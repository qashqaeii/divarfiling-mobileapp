package ir.divarfiling.mobile.feature.extract.components

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import ir.divarfiling.mobile.R

/**
 * Bundled, offline extraction animation. The waiting loop intentionally excludes
 * the original GIF's success frames: only the real extraction state may signal success.
 */
@Composable
internal fun ExtractRobotAnimation(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val loader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
    DisposableEffect(loader) {
        onDispose { loader.shutdown() }
    }

    val fallback = painterResource(R.drawable.home_illustration_robot)
    AsyncImage(
        model = R.raw.robot_animation_extract_loading,
        imageLoader = loader,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        placeholder = fallback,
        error = fallback,
    )
}
