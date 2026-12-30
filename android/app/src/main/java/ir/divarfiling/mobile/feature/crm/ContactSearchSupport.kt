package ir.divarfiling.mobile.feature.crm

import ir.divarfiling.mobile.core.network.ContactDto

/** Normalize only the submitted query, never the active IME editor. */
internal fun contactApiQuery(raw: String): String = raw.trim().map { ch ->
    when (ch) {
        in '۰'..'۹' -> '0' + (ch - '۰')
        in '٠'..'٩' -> '0' + (ch - '٠')
        else -> ch
    }
}.joinToString("")

/** Stable ordering with updated values when offset-based pages overlap. */
internal fun mergeContactPages(
    existing: List<ContactDto>,
    incoming: List<ContactDto>,
): List<ContactDto> = (existing + incoming).associateBy { it.id }.values.toList()

internal fun ContactsUiState.canLoadMoreContacts(): Boolean =
    hasMore && !isLoading && !isLoadingMore && !isRefreshing && error == null

/** A list request belongs to exactly one generation and filter combination. */
internal class ContactRequestGate {
    private var generation = 0L

    data class Request(
        val generation: Long,
        val query: String,
        val page: Int,
        val status: String?,
        val customerType: String?,
        val archiveScope: ContactArchiveScope,
        val archiveDue: String?,
    )

    fun begin(state: ContactsUiState, reset: Boolean): Request =
        stamp(state, ++generation, if (reset) 1 else state.page + 1)

    fun accepts(request: Request, state: ContactsUiState): Boolean =
        request == stamp(state, generation, request.page)

    private fun stamp(state: ContactsUiState, generation: Long, page: Int) = Request(
        generation, contactApiQuery(state.query), page, state.statusFilter,
        state.customerTypeFilter, state.archiveScope, state.archiveDueFilter.apiValue,
    )
}
