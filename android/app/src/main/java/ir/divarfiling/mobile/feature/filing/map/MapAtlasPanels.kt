@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package ir.divarfiling.mobile.feature.filing.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

private fun fa(n:Int)=DateUtils.toPersianDigits(n.toString())
@Composable internal fun MapAtlasToolbar(layer:String,loading:Boolean,onChoose:()->Unit,onLegend:()->Unit,modifier:Modifier=Modifier){
    Surface(modifier.fillMaxWidth(),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
        Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
            Surface(onClick=onChoose,modifier=Modifier.weight(1f),shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f)){
                Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=8.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Icon(DfIcons.Layers,null,tint=DfThemeColors.textSecondary(),modifier=Modifier.size(20.dp))
                    Column(Modifier.weight(1f)){
                        Text("لایه تحلیل",style=AppTypography.meta,color=DfThemeColors.textSecondary())
                        Text(atlasLayer(layer).label,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold,color=DfThemeColors.textSecondary())
                    }
                    if(loading) CircularProgressIndicator(Modifier.size(16.dp),strokeWidth=1.5.dp,color=DfThemeColors.textSecondary())
                }
            }
            TextButton(onClick=onLegend,modifier=Modifier.heightIn(min=48.dp)){Text("راهنما")}
        }
    }
}

@Composable internal fun MapAtlasPicker(selected:String,onDismiss:()->Unit,onChoose:(String)->Unit){
    var draft by remember(selected){mutableStateOf(selected)}
    var group by remember(selected){mutableStateOf(atlasLayer(selected).group)}
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="لایه‌های تحلیلی نقشه",subtitle="۱۹ لایه تخصصی و نمایش عادی نقاط",icon=DfIcons.Layers,onClose=onDismiss,bodyHeightFraction=.80f,compactContent=true,
            footer={
                Button(onClick={onChoose(draft)},modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){Text("نمایش "+atlasLayer(draft).label)}
            }){
            // Intentionally no editable text or focus requester in this sheet.
            AtlasGroup.entries.chunked(2).forEach{groups->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    groups.forEach{g->
                        Surface(onClick={group=g},modifier=Modifier.weight(1f).semantics{this.selected=group==g},shape=FilingChrome.shapeSmall,
                            color=if(group==g)DfThemeColors.surfaceVariant().copy(alpha=.65f)else DfThemeColors.surfaceVariant().copy(alpha=.35f),
                            border=if(group==g)BorderStroke(1.dp,DfThemeColors.textSecondary())else FilingChrome.border()){
                            Box(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(8.dp),contentAlignment=Alignment.Center){
                                Text(g.label,style=AppTypography.labelLarge,color=if(group==g)DfThemeColors.textSecondary()else DfThemeColors.textPrimary())
                            }
                        }
                    }
                    if(groups.size==1)Spacer(Modifier.weight(1f))
                }
            }
            Text(group.label,style=AppTypography.sectionTitle,fontWeight=FontWeight.Bold)
            atlasLayers.filter{it.group==group}.forEach{item->
                val active=draft==item.key
                Surface(onClick={draft=item.key},modifier=Modifier.semantics{this.selected=active},shape=FilingChrome.shapeSmall,color=if(active)DfThemeColors.surfaceVariant().copy(alpha=.35f)else FilingChrome.surface(),
                    border=if(active)BorderStroke(1.dp,DfThemeColors.textSecondary())else FilingChrome.border()){
                    Row(Modifier.fillMaxWidth().heightIn(min=56.dp).padding(horizontal=10.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                            Text(item.label,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                            Text(item.description,style=AppTypography.meta,color=DfThemeColors.textSecondary())
                        }
                        RadioButton(selected=active,onClick=null)
                    }
                }
            }
            Text("لایه انتخابی: "+atlasLayer(draft).label,style=AppTypography.meta,color=DfThemeColors.textSecondary())
        }
    }
}

@Composable private fun BandDot(band:AtlasBand,modifier:Modifier=Modifier){
    Box(modifier.size(10.dp).background(Color(atlasColor(band)),CircleShape))
}
@Composable internal fun MapAtlasCompactLegend(meta:MapLayerMetaV3){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
        listOf(AtlasBand.Low to "کم",AtlasBand.Middle to "میانی",AtlasBand.High to "زیاد",AtlasBand.Unknown to "نامشخص").forEach{(band,label)->
            Row(Modifier.weight(1f),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
                BandDot(band)
                Text(label,style=AppTypography.labelSmall,color=DfThemeColors.textSecondary())
            }
        }
    }
    Text("داده معتبر: ${fa(meta.known)} از ${fa(meta.total)} آگهی",style=AppTypography.meta,color=DfThemeColors.textSecondary())
}
@Composable private fun AtlasMetricLine(label:String,value:String){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Text(label,Modifier.weight(1f),style=AppTypography.meta,color=DfThemeColors.textSecondary())
        Text(value,Modifier.weight(1f),style=AppTypography.labelLarge,fontWeight=FontWeight.SemiBold,color=DfThemeColors.textPrimary())
    }
}
@Composable internal fun MapAtlasLegendSheet(layer:String,meta:MapLayerMetaV3?,onDismiss:()->Unit){
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="راهنمای نقشه",subtitle=atlasLayer(layer).label,onClose=onDismiss,bodyHeightFraction=.78f,compactContent=true){
            Text("برای مشاهده آگهی‌های یک محدوده، روی نقطه یا خوشه بزنید. با تغییر فیلترها و لایه، داده‌های نقشه تغییر می‌کنند.",style=AppTypography.bodyDescription,color=DfThemeColors.textSecondary())
            HorizontalDivider()
            if(layer=="markers"){
                listOf("مالک احتمالی" to 0xFF10B981,"مشاور" to 0xFF2563EB,"مشاور پنهان احتمالی" to 0xFFF59E0B,"نامشخص" to 0xFF64748B).forEach{(label,color)->
                    Row(Modifier.fillMaxWidth().heightIn(min=40.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                        Box(Modifier.size(14.dp).background(Color(color),CircleShape));Text(label,style=AppTypography.labelLarge)
                    }
                }
                Text("حلقه خوشه، ترکیب آگهی‌دهندگان را نشان می‌دهد؛ تشخیص مالک قطعی نیست.",style=AppTypography.bodyDescription)
            }else if(meta==null){
                Text("راهنما بعد از دریافت داده لایه از سرور نمایش داده می‌شود.",style=AppTypography.bodyDescription)
            }else{
                Text(atlasLayer(layer).description,style=AppTypography.bodyDescription)
                val breaks=meta.breaks
                if(breaks.size==2){
                    val lo=atlasValue(breaks[0],meta);val hi=atlasValue(breaks[1],meta)
                    listOf(AtlasBand.Low to "کمتر از $lo",AtlasBand.Middle to "$lo تا $hi",AtlasBand.High to "بیشتر از $hi",AtlasBand.Unknown to "داده ناکافی یا نامشخص").forEach{(band,label)->
                        Row(Modifier.fillMaxWidth().heightIn(min=40.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                            BandDot(band);Text(label,style=AppTypography.labelLarge,modifier=Modifier.weight(1f))
                        }
                    }
                }else Text("آستانه معتبر برای رنگ‌بندی موجود نیست.",style=AppTypography.bodyDescription)
                HorizontalDivider()
                AtlasMetricLine("روش تجمیع",when(meta.statistic){"count"->"تعداد";"share"->"درصد از نمونه‌های معلوم";else->"میانه"})
                AtlasMetricLine("پوشش داده","${fa(meta.known)} از ${fa(meta.total)} آگهی")
                AtlasMetricLine("حداقل نمونه برای هر سلول",fa(meta.minimum))
                if(meta.displayedCells!=null&&meta.totalCells!=null)AtlasMetricLine("سلول‌های دارای مقدار","${fa(meta.displayedCells)} از ${fa(meta.totalCells)}")
                Text("آستانه‌ها مربوط به نمای فیلترشده یا محدوده انتخابی‌اند؛ رنگ یکسان در دو محدوده لزوماً مقدار یکسان نیست. مرز سلول، مرز رسمی محله نیست.",style=AppTypography.meta,color=DfThemeColors.textSecondary())
                if(layer=="relative")Text("مقدار منفی پایین‌تر و مقدار مثبت بالاتر از مشابه‌هاست؛ ارزش قطعی ملک نیست.",style=AppTypography.meta)
                if(layer=="health")Text("سلامت فقط آخرین وضعیت ثبت‌شده است؛ وضعیت نامشخص فعال محسوب نمی‌شود.",style=AppTypography.meta)
            }
        }
    }
}
@Composable internal fun MapAtlasCellMetric(cell:MapCellV3,meta:MapLayerMetaV3){
    val metric=cell.metric
    Surface(shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f)){
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(meta.label,style=AppTypography.labelLarge)
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                BandDot(atlasBand(metric?.value,meta))
                Text(atlasValue(metric?.value,meta),style=AppTypography.sectionTitle,fontWeight=FontWeight.Bold)
            }
            if(metric!=null){
                AtlasMetricLine("نمونه معلوم","${fa(metric.known)} از ${fa(metric.total)}")
                if(metric.value==null)Text("مقدار معتبر موجود نیست؛ حداقل نمونه لازم ${fa(meta.minimum)} است.",style=AppTypography.meta)
            }else Text("شاخص سلول دریافت نشده است.",style=AppTypography.meta)
        }
    }
}
@Composable internal fun MapAtlasPointMetric(point:MapPointV3,meta:MapLayerMetaV3){
    AtlasMetricLine(meta.label,if(meta.statistic=="share"){
        when(point.layerValue){0.0->"خیر";100.0->"بله";else->"نامشخص"}
    }else if(meta.statistic=="count")"یک آگهی" else atlasValue(point.layerValue,meta))
}
