package ir.divarfiling.mobile.feature.contentstudio.canvas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PcsPosterViewportTransformTest {

    @Test
    fun screenToSceneUsesFitCenterAndZoom() {
        val vp = PcsPosterViewportTransform.computeViewport(
            containerWidth = 400,
            containerHeight = 800,
            sceneWidth = 1080,
            sceneHeight = 1920,
            userScale = 2f,
            panX = 0f,
            panY = 0f,
        )
        assertNotNull(vp)
        val center = PcsPosterViewportTransform.screenToScene(200f, 400f, vp!!, 1080, 1920)
        assertNotNull(center)
        assertEquals(540f, center!!.first, 1f)
        assertEquals(960f, center.second, 1f)
    }

    @Test
    fun screenDeltaScalesByFitScale() {
        val vp = PcsPosterViewportTransform.computeViewport(400, 400, 1080, 1080, 1f, 0f, 0f)!!
        val (dx, dy) = PcsPosterViewportTransform.screenDeltaToScene(10f, 0f, vp)
        assertEquals(10f / vp.fitScale, dx, 0.01f)
        assertEquals(0f, dy, 0.01f)
    }
    @Test
    fun panIsCenteredAtOriginalScale() {
        val (x, y) = PcsPosterViewportTransform.clampPan(
            400, 800, 1080, 1920, 1f, 300f, -300f,
        )
        assertEquals(0f, x, 0.001f)
        assertEquals(0f, y, 0.001f)
    }

    @Test
    fun zoomedPosterPanCannotLeaveVisibleViewport() {
        val (x, y) = PcsPosterViewportTransform.clampPan(
            400, 800, 1080, 1920, 2f, 999f, -999f,
        )
        assertEquals(200f, x, 0.01f)
        assertEquals(-311.1111f, y, 0.1f)
    }

    @Test
    fun fittedAxisStaysCenteredEvenWhenOtherAxisCanPan() {
        val (x, y) = PcsPosterViewportTransform.clampPan(
            800, 400, 1000, 2000, 2f, 100f, 400f,
        )
        assertEquals(0f, x, 0.001f)
        assertEquals(200f, y, 0.01f)
    }

    @Test
    fun invalidCanvasDimensionsResetPan() {
        val (x, y) = PcsPosterViewportTransform.clampPan(
            0, 800, 1080, 1920, 2f, 50f, 60f,
        )
        assertEquals(0f, x, 0.001f)
        assertEquals(0f, y, 0.001f)
    }

}
