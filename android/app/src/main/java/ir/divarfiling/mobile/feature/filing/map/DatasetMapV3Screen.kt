@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package ir.divarfiling.mobile.feature.filing.map

import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.*
import org.osmdroid.tileprovider.tilesource.TileSourceFactory

private enum class BaseMap(val label:String){Standard("استاندارد"),Topo("توپوگرافی"),Satellite("ماهواره")}
private fun fa(n:Int)=DateUtils.toPersianDigits(n.toString())
private fun textValue(s:String?)=s?.takeIf{it.isNotBlank()&&it!="—"}
@Composable
fun DatasetMapScreen(onBack:()->Unit,onListingClick:(String)->Unit,onListings:(()->Unit)?=null,
    onInsights:(()->Unit)?=null,viewModel:DatasetMapViewModel=hiltViewModel(),onAnalysisHandoff:((String)->Unit)?=null){
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var legacy by rememberSaveable{mutableStateOf(false)}
    if(legacy){
        Column(Modifier.fillMaxSize()){
            TextButton(onClick={legacy=false},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("بازگشت به نقشه هوشمند V3")}
            Box(Modifier.weight(1f)){LegacyDatasetMapScreen(onBack,onListingClick,onListings,onInsights,viewModel)}
        }
        return
    }
    val bootstrap=state.bootstrap
    val control=remember{V3CameraControl()}
    var seller by rememberSaveable{mutableStateOf("all")}
    var tier by rememberSaveable{mutableStateOf("all")}
    var neighborhood by rememberSaveable{mutableStateOf("")}
    var base by rememberSaveable{mutableStateOf(BaseMap.Standard.name)}
    var settings by rememberSaveable{mutableStateOf(false)}
    var layer by rememberSaveable{mutableStateOf("markers")}
    var layersOpen by rememberSaveable{mutableStateOf(false)}
    var legendOpen by rememberSaveable{mutableStateOf(false)}
    var appliedGeo by rememberSaveable{mutableStateOf<String?>(null)}
    val selectedGeo=remember(appliedGeo){geoFromQuery(appliedGeo)}
    var draft by remember{mutableStateOf<GeoDraft?>(null)}
    val drawing=draft!=null
    var geoPicker by rememberSaveable{mutableStateOf(false)}
    var geoNotice by remember{mutableStateOf<String?>(null)}
    fun addVertex(p:GeoVertex){
        val old=draft?:return
        val next=old.add(p)
        if(next==old)geoNotice="نقطه تکراری، خارج از محدوده مجاز یا سقف نقاط است." else {draft=next;geoNotice=null}
    }
    BackHandler(drawing){draft=null;geoNotice=null}
    val focusManager=LocalFocusManager.current
    val keyboard=LocalSoftwareKeyboardController.current
    var point by remember{mutableStateOf<MapPointV3?>(null)}
    var cell by remember{mutableStateOf<MapCellV3?>(null)}
    var resultsOpen by rememberSaveable{mutableStateOf(false)}
    var resultsQuery by rememberSaveable{mutableStateOf("")}
    var resultsOrder by rememberSaveable{mutableStateOf(MapResultOrder.Server.name)}
    var resultsIndex by rememberSaveable{mutableIntStateOf(0)}
    var resultsOffset by rememberSaveable{mutableIntStateOf(0)}
    var fromResults by remember{mutableStateOf(false)}
    var highlightedId by remember{mutableStateOf<Long?>(null)}
    val filters=remember(seller,tier,neighborhood,layer,appliedGeo){mapOf("m_seller" to seller,"m_valueTier" to tier,"m_neighborhood" to neighborhood,"atlas_layer" to layer)+(appliedGeo?.let{mapOf("geo_shape" to it)}?:emptyMap())}
    val currentData=state.viewportData?.takeIf{it.layer==layer && state.viewportFilters==filters && it.geoScope==(selectedGeo?.kind?.wire?:"viewport")}
    val meta=currentData?.layerMeta
    val source=when(base){BaseMap.Topo.name->TileSourceFactory.OpenTopo;BaseMap.Satellite.name->TileSourceFactory.USGS_SAT;else->TileSourceFactory.MAPNIK}
    LaunchedEffect(filters,drawing){
        point=null;cell=null;resultsOpen=false;fromResults=false;highlightedId=null
        resultsQuery="";resultsOrder=MapResultOrder.Server.name;resultsIndex=0;resultsOffset=0
        if(drawing)viewModel.suspendViewport()
        else if(control.initialized)control.view?.let{viewModel.loadViewport(readMapViewport(it),filters)}
    }
    DisposableEffect(Unit){onDispose{viewModel.suspendViewport()}}
    if(geoPicker) GeoSearchPicker(selectedGeo,onDismiss={geoPicker=false},onStart={kind->
        geoPicker=false;settings=false;layersOpen=false;legendOpen=false;point=null;cell=null
        viewModel.suspendViewport();geoNotice=null;draft=GeoDraft(kind)
    },onEdit={geoPicker=false;viewModel.suspendViewport();draft=selectedGeo;geoNotice=null},onClear={geoPicker=false;appliedGeo=null})
    if(settings && !drawing) MapV3Settings(seller,tier,neighborhood,base,onDismiss={settings=false},onApply={s,t,n,m->
        seller=s;tier=t;neighborhood=n;base=m;settings=false
    },onLegacy={settings=false;legacy=true})
    if(layersOpen && !drawing) MapAtlasPicker(layer,onDismiss={layersOpen=false},onChoose={layer=it;layersOpen=false})
    if(legendOpen && !drawing) MapAtlasLegendSheet(layer,meta.takeUnless{state.viewportLoading},onDismiss={legendOpen=false})
    LaunchedEffect(currentData){point=null;cell=null}
    if(!drawing && resultsOpen && point==null && cell==null) MapResultsSheet(currentData,state.viewportLoading,state.viewportError,
        query=resultsQuery,order=resultsOrder,onQuery={resultsQuery=it;resultsIndex=0;resultsOffset=0},
        onOrder={resultsOrder=it;resultsIndex=0;resultsOffset=0},initialIndex=resultsIndex,initialOffset=resultsOffset,
        onScroll={index,offset->resultsIndex=index;resultsOffset=offset},
        onDismiss={resultsOpen=false},onPage={resultsIndex=0;resultsOffset=0;viewModel.requestPointPage(it)},onRetry=viewModel::retryViewport,
        onPreview={p->resultsOpen=false;fromResults=true;highlightedId=p.id;point=p},
        onLocate={p->resultsOpen=false;highlightedId=p.id;control.focusPoint(p)},
        onAnalysis=if(selectedGeo!=null&&onAnalysisHandoff!=null) ({resultsOpen=false;onAnalysisHandoff(mapAnalysisHandoff(appliedGeo))}) else null)
    if(!drawing)point?.let{p->MapPropertyPreview(p,meta,onDismiss={point=null;if(fromResults)resultsOpen=true;fromResults=false},
        onOpen={token->point=null;fromResults=false;onListingClick(token)},
        onLocate={point=null;fromResults=false;highlightedId=p.id;control.focusPoint(p)},
        onValuation=if(onAnalysisHandoff!=null&&p.transactionMode in setOf("sale","rent")) ({point=null;fromResults=false;onAnalysisHandoff(mapPropertyHandoff(p,"valuation"))}) else null,
        onCrm=if(onAnalysisHandoff!=null) ({point=null;fromResults=false;onAnalysisHandoff(mapPropertyHandoff(p,"crm"))}) else null)}
    if(!drawing)cell?.let{c->MapV3ClusterSheet(c,meta,{cell=null},{cell=null;control.focus(c)},{cell=null;resultsOpen=true;viewModel.requestPointPage(0)})}
    Scaffold(containerColor=DfScreenContainerColor){padding->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)){
        // Capture constraints before entering a nested Compose layout scope.
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        val drawingPanelMax = availableHeight * .55f
        val compact = availableHeight < 560.dp || availableWidth < 340.dp
        val showDrawingTitle = availableHeight >= 400.dp
        Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(4.dp)){
            if(!drawing) Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(4.dp)){
                IconButton(onClick=onBack){Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,contentDescription="بازگشت")}
                Column(Modifier.weight(1f)){
                    Text(bootstrap?.name?:"نقشه هوشمند",style=AppTypography.cardTitle,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Text(bootstrap?.let{"${it.city} · ${fa(it.geoCount)} آگهی دارای مختصات"}?:"میزکار نقشه فایل",
                        style=AppTypography.meta,color=DfThemeColors.textSecondary(),maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                IconButton(onClick={settings=true}){Icon(DfIcons.SlidersHorizontal,contentDescription="تنظیمات و فیلتر نقشه",tint=DfThemeColors.primary())}
            }
            if(!drawing&&!compact&&onListings!=null&&onInsights!=null) DatasetWorkspaceNavigation(DatasetWorkspaceTab.Map,onListings,onInsights,{},compact=true,
                modifier=Modifier.padding(horizontal=AppSpacing.screenHorizontal))
            when{
                bootstrap==null->Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    if(state.bootstrapLoading)DfDetailSkeleton()
                    else{
                        Text(state.bootstrapError?:"اطلاعات محدوده دریافت نشد.",style=AppTypography.bodyDescription)
                        Button(onClick=viewModel::loadBootstrap,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("تلاش مجدد")}
                        OutlinedButton(onClick={legacy=true},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("نمایش نقشه قبلی")}
                    }
                }
                bootstrap.geoCount==0->Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){
                    DfEmptyState(title="مختصات موجود نیست",subtitle="این دیتاست آگهی دارای مختصات معتبر ندارد.",variant=DfEmptyVariant.Empty)
                }
                else->{
                    if(!drawing&&compact) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=8.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        TextButton(onClick={focusManager.clearFocus(force=true);keyboard?.hide();layersOpen=true}){Text(atlasLayer(layer).label,maxLines=1)}
                        TextButton(onClick={focusManager.clearFocus(force=true);keyboard?.hide();geoPicker=true}){Text(if(selectedGeo==null)"محدوده" else "محدوده فعال")}
                        TextButton(onClick={legendOpen=true}){Text("راهنما")}
                        if(onListings!=null)TextButton(onClick=onListings){Text("آگهی‌ها")}
                        if(onInsights!=null)TextButton(onClick=onInsights){Text("تحلیل")}
                    }
                    if(!drawing&&!compact) MapAtlasToolbar(layer=layer, loading=state.viewportLoading,
                        onChoose={focusManager.clearFocus(force=true);keyboard?.hide();settings=false;legendOpen=false;layersOpen=true},
                        onLegend={focusManager.clearFocus(force=true);keyboard?.hide();layersOpen=false;legendOpen=true},
                        modifier=Modifier.padding(horizontal=8.dp))
                    if(!drawing&&!compact) GeoSearchToolbar(selectedGeo,onOpen={focusManager.clearFocus(force=true);keyboard?.hide();geoPicker=true},
                        onClear={appliedGeo=null},modifier=Modifier.padding(horizontal=8.dp))
                    else if(drawing&&showDrawingTitle) Text("رسم محدوده جست‌وجو",style=AppTypography.cardTitle,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=12.dp,vertical=4.dp))
                    Box(Modifier.weight(1f).fillMaxWidth()){
                        DatasetV3NativeMap(bootstrap,viewModel.restoredCamera(),if(drawing)null else currentData,source,control,
                            onViewport={if(drawing)viewModel.recordCamera(it)else if(!resultsOpen&&point==null&&cell==null)viewModel.loadViewport(it,filters)},
                            onPoint={if(!drawing&&!state.viewportLoading){fromResults=false;highlightedId=it.id;point=it}},
                            onCell={if(!drawing&&!state.viewportLoading)cell=it},
                            geometry=draft?:selectedGeo,drawing=drawing,onGeoTap=::addVertex,highlightedId=highlightedId,modifier=Modifier.fillMaxSize())
                        if(drawing) GeoCenterCrosshair(Modifier.align(Alignment.Center))
                        Column(Modifier.align(Alignment.TopEnd).padding(8.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                            MapV3Control("+","بزرگ‌نمایی"){control.zoomBy(1.0)}
                            MapV3Control("−","کوچک‌نمایی"){control.zoomBy(-1.0)}
                            if(!drawing) Surface(onClick={control.fit(bootstrap)},shape=FilingChrome.shapeSmall,color=FilingChrome.surface(),border=FilingChrome.border()){
                                Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Icon(DfIcons.Map,contentDescription="نمای کامل فایل")}
                            }
                        }
                        if(!drawing&&state.viewportLoading) LinearProgressIndicator(Modifier.align(Alignment.TopCenter).fillMaxWidth())
                    }
                    val activeDraft=draft
                    if(activeDraft!=null) GeoDrawingControls(activeDraft,geoNotice,
                        onCenter={control.view?.mapCenter?.let{addVertex(GeoVertex(it.latitude,it.longitude))}},
                        onUndo={draft=activeDraft.undo();geoNotice=null},onRadius={draft=activeDraft.copy(radius=it);geoNotice=null},
                        onCancel={draft=null;geoNotice=null},onApply={
                            val encoded=activeDraft.toQuery()
                            if(encoded!=null){appliedGeo=encoded;draft=null;geoNotice=null}
                        },modifier=Modifier.padding(horizontal=8.dp).heightIn(max=drawingPanelMax))
                    else Surface(shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border(),modifier=Modifier.fillMaxWidth().padding(horizontal=8.dp)){
                        Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                            val data=currentData
                            Text(when{
                                state.viewportLoading->"در حال دریافت محدوده…"
                                state.viewportError!=null->state.viewportError.orEmpty()
                                data==null->"در انتظار محدوده نقشه"
                                data.count==0->"آگهی مطابق فیلتر در این محدوده نیست"
                                data.mode=="clusters"->"${fa(data.count)} آگهی · ${fa(data.cells.size)} ${if(layer=="markers") "خوشه" else "سلول تحلیلی"}"
                                else->"${fa(data.count)} آگهی · ${fa(data.markers.size)} نقطه در صفحه"
                            },style=AppTypography.labelLarge,fontWeight=FontWeight.Bold,maxLines=if(compact)2 else 4,overflow=TextOverflow.Ellipsis,color=if(state.viewportError!=null)DfThemeColors.error()else DfThemeColors.textPrimary())
                            if(data!=null&&!state.viewportLoading){
                                if(selectedGeo!=null&&!compact)Text("نتایج کل محدوده انتخابی، مستقل از موقعیت دوربین",style=AppTypography.meta,color=DfThemeColors.primary())
                                if(!compact&&layer!="markers"&&meta!=null) MapAtlasCompactLegend(meta)
                                else if(!compact&&layer=="markers") Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                                    listOf(Triple("مالک احتمالی",data.counts.genuineCount,0xFF10B981),Triple("مشاور",data.counts.consultantCount,0xFF2563EB),
                                        Triple("پنهان احتمالی",data.counts.disguisedCount,0xFFF59E0B),Triple("نامشخص",data.counts.unknownCount,0xFF64748B)).forEach{(label,count,color)->
                                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                                            Box(Modifier.size(9.dp).background(Color(color),CircleShape))
                                            Text("$label ${fa(count)}",style=AppTypography.meta,color=DfThemeColors.textSecondary())
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
                                    Button(onClick={resultsOpen=true;if(data.mode=="clusters")viewModel.requestPointPage(0)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("فهرست آگهی‌ها")}
                                    if(data.mode=="points"&&(data.pageCount>1||layer!="markers"))
                                        OutlinedButton(onClick=viewModel::returnToClusters,modifier=Modifier.heightIn(min=48.dp)){Text(if(layer=="markers")"خوشه‌ها" else "سلول‌ها")}
                                }
                            }
                            if(state.viewportError!=null)TextButton(onClick=viewModel::retryViewport){Text("تلاش مجدد")}
                            else if(data!=null&&!state.viewportLoading&&data.mode=="points"&&data.pageCount==1&&layer=="markers"&&selectedGeo==null&&!compact)
                                TextButton(onClick={viewModel.refreshViewport(filters)},modifier=Modifier.heightIn(min=48.dp)){Text("به‌روزرسانی محدوده")}
                        }
                    }
                }
            }
        }
        }
    }
}
@Composable private fun MapV3Control(label:String,description:String,onClick:()->Unit){
    Surface(onClick=onClick,shape=FilingChrome.shapeSmall,color=FilingChrome.surface(),border=FilingChrome.border()){
        Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Text(label,style=AppTypography.sectionTitle,modifier=Modifier.semantics{contentDescription=description})}
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable private fun MapV3Settings(seller:String,tier:String,neighborhood:String,base:String,onDismiss:()->Unit,
    onApply:(String,String,String,String)->Unit,onLegacy:()->Unit){
    var s by remember{mutableStateOf(seller)};var t by remember{mutableStateOf(tier)}
    var n by remember{mutableStateOf(neighborhood)};var m by remember{mutableStateOf(base)}
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="تنظیمات نقشه",subtitle="فیلترها روی کل محدوده در سرور اعمال می‌شوند.",onClose=onDismiss,bodyHeightFraction=.82f){
            Text("نقشه پایه",style=AppTypography.labelLarge)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){BaseMap.entries.forEach{FilterChip(selected=m==it.name,onClick={m=it.name},label={Text(it.label)})}}
            Text("آگهی‌دهنده",style=AppTypography.labelLarge)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                listOf("all" to "همه","genuine" to "مالک احتمالی","consultant" to "مشاور","disguised" to "پنهان احتمالی","personal" to "نامشخص / شخصی").forEach{(v,l)->
                    FilterChip(selected=s==v,onClick={s=v},label={Text(l)},modifier=Modifier.heightIn(min=48.dp))}
            }
            Text("موقعیت قیمت نسبت به مشابه‌ها",style=AppTypography.labelLarge)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                listOf("all" to "همه","under" to "پایین‌تر","fair" to "نزدیک","over" to "بالاتر","unknown" to "نامشخص").forEach{(v,l)->
                    FilterChip(selected=t==v,onClick={t=v},label={Text(l)},modifier=Modifier.heightIn(min=48.dp))}
            }
            DfTextField(n,{n=it.take(200)},label="نام دقیق محله")
            Button(onClick={onApply(s,t,n.trim(),m)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("اعمال تنظیمات")}
            TextButton(onClick={s="all";t="all";n=""},modifier=Modifier.heightIn(min=48.dp)){Text("پاک کردن فیلترها")}
            TextButton(onClick=onLegacy,modifier=Modifier.heightIn(min=48.dp)){Text("نمایش نقشه قبلی")}
        }
    }
}
@Composable private fun MapV3ClusterSheet(c:MapCellV3,meta:MapLayerMetaV3?,onDismiss:()->Unit,onZoom:()->Unit,onPoints:()->Unit){
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title=if(meta==null)"خوشه آگهی‌ها" else "تحلیل محدوده",subtitle="${fa(c.count)} آگهی در این سلول",onClose=onDismiss,bodyHeightFraction=.76f){
            if(meta!=null) MapAtlasCellMetric(c,meta)
            listOf("مالک احتمالی" to c.counts.genuineCount,"مشاور" to c.counts.consultantCount,"مشاور پنهان احتمالی" to c.counts.disguisedCount,"نامشخص" to c.counts.unknownCount).forEach{(label,count)->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(label,style=AppTypography.bodyDescription);Text(fa(count),style=AppTypography.labelLarge)}
            }
            Button(onClick=onZoom,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("بزرگ‌نمایی روی محدوده")}
            OutlinedButton(onClick=onPoints,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("صفحه نقاط کل نمای فعلی")}
        }
    }
}
