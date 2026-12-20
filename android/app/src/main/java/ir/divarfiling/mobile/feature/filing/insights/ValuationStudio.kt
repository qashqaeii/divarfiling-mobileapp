package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import java.text.NumberFormat
import java.util.Locale

private fun fa(s:String)=DateUtils.toPersianDigits(s)
private fun number(n:Number?):String=n?.let{fa(NumberFormat.getNumberInstance(Locale.US).apply{maximumFractionDigits=1}.format(it))}?:"نامشخص"
private fun money(n:Number?):String=if(n==null)"داده کافی نیست" else number(n)+" تومان"
@Composable
private fun ValCard(title:String,subtitle:String,content:@Composable ColumnScope.()->Unit){
    Surface(Modifier.fillMaxWidth(),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)){
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold,color=DfThemeColors.textPrimary())
            if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.meta,color=DfThemeColors.textSecondary())
            content()
        }
    }
}
@Composable
private fun ValLine(label:String,value:String){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
        Text(label,Modifier.weight(1f),style=AppTypography.meta,color=DfThemeColors.textSecondary())
        Text(value,Modifier.weight(1f),style=AppTypography.labelLarge,color=DfThemeColors.textPrimary(),fontWeight=FontWeight.SemiBold)
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ValuationStudio(state:ValuationUiState,datasetMode:String,onCatalog:()->Unit,onDraft:(Map<String,String>)->Unit,onEstimate:()->Unit){
    val f=state.draft
    val focus=LocalFocusManager.current
    fun update(key:String,value:String){
        var next=f+ (key to value)
        if(key=="city")next=next-"neighborhood"-"street"
        if(key=="neighborhood")next=next-"street"
        // Explicit detachment preserves subject exclusion when correcting its details.
        if(key=="mode" && value!=f["mode"])next=next-"subject_id"-"asking"
        onDraft(next)
    }
    val modes=if(datasetMode=="mixed")listOf("sale","rent")else listOf(datasetMode).filter{it in setOf("sale","rent")}
    val city=state.catalog?.cities?.firstOrNull{it.name==f["city"]}
    val neighborhood=city?.neighborhoods?.firstOrNull{it.name==f["neighborhood"]}
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp)){
        ValCard("استودیو ارزش‌گذاری ملک","برآورد از قیمت پیشنهادی آگهی‌های مشابه همین دیتاست؛ مستقل از فیلترهای عمومی تحلیل."){
            if(f["subject_id"]!=null){
                Text("ملک از رادار انتخاب شده؛ نوع ملک و مشخصات را تأیید کنید. خود ملک از نمونه‌های مشابه حذف می‌شود.",
                    style=AppTypography.meta,color=DfThemeColors.textSecondary())
                TextButton(onClick={onDraft(f-"subject_id")},modifier=Modifier.heightIn(min=48.dp)){Text("حذف ارتباط با ملک مرجع")}
            }
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                modes.forEach{mode->FilterChip(selected=f["mode"]==mode,onClick={update("mode",mode)},label={Text(if(mode=="sale")"فروش" else "اجاره")},modifier=Modifier.heightIn(min=48.dp))}
            }
            Text("۱. موقعیت ملک",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            if(state.catalogLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if(state.catalogError!=null){
                Text("فهرست موقعیت‌ها در دسترس نیست؛ ورود دستی امکان‌پذیر است.",style=AppTypography.meta)
                TextButton(onClick=onCatalog,modifier=Modifier.heightIn(min=48.dp)){Text("دریافت مجدد موقعیت‌ها")}
            }
            LocationField("شهر",f["city"].orEmpty(),state.catalog?.cities.orEmpty().map{it.name to it.count}){update("city",it)}
            LocationField("محله",f["neighborhood"].orEmpty(),city?.neighborhoods.orEmpty().map{it.name to it.count}){update("neighborhood",it)}
            LocationField("خیابان (اختیاری)",f["street"].orEmpty(),(neighborhood?.streets?:city?.streets).orEmpty().map{it.name to it.count}){update("street",it)}
            Text("۲. مشخصات ملک",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                valuationTypes.forEach{type->FilterChip(selected=f["property_type"]==type,onClick={update("property_type",type)},label={Text(type)},modifier=Modifier.heightIn(min=48.dp))}
            }
            DfTextField(f["area"].orEmpty(),{update("area",it.take(24))},label="متراژ (متر مربع)",keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                DfTextField(f["rooms"].orEmpty(),{update("rooms",it.take(3))},Modifier.weight(1f),label="اتاق (اختیاری)",keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
                DfTextField(f["build_year"].orEmpty(),{update("build_year",it.take(4))},Modifier.weight(1f),label="سال ساخت شمسی",keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
            }
            DfTextField(f["floor"].orEmpty(),{update("floor",it.take(4))},label="طبقه (اختیاری؛ منفی برای زیرزمین)")
            listOf("parking" to "پارکینگ","elevator" to "آسانسور","storage" to "انباری").forEach{(key,label)->
                Text(label,style=AppTypography.labelLarge)
                FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    listOf("" to "مهم نیست","1" to "دارد","0" to "ندارد").forEach{(v,l)->FilterChip(selected=f[key].orEmpty()==v,onClick={update(key,v)},label={Text(l)},modifier=Modifier.heightIn(min=48.dp))}
                }
            }
            Text("۳. قیمت پیشنهادی برای مقایسه",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            DfMoneyField(f["asking"].orEmpty(),{update("asking",it)},label=if(f["mode"]=="rent")"رهن کامل معادل (اختیاری)" else "قیمت کل فروش (اختیاری)")
            val error=valuationError(f)
            if(error!=null)Text(error,style=AppTypography.meta,color=DfThemeColors.textSecondary())
            if(state.error!=null)Text(state.error,style=AppTypography.bodyDescription,color=DfThemeColors.error())
            Button(onClick={focus.clearFocus();onEstimate()},enabled=!state.loading&&error==null,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){
                if(state.loading){CircularProgressIndicator(Modifier.size(20.dp),strokeWidth=2.dp);Spacer(Modifier.width(8.dp))}
                Text(if(state.loading)"در حال بررسی نمونه‌ها…" else "محاسبه ارزش پیشنهادی")
            }
        }
        state.result?.let{ValuationReport(it)}
    }
}

@Composable
private fun LocationField(label:String,value:String,options:List<Pair<String,Int>>,onChange:(String)->Unit){
    var expanded by remember{mutableStateOf(false)}
    val visible=remember(options,value){options.filter{value.isBlank()||it.first.contains(value,true)}.take(40)}
    DfTextField(value,{onChange(it.take(200));expanded=false},label=label)
    if(options.isNotEmpty()){
        Box{
            TextButton(onClick={expanded=!expanded},enabled=visible.isNotEmpty(),modifier=Modifier.heightIn(min=48.dp)){Text(if(expanded)"بستن پیشنهادها" else "مشاهده موقعیت‌های مطابق متن")}
            DropdownMenu(expanded=expanded&&visible.isNotEmpty(),onDismissRequest={expanded=false},modifier=Modifier.heightIn(max=300.dp)){
                visible.forEach{(name,count)->DropdownMenuItem(text={Text("$name · ${fa(count.toString())} آگهی")},onClick={expanded=false;onChange(name)})}
            }
        }
    }
}

@Composable
private fun ValuationReport(r:ValuationResult){
    val estimate=r.estimate
    ValCard("گزارش ارزش‌گذاری",if(r.locationScope=="street")"محدوده دقیق خیابان" else "محدوده محله"){
        ValLine("ملک مرجع","${r.subject.propertyType} · ${number(r.subject.area)} متر")
        ValLine("موقعیت",listOf(r.subject.city,r.subject.neighborhood,r.subject.street).filter{it.isNotBlank()}.joinToString(" · "))
        if(r.available&&estimate!=null){
            Text("میانه قیمت پیشنهادی مشابه‌ها",style=AppTypography.meta,color=DfThemeColors.textSecondary())
            Text(money(estimate.central),style=AppTypography.sectionTitle,color=DfThemeColors.textSecondary(),fontWeight=FontWeight.Bold)
            Surface(shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.4f)){
                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    ValLine("چارک پایین",money(estimate.low))
                    LinearProgressIndicator(progress={if(estimate.high==estimate.low) .5f else ((estimate.central-estimate.low).toDouble()/(estimate.high-estimate.low)).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(4.dp),color=DfThemeColors.textSecondary())
                    ValLine("چارک بالا",money(estimate.high))
                    Text("بازه ۵۰٪ میانی قیمت‌ها؛ نه بازه پیش‌بینی یا قیمت قطعی معامله.",style=AppTypography.meta)
                }
            }
            r.evidenceScore?.let{
                ValLine("امتیاز پوشش شواهد (نه اطمینان آماری)",fa("$it از 100"))
                LinearProgressIndicator(progress={(it/100f).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(4.dp),color=DfThemeColors.textSecondary())
            }
            ValLine("نمونه استفاده‌شده",number(r.usedCount))
            ValLine("نمونه واجد شرایط",number(r.eligibleCount))
            r.askingDifferencePct?.let{ValLine("اختلاف قیمت واردشده با میانه",number(it)+"٪")}
            Text("سناریوهای پیشنهادی",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            listOf("conservative" to "محافظه‌کارانه","balanced" to "متعادل","upper" to "سقف مقایسه").forEach{(key,label)->ValLine(label,money(r.scenarios[key]))}
        }else{
            Text("نمونه مشابه کافی نیست.",style=AppTypography.sectionTitle,color=DfThemeColors.textPrimary())
            Text("${number(r.eligibleCount)} نمونه از حداقل ${number(r.minimum?:r.methodology.minimumPeers)} مورد؛ مشخصات یا محدوده را بازبینی کنید.",style=AppTypography.bodyDescription)
        }
        r.neighborhoodReference?.let{reference->
            HorizontalDivider()
            Text("مرجع محله (جدا از خیابان)",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            ValLine("نمونه",number(reference.eligibleCount))
            ValLine("میانه محله",money(reference.estimate?.central))
        }
        Text("روش: حداکثر ${number(r.methodology.maximumPeers)} نمونه؛ بازه متراژ ±${number(r.methodology.areaTolerancePct)}٪؛ انتشار حداکثر ${number(r.methodology.maxAgeDays)} روز قبل. وضعیت فعال فقط آخرین وضعیت ثبت‌شده است.",style=AppTypography.meta,color=DfThemeColors.textSecondary())
    }
    if(r.peers.isNotEmpty()){
        var limit by remember(r){mutableIntStateOf(5)}
        ValCard("نمونه‌های مشابه","ترتیب نزدیکی مشخصات طبق موتور سرور؛ نمونه‌های نامشخص را قبل از تصمیم بررسی کنید."){
            r.peers.take(limit).forEach{p->
                Text(p.title,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                Text(listOf(p.neighborhood,p.street,number(p.area)+" متر",number(p.ageDays)+" روز قبل").filter{it.isNotBlank()}.joinToString(" · "),style=AppTypography.meta)
                ValLine("قیمت آگهی",money(p.price))
                ValLine("قیمت مقایسه‌ای",money(p.normalized))
                ValLine("وضعیت ثبت‌شده",if(p.health=="active")"فعال" else "نامشخص")
                HorizontalDivider()
            }
            if(limit<r.peers.size)OutlinedButton(onClick={limit+=5},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("نمونه‌های بیشتر")}
        }
    }
    if(r.streetComparison.isNotEmpty()){
        var limit by remember(r){mutableIntStateOf(5)}
        ValCard("مقایسه خیابان‌ها","مرجع‌های مستقل با نمونه‌های کافی؛ نه قیمت قطعی ملک."){
            r.streetComparison.take(limit).forEach{street->
                Text(listOf(street.neighborhood,street.street).filter{it.isNotBlank()}.joinToString(" · "),style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                ValLine("میانه",money(street.central))
                ValLine("بازه میانی",money(street.low)+" تا "+money(street.high))
                ValLine("تعداد نمونه",number(street.count))
                HorizontalDivider()
            }
            if(limit<r.streetComparison.size) TextButton(onClick={limit+=5},modifier=Modifier.heightIn(min=48.dp)){Text("خیابان‌های بیشتر")}
        }
    }
}
