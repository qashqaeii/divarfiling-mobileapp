package ir.divarfiling.mobile.feature.filing.map

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.osmdroid.views.overlay.Marker

@RunWith(AndroidJUnit4::class)
class ComposeOwnedMapViewTest {
    @Test
    fun temporaryDetachKeepsMarkerRepositoryAliveUntilRelease() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            val map = ComposeOwnedMapView(instrumentation.targetContext)
            try {
                val repository = map.repository
                map.overlays.add(Marker(map))

                // Invoke the actual window-detach callback. Compose can do this
                // while retaining the AndroidView for a subsequent update.
                ComposeOwnedMapView::class.java.getDeclaredMethod("onDetachedFromWindow")
                    .apply { isAccessible = true }
                    .invoke(map)

                assertFalse(map.isReleased)
                assertSame(repository, map.repository)
                map.overlays.add(Marker(map)) // previously crashed inside MarkerInfoWindow
            } finally {
                map.release()
                map.release() // final destruction is idempotent
            }
            assertTrue(map.isReleased)
        }
    }
}
