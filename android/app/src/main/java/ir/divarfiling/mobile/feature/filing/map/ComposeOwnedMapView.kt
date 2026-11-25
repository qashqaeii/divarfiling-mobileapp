package ir.divarfiling.mobile.feature.filing.map

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import org.osmdroid.views.MapView

/**
 * A Compose AndroidView may be temporarily detached (lazy content, navigation,
 * transitions) and subsequently updated or attached again. osmdroid's default
 * detach destroys its marker repository and cannot be reversed by onResume().
 * Keep that repository alive until AndroidView.onRelease owns final destruction.
 */
internal class ComposeOwnedMapView(context: Context) : MapView(context) {
    var isReleased: Boolean = false
        private set
    private var resumed = false
    private var owner: LifecycleOwner? = null
    private val observer = LifecycleEventObserver { _, _ -> syncLifecycle() }

    init {
        setDestroyMode(false)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (isReleased) return
        owner = findViewTreeLifecycleOwner()
        owner?.lifecycle?.addObserver(observer)
        syncLifecycle()
    }

    override fun onDetachedFromWindow() {
        owner?.lifecycle?.removeObserver(observer)
        owner = null
        pauseIfNeeded()
        // Destroy mode is false; a temporary window detach is not disposal.
        super.onDetachedFromWindow()
    }

    private fun syncLifecycle() {
        val shouldResume = !isReleased && isAttachedToWindow &&
            (owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) != false)
        if (shouldResume && !resumed) {
            onResume()
            resumed = true
        } else if (!shouldResume) {
            pauseIfNeeded()
        }
    }

    private fun pauseIfNeeded() {
        if (resumed) {
            resumed = false
            onPause()
        }
    }

    /** Called exactly at permanent AndroidView release, never on recomposition. */
    fun release() {
        if (isReleased) return
        isReleased = true
        owner?.lifecycle?.removeObserver(observer)
        owner = null
        pauseIfNeeded()
        setOnTouchListener(null)
        onDetach()
    }
}
