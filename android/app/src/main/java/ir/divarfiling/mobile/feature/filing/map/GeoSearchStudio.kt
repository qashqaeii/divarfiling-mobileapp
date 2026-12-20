@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package ir.divarfiling.mobile.feature.filing.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

private fun fa(s:String)=DateUtils.toPersianDigits(s)
private fun radiusText(n:Int)=if(n>=1000)fa((n/1000.0).toString().removeSuffix(".0"))+" کیلومتر" else fa(n.toString())+" متر"

@Composable internal fun GeoSearchToolbar(selection:GeoDraft?,onOpen:()->Unit,onClear:()->Unit,modifier:Modifier=Modifier){
    Surface(modifier.fillMaxWidth(),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border(emphasized=selection!=null)){
        Row(Modifier.padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically){
            Surface(onClick=onOpen,modifier=Modifier.weight(1f),shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f)){
                Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Icon(DfIcons.MapPin,null,tint=DfThemeColors.textSecondary(),modifier=Modifier.size(20.dp))
                    Column(Modifier.weight(1f)){
                        Text(if(selection==null)"جست‌وجو روی نقشه" else "محدوده "+selection.kind.label,
                            style=AppTypography.labelLarge,fontWeight=FontWeight.Bold,color=DfThemeColors.textSecondary())
                        Text(if(selection==null)"رسم محدوده یا انتخاب شعاع" else if(selection.kind==GeoKind.Circle)radiusText(selection.radius) else "فقط آگهی‌های داخل محدوده",
                            style=AppTypography.meta,color=DfThemeColors.textSecondary())
                    }
                }
            }
            if(selection!=null)TextButton(onClick=onClear,modifier=Modifier.heightIn(min=48.dp)){Text("حذف")}
        }
    }
}
@Composable internal fun GeoSearchPicker(selection:GeoDraft?,onDismiss:()->Unit,onStart:(GeoKind)->Unit,onEdit:()->Unit,onClear:()->Unit){
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="جست‌وجوی مکانی",subtitle="محدوده دلخواه روی نقشه را انتخاب کنید.",icon=DfIcons.MapPin,onClose=onDismiss,bodyHeightFraction=.65f,compactContent=true){
            if(selection!=null){
                Text("محدوده فعال: "+selection.kind.label,style=AppTypography.labelLarge,color=DfThemeColors.textSecondary())
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    OutlinedButton(onClick=onEdit,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("ویرایش")}
                    OutlinedButton(onClick=onClear,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("حذف")}
                }
            }
            GeoKind.entries.forEach{kind->
                Surface(onClick={onStart(kind)},shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f),border=FilingChrome.border()){
                    Row(Modifier.fillMaxWidth().heightIn(min=64.dp).padding(8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                        GeoModeIcon(kind,Modifier.size(36.dp))
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Text(kind.label,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                            Text(kind.instruction,style=AppTypography.meta,color=DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            Text("نتیجه بر اساس مختصات ذخیره‌شده آگهی‌هاست؛ موقعیت تقریبی ممکن است با نشانی واقعی تفاوت داشته باشد.",style=AppTypography.meta,color=DfThemeColors.textSecondary())
        }
    }
}
@Composable private fun GeoModeIcon(kind:GeoKind,modifier:Modifier){
    val accent=DfThemeColors.textSecondary()
    Canvas(modifier){
        val w=size.width;val h=size.height;val stroke=2.dp.toPx()
        when(kind){
            GeoKind.Circle->{drawCircle(accent.copy(alpha=.12f),w*.4f);drawCircle(accent,w*.4f,style=Stroke(stroke));drawCircle(accent,3.dp.toPx())}
            GeoKind.Rectangle->{drawRect(accent.copy(alpha=.12f),Offset(w*.12f,h*.22f),androidx.compose.ui.geometry.Size(w*.76f,h*.56f));drawRect(accent,Offset(w*.12f,h*.22f),androidx.compose.ui.geometry.Size(w*.76f,h*.56f),style=Stroke(stroke))}
            GeoKind.Polygon->{
                val path=androidx.compose.ui.graphics.Path().apply{moveTo(w*.12f,h*.36f);lineTo(w*.47f,h*.10f);lineTo(w*.87f,h*.36f);lineTo(w*.71f,h*.85f);lineTo(w*.20f,h*.78f);close()}
                drawPath(path,accent.copy(alpha=.12f));drawPath(path,accent,style=Stroke(stroke))
            }
        }
    }
}
@Composable internal fun GeoCenterCrosshair(modifier:Modifier=Modifier){
    Canvas(modifier.size(32.dp)){
        val c=center;val r=12.dp.toPx()
        drawCircle(Color.White,r,style=Stroke(3.dp.toPx()))
        drawCircle(Color(0xFF334155),r,style=Stroke(1.5.dp.toPx()))
        drawLine(Color(0xFF7C3AED),Offset(c.x-r,c.y),Offset(c.x+r,c.y),2.dp.toPx())
        drawLine(Color(0xFF7C3AED),Offset(c.x,c.y-r),Offset(c.x,c.y+r),2.dp.toPx())
    }
}
@Composable internal fun GeoDrawingControls(draft:GeoDraft,notice:String?,onCenter:()->Unit,onUndo:()->Unit,onRadius:(Int)->Unit,onCancel:()->Unit,onApply:()->Unit,modifier:Modifier=Modifier){
    val error=draft.error()
    Surface(modifier.fillMaxWidth(),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
        Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
            Column(Modifier.weight(1f,fill=false).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(4.dp)){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                Text(draft.kind.label,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                Text(when(draft.kind){GeoKind.Circle->if(draft.points.isEmpty())"بدون مرکز" else "مرکز انتخاب شد";GeoKind.Rectangle->fa("${draft.points.size} از 2 نقطه");GeoKind.Polygon->fa("${draft.points.size} از 24 نقطه")},style=AppTypography.meta,color=DfThemeColors.textSecondary())
            }
            Text(notice?:draft.kind.instruction,style=AppTypography.meta,color=if(notice!=null)DfThemeColors.error()else DfThemeColors.textSecondary())
            if(draft.kind==GeoKind.Circle){
                val i=geoRadii.indexOf(draft.radius).coerceAtLeast(0)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                    OutlinedButton(onClick={onRadius(geoRadii[(i-1).coerceAtLeast(0)])},enabled=i>0,modifier=Modifier.heightIn(min=48.dp)){Text("−",modifier=Modifier.semantics{contentDescription="کاهش شعاع"})}
                    Column(horizontalAlignment=Alignment.CenterHorizontally){Text("شعاع",style=AppTypography.meta);Text(radiusText(draft.radius),style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)}
                    OutlinedButton(onClick={onRadius(geoRadii[(i+1).coerceAtMost(geoRadii.lastIndex)])},enabled=i<geoRadii.lastIndex,modifier=Modifier.heightIn(min=48.dp)){Text("+",modifier=Modifier.semantics{contentDescription="افزایش شعاع"})}
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                OutlinedButton(onClick=onCenter,modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=draft.kind==GeoKind.Circle||draft.points.size<(if(draft.kind==GeoKind.Rectangle)2 else 24)){
                    Text(if(draft.kind==GeoKind.Circle)"مرکز نقشه" else "افزودن نقطه مرکز")
                }
                TextButton(onClick=onUndo,enabled=draft.points.isNotEmpty(),modifier=Modifier.heightIn(min=48.dp)){Text("برگشت نقطه")}
            }
            if(error!=null&&draft.points.isNotEmpty())Text(error,style=AppTypography.meta,color=DfThemeColors.error())
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                OutlinedButton(onClick=onCancel,modifier=Modifier.weight(.7f).heightIn(min=48.dp)){Text("لغو")}
                Button(onClick=onApply,enabled=error==null,modifier=Modifier.weight(1.3f).heightIn(min=48.dp)){Text("جست‌وجو در محدوده")}
            }
        }
    }
}
