package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.DateUtils
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.image.ImageUrlFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DfImageGallery(
    images: List<String>,
    modifier: Modifier = Modifier,
    heroHeight: androidx.compose.ui.unit.Dp = 280.dp,
    onEditImage: ((String) -> Unit)? = null,
) {
    val urls = remember(images) {
        images.mapNotNull { ImageUrlFormatter.normalize(it) }.distinct()
    }
    if (urls.isEmpty()) {
        DfImagePlaceholder(
            modifier = modifier
                .fillMaxWidth()
                .height(heroHeight),
            shape = AppShapes.CardSmall,
        )
        return
    }

    var fullscreenIndex by remember(urls) { mutableIntStateOf(-1) }
    val pagerState = rememberPagerState(pageCount = { urls.size })

    Box(modifier = modifier.fillMaxWidth().clip(AppShapes.CardSmall)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight),
        ) { page ->
            DfAsyncImage(
                url = urls[page],
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClickLabel = "نمایش تمام‌صفحه تصویر") { fullscreenIndex = page },
                contentDescription = "تصویر ملک ${DateUtils.toPersianDigits((page + 1).toString())}",
                contentScale = ContentScale.Crop,
            )
        }

        if (urls.size > 1) {
            if (urls.size <= 8) Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                urls.indices.forEach { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == pagerState.currentPage) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == pagerState.currentPage) Color.White
                                else Color.White.copy(alpha = 0.45f),
                            ),
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.45f),
            ) {
                Text(
                    DateUtils.toPersianDigits("${(pagerState.currentPage + 1).coerceAtMost(urls.size)} / ${urls.size}"),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }

    if (fullscreenIndex in urls.indices) {
        DfFullscreenImageViewer(
            urls = urls,
            initialIndex = fullscreenIndex,
            onDismiss = { fullscreenIndex = -1 },
            onEdit = onEditImage?.let { edit -> { url ->
                images.firstOrNull { ImageUrlFormatter.normalize(it) == url }?.let(edit)
            } },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DfFullscreenImageViewer(
    urls: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onEdit: ((String) -> Unit)? = null,
) {
    if (urls.isEmpty()) return
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(urls.indices), pageCount = { urls.size })
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var playing by remember(urls, initialIndex) { mutableStateOf(false) }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val closeAlignment = if (LocalLayoutDirection.current == LayoutDirection.Rtl) Alignment.TopEnd else Alignment.TopStart

    // A user swipe takes precedence over playback; lifecycle changes stop it until explicitly restarted.
    LaunchedEffect(isDragged) {
        if (isDragged) playing = false
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_DESTROY) {
                playing = false
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(playing, urls, pagerState) {
        if (!playing || urls.size < 2) return@LaunchedEffect
        while (true) {
            delay(GalleryPlayback.INTERVAL_MILLIS)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(GalleryPlayback.adjacent(pagerState.currentPage, 1, urls.size))
            }
        }
    }

    val dismiss: () -> Unit = {
        playing = false
        onDismiss()
    }
    val navigate: (Int) -> Unit = { step ->
        playing = false
        scope.launch {
            pagerState.animateScrollToPage(GalleryPlayback.adjacent(pagerState.currentPage, step, urls.size))
        }
    }
    Dialog(
        onDismissRequest = dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                DfAsyncImage(
                    url = urls[page],
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "تصویر ملک ${DateUtils.toPersianDigits((page + 1).toString())}",
                    contentScale = ContentScale.Fit,
                )
            }

            Surface(
                modifier = Modifier
                    .align(closeAlignment)
                    .statusBarsPadding()
                    .padding(8.dp),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.65f),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row {
                        IconButton(onClick = dismiss) {
                            Icon(DfIcons.X, contentDescription = "بستن", tint = Color.White)
                        }
                        onEdit?.let { edit ->
                            IconButton(onClick = {
                                playing = false
                                val url = urls.getOrNull(pagerState.currentPage)
                                dismiss()
                                url?.let(edit)
                            }) { Icon(DfIcons.Pencil, contentDescription = "ویرایش تصویر", tint = Color.White) }
                        }
                    }
                }
            }

            if (urls.size > 1) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(shape = RoundedCornerShape(20.dp), color = Color.Black.copy(alpha = 0.65f)) {
                        Text(
                            DateUtils.toPersianDigits("${(pagerState.currentPage + 1).coerceIn(1, urls.size)} / ${urls.size}"),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                    // Physical left / play-stop / right are consistent regardless of the app's RTL layout.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Surface(shape = RoundedCornerShape(28.dp), color = Color.Black.copy(alpha = 0.72f)) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { navigate(-1) }) {
                                    Icon(DfIcons.ChevronLeft, contentDescription = "تصویر قبلی", tint = Color.White)
                                }
                                IconButton(onClick = {
                                    if (playing) playing = false
                                    else if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) playing = true
                                }) {
                                    Icon(
                                        if (playing) DfIcons.Square else DfIcons.Play,
                                        contentDescription = if (playing) "توقف نمایش خودکار" else "شروع نمایش خودکار",
                                        tint = Color.White,
                                    )
                                }
                                IconButton(onClick = { navigate(1) }) {
                                    Icon(DfIcons.ChevronRight, contentDescription = "تصویر بعدی", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfBottomSheetPicker(
    visible: Boolean,
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!visible) return
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = title,
            onClose = onDismiss,
            scrollable = false,
        ) {
            content()
        }
    }
}
