package ir.divarfiling.mobile.core.diagnostics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputCrashDiagnosticsTest {
    @Test fun summaryOmitsExceptionMessagesAndFilePaths() {
        val error = IllegalStateException("09123456789 private price", IllegalArgumentException("private note"))
        error.stackTrace = arrayOf(StackTraceElement("ir.divarfiling.mobile.Example", "edit", "/private/user.kt", 42))
        val summary = safeCrashFrames(error)
        assertTrue(summary.contains("IllegalStateException"))
        assertTrue(summary.contains("Example.edit:42"))
        assertTrue(summary.contains("IllegalArgumentException"))
        assertFalse(summary.contains("09123456789"))
        assertFalse(summary.contains("private"))
        assertTrue(summary.length <= 3500)
    }
}
