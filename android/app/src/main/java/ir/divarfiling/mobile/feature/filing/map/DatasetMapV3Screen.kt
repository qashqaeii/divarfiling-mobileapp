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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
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
    var workspaceMenu by remember{mutableStateOf(false)}
    var errorDetails by remember{mutableStateOf(false)}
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
    val filters=remember(seller,tier,neighborhood,layer,appliedGeo){mapOf("m_seller" to seller,"m_valueTier" to tier,"m_neighborhood" to neighborhood,"atlas_layer" to layer,"mobile_clusters" to "1")+(appliedGeo?.let{mapOf("geo_shape" to it)}?:emptyMap())}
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
    if(errorDetails) AlertDialog(onDismissRequest={errorDetails=false},title={Text("خطای دریافت نقشه")},text={Text(state.viewportError?:"اطلاعات جدید در دسترس نیست.")},confirmButton={TextButton(onClick={errorDetails=false;viewModel.retryViewport()}){Text("تلاش مجدد")}},dismissButton={TextButton(onClick={errorDetails=false}){Text("بستن")}})
    if(settings && !drawing) MapV3Settings(seller,tier,neighborhood,base,onDismiss={settings=false},onApply={s,t,n,m->
        seller=s;tier=t;neighborhood=n;base=m;settings=false
    },onLegacy={settings=false;legacy=true})
    if(layersOpen && !drawing) MapAtlasPicker(layer,onDismiss={layersOpen=false},onChoose={layer=it;layersOpen=false})
    if(legendOpen && !drawing) MapAtlasLegendSheet(layer,meta.takeUnless{state.viewportLoading},onDismiss={legendOpen=false})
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
        val drawingPanelMax = availableHeight * .55f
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
                IconButton(onClick={focusManager.clearFocus(force=true);keyboard?.hide();settings=true},modifier=Modifier.size(48.dp)){
                    Icon(DfIcons.SlidersHorizontal,contentDescription="تنظیمات و فیلتر نقشه",tint=DfThemeColors.primary())
                }
                Box{
                    IconButton(onClick={workspaceMenu=true},modifier=Modifier.size(48.dp)){Icon(DfIcons.MoreVertical,"ابزارها و جابه‌جایی")}
                    DropdownMenu(expanded=workspaceMenu,onDismissRequest={workspaceMenu=false}){
                        onListings?.let{action->DropdownMenuItem(text={Text("فهرست آگهی‌های دیتاست")},leadingIcon={Icon(DfIcons.List,null)},onClick={workspaceMenu=false;action()})}
                        onInsights?.let{action->DropdownMenuItem(text={Text("مرکز تحلیل بازار")},leadingIcon={Icon(DfIcons.BarChart,null)},onClick={workspaceMenu=false;action()})}
                        if(selectedGeo!=null&&onAnalysisHandoff!=null)DropdownMenuItem(text={Text("تحلیل محدوده رسم‌شده")},leadingIcon={Icon(DfIcons.BarChart,null)},onClick={workspaceMenu=false;onAnalysisHandoff(mapAnalysisHandoff(appliedGeo))})
                        if(currentData?.mode=="points"&&(currentData.pageCount>1||layer!="markers"||state.viewportExplicitPage))
                            DropdownMenuItem(text={Text("بازگشت به نمای سلول‌ها")},leadingIcon={Icon(DfIcons.Layers,null)},onClick={workspaceMenu=false;viewModel.returnToClusters()})
                        if(state.viewportError!=null)DropdownMenuItem(text={Text("جزئیات خطای دریافت")},onClick={workspaceMenu=false;errorDetails=true})
                        DropdownMenuItem(text={Text("راهنمای لایه")},leadingIcon={Icon(DfIcons.Info,null)},onClick={workspaceMenu=false;legendOpen=true})
                    }
                }
            }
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
                    if(!drawing) Surface(Modifier.fillMaxWidth().padding(horizontal=8.dp),shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
                        Row(Modifier.fillMaxWidth().padding(horizontal=4.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)){
                            Surface(onClick={focusManager.clearFocus(force=true);keyboard?.hide();settings=false;legendOpen=false;layersOpen=true},
                                modifier=Modifier.weight(1f),shape=FilingChrome.shapeSmall,color=DfThemeColors.primary().copy(alpha=.08f)){
                                Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                    Icon(DfIcons.Layers,null,tint=DfThemeColors.primary(),modifier=Modifier.size(20.dp))
                                    Text(atlasLayer(layer).label,style=AppTypography.labelLarge,color=DfThemeColors.primary(),maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.weight(1f))
                                }
                            }
                            TextButton(onClick={focusManager.clearFocus(force=true);keyboard?.hide();geoPicker=true},modifier=Modifier.heightIn(min=48.dp)){
                                Icon(DfIcons.MapPin,null,modifier=Modifier.size(18.dp));Spacer(Modifier.width(3.dp));Text(if(selectedGeo==null)"محدوده" else "محدوده فعال",maxLines=1)
                            }
                            IconButton(onClick={focusManager.clearFocus(force=true);keyboard?.hide();legendOpen=true},modifier=Modifier.size(48.dp)){Icon(DfIcons.Info,"راهنمای نقشه",tint=DfThemeColors.primary())}
                        }
                    }
                    if(drawing&&showDrawingTitle) Text("رسم محدوده جست‌وجو",style=AppTypography.cardTitle,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=12.dp,vertical=4.dp))
                    Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal=8.dp).clip(FilingChrome.shape).clipToBounds()) {
                        DatasetV3NativeMap(bootstrap,viewModel.restoredCamera(),if(drawing)null else currentData,source,control,
                            onViewport={if(drawing||resultsOpen||point!=null||cell!=null||settings||layersOpen||legendOpen||geoPicker)viewModel.recordCamera(it)else viewModel.loadViewport(it,filters)},
                            onPoint={if(!drawing){fromResults=false;highlightedId=it.id;point=it}},
                            onCell={if(!drawing)cell=it},
                            geometry=draft?:selectedGeo,drawing=drawing,onGeoTap=::addVertex,highlightedId=highlightedId,modifier=Modifier.fillMaxSize())
                        if(drawing) GeoCenterCrosshair(Modifier.align(Alignment.Center))
                        Column(Modifier.align(Alignment.TopEnd).padding(8.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                            MapV3Control("+","بزرگ‌نمایی"){control.zoomBy(1.0)}
                            MapV3Control("−","کوچک‌نمایی"){control.zoomBy(-1.0)}
                            if(!drawing) Surface(onClick={control.fit(bootstrap)},shape=FilingChrome.shapeSmall,color=FilingChrome.surface(),border=FilingChrome.border()){
                                Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){Icon(DfIcons.Map,contentDescription="نمای کامل فایل")}
                            }
                        }
                        if(!drawing&&state.viewportLoading) LinearProgressIndicator(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(2.dp))
                    }
                    val activeDraft=draft
                    if(activeDraft!=null) GeoDrawingControls(activeDraft,geoNotice,
                        onCenter={control.view?.mapCenter?.let{addVertex(GeoVertex(it.latitude,it.longitude))}},
                        onUndo={draft=activeDraft.undo();geoNotice=null},onRadius={draft=activeDraft.copy(radius=it);geoNotice=null},
                        onCancel={draft=null;geoNotice=null},onApply={
                            val encoded=activeDraft.toQuery()
                            if(encoded!=null){appliedGeo=encoded;draft=null;geoNotice=null}
                        },modifier=Modifier.padding(horizontal=8.dp).heightIn(max=drawingPanelMax))
                    else Surface(shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border(),
                        modifier=Modifier.fillMaxWidth().padding(horizontal=8.dp).zIndex(1f)){
                        // Keep dock height independent of network state and result count.
                        val data=currentData
                        Column(Modifier.fillMaxWidth().padding(horizontal=6.dp,vertical=4.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Row(Modifier.fillMaxWidth().height(56.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                                Column(Modifier.weight(1f)){
                                    Text(if(data!=null)"${fa(data.count)} آگهی" else "نتایج نقشه",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    Text(when{
                                        state.viewportError!=null->"خطا در دریافت"
                                        state.viewportLoading->"در حال به‌روزرسانی"
                                        selectedGeo!=null->"محدوده انتخابی"
                                        data?.mode=="clusters"->"${fa(data.cells.size)} محدوده"
                                        data!=null->"نمای فعلی"
                                        else->"در انتظار دریافت"
                                    },style=AppTypography.meta,maxLines=1,overflow=TextOverflow.Ellipsis,color=if(state.viewportError!=null)DfThemeColors.error()else DfThemeColors.textSecondary())
                                }
                                IconButton(onClick={if(state.viewportError!=null)errorDetails=true else viewModel.refreshViewport(filters)},
                                    modifier=Modifier.size(48.dp),enabled=!state.viewportLoading){
                                    if(state.viewportLoading)CircularProgressIndicator(Modifier.size(18.dp),strokeWidth=2.dp)
                                    else Icon(DfIcons.RefreshCw,if(state.viewportError!=null)"جزئیات خطا و تلاش مجدد" else "به‌روزرسانی محدوده",tint=DfThemeColors.primary(),modifier=Modifier.size(20.dp))
                                }
                                Button(onClick={resultsOpen=true;if(data?.mode=="clusters")viewModel.requestPointPage(0)},
                                    enabled=data!=null&&data.count>0,modifier=Modifier.heightIn(min=48.dp),contentPadding=PaddingValues(horizontal=12.dp,vertical=4.dp)){
                                    Icon(DfIcons.List,null,modifier=Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("آگهی‌ها",style=AppTypography.labelSmall)
                                }
                            }
                            if(selectedGeo!=null&&onAnalysisHandoff!=null)OutlinedButton(onClick={onAnalysisHandoff(mapAnalysisHandoff(appliedGeo))},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
                                Text("تحلیل محدوده انتخابی")
                            }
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
    val focus=LocalFocusManager.current
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title="تنظیمات نقشه",subtitle="نوع نقشه و فیلتر آگهی‌ها",icon=DfIcons.SlidersHorizontal,onClose=onDismiss,
            bodyHeightFraction=.88f,compactContent=true,footer={
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    OutlinedButton(onClick={s="all";t="all";n=""},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("بازنشانی")}
                    Button(onClick={focus.clearFocus();onApply(s,t,n.trim(),m)},modifier=Modifier.weight(1.5f).heightIn(min=48.dp)){Text("اعمال تنظیمات")}
                }
            }){
            MapSettingsChoices("نقشه پایه","نوع نمایش خیابان‌ها و عوارض",BaseMap.entries.map{it.name to it.label},m,{m=it},3)
            MapSettingsChoices("آگهی‌دهنده","تشخیص نوع آگهی‌دهنده قطعی نیست.",
                listOf("all" to "همه","genuine" to "مالک احتمالی","consultant" to "مشاور","disguised" to "پنهان احتمالی","personal" to "شخصی (شامل نامشخص)"),s,{s=it})
            MapSettingsChoices("قیمت نسبت به مشابه‌ها","بر اساس قیمت پیشنهادی آگهی‌ها",
                listOf("all" to "همه","under" to "پایین‌تر","fair" to "نزدیک","over" to "بالاتر","unknown" to "نامشخص"),t,{t=it})
            DfTextField(n,{n=it.take(200)},label="نام دقیق محله (اختیاری)")
            TextButton(onClick=onLegacy,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("نمایش نقشه کلاسیک")}
        }
    }
}

@Composable private fun MapSettingsChoices(title:String,subtitle:String,options:List<Pair<String,String>>,selected:String,onSelect:(String)->Unit,columns:Int=2){
    Surface(shape=FilingChrome.shape,color=FilingChrome.surface(),border=FilingChrome.border()){
        Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
            Text(title,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            Text(subtitle,style=AppTypography.meta,color=DfThemeColors.textSecondary())
            options.chunked(columns).forEach{row->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    row.forEach{(key,label)->
                        val active=selected==key
                        Surface(onClick={onSelect(key)},modifier=Modifier.weight(1f),shape=FilingChrome.shapeSmall,
                            color=if(active)DfThemeColors.primary().copy(alpha=.12f)else DfThemeColors.surfaceVariant().copy(alpha=.35f),
                            border=if(active)androidx.compose.foundation.BorderStroke(1.dp,DfThemeColors.primary())else FilingChrome.border()){
                            Box(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(6.dp),contentAlignment=Alignment.Center){
                                Text(label,style=AppTypography.labelLarge,color=if(active)DfThemeColors.primary()else DfThemeColors.textPrimary(),
                                    fontWeight=if(active)FontWeight.Bold else FontWeight.Normal,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                    repeat(columns-row.size){Spacer(Modifier.weight(1f))}
                }
            }
        }
    }
}
@Composable private fun MapV3ClusterSheet(c:MapCellV3,meta:MapLayerMetaV3?,onDismiss:()->Unit,onZoom:()->Unit,onPoints:()->Unit){
    DfModalBottomSheet(onDismissRequest=onDismiss){
        DfSheetScaffold(title=if(meta==null)"خوشه آگهی‌ها" else "تحلیل محدوده",subtitle="${fa(c.count)} آگهی در این سلول",onClose=onDismiss,bodyHeightFraction=.76f,compactContent=true,footer={
            Button(onClick=onZoom,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("بزرگ‌نمایی روی محدوده")}
            OutlinedButton(onClick=onPoints,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("آگهی‌های کل محدوده فعلی")}
        }){
            if(meta!=null) MapAtlasCellMetric(c,meta)
            listOf("مالک احتمالی" to c.counts.genuineCount,"مشاور" to c.counts.consultantCount,"مشاور پنهان احتمالی" to c.counts.disguisedCount,"نامشخص" to c.counts.unknownCount).forEach{(label,count)->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(label,style=AppTypography.bodyDescription);Text(fa(count),style=AppTypography.labelLarge)}
            }
        }
    }
}
