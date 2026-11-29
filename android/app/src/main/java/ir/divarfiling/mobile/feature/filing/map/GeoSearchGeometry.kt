package ir.divarfiling.mobile.feature.filing.map

import kotlinx.serialization.json.*
import kotlin.math.*

internal enum class GeoKind(val wire:String,val label:String,val instruction:String){
    Polygon("polygon","چندضلعی","گوشه‌های محدوده را به‌ترتیب روی نقشه انتخاب کنید."),
    Rectangle("rectangle","مستطیل","دو گوشه مقابل مستطیل را انتخاب کنید."),
    Circle("circle","شعاعی","مرکز را انتخاب کنید و شعاع را تنظیم کنید.")
}
internal data class GeoVertex(val lat:Double,val lng:Double){
    fun valid()=lat.isFinite()&&lng.isFinite()&&lat in 20.0..45.0&&lng in 40.0..70.0
}
internal val geoRadii=listOf(50,100,250,500,1000,2000,5000,10000,25000,50000,100000)
private const val EPS=1e-10
internal data class GeoDraft(val kind:GeoKind,val points:List<GeoVertex> = emptyList(),val radius:Int=1000){
    fun add(p:GeoVertex):GeoDraft{
        if(!p.valid())return this
        return when(kind){
            GeoKind.Circle->copy(points=listOf(p))
            GeoKind.Rectangle->if(points.size>=2||p in points)this else copy(points=points+p)
            GeoKind.Polygon->if(points.size>=24||p in points)this else copy(points=points+p)
        }
    }
    fun undo()=copy(points=points.dropLast(1))
    fun error():String?{
        if(points.any{!it.valid()}||points.distinct().size!=points.size)return "مختصات نامعتبر یا تکراری است."
        if(kind==GeoKind.Circle)return when{
            points.size!=1->"یک مرکز انتخاب کنید."
            radius !in 50..100000->"شعاع باید بین ۵۰ متر و ۱۰۰ کیلومتر باشد."
            else->null
        }
        if(kind==GeoKind.Rectangle&&points.size!=2)return "دو گوشه مقابل لازم است."
        if(kind==GeoKind.Polygon&&points.size !in 3..24)return "بین ۳ تا ۲۴ نقطه انتخاب کنید."
        val s=points.minOf{it.lat};val n=points.maxOf{it.lat}
        val w=points.minOf{it.lng};val e=points.maxOf{it.lng}
        if(n-s !in .00001..3.0||e-w !in .00001..3.0)return "محدوده بیش از حد کوچک یا بزرگ است."
        if(kind==GeoKind.Polygon){
            val edges=points.indices.map{points[it] to points[(it+1)%points.size]}
            if(abs(edges.sumOf{(a,b)->cross(points[0],a,b)})<EPS)return "مساحت محدوده کافی نیست."
            for(i in edges.indices)for(j in i+1 until edges.size){
                if(j==i+1||(i==0&&j==edges.lastIndex))continue
                if(intersects(edges[i].first,edges[i].second,edges[j].first,edges[j].second))return "ضلع‌های محدوده نباید یکدیگر را قطع کنند."
            }
            for(i in points.indices){
                val a=points[(i+points.size-1)%points.size];val b=points[i];val c=points[(i+1)%points.size]
                if(onSegment(a,b,c)||onSegment(b,c,a))return "ضلع‌ها نباید روی هم برگردند."
            }
        }
        return null
    }
    fun toQuery():String?{
        if(error()!=null)return null
        fun coordinate(p:GeoVertex)=buildJsonArray{add(JsonPrimitive(p.lat));add(JsonPrimitive(p.lng))}
        return buildJsonObject{
            put("type",kind.wire)
            if(kind==GeoKind.Circle){put("center",coordinate(points.single()));put("radius",radius)}
            else put("points",buildJsonArray{points.forEach{add(coordinate(it))}})
        }.toString()
    }
}
private fun cross(a:GeoVertex,b:GeoVertex,c:GeoVertex)=(b.lat-a.lat)*(c.lng-a.lng)-(b.lng-a.lng)*(c.lat-a.lat)
private fun onSegment(a:GeoVertex,b:GeoVertex,p:GeoVertex)=abs(cross(a,b,p))<=EPS&&
    p.lat>=min(a.lat,b.lat)-EPS&&p.lat<=max(a.lat,b.lat)+EPS&&p.lng>=min(a.lng,b.lng)-EPS&&p.lng<=max(a.lng,b.lng)+EPS
private fun intersects(a:GeoVertex,b:GeoVertex,c:GeoVertex,d:GeoVertex)=
    onSegment(a,b,c)||onSegment(a,b,d)||onSegment(c,d,a)||onSegment(c,d,b)||
        ((cross(a,b,c)>0)!=(cross(a,b,d)>0)&&(cross(c,d,a)>0)!=(cross(c,d,b)>0))

internal fun geoFromQuery(raw:String?):GeoDraft?{
    if(raw==null||raw.length>4096)return null
    return runCatching{
        val obj=Json.parseToJsonElement(raw).jsonObject
        val kind=GeoKind.entries.first{it.wire==obj.getValue("type").jsonPrimitive.content}
        fun vertex(el:JsonElement):GeoVertex{
            val pair=el.jsonArray;require(pair.size==2)
            require(pair.none{it.jsonPrimitive.isString})
            return GeoVertex(pair[0].jsonPrimitive.double,pair[1].jsonPrimitive.double)
        }
        val draft=if(kind==GeoKind.Circle){
            require(obj.keys==setOf("type","center","radius"))
            GeoDraft(kind,listOf(vertex(obj.getValue("center"))),obj.getValue("radius").jsonPrimitive.int)
        }else{
            require(obj.keys==setOf("type","points"))
            GeoDraft(kind,obj.getValue("points").jsonArray.map(::vertex))
        }
        draft.takeIf{it.error()==null}
    }.getOrNull()
}
internal fun geoOutline(d:GeoDraft):List<GeoVertex>{
    val p=d.points
    if(d.kind==GeoKind.Circle&&p.size==1){
        val a=p[0];val lat=Math.toRadians(a.lat);val lon=Math.toRadians(a.lng);val delta=d.radius/6371000.0
        return (0 until 64).map{i->
            val bearing=i*2*PI/64
            val phi=asin((sin(lat)*cos(delta)+cos(lat)*sin(delta)*cos(bearing)).coerceIn(-1.0,1.0))
            val lambda=lon+atan2(sin(bearing)*sin(delta)*cos(lat),cos(delta)-sin(lat)*sin(phi))
            GeoVertex(Math.toDegrees(phi),Math.toDegrees(lambda))
        }
    }
    if(d.kind==GeoKind.Rectangle&&p.size==2){
        val a=p[0];val b=p[1];return listOf(a,GeoVertex(a.lat,b.lng),b,GeoVertex(b.lat,a.lng))
    }
    return p
}
