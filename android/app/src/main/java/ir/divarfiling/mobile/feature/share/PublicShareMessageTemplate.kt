package ir.divarfiling.mobile.feature.share

/** Same public-share template contract as Django. */
internal object PublicShareMessageTemplate {
    const val TITLE = "{title}"
    const val URL = "{url}"
    const val DEFAULT = "سلام،\nجزئیات «{title}» را در این لینک ببینید:\n{url}\nبا تشکر مشاور شما"

    private val variablePattern = Regex("\\{(?:title|TITLE|url|URL)\\}")

    fun render(template: String, title: String, url: String): String =
        variablePattern.replace(template.trim().ifBlank { DEFAULT }) { match ->
            if (match.value.equals(TITLE, ignoreCase = true)) title.trim().ifBlank { "ملک" }
            else url.trim()
        }

    fun appendVariable(draft: String, variable: String): String {
        require(variable == TITLE || variable == URL)
        val separator = if (draft.isEmpty() || draft.last().isWhitespace()) "" else " "
        return draft + separator + variable
    }

    /** Null leaves the account default unchanged; an explicit empty edit resets it. */
    fun changedDefault(draft: String, saved: String?): String? =
        draft.trim().takeIf { it != saved.orEmpty().trim() }
}
