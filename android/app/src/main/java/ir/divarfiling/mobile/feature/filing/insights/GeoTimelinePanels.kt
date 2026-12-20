package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.PI

internal enum class AtlasLayer(val label: String, val unit: String) {
    Density("تراکم","آگهی"), Price("قیمت","تومان"), Relative("اختلاف نسبی","٪"),
    Owner("مالک احتمالی","٪"), Competition("رقابت","٪"), Freshness("تازگی","٪"),
    Active("سلامت ثبت‌شده","٪"), Area("متراژ","متر"), Age("سن بنا","سال"), Dispersion("پراکندگی","٪")
}
internal fun atlasValue(c: GeoCellV2, layer: AtlasLayer): Double? = when(layer) {
    AtlasLayer.Density -> c.count.toDouble()
    AtlasLayer.Price -> c.median
    AtlasLayer.Relative -> c.relativePct
    AtlasLayer.Owner -> c.insights.owner?.value
    AtlasLayer.Competition -> c.insights.competition?.value
    AtlasLayer.Freshness -> c.insights.freshness?.value
    AtlasLayer.Active -> c.insights.active?.value
    AtlasLayer.Area -> c.insights.area?.value
    AtlasLayer.Age -> c.insights.age?.value
    AtlasLayer.Dispersion -> c.insights.dispersion?.value
}?.takeIf { it.isFinite() }

internal fun validGeoCell(c: GeoCellV2): Boolean =
    c.count > 0 && c.id.matches(Regex("[0-9]{4}:[0-9]{4}")) &&
        c.bounds.size == 2 && c.bounds.all { it.size == 2 && it.all(Double::isFinite) } &&
        c.bounds[0][0] in -90.0..90.0 && c.bounds[1][0] in -90.0..90.0 &&
        c.bounds[0][1] in -180.0..180.0 && c.bounds[1][1] in -180.0..180.0 &&
        c.bounds[0][0] < c.bounds[1][0] && c.bounds[0][1] < c.bounds[1][1]

internal data class AtlasRect(val id: String, val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun contains(x: Float,y: Float) = x in left..right && y in top..bottom
}
internal fun atlasRects(cells: List<GeoCellV2>, width: Float, height: Float): List<AtlasRect> {
    val valid = cells.filter(::validGeoCell)
    if(valid.isEmpty() || width <= 0 || height <= 0) return emptyList()
    val south=valid.minOf { it.bounds[0][0] }; val north=valid.maxOf { it.bounds[1][0] }
    val west=valid.minOf { it.bounds[0][1] }; val east=valid.maxOf { it.bounds[1][1] }
    val factor=cos((south+north)/2*PI/180).coerceAtLeast(.01)
    val spanX=(east-west)*factor; val spanY=north-south
    val scale=minOf(width/spanX,height/spanY)
    val ox=(width-spanX*scale)/2; val oy=(height-spanY*scale)/2
    return valid.map { c ->
        fun x(v:Double)=(ox+(v-west)*factor*scale).toFloat()
        fun y(v:Double)=(oy+(north-v)*scale).toFloat()
        AtlasRect(c.id,x(c.bounds[0][1]),y(c.bounds[1][0]),x(c.bounds[1][1]),y(c.bounds[0][0]))
    }
}
private fun digits(s:String)=DateUtils.toPersianDigits(s)
private fun num(n:Double?):String=n?.takeIf{it.isFinite()}?.let{
    digits(NumberFormat.getNumberInstance(Locale.US).apply{maximumFractionDigits=1}.format(it))
} ?: "نامشخص"
private fun amount(n:Double?):String {
    if(n==null || !n.isFinite())return "داده کافی نیست"
    return when { n>=1e9 -> num(n/1e9)+" میلیارد"; n>=1e6 -> num(n/1e6)+" میلیون"; else -> num(n) }
}
internal fun geoLayerValueText(value:Double?,layer:AtlasLayer):String = when {
    value==null || !value.isFinite() -> "داده ناکافی"
    layer==AtlasLayer.Price -> amount(value)+" تومان"
    else -> num(value)+" "+layer.unit
}
private fun date(s:String)=DateUtils.formatJalaliDate(s) ?: digits(s)
private fun metricName(s:String)=when(s){"price_per_sqm"->"قیمت هر متر مربع";"price"->"قیمت کل فروش";"full_deposit"->"رهن کامل معادل";else->s}

@Composable
private fun AtlasCard(title:String, subtitle:String, content:@Composable ColumnScope.()->Unit){
    Surface(Modifier.fillMaxWidth(),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)){
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold,color=DfThemeColors.textPrimary())
            if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.meta,color=DfThemeColors.textSecondary())
            content()
        }
    }
}
@Composable
private fun StatLine(label:String,value:String){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
        Text(label,Modifier.weight(1f),style=AppTypography.bodyDescription,color=DfThemeColors.textSecondary())
        Text(value,Modifier.weight(1f),style=AppTypography.labelLarge,fontWeight=FontWeight.SemiBold,color=DfThemeColors.textPrimary())
    }
}
@Composable
private fun RatioBar(value:Double?){
    if(value!=null&&value.isFinite()) LinearProgressIndicator(progress={(value/100).coerceIn(0.0,1.0).toFloat()},
        modifier=Modifier.fillMaxWidth().height(4.dp),color=DfThemeColors.textSecondary())
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GeoIntelligencePanel(geo:GeoIntelligenceV2?,filters:Map<String,String>,onApply:(Map<String,String>)->Unit){
    if(geo==null){AtlasCard("هوش جغرافیایی","داده کافی برای این جامعه موجود نیست."){};return}
    val cells=remember(geo){geo.cells.filter(::validGeoCell)}
    var layer by rememberSaveable{mutableStateOf(AtlasLayer.Density)}
    var selectedId by rememberSaveable{mutableStateOf<String?>(null)}
    val id=selectedId?.takeIf{selected -> cells.any{it.id==selected}} ?: cells.firstOrNull()?.id
    val current=cells.firstOrNull{it.id==id}
    val values=remember(cells,layer){cells.mapNotNull{atlasValue(it,layer)}}
    val low=values.minOrNull();val high=values.maxOrNull()
    val accent=DfThemeColors.textSecondary();val muted=DfThemeColors.textSecondary()
    AtlasCard("اطلس هوش جغرافیایی","شبکه تحلیلی بر اساس مختصات گزارش‌شده؛ نه مرز رسمی محله یا نشانی دقیق."){
        StatLine("شاخص مالی",metricName(geo.metric))
        StatLine("میانه جامعه",amount(geo.baselineMedian)+" تومان")
        StatLine("نمونه‌های دارای مختصات",digits("${geo.coverage.validCoordinateCount} از ${geo.total}"))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            AtlasLayer.entries.forEach{ item ->
                FilterChip(selected=layer==item,onClick={layer=item},label={Text(item.label)},modifier=Modifier.heightIn(min=48.dp))
            }
        }
        if(cells.isEmpty()) Text("هیچ سلول واجد شرایطی وجود ندارد.",style=AppTypography.bodyDescription)
        else{
            Text("لایه فعال: ${layer.label}",style=AppTypography.labelLarge,fontWeight=FontWeight.SemiBold,color=accent)
            GeoAnalysisNativeMap(cells, layer, id, onSelect={selectedId=it},
                modifier=Modifier.fillMaxWidth().height(290.dp))
            if(low!=null && high!=null) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically){
                    Text(geoLayerValueText(low,layer),style=AppTypography.meta,color=muted)
                    Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(2.dp)){
                        listOf(.28f,.44f,.60f,.76f,.92f).forEach{alpha->
                            Box(Modifier.weight(1f).height(9.dp).background(accent.copy(alpha=alpha)))
                        }
                    }
                    Text(geoLayerValueText(high,layer),style=AppTypography.meta,color=muted)
                }
            }
            Text("خاکستری: داده ناکافی · برای جزئیات، سلول را لمس کنید.",style=AppTypography.meta,color=muted)
            val index=cells.indexOfFirst{it.id==id}.coerceAtLeast(0)
            if(cells.size>1) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                TextButton(onClick={selectedId=cells[index-1].id},enabled=index>0,modifier=Modifier.heightIn(min=48.dp)){Text("قبلی")}
                Text(digits("${index+1} از ${cells.size}"),style=AppTypography.meta)
                TextButton(onClick={selectedId=cells[index+1].id},enabled=index<cells.lastIndex,modifier=Modifier.heightIn(min=48.dp)){Text("بعدی")}
            }
            current?.let{cell->
                val title=cell.insights.reportedArea?.let{"${it.city} · ${it.neighborhood}"} ?: "سلول تحلیلی ${digits(cell.id)}"
                Text(title,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                StatLine("تعداد آگهی",digits(cell.count.toString()))
                StatLine(layer.label,geoLayerValueText(atlasValue(cell,layer),layer))
                Button(onClick={onApply((filters-"geo_neighborhood"-"geo_city")+("geo_cell" to cell.id))},
                    modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("تحلیل همین سلول")}
            }
        }
        if(filters.keys.any{it in setOf("geo_cell","geo_city","geo_neighborhood")}){
            TextButton(onClick={onApply(filters-"geo_cell"-"geo_city"-"geo_neighborhood")},modifier=Modifier.heightIn(min=48.dp)){Text("حذف محدودیت جغرافیایی تحلیل")}
        }
        Text("نمایش ${digits(geo.coverage.shownCount.toString())} نمونه؛ ${digits(geo.coverage.sparseHiddenCount.toString())} نمونه در سلول‌های کم‌تعداد و ${digits(geo.coverage.capHiddenCount.toString())} نمونه به دلیل سقف نمایش کنار گذاشته شده‌اند.",style=AppTypography.meta,color=muted)
    }
    Spacer(Modifier.height(10.dp))
    var streets by remember{mutableStateOf(false)}
    var limit by remember(streets){mutableIntStateOf(10)}
    AtlasCard("رتبه‌بندی محله‌ها و خیابان‌ها","میانه شاخص مالی؛ فقط گروه‌های دارای نمونه کافی."){
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            FilterChip(selected=!streets,onClick={streets=false},label={Text("محله‌ها")},modifier=Modifier.heightIn(min=48.dp))
            FilterChip(selected=streets,onClick={streets=true},label={Text("خیابان‌ها")},modifier=Modifier.heightIn(min=48.dp))
        }
        val groups=if(streets)geo.streets else geo.neighborhoods
        val total=if(streets)geo.streetGroups else geo.neighborhoodGroups
        if(groups.isEmpty()) Text("گروه قابل مقایسه موجود نیست.",style=AppTypography.bodyDescription)
        groups.take(limit).forEach{group->
            Text("${group.city} · ${group.street?:group.neighborhood.orEmpty()}",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            StatLine("میانه",amount(group.median)+" تومان")
            StatLine("نمونه / اختلاف با جامعه",digits(group.count.toString())+" / "+num(group.relativePct)+"٪")
            if(!streets&&group.neighborhood!=null){
                TextButton(onClick={onApply((filters-"geo_cell")+mapOf("geo_city" to group.city,"geo_neighborhood" to group.neighborhood))},modifier=Modifier.heightIn(min=48.dp)){Text("تحلیل این محله")}
            }
            HorizontalDivider()
        }
        if(limit<groups.size) TextButton(onClick={limit+=10},modifier=Modifier.heightIn(min=48.dp)){Text("نمایش بیشتر")}
        Text(digits("${groups.size} گروه از $total در پاسخ سرور"),style=AppTypography.meta,color=muted)
    }
}

internal fun timelineSegments(rows:List<TimelineWeekV2>):List<Pair<Int,Int>> =
    (0 until (rows.size-1).coerceAtLeast(0)).filter{ i->rows[i].median?.isFinite()==true&&rows[i+1].median?.isFinite()==true }.map{it to it+1}

@Composable
internal fun MarketTimelinePanel(timeline:MarketTimelineV2?){
    if(timeline==null){AtlasCard("تاریخچه بازار","داده تاریخچه در دسترس نیست."){};return}
    var history by remember{mutableStateOf(false)}
    val rows=if(history)timeline.history else timeline.publication
    var selected by remember(history,rows){mutableIntStateOf(rows.indexOfLast{it.median?.isFinite()==true}.takeIf{it>=0} ?: rows.indexOfLast{it.count>0}.coerceAtLeast(0))}
    AtlasCard("روند هفتگی بازار","انتشار آگهی با تغییر ثبت‌شده قیمت متفاوت است؛ هیچ‌کدام تاریخچه معاملات قطعی نیست."){
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            FilterChip(selected=!history,onClick={history=false},label={Text("انتشار آگهی")},modifier=Modifier.heightIn(min=48.dp))
            FilterChip(selected=history,onClick={history=true},label={Text("تغییرات قیمت")},modifier=Modifier.heightIn(min=48.dp))
        }
        Text(metricName(if(history)timeline.historyMetric else timeline.publicationMetric),style=AppTypography.labelLarge)
        if(history&&timeline.historyLimited) Text("حجم تاریخچه بیشتر از سقف محاسبه سرور است.",style=AppTypography.bodyDescription)
        else if(rows.isEmpty()) Text("تاریخچه ثبت‌شده موجود نیست.",style=AppTypography.bodyDescription)
        else{
            val vals=rows.mapNotNull{it.median?.takeIf(Double::isFinite)}
            val lo=vals.minOrNull();val hi=vals.maxOrNull()
            val accent=DfThemeColors.textSecondary();val secondary=DfThemeColors.textSecondary()
            if(lo==null||hi==null) Text("برای میانه هفتگی نمونه کافی وجود ندارد.",style=AppTypography.bodyDescription)
            else if(vals.size==1) {
                Surface(color=DfThemeColors.surfaceVariant(),shape=FilingChrome.shapeSmall){
                    Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                        Text("فقط یک هفته دارای میانه معتبر است",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold,color=DfThemeColors.textPrimary())
                        Text("برای نمایش روند، دست‌کم دو هفته با داده معتبر لازم است.",style=AppTypography.meta,color=secondary)
                        Text(amount(vals.single())+" تومان",style=AppTypography.sectionTitle,color=accent,fontWeight=FontWeight.Bold)
                    }
                }
            } else Canvas(Modifier.fillMaxWidth().height(160.dp).semantics{contentDescription="نمودار میانه هفتگی؛ هفته‌های بدون داده به هم وصل نشده‌اند."}
                .pointerInput(rows){detectTapGestures{p->selected=((p.x/size.width)*(rows.size-1)).toInt().coerceIn(0,rows.lastIndex)}}){
                fun x(i:Int)=if(rows.size==1)size.width/2 else i*size.width/(rows.size-1)
                fun y(v:Double)=size.height-8.dp.toPx()-(size.height-16.dp.toPx())*(if(lo==hi) .5f else ((v-lo)/(hi-lo)).toFloat())
                repeat(4){i->drawLine(secondary.copy(alpha=.13f),Offset(0f,i*size.height/3),Offset(size.width,i*size.height/3))}
                timelineSegments(rows).forEach{(a,b)->drawLine(accent,Offset(x(a),y(rows[a].median!!)),Offset(x(b),y(rows[b].median!!)),2.dp.toPx())}
                rows.forEachIndexed{i,row->row.median?.takeIf(Double::isFinite)?.let{drawCircle(accent,if(i==selected)5.dp.toPx()else 2.5.dp.toPx(),Offset(x(i),y(it)))}}
            }
            StatLine("بازه زمانی",date(rows.first().week)+" تا "+date(rows.last().week))
            if(vals.size>1 && timelineSegments(rows).isEmpty()) Text("هفته‌های معتبر پیوسته نیستند؛ نقاط مستقل نمایش داده می‌شوند.",style=AppTypography.meta,color=secondary)
            val week=rows[selected.coerceIn(0,rows.lastIndex)]
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                TextButton(onClick={selected--},enabled=selected>0,modifier=Modifier.heightIn(min=48.dp)){Text("قبلی")}
                Text(date(week.week),style=AppTypography.labelLarge)
                TextButton(onClick={selected++},enabled=selected<rows.lastIndex,modifier=Modifier.heightIn(min=48.dp)){Text("بعدی")}
            }
            if(week.partial) Text("هفته جاری هنوز کامل نشده است.",style=AppTypography.meta)
            StatLine("میانه",week.median?.takeIf(Double::isFinite)?.let{amount(it)+" تومان"} ?: "داده ناکافی")
            StatLine("نمونه",digits(week.count.toString()))
            if(history){
                StatLine("افزایش ثبت‌شده",week.increased?.let{digits(it.toString())}?:"نامشخص")
                StatLine("کاهش ثبت‌شده",week.decreased?.let{digits(it.toString())}?:"نامشخص")
                StatLine("بدون تغییر",week.unchanged?.let{digits(it.toString())}?:"نامشخص")
                StatLine("آگهی‌های مقایسه‌شده",week.comparedTokens?.let{digits(it.toString())}?:"نامشخص")
            }
            Text("حداقل نمونه برای میانه: ${digits(timeline.minPriceCount.toString())}؛ خط در هفته‌های بدون داده قطع می‌شود.",style=AppTypography.meta,color=secondaryColor())
        }
    }
}
@Composable private fun secondaryColor()=DfThemeColors.textSecondary()

@Composable
internal fun DatasetHealthPanel(health:DatasetHealthV2?){
    if(health==null){AtlasCard("سلامت داده","گزارش کیفیت داده در دسترس نیست."){};return}
    AtlasCard("داشبورد سلامت داده","کل نمونه‌های یکتا قبل از پاک‌سازی مالی؛ وضعیت ثبت‌شده، نه بررسی زنده."){
        Text(health.completenessScore?.let{digits("$it از 100")}?:"داده کافی نیست",style=AppTypography.sectionTitle,color=DfThemeColors.textSecondary(),fontWeight=FontWeight.Bold)
        RatioBar(health.completenessScore?.toDouble())
        StatLine("آخرین مبنای گزارش",date(health.asOf))
        StatLine("جامعه آماری",digits(health.population.toString()))
        val names=mapOf("financial" to "اطلاعات مالی","area" to "متراژ","publication" to "تاریخ انتشار","location" to "شهر و محله","coordinates" to "مختصات","build_year" to "سال ساخت","amenities" to "امکانات")
        health.completeness.forEach{field->
            StatLine(names[field.key]?:field.key,num(field.pct)+"٪")
            RatioBar(field.pct)
            Text("${digits(field.known.toString())} معتبر · ${digits(field.missing.toString())} ناموجود",style=AppTypography.meta,color=DfThemeColors.textSecondary())
        }
    }
    Spacer(Modifier.height(10.dp))
    AtlasCard("تازگی و وضعیت آگهی‌ها","تاریخ انتشار و تاریخ آخرین بررسی دو شاخص مستقل هستند."){
        val age=mapOf("recent" to "۷ روز اخیر","days_8_30" to "۸ تا ۳۰ روز","days_31_90" to "۳۱ تا ۹۰ روز","older" to "قدیمی‌تر","unknown" to "نامشخص","never" to "بررسی‌نشده")
        val status=mapOf("active" to "فعال","removed" to "حذف‌شده","not_found" to "یافت نشد","review" to "نیازمند بررسی","unknown" to "نامشخص","unchecked" to "بررسی‌نشده","temporary_error" to "خطای موقت")
        listOf(Triple("سن انتشار",health.freshness,age),Triple("آخرین بررسی",health.checkRecency,age),Triple("وضعیت ثبت‌شده",health.status,status)).forEach{(title,counts,labels)->
            Text(title,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            if(counts.isEmpty())Text("اطلاعات موجود نیست.",style=AppTypography.meta)
            counts.forEach{(key,count)->
                StatLine(labels[key]?:key,digits(count.toString()))
                RatioBar(if(health.population>0)count*100.0/health.population else null)
            }
            HorizontalDivider()
        }
    }
}
