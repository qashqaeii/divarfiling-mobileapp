package ir.divarfiling.mobile.core.design.components

import org.junit.Assert.assertEquals
import org.junit.Test

class GalleryPlaybackTest {
    @Test fun advancesEveryTwoSeconds() {
        assertEquals(2_000L, GalleryPlayback.INTERVAL_MILLIS)
        assertEquals(1, GalleryPlayback.adjacent(0, 1, 3))
    }

    @Test fun wrapsInEitherDirection() {
        assertEquals(0, GalleryPlayback.adjacent(2, 1, 3))
        assertEquals(2, GalleryPlayback.adjacent(0, -1, 3))
    }

    @Test fun noNavigationForOneOrZeroImages() {
        assertEquals(0, GalleryPlayback.adjacent(0, -1, 1))
        assertEquals(0, GalleryPlayback.adjacent(0, 1, 0))
    }

    @Test fun clampsStaleIndexAfterImageListShrinks() {
        assertEquals(0, GalleryPlayback.adjacent(10, 1, 2))
    }
}
