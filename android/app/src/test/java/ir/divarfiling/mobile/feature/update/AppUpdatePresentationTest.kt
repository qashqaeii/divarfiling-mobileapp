package ir.divarfiling.mobile.feature.update

import ir.divarfiling.mobile.data.repository.ApkDownloadProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdatePresentationTest {
    @Test
    fun downloadProgressHandlesUnknownSizeAndBounds() {
        assertEquals(0f, ApkDownloadProgress(25L, -1L).fraction, 0.001f)
        assertEquals(0.5f, ApkDownloadProgress(50L, 100L).fraction, 0.001f)
        assertEquals(1f, ApkDownloadProgress(120L, 100L).fraction, 0.001f)
        assertEquals(0f, ApkDownloadProgress(-10L, 100L).fraction, 0.001f)
    }

    @Test
    fun everyUpdatePhaseHasUserFacingCopy() {
        AppUpdatePhase.entries.forEach { phase ->
            val state = AppUpdateUiState(phase = phase)
            assertTrue(updateTitle(state).isNotBlank())
            assertTrue(updateSubtitle(state).isNotBlank())
        }
    }

    @Test
    fun installationIsDistinctFromDownloadAndError() {
        assertEquals("آماده نصب", updateTitle(AppUpdateUiState(phase = AppUpdatePhase.ReadyToInstall)))
        assertEquals("در حال دریافت نسخه جدید", updateTitle(AppUpdateUiState(phase = AppUpdatePhase.Downloading)))
        assertEquals("به‌روزرسانی انجام نشد", updateTitle(AppUpdateUiState(phase = AppUpdatePhase.Error)))
        assertEquals("به‌روزرسانی ضروری", updateTitle(AppUpdateUiState(phase = AppUpdatePhase.Available, forceUpdate = true)))
    }
}
