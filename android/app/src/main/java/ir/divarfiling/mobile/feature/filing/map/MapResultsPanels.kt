@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package ir.divarfiling.mobile.feature.filing.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collect
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

private fun fa(n:Number)=DateUtils.toPersianDigits(n.toString().removeSuffix(".0"))
private fun value(s:String?)=s?.trim()?.takeIf{it.isNotEmpty()&&it!="—"&&it!="-"}
private fun location(p:MapPointV3)=listOfNotNull(value(p.city),value(p.neighborhood),value(p.street)).joinToString(" · ").ifBlank{"موقعیت نامشخص"}
private fun financial(p:MapPointV3)=if(p.transactionMode=="rent") listOfNotNull(value(p.depositLabel)?.let{"ودیعه: $it"},value(p.rentLabel)?.let{"اجاره: $it"}).joinToString(" · ").ifBlank{"مبلغ نامشخص"} else value(p.priceLabel)?:"مبلغ نامشخص"

@Composable internal fun MapResultsSheet(data:DatasetMapV3?,loading:Boolean,error:String?,onDismiss:()->Unit,onPage:(Int)->Unit,onRetry:()->Unit,
    onPreview:(MapPointV3)->Unit,onLocate:(MapPointV3)->Unit,onAnalysis:(()->Unit)?,
    query:String,order:String,onQuery:(String)->Unit,onOrder:(String)->Unit,initialIndex:Int,initialOffset:Int,onScroll:(Int,Int)->Unit){
    var menu by remember{mutableStateOf(false)}
    val chosen=MapResultOrder.entries.firstOrNull{it.name==order}?:MapResultOrder.Server
    val rows=remember(data,query,chosen){resultRows(data?.markers.orEmpty(),query,chosen)}
    val page=data?.page?:0
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="نتایج نقشه",subtitle=data?.let{"${fa(it.count)} آگهی در محدوده · صفحه ${fa(page+1)} از ${fa(it.pageCount)}"}?:"در انتظار دریافت آگهی‌ها",
            icon=DfIcons.MapPin,onClose=onDismiss,scrollable=false,bodyHeightFraction=.9f,compactContent=true,
            footer={
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                    TextButton(onClick={onPage(page-1)},enabled=!loading&&data?.mode=="points"&&page>0){Text("قبلی")}
                    Text(data?.let{"${fa(page+1)} / ${fa(it.pageCount)}"}?:"—",style=AppTypography.meta)
                    TextButton(onClick={onPage(page+1)},enabled=!loading&&data?.mode=="points"&&page+1<(data?.pageCount?:0)){Text("بعدی")}
                }
                if(onAnalysis!=null)OutlinedButton(onClick=onAnalysis,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("تحلیل تخصصی محدوده رسم‌شده")}
            }){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                DfPanelSearchField(query=query,onQueryChange={onQuery(it.take(120))},placeholder="جست‌وجو در صفحه…",onSearch={},modifier=Modifier.weight(1f))
                Box{
                    TextButton(onClick={menu=true}){Text(chosen.label)}
                    DropdownMenu(expanded=menu,onDismissRequest={menu=false}){
                        MapResultOrder.entries.forEach{item->DropdownMenuItem(text={Text(item.label)},onClick={onOrder(item.name);menu=false})}
                    }
                }
            }
            Text("${fa(rows.size)} نتیجه · جست‌وجو و مرتب‌سازی در همین صفحه",style=AppTypography.meta,color=DfThemeColors.textSecondary())
            if(loading)LinearProgressIndicator(Modifier.fillMaxWidth())
            if(error!=null){Text(error,style=AppTypography.bodyDescription,color=DfThemeColors.error());TextButton(onClick=onRetry){Text("تلاش مجدد")}}
            else if(!loading&&data?.mode=="clusters")Button(onClick={onPage(0)},modifier=Modifier.fillMaxWidth()){Text("دریافت نقاط")}
            else if(!loading&&rows.isEmpty())Text("در این صفحه نتیجه‌ای مطابق جست‌وجو نیست.",style=AppTypography.bodyDescription)
            if(rows.isNotEmpty())key(data?.page,query,chosen){
                val listState=rememberLazyListState(initialFirstVisibleItemIndex=initialIndex.coerceIn(0,rows.lastIndex),initialFirstVisibleItemScrollOffset=initialOffset.coerceAtLeast(0))
                val latestScroll by rememberUpdatedState(onScroll)
                LaunchedEffect(listState){snapshotFlow{listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset}.distinctUntilChanged().collect{(index,offset)->latestScroll(index,offset)}}
                LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=listState,verticalArrangement=Arrangement.spacedBy(8.dp)){
                    items(rows,key={it.id}){p->
                        Surface(onClick={onPreview(p)},modifier=Modifier.dfMotionReveal(DfRevealPattern.SoftScale),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
                            Column(Modifier.fillMaxWidth().padding(8.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                                    DfListingImage(p.thumb,Modifier.size(84.dp),shape=FilingChrome.shapeSmall,contentDescription=p.title)
                                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                                        Text(value(p.title)?:"آگهی ملک",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                                        Text(location(p),style=AppTypography.meta,maxLines=2,overflow=TextOverflow.Ellipsis)
                                        Text(financial(p),style=AppTypography.labelLarge,color=DfThemeColors.textPrimary(),fontWeight=FontWeight.Bold)
                                    }
                                }
                                Text(listOfNotNull(p.area?.takeIf{it.isFinite()&&it>0}?.let{fa(it)+" متر مربع"},mapSellerLabel(p.advertiserSignal)).joinToString(" · "),style=AppTypography.meta)
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                    TextButton(onClick={onLocate(p)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Icon(DfIcons.MapPin,null,modifier=Modifier.size(18.dp));Spacer(Modifier.width(4.dp));Text("روی نقشه")}
                                    TextButton(onClick={onPreview(p)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("پیش‌نمایش");Icon(DfIcons.ChevronLeft,null,modifier=Modifier.size(18.dp))}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable internal fun MapPropertyPreview(p:MapPointV3,meta:MapLayerMetaV3?,onDismiss:()->Unit,onOpen:(String)->Unit,onLocate:()->Unit,onValuation:(()->Unit)?,onCrm:(()->Unit)?){
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="پیش‌نمایش ملک",subtitle=mapSellerLabel(p.advertiserSignal),onClose=onDismiss,bodyHeightFraction=.66f,compactContent=true,
            footer={Button(onClick={p.token?.let(onOpen)},enabled=!p.token.isNullOrBlank(),modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){Text("مشاهده جزئیات ملک")}}){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.Top){
                if(!p.thumb.isNullOrBlank())DfListingImage(p.thumb,Modifier.size(72.dp),shape=FilingChrome.shapeSmall,contentDescription=p.title)
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                    Text(value(p.title)?:"آگهی ملک",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                    Text(location(p),style=AppTypography.meta,color=DfThemeColors.textSecondary())
                    p.area?.takeIf{it.isFinite()&&it>0}?.let{Text(fa(it)+" متر مربع",style=AppTypography.meta)}
                }
            }
            Surface(shape=FilingChrome.shapeSmall,color=DfThemeColors.surfaceVariant().copy(alpha=.35f)){
                Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
                    Text("مبلغ پیشنهادی آگهی",style=AppTypography.meta,color=DfThemeColors.textPrimary())
                    Text(financial(p),style=AppTypography.sectionTitle,fontWeight=FontWeight.Bold,color=DfThemeColors.textPrimary())
                }
            }
            p.valueScore?.takeIf{it.isFinite()}?.let{score->
                Surface(shape=FilingChrome.shapeSmall,color=FilingChrome.surface(),border=FilingChrome.border()){
                    Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                        Text("اختلاف با مرجع مشابه‌ها",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
                        Text(fa(kotlin.math.round(score*10)/10)+"٪ · "+when(p.marketTier){"under"->"پایین‌تر";"over"->"بالاتر";"fair"->"نزدیک";else->"نامشخص"},style=AppTypography.labelLarge)
                        p.peerCount?.let{Text(fa(it)+" نمونه مشابه",style=AppTypography.meta)}
                        Text("قیمت پیشنهادی است؛ ارزش قطعی معامله نیست.",style=AppTypography.meta)
                    }
                }
            }
            if(meta!=null)MapAtlasPointMetric(p,meta)
            value(p.locationLabel)?.let{Text(it,style=AppTypography.meta)}
            if((p.locationRadiusM?:0)>0)Text("موقعیت تقریبی · شعاع ${fa(p.locationRadiusM?:0)} متر",style=AppTypography.meta)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                MapPreviewAction("روی نقشه",DfIcons.MapPin,onLocate,Modifier.weight(1f))
                if(onValuation!=null)MapPreviewAction("ارزش‌گذاری",DfIcons.Calculator,onValuation,Modifier.weight(1f))
                if(onCrm!=null)MapPreviewAction("تطبیق مشتری",DfIcons.Users,onCrm,Modifier.weight(1f))
            }
        }
    }
}

@Composable private fun MapPreviewAction(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,onClick:()->Unit,modifier:Modifier){
    Surface(onClick=onClick,modifier=modifier,shape=FilingChrome.shapeSmall,color=FilingChrome.surface(),border=FilingChrome.border()){
        Column(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(4.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp,Alignment.CenterVertically)){
            Icon(icon,null,tint=DfThemeColors.textSecondary(),modifier=Modifier.size(20.dp))
            Text(label,style=AppTypography.labelSmall,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
