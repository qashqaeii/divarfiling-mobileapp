package ir.divarfiling.mobile.core.diagnostics

import android.os.Build
import android.util.Log
import ir.divarfiling.mobile.BuildConfig

/** A bounded diagnostic summary: no exception message, field text, identifiers,
 * request payload, file paths or thread names. No network or persistent storage. */
internal fun safeCrashFrames(error: Throwable): String = buildString {
    val safeName = Regex("[A-Za-z0-9_$.<>]+")
    fun name(value: String) = value.takeIf { it.length <= 160 && safeName.matches(it) } ?: "redacted"
    var cause: Throwable? = error
    repeat(3) {
        val current = cause ?: return@buildString
        append(name(current.javaClass.name)).append('\n')
        current.stackTrace.take(12).forEach { frame ->
            append(name(frame.className)).append('.').append(name(frame.methodName))
                .append(':').append(frame.lineNumber).append('\n')
        }
        cause = current.cause?.takeUnless { it === current }
    }
}.take(3500)

internal object InputCrashDiagnostics {
    private const val TAG = "DfInputCrash"

    private fun deviceLabel(value: String): String =
        value.take(80).replace(Regex("[^A-Za-z0-9_. /-]"), "_")

    fun install() {
        val previous = Thread.getDefaultUncaughtExceptionHandler() ?: return
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                Log.e(
                    TAG,
                    "version=${BuildConfig.VERSION_NAME} code=${BuildConfig.VERSION_CODE} sdk=${Build.VERSION.SDK_INT}" +
                        " device=${deviceLabel(Build.MANUFACTURER)}/${deviceLabel(Build.MODEL)}\n${safeCrashFrames(error)}",
                )
            } catch (_: Throwable) {
                // Diagnostics must never obstruct the platform's fatal-crash handler.
            } finally {
                previous.uncaughtException(thread, error)
            }
        }
    }
}

