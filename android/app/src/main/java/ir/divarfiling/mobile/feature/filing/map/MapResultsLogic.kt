package ir.divarfiling.mobile.feature.filing.map

import ir.divarfiling.mobile.core.network.MapPointV3
import kotlinx.serialization.json.*
import java.math.BigDecimal

internal data class MapHandoff(val action:String,val geo:String?=null,val crmId:Long?=null,val valuation:Map<String,String> = emptyMap())
internal fun mapAnalysisHandoff(geo:String?)=buildJsonObject{put("action","analysis");geo?.let{put("geo",it)}}.toString()
internal fun mapPropertyHandoff(p:MapPointV3,action:String)=buildJsonObject{
    put("action",action);put("id",p.id)
    if(action=="valuation"){
        p.transactionMode?.let{put("mode",it)}
        listOf("city" to p.city,"neighborhood" to p.neighborhood,"street" to p.street).forEach{(k,v)->v?.takeIf{it.isNotBlank()&&it!="—"&&it!="-"}?.let{put(k,it.take(200))}}
        p.area?.takeIf{it.isFinite()&&it>0}?.let{put("area",BigDecimal.valueOf(it).stripTrailingZeros().toPlainString())}
        if(p.transactionMode=="sale")p.price?.takeIf{it.isFinite()&&it>=1&&it<=9e18}?.let{put("asking",it.toLong().toString())}
    }
}.toString()
internal fun parseMapHandoff(raw:String?):MapHandoff?{
    if(raw==null||raw.length>8192)return null
    return runCatching{
        val obj=Json.parseToJsonElement(raw).jsonObject
        val action=obj.getValue("action").jsonPrimitive.content
        when(action){
            "analysis"->{val shape=obj["geo"]?.jsonPrimitive?.content;require(geoFromQuery(shape)!=null);MapHandoff(action,geo=shape)}
            "crm"->{val id=obj.getValue("id").jsonPrimitive.long;require(id>0);MapHandoff(action,crmId=id)}
            "valuation"->{
                val id=obj.getValue("id").jsonPrimitive.long;require(id>0)
                val mode=obj.getValue("mode").jsonPrimitive.content;require(mode in setOf("sale","rent"))
                val fields=buildMap{
                    put("subject_id",id.toString());put("mode",mode)
                    listOf("city","neighborhood","street","area","asking").forEach{k->obj[k]?.jsonPrimitive?.content?.take(200)?.let{put(k,it)}}
                }
                MapHandoff(action,valuation=fields)
            }
            else->null
        }
    }.getOrNull()
}
internal enum class MapResultOrder(val label:String){Server("ترتیب سرور"),Area("متراژ بیشتر"),SalePrice("قیمت فروش کمتر"),Relative("اختلاف با مشابه‌ها")}
internal fun resultRows(points:List<MapPointV3>,query:String,order:MapResultOrder):List<MapPointV3>{
    fun normalize(s:String)=s.trim().replace('ي','ی').replace('ك','ک').replace("\u200c"," ")
    val q=normalize(query)
    val rows=points.distinctBy{it.id}.filter{p->q.isBlank()||normalize(listOfNotNull(p.title,p.city,p.neighborhood,p.street).joinToString(" ")).contains(q,true)}
    fun finite(v:Double?)=v?.takeIf{it.isFinite()}
    return when(order){
        MapResultOrder.Server->rows
        MapResultOrder.Area->rows.sortedByDescending{finite(it.area)?:Double.NEGATIVE_INFINITY}
        MapResultOrder.SalePrice->rows.sortedBy{if(it.transactionMode=="sale")finite(it.price)?.takeIf{v->v>0}?:Double.POSITIVE_INFINITY else Double.POSITIVE_INFINITY}
        MapResultOrder.Relative->rows.sortedBy{finite(it.valueScore)?:Double.POSITIVE_INFINITY}
    }
}
