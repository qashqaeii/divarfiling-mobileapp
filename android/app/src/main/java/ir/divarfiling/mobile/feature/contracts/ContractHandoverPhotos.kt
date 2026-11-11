package ir.divarfiling.mobile.feature.contracts

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.ContractsRepository
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Existing attachment API remains the sole source of evidence photos. */
@Composable
fun HandoverPhotosGrid(
    contractId: Long,
    photos: List<HandoverPhotoItem>,
    repository: ContractsRepository,
    modifier: Modifier = Modifier,
) {
    var selectedPhoto by remember { mutableStateOf<Pair<File, String>?>(null) }
    HandoverPanel(modifier = modifier) {
        HandoverSectionHeading(
            title = "تصاویر ثبت‌شده",
            subtitle = "مدارک تصویری مرتبط با وضعیت ملک",
            icon = DfIcons.Upload,
            accessory = {
                Surface(shape = AppShapes.Chip, color = DfThemeColors.primaryContainer()) {
                    Text(
                        DateUtils.toPersianDigits(photos.size.toString()),
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.primary(),
                        modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                    )
                }
            },
        )
        if (photos.isEmpty()) {
            Text(
                "هنوز تصویری برای این صورت‌جلسه ثبت نشده است.",
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
            )
        } else {
            // Non-lazy rows are important: this gallery is already inside the
            // parent LazyColumn and must never crop photos to a fixed height.
            photos.chunked(3).forEach { rowPhotos ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    rowPhotos.forEach { photo ->
                        HandoverPhotoThumb(
                            contractId = contractId,
                            photo = photo,
                            repository = repository,
                            modifier = Modifier.weight(1f).aspectRatio(1f),
                            onOpen = { file -> selectedPhoto = file to photo.title },
                        )
                    }
                    repeat(3 - rowPhotos.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
    selectedPhoto?.let { (file, title) ->
        HandoverPhotoPreview(
            file = file,
            title = title,
            onDismiss = { selectedPhoto = null },
        )
    }
}

@Composable
private fun HandoverPhotoThumb(
    contractId: Long,
    photo: HandoverPhotoItem,
    repository: ContractsRepository,
    modifier: Modifier,
    onOpen: (File) -> Unit,
) {
    var attempts by remember(photo.id) { mutableIntStateOf(0) }
    var loading by remember(photo.id) { mutableStateOf(true) }
    var bitmap by remember(photo.id) { mutableStateOf<Bitmap?>(null) }
    var cachedFile by remember(photo.id) { mutableStateOf<File?>(null) }

    LaunchedEffect(photo.id, attempts) {
        loading = true
        when (val result = repository.downloadAttachment(contractId, photo.id, "handover_photo_${photo.id}.img")) {
            is ApiResult.Success -> {
                cachedFile = result.data
                bitmap = withContext(Dispatchers.IO) {
                    decodeSampled(result.data, maxDimension = 480)
                }
            }
            is ApiResult.Error -> {
                cachedFile = null
                bitmap = null
            }
        }
        loading = false
    }
    Surface(
        onClick = {
            val file = cachedFile
            if (file != null && bitmap != null) onOpen(file) else attempts++
        },
        enabled = !loading,
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.4f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                loading -> CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = DfThemeColors.primary(),
                    strokeWidth = 2.dp,
                )
                bitmap != null -> Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = photo.title.ifBlank { "تصویر صورت‌جلسه" },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                else -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Icon(DfIcons.RefreshCw, contentDescription = null, tint = DfThemeColors.primary())
                    Text(
                        "تلاش مجدد",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HandoverPhotoPreview(
    file: File,
    title: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var bitmap by remember(file.absolutePath) { mutableStateOf<Bitmap?>(null) }
    var decodeFailed by remember(file.absolutePath) { mutableStateOf(false) }
    var zoom by remember(file.absolutePath) { mutableFloatStateOf(1f) }
    var panX by remember(file.absolutePath) { mutableFloatStateOf(0f) }
    var panY by remember(file.absolutePath) { mutableFloatStateOf(0f) }

    LaunchedEffect(file.absolutePath) {
        decodeFailed = false
        bitmap = withContext(Dispatchers.IO) { decodeSampled(file, maxDimension = 2000) }
        decodeFailed = bitmap == null
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f),
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                HandoverSectionHeading(
                    title = title.ifBlank { "تصویر ملک" },
                    subtitle = "برای بزرگ‌نمایی از دو انگشت استفاده کنید.",
                    icon = DfIcons.File,
                )
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp, max = 560.dp)
                        .clip(AppShapes.CardSmall)
                        .pointerInput(file.absolutePath) {
                            detectTransformGestures { _, pan, scale, _ ->
                                zoom = (zoom * scale).coerceIn(1f, 4f)
                                panX = if (zoom == 1f) 0f else panX + pan.x
                                panY = if (zoom == 1f) 0f else panY + pan.y
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = title,
                            modifier = Modifier.fillMaxWidth()
                                .graphicsLayer(
                                    scaleX = zoom,
                                    scaleY = zoom,
                                    translationX = panX,
                                    translationY = panY,
                                ),
                            contentScale = ContentScale.Fit,
                        )
                    } else if (decodeFailed) {
                        Text(
                            "خواندن این تصویر امکان‌پذیر نیست.",
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.error(),
                        )
                    } else {
                        CircularProgressIndicator(color = DfThemeColors.primary())
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    DfSecondaryButton(
                        text = "بستن",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    ContractPremiumButton(
                        text = "اشتراک‌گذاری",
                        onClick = { ContractFilesHelper.shareFile(context, file, "image/*") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Decode with bounds sampling to prevent large camera images exhausting UI memory. */
private fun decodeSampled(file: File, maxDimension: Int): Bitmap? {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, opts)
    var sample = 1
    while (opts.outWidth / sample > maxDimension || opts.outHeight / sample > maxDimension) {
        sample *= 2
    }
    return BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) },
    )
}
