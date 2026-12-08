package ir.divarfiling.mobile.feature.ai.voice.experimental

/** Command dictation is continuous; recognition pauses are not sentence boundaries.
 * Preserve decimal numbers, URLs and internal punctuation inside tokens.
 */
internal fun cleanVoiceTranscript(text: String): String = text
    .replace(Regex("""(?<!\d)[.]+(?=\s|$)|[.]+(?=\s|$)"""), "")
    .replace(Regex("""[؟?!،؛…]+(?=\s|$)"""), "")
    .replace(Regex("""\s+"""), " ")
    .trim()
