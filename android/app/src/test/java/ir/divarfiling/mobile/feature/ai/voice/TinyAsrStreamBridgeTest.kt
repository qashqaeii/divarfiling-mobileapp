package ir.divarfiling.mobile.feature.ai.voice

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TinyAsrStreamBridgeTest {
    @Test fun finishPreservesAllQueuedPcmAndRejectsLateAudio() {
        val bridge = TinyAsrStreamBridge {}
        bridge.offer(shortArrayOf(1, 2))
        bridge.offer(shortArrayOf(3))
        bridge.finish()
        bridge.offer(shortArrayOf(99))
        assertArrayEquals(shortArrayOf(1, 2), bridge.nextChunk())
        assertArrayEquals(shortArrayOf(3), bridge.nextChunk())
        assertArrayEquals(ShortArray(0), bridge.nextChunk())
        assertFalse(bridge.isCancelled())
    }

    @Test fun cancellationDiscardsQueuedAudioAndLatePartials() {
        val partials = mutableListOf<String>()
        val bridge = TinyAsrStreamBridge { partials.add(it) }
        bridge.publish("سلام")
        bridge.offer(shortArrayOf(1, 2))
        bridge.cancel()
        bridge.publish("متن قدیمی")
        assertTrue(bridge.isCancelled())
        assertTrue(bridge.initialized.isCancelled)
        assertArrayEquals(ShortArray(0), bridge.nextChunk())
        assertEquals(listOf("سلام"), partials)
    }

    @Test fun modelReadySignalCompletesBeforeMicCapture() {
        val bridge = TinyAsrStreamBridge {}
        assertFalse(bridge.initialized.isCompleted)
        bridge.ready()
        assertTrue(bridge.initialized.isCompleted)
    }
}
