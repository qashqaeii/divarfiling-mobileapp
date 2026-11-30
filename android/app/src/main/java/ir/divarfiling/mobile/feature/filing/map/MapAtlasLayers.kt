package ir.divarfiling.mobile.feature.filing.map

import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.core.design.DateUtils
import java.text.NumberFormat
import java.util.Locale

internal enum class AtlasGroup(val label:String) {
    Overview("نمای بازار"), Finance("قیمت و ارزش"), Supply("آگهی‌دهندگان"), Property("مشخصات ملک"), Quality("تازگی و کیفیت")
}
internal data class AtlasLayer(val key:String,val label:String,val group:AtlasGroup,val description:String)
internal val atlasLayers=listOf(
    AtlasLayer("markers","نقاط و خوشه‌ها",AtlasGroup.Overview,"نمای عادی و ترکیب آگهی‌دهندگان"),
    AtlasLayer("heatmap","تراکم عرضه",AtlasGroup.Overview,"تعداد آگهی در هر سلول جغرافیایی"),
    AtlasLayer("sale_price","قیمت کل فروش",AtlasGroup.Finance,"میانه قیمت پیشنهادی فروش"),
    AtlasLayer("pps","قیمت هر متر مربع",AtlasGroup.Finance,"میانه قیمت پیشنهادی هر متر"),
    AtlasLayer("deposit","ودیعه",AtlasGroup.Finance,"میانه مبلغ ودیعه"),
    AtlasLayer("rent","اجاره ماهانه",AtlasGroup.Finance,"میانه مبلغ اجاره"),
    AtlasLayer("equivalent","رهن کامل معادل",AtlasGroup.Finance,"میانه رهن معادل طبق نسبت تبدیل سرور"),
    AtlasLayer("relative","اختلاف با مشابه‌ها",AtlasGroup.Finance,"اختلاف نسبی قیمت با املاک مشابه در نمای فعلی یا محدوده انتخابی"),
    AtlasLayer("owner_share","مالک احتمالی",AtlasGroup.Supply,"سهم مالک احتمالی از آگهی‌دهندگان شناخته‌شده"),
    AtlasLayer("consultant_share","رقابت مشاوران",AtlasGroup.Supply,"سهم مشاور و مشاور پنهان احتمالی"),
    AtlasLayer("hidden_share","مشاور پنهان احتمالی",AtlasGroup.Supply,"سهم مشاور پنهان از موارد شناخته‌شده"),
    AtlasLayer("area","متراژ",AtlasGroup.Property,"میانه متراژ املاک"),
    AtlasLayer("age","سن ساختمان",AtlasGroup.Property,"میانه سن ساختمان به سال"),
    AtlasLayer("rooms","تعداد اتاق",AtlasGroup.Property,"میانه تعداد اتاق"),
    AtlasLayer("parking","پارکینگ",AtlasGroup.Property,"سهم دارای پارکینگ از موارد دارای اطلاعات"),
    AtlasLayer("elevator","آسانسور",AtlasGroup.Property,"سهم دارای آسانسور از موارد دارای اطلاعات"),
    AtlasLayer("storage","انباری",AtlasGroup.Property,"سهم دارای انباری از موارد دارای اطلاعات"),
    AtlasLayer("fresh7","تازگی هفت‌روزه",AtlasGroup.Quality,"سهم آگهی‌های منتشرشده در هفت روز اخیر"),
    AtlasLayer("health","سلامت ثبت‌شده آگهی",AtlasGroup.Quality,"سهم فعال از وضعیت‌های معتبر ثبت‌شده؛ نه بررسی زنده"),
    AtlasLayer("accuracy","دقت اعلام‌شده موقعیت",AtlasGroup.Quality,"سهم مختصات دقیق اعلام‌شده؛ نه تأیید نشانی")
)
internal fun atlasLayer(key:String)=atlasLayers.firstOrNull{it.key==key}?:atlasLayers.first()
internal enum class AtlasBand { Low, Middle, High, Unknown }
internal fun atlasBand(value:Double?,meta:MapLayerMetaV3):AtlasBand{
    if(value==null||!value.isFinite()||meta.breaks.size!=2||meta.breaks.any{!it.isFinite()}||meta.breaks[0]>meta.breaks[1])return AtlasBand.Unknown
    return when{value<meta.breaks[0]->AtlasBand.Low;value>meta.breaks[1]->AtlasBand.High;else->AtlasBand.Middle}
}
internal fun atlasColor(band:AtlasBand):Int=when(band){
    AtlasBand.Low->0xFF0F766E.toInt()
    AtlasBand.Middle->0xFF7C3AED.toInt()
    AtlasBand.High->0xFFB45309.toInt()
    AtlasBand.Unknown->0xFF94A3B8.toInt()
}
internal fun atlasBounds(c:MapCellV3):List<Double>?{
    if(c.bounds.size!=2||c.bounds.any{it.size!=2||it.any{v->!v.isFinite()}})return null
    val (s,w)=c.bounds[0];val(n,e)=c.bounds[1]
    return if(s in -85.0..85.0 && n in -85.0..85.0 && w in -180.0..180.0 && e in -180.0..180.0 && s<n&&w<e) listOf(s,w,n,e) else null
}
internal fun matchesAtlasResponse(data:DatasetMapV3,layer:String,page:Int?,geoScope:String="viewport"):Boolean{
    if(data.layer!=layer||data.geoScope!=geoScope||geoScope !in setOf("viewport","polygon","rectangle","circle"))return false
    if(data.comparisonScope != if(geoScope=="viewport") "viewport_before_map_filters" else "selection_before_map_filters")return false
    if(page!=null&&(data.mode!="points"||data.page!=page))return false
    if(layer=="markers")return data.layerMeta==null
    val m=data.layerMeta?:return false
    return m.key==layer&&m.statistic in setOf("count","median","share")&&m.scope=="filtered_viewport"&&
        m.known in 0..m.total&&m.total==data.count&&m.minimum>0&&
        (m.breaks.isEmpty()||(m.breaks.size==2&&m.breaks.all(Double::isFinite)&&m.breaks[0]<=m.breaks[1]))&&
        (page!=null||data.mode=="clusters")
}
private fun number(value:Double):String=DateUtils.toPersianDigits(NumberFormat.getNumberInstance(Locale.US).apply{maximumFractionDigits=1}.format(value))
internal fun atlasValue(value:Double?,meta:MapLayerMetaV3):String=
    if(value==null||!value.isFinite())"نامشخص" else number(value)+" "+meta.unit
internal fun atlasShortValue(value:Double?,meta:MapLayerMetaV3):String{
    if(value==null||!value.isFinite())return "نامشخص"
    val abs=kotlin.math.abs(value)
    return when{
        meta.unit.startsWith("تومان")&&abs>=1e9->number(value/1e9)+" میلیارد"
        meta.unit.startsWith("تومان")&&abs>=1e6->number(value/1e6)+" میلیون"
        meta.unit.startsWith("تومان")&&abs>=1e3->number(value/1e3)+" هزار"
        meta.unit=="٪"->number(value)+"٪"
        else->number(value)
    }
}
