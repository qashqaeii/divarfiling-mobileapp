package ir.divarfiling.mobile.feature.filing.insights

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import java.text.NumberFormat
import java.util.Locale

private fun fa(s:String)=DateUtils.toPersianDigits(s)
private fun n(value: Number)=fa(NumberFormat.getNumberInstance(Locale.US).apply{maximumFractionDigits=2}.format(value))
@Composable
private fun ActionCard(title:String, subtitle:String, content:@Composable ColumnScope.()->Unit){
    Surface(Modifier.fillMaxWidth(),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)){
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold,color=DfThemeColors.textPrimary())
            if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.meta,color=DfThemeColors.textSecondary())
            content()
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CrmIntelligencePanel(state:CrmIntelligenceState,radar:OpportunityRadarV2?,onSelect:(List<Long>)->Unit,
    onLoad:()->Unit,onReminder:(Long,Long?,Int)->Unit){
    val candidates=radar?.views?.values?.flatten().orEmpty().distinctBy{it.listingId}
    var search by rememberSaveable{mutableStateOf("")}
    var picker by rememberSaveable{mutableStateOf(false)}
    var reminderListing by rememberSaveable{mutableStateOf<Long?>(null)}
    var reminderCustomer by rememberSaveable{mutableStateOf<Long?>(null)}
    val current=state.matches?.items?.firstOrNull{it.listingId==reminderListing}
    if(current!=null) ReminderSheet(current,reminderCustomer,state.reminderLoading,
        onDismiss={reminderListing=null;reminderCustomer=null},onConfirm={minutes->
            onReminder(current.listingId,reminderCustomer,minutes);reminderListing=null;reminderCustomer=null
        })
    if(picker) DfModalBottomSheet(onDismissRequest={picker=false}){
        DfSheetScaffold(title="انتخاب فرصت‌ها",subtitle="حداکثر هشت ملک از رادار جامعه فعلی",onClose={picker=false},bodyHeightFraction=.86f){
            DfTextField(search,{search=it.take(100)},label="جست‌وجوی عنوان یا محله")
            candidates.filter{search.isBlank()||it.title.contains(search,true)||it.neighborhood.contains(search,true)}.take(100).forEach{row->
                val checked=row.listingId in state.selectedIds
                Surface(onClick={
                    if(!state.reminderLoading && (checked||state.selectedIds.size<8))
                        onSelect(if(checked) state.selectedIds-row.listingId else state.selectedIds+row.listingId)
                },shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.3f)){
                    Row(Modifier.fillMaxWidth().heightIn(min=56.dp).padding(8.dp),verticalAlignment=Alignment.CenterVertically){
                        Checkbox(checked=checked,onCheckedChange=null,enabled=!state.reminderLoading&&(checked||state.selectedIds.size<8))
                        Column(Modifier.weight(1f).padding(horizontal=8.dp)){
                            Text(row.title,style=AppTypography.labelLarge)
                            Text(row.neighborhood,style=AppTypography.meta)
                        }
                    }
                }
            }
            Button(onClick={picker=false},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("تأیید انتخاب")}
        }
    }
    ActionCard("تطبیق فرصت با مشتری","مشتریان شخصی و فعال در CRM؛ بدون نمایش شماره تماس یا اطلاعات خصوصی اضافی."){
        Text("${n(state.selectedIds.size)} از ۸ ملک انتخاب شده",style=AppTypography.labelLarge)
        if(state.selectedIds.isEmpty())Text("ملک را از رادار یا فهرست فرصت‌ها انتخاب کنید.",style=AppTypography.meta)
        if(state.selectedIds.any{id->candidates.none{it.listingId==id}}) Text("بعضی فایل‌های انتخاب‌شده از جامعه قبلی هستند؛ می‌توانید انتخاب را تغییر دهید.",style=AppTypography.meta)
        if(state.selectedIds.isNotEmpty()) TextButton(onClick={onSelect(emptyList())},enabled=!state.reminderLoading,modifier=Modifier.heightIn(min=48.dp)){Text("پاک کردن انتخاب")}
        state.selectedIds.forEach{id->
            val row=candidates.firstOrNull{it.listingId==id}
            Text(row?.title?:state.matches?.items?.firstOrNull{it.listingId==id}?.title?:"فایل ${n(id)}",style=AppTypography.bodyDescription)
        }
        OutlinedButton(onClick={picker=true},enabled=!state.reminderLoading,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("انتخاب یا تغییر املاک")}
        Button(onClick=onLoad,enabled=state.selectedIds.isNotEmpty()&&!state.loading&&!state.reminderLoading,
            modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(state.loading)"در حال تطبیق…" else "یافتن مشتریان مناسب")}
        if(state.loading)LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = DfThemeColors.textSecondary())
        state.error?.let{Text(it,color=DfThemeColors.error(),style=AppTypography.bodyDescription)}
        state.reminderError?.let{Text(it,color=DfThemeColors.error(),style=AppTypography.bodyDescription)}
        state.reminder?.let{result->
            Text(if(result.created)"پیگیری ثبت شد." else "پیگیری باز قبلی وجود دارد؛ دوباره ثبت نشد.",color=DfThemeColors.textSecondary(),style=AppTypography.labelLarge)
            Text("زمان ثبت‌شده: "+(DateUtils.formatJalaliDateTime(result.dueAt)?:fa(result.dueAt)),style=AppTypography.meta)
        }
        if(state.reminderLoading)Text("در حال ثبت پیگیری…",style=AppTypography.meta)
    }
    state.matches?.let{matches->
        ActionCard("نتیجه تطبیق","${n(matches.contactCount)} مخاطب واجد بررسی؛ حداکثر ${n(matches.matchLimit)} نتیجه برای هر ملک."){
            matches.items.forEach{item->
                Text(item.title,style=AppTypography.sectionTitle,fontWeight=FontWeight.Bold)
                Text(when(item.reason){"not_owner"->"مالک احتمالی تأیید نشده؛ تطبیق مشتری انجام نمی‌شود."
                    "unavailable"->"آگهی برای پیگیری در دسترس نیست."
                    else->"${n(item.matchCount)} مشتری منطبق"},style=AppTypography.meta)
                if(item.health=="unknown")Text("سلامت آگهی نامشخص است.",style=AppTypography.meta)
                if(item.reason!="unavailable")OutlinedButton(onClick={reminderListing=item.listingId;reminderCustomer=null},
                    enabled=!state.reminderLoading,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("ثبت پیگیری ملک")}
                item.matches.forEach{contact->
                    Surface(shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f)){
                        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                                Column(Modifier.weight(1f)){Text(contact.name,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold);Text(contact.customerType,style=AppTypography.meta)}
                                Text(n(contact.score),color=DfThemeColors.textSecondary(),style=AppTypography.sectionTitle,fontWeight=FontWeight.Bold)
                            }
                            LinearProgressIndicator(progress={(contact.score/100f).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth())
                            contact.reasons.forEach{Text("• "+it,style=AppTypography.bodyDescription)}
                            OutlinedButton(onClick={reminderListing=item.listingId;reminderCustomer=contact.customerId},enabled=!state.reminderLoading,
                                modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("ثبت پیگیری این مشتری")}
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class,ExperimentalLayoutApi::class)
@Composable
private fun ReminderSheet(item:DatasetCrmListing,customerId:Long?,loading:Boolean,onDismiss:()->Unit,onConfirm:(Int)->Unit){
    var minutes by rememberSaveable{mutableIntStateOf(1440)}
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="زمان پیگیری",subtitle=item.title,onClose=onDismiss,bodyHeightFraction=.65f){
            Text(item.matches.firstOrNull{it.customerId==customerId}?.name?:"پیگیری ملک بدون مخاطب",style=AppTypography.labelLarge)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf(60 to "۱ ساعت",240 to "۴ ساعت",1440 to "۲۴ ساعت",4320 to "۳ روز",10080 to "یک هفته").forEach{(v,label)->
                    FilterChip(selected=minutes==v,onClick={minutes=v},label={Text(label)},modifier=Modifier.heightIn(min=48.dp))
                }
            }
            Text("اگر پیگیری باز مشابه وجود داشته باشد، همان رکورد برگردانده می‌شود.",style=AppTypography.meta)
            Button(onClick={onConfirm(minutes)},enabled=!loading,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("تأیید ثبت یادآوری")}
        }
    }
}

internal fun evidenceShareText(result:EvidenceResponse):String=buildString{
    appendLine(if(result.audience=="customer")"گزارش بازار برای مشتری" else "گزارش تحلیلی بازار")
    appendLine(if(result.mode=="sale")"فروش" else "اجاره")
    if(result.audience=="manager")result.datasetName?.takeIf{it.isNotBlank()}?.let{appendLine(it)}
    appendLine("تاریخ داده: "+result.generatedAt)
    result.facts.forEach{f->appendLine("${f.label}: ${n(f.value)} ${f.unit}"+(f.location?.let{" · $it"}?:""));appendLine(f.note)}
    if(result.audience=="manager")result.recommendations.forEach{appendLine(it.text)}
    result.limitations.forEach{appendLine("• $it")}
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EvidenceAssistantPanel(state:EvidenceState,mode:String?,ready:Boolean,
    onRequest:(String,String,String,Boolean,String?)->Unit,onSection:(String)->Unit){
    var question by rememberSaveable{mutableStateOf("")}
    var topic by rememberSaveable{mutableStateOf("auto")}
    var ai by rememberSaveable{mutableStateOf(false)}
    val focus=LocalFocusManager.current
    val context=LocalContext.current
    val active=state.takeIf{it.mode==mode}
    val available=ready&&mode!=null&&active?.loading!=true
    fun request(audience:String?=null){
        val m=mode?:return
        focus.clearFocus()
        onRequest(m,if(audience==null)question else "",if(audience==null)topic else "auto",ai&&topic=="auto",audience)
    }
    ActionCard("دستیار تخصصی بازار","پاسخ از شواهد محاسبه‌شده همان دیتاست، نوع معامله و فیلترهای فعلی."){
        FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
            listOf("auto" to "سؤال آزاد","overview" to "نمای کلی","price" to "قیمت","geography" to "محله‌ها",
                "competition" to "رقابت","opportunities" to "فرصت‌ها","history" to "تاریخچه","quality" to "کیفیت").forEach{(v,label)->
                FilterChip(selected=topic==v,onClick={topic=v},label={Text(label)},modifier=Modifier.heightIn(min=48.dp))
            }
        }
        DfTextField(question,{question=it.take(500)},label="سؤال شما",singleLine=false,minLines=2,maxLines=4,
            helperText="مثلاً قیمت هر متر در این دیتاست چقدر است؟")
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Column(Modifier.weight(1f)){
                Text("انتخاب شواهد با هوش مصنوعی",style=AppTypography.labelLarge)
                Text("اختیاری؛ سؤال را بدون اطلاعات شخصی وارد کنید. آمار از سرور محاسبه می‌شود.",style=AppTypography.meta)
            }
            Switch(checked=ai,onCheckedChange={ai=it},enabled=topic=="auto")
        }
        Button(onClick={request()},enabled=available&&(topic!="auto"||question.isNotBlank()),
            modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("بررسی سؤال")}
        HorizontalDivider()
        Text("گزارش قابل اشتراک",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
        OutlinedButton(onClick={request("customer")},enabled=available,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("گزارش مناسب مشتری")}
        OutlinedButton(onClick={request("manager")},enabled=available,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("گزارش داخلی مدیر")}
        if(!ready)Text("ابتدا تحلیل را به‌روزرسانی کنید.",style=AppTypography.meta)
        if(active?.loading==true)LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = DfThemeColors.textSecondary())
        active?.error?.let{Text(it,style=AppTypography.bodyDescription,color=DfThemeColors.error())}
    }
    active?.response?.let{result->
        ActionCard(if(result.audience=="customer")"گزارش مشتری" else if(result.audience=="manager")"گزارش داخلی" else "شواهد پاسخ",
            result.message?: "داده‌های محاسبه‌شده از جامعه فعلی"){
            if(result.aiState!=null)Text(if(result.aiState=="ok")"انتخاب شواهد با AI" else "انتخاب شواهد محلی",style=AppTypography.meta)
            if(result.facts.isEmpty())Text("شواهد مرتبط کافی نیست.",style=AppTypography.bodyDescription)
            result.facts.forEach{fact->
                Surface(shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f)){
                    Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                        Text(fact.label,style=AppTypography.labelLarge)
                        Text(n(fact.value)+" "+fact.unit,style=AppTypography.sectionTitle,color=DfThemeColors.textSecondary(),fontWeight=FontWeight.Bold)
                        fact.location?.let{Text(it,style=AppTypography.meta)}
                        fact.sampleCount?.let{Text("${n(it)} نمونه",style=AppTypography.meta)}
                        Text(fact.note,style=AppTypography.meta)
                        if(fact.action.isNotBlank())TextButton(onClick={onSection(fact.action)},modifier=Modifier.heightIn(min=48.dp)){Text("مشاهده تحلیل")}
                    }
                }
            }
            result.recommendations.forEach{rec->
                Text(rec.text,style=AppTypography.bodyDescription)
                TextButton(onClick={onSection(rec.section)},modifier=Modifier.heightIn(min=48.dp)){Text("رفتن به بخش مربوط")}
            }
            Text("محدودیت‌ها",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            result.limitations.forEach{Text("• "+it,style=AppTypography.meta)}
            if(result.audience!=null)Button(onClick={
                val intent=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,evidenceShareText(result))}
                context.startActivity(Intent.createChooser(intent,"اشتراک گزارش بازار"))
            },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("اشتراک گزارش")}
        }
    }
}
