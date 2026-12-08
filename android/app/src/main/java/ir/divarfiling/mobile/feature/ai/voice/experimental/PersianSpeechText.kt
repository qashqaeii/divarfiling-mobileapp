package ir.divarfiling.mobile.feature.ai.voice.experimental

/** Speech-only transformations; never mutate the transcript or CRM payload.
 * Use phrase-level rules to avoid ambiguous homographs outside known contexts.
 * Explicit user diacritics and custom overrides take precedence.
 */
internal object PersianSpeechText {
    private val defaults = linkedMapOf(
        "با موفقیت ثبت شد" to "با مُوَفَّقیّت ثَبت شُد",
        "با موفقیت" to "با مُوَفَّقیّت",
        "ثبت شد" to "ثَبت شُد",
        "ذخیره شد" to "ذَخیره شُد",
        "قیمت ملک" to "قیمتِ مِلک",
        "متراژ ملک" to "مِتراژِ مِلک",
        "مشخصات ملک" to "مُشَخَّصاتِ مِلک",
        "مالک ملک" to "مالِکِ مِلک",
        "بازدید ملک" to "بازدیدِ مِلک",
        "فروش ملک" to "فروشِ مِلک",
        "اجاره ملک" to "اجارهٔ مِلک",
        "بودجه مشتری" to "بودجهٔ مُشتَری",
        "نیاز مشتری" to "نیازِ مُشتَری",
        "تماس با مشتری" to "تَماس با مُشتَری",
        "یادآوری تماس" to "یادآوریِ تَماس",
        "رهن کامل" to "رَهنِ کامِل",
        "قیمت پیشنهادی" to "قیمتِ پیشنهادی",
        "سند تک برگ" to "سَنَدِ تَک بَرگ",
        "فایلینگ دیوار" to "فایلینگِ دیوار"
    )
    private val marks = Regex("[\\u064B-\\u065F\\u0670]")
    private val letters = Regex("[\\p{L}\\p{N}\\p{M}]")
    fun parseDictionary(raw: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        raw.lineSequence().take(100).forEach { line ->
            val key = line.substringBefore('=', "").trim()
            val value = line.substringAfter('=', "").trim()
            if (key.isNotEmpty() && value.isNotEmpty() && key.length <= 100 && value.length <= 160)
                result[key] = value
        }
        return result
    }

    fun prepare(text: String, enabled: Boolean, custom: Map<String, String>): String {
        val rules = linkedMapOf<String, String>()
        if (enabled) rules.putAll(defaults)
        rules.putAll(custom)
        if (rules.isEmpty()) return text
        // Single pass: inserted pronunciations are never processed again.
        val keys = rules.keys.filter { it.isNotBlank() }.sortedByDescending { it.length }
        if (keys.isEmpty()) return text
        val pattern = Regex(keys.joinToString("|") { Regex.escape(it) })
        return pattern.replace(text) { match ->
            val start = match.range.first
            val end = match.range.last + 1
            val before = text.getOrNull(start - 1)?.toString().orEmpty()
            val after = text.getOrNull(end)?.toString().orEmpty()
            if (letters.containsMatchIn(before) || letters.containsMatchIn(after) ||
                marks.containsMatchIn(match.value)) match.value
            else rules[match.value] ?: match.value
        }
    }
}
