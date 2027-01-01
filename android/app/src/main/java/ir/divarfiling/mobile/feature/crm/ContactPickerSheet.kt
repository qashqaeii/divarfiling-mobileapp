package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfContactListSkeleton
import ir.divarfiling.mobile.core.design.components.DfContactRow
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPremiumCard
import ir.divarfiling.mobile.core.design.components.DfSearchField
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

data class ContactPickerUiState(
    val contacts: List<ContactDto> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ContactPickerViewModel @Inject constructor(
    private val crmRepository: CrmRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactPickerUiState())
    val uiState: StateFlow<ContactPickerUiState> = _uiState.asStateFlow()

    private var requestJob: Job? = null
    private var debounceJob: Job? = null

    init { load() }

    fun load(query: String = _uiState.value.query, append: Boolean = false) {
        if (append && (_uiState.value.isLoading || _uiState.value.loadingMore || !_uiState.value.hasMore)) return
        requestJob?.cancel()
        val page = if (append) _uiState.value.page + 1 else 1
        requestJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = !append, loadingMore = append, error = null) }
            try {
                val result = withTimeout(15_000L) {
                    crmRepository.getContacts(query = query, page = page, pageSize = 50)
                }
                _uiState.update { current ->
                    if (current.query != query) current
                    else when (result) {
                        is ApiResult.Success -> current.copy(
                            contacts = (if (append) current.contacts + result.data.items else result.data.items).distinctBy { it.id }, page = page, hasMore = result.data.hasMore, isLoading = false, loadingMore = false, error = null)
                        is ApiResult.Error -> current.copy(
                            isLoading = false, loadingMore = false, error = result.message)
                    }
                }
            } catch (_: TimeoutCancellationException) {
                _uiState.update { current ->
                    if (current.query != query) current
                    else current.copy(isLoading = false, loadingMore = false,
                        error = "دریافت مخاطبین بیش از حد طول کشید. دوباره تلاش کنید.")
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { current ->
                    if (current.query != query) current
                    else current.copy(isLoading = false, loadingMore = false,
                        error = "دریافت مخاطبین انجام نشد. اتصال اینترنت را بررسی کنید.")
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        if (_uiState.value.query == query) return
        debounceJob?.cancel()
        requestJob?.cancel()
        _uiState.update { it.copy(query = query, contacts = emptyList(), page = 1, hasMore = false, loadingMore = false, isLoading = true, error = null) }
        debounceJob = viewModelScope.launch {
            delay(300)
            load(query)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactPickerSheet(
    onDismiss: () -> Unit,
    onContactSelected: (ContactDto) -> Unit,
    viewModel: ContactPickerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "انتخاب مخاطب",
            subtitle = "مخاطب CRM را برای ادامه عملیات انتخاب کنید",
            sectionLabel = "فایلینگ",
            icon = DfIcons.Users,
            onClose = onDismiss,
            scrollable = false,
            bodyHeightFraction = 0.86f,
            compactContent = true,
        ) {
            DfSearchField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "جستجوی نام یا تلفن…",
            )
            when {
                state.isLoading && state.contacts.isEmpty() -> DfContactListSkeleton(count = 3)
                state.error != null && state.contacts.isEmpty() -> DfEmptyState(
                    title = "دریافت مخاطبین ناموفق بود",
                    subtitle = state.error ?: "اتصال را بررسی کنید.",
                    variant = DfEmptyVariant.Error,
                    actionLabel = "تلاش مجدد",
                    onAction = { viewModel.load() },
                )
                state.contacts.isEmpty() -> DfEmptyState(
                    title = if (state.query.isBlank()) "هنوز مخاطبی ثبت نشده" else "مخاطبی پیدا نشد",
                    subtitle = if (state.query.isBlank())
                        "ابتدا یک مخاطب در CRM ثبت کنید" else "عبارت دیگری جستجو کنید.",
                    variant = if (state.query.isBlank()) DfEmptyVariant.Empty else DfEmptyVariant.NoResults,
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = AppSpacing.xl),
                    ) {
                        items(state.contacts, key = { it.id }) { contact ->
                            DfContactRow(
                                name = contact.fullName,
                                phone = contact.phone,
                                status = contact.status,
                                customerType = contact.customerType,
                                photoUrl = contact.photoUrl,
                                avatarKey = contact.avatarKey,
                                onClick = { onContactSelected(contact) },
                            )
                        }
                        if (state.hasMore) item {
                            androidx.compose.material3.TextButton(onClick = { viewModel.load(append = true) }, enabled = !state.loadingMore, modifier = Modifier.fillMaxWidth()) {
                                Text(if (state.loadingMore) "در حال دریافت…" else if (state.error != null) "تلاش مجدد" else "نمایش مخاطبین بیشتر")
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ListingPickerUiState(
    val listings: List<ListingDto> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ListingPickerViewModel @Inject constructor(
    private val filingRepository: ir.divarfiling.mobile.data.repository.FilingRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ListingPickerUiState())
    val uiState: StateFlow<ListingPickerUiState> = _uiState.asStateFlow()

    private var requestJob: Job? = null
    private var debounceJob: Job? = null

    init { load() }

    fun load(query: String = _uiState.value.query, append: Boolean = false) {
        if (append && (_uiState.value.loadingMore || _uiState.value.isLoading || !_uiState.value.hasMore)) return
        requestJob?.cancel()
        val page = if (append) _uiState.value.page + 1 else 1
        requestJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = !append, loadingMore = append, error = null) }
            val result = try {
                withTimeout(15_000L) { filingRepository.searchListings(query = query, page = page, pageSize = 40) }
            } catch (_: TimeoutCancellationException) {
                ApiResult.Error("دریافت آگهی‌ها بیش از حد طول کشید.")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ApiResult.Error("دریافت آگهی‌ها ناموفق بود.")
            }
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            when (result) {
                is ApiResult.Success -> _uiState.update {
                    if (it.query != query) it
                    else it.copy(listings = (if (append) it.listings + result.data.items else result.data.items).distinctBy { row -> row.token }, page = page, hasMore = result.data.hasMore, isLoading = false, loadingMore = false)
                }
                is ApiResult.Error -> _uiState.update {
                    if (it.query != query) it
                    else it.copy(listings = if (append) it.listings else emptyList(), isLoading = false, loadingMore = false, error = result.message)
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        if (_uiState.value.query == query) return
        debounceJob?.cancel()
        requestJob?.cancel()
        _uiState.update { it.copy(query = query, listings = emptyList(), page = 1, hasMore = false, loadingMore = false, isLoading = true, error = null) }
        debounceJob = viewModelScope.launch {
            delay(300)
            load(query)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingPickerSheet(
    onDismiss: () -> Unit,
    onListingSelected: (ListingDto) -> Unit,
    viewModel: ListingPickerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "انتخاب آگهی",
            subtitle = "از فایلینگ خود یک آگهی انتخاب کنید",
            icon = DfIcons.Home,
            onClose = onDismiss,
            scrollable = false,
            bodyHeightFraction = 0.86f,
            compactContent = true,
            sectionLabel = "فایلینگ",
        ) {
            DfSearchField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "جستجوی عنوان یا محله…",
            )
            when {
                state.isLoading -> DfCardListSkeleton(count = 5)
                state.error != null && state.listings.isEmpty() -> DfEmptyState(
                    title = "دریافت آگهی‌ها ناموفق بود",
                    subtitle = state.error ?: "اتصال را بررسی کنید.",
                    variant = DfEmptyVariant.Error,
                    actionLabel = "تلاش مجدد",
                    onAction = { viewModel.load() },
                )
                state.listings.isEmpty() -> DfEmptyState(
                    title = if (state.query.isBlank()) "هنوز آگهی‌ای ندارید" else "آگهی پیدا نشد",
                    subtitle = if (state.query.isBlank()) "از فایلینگ آگهی استخراج کنید"
                        else "عنوان یا محله دیگری جستجو کنید.",
                    variant = if (state.query.isBlank()) DfEmptyVariant.Empty else DfEmptyVariant.NoResults,
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = AppSpacing.xl),
                    ) {
                        items(state.listings, key = { it.token }) { listing ->
                            DfPremiumCard(onClick = { onListingSelected(listing) }) {
                                Text(
                                    listing.title.orEmpty().ifBlank { "آگهی بدون عنوان" },
                                    style = AppTypography.cardTitle,
                                )
                                Text(
                                    listOfNotNull(listing.city, listing.district).filter { it.isNotBlank() }.distinct().joinToString(" · "),
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                                val price = ir.divarfiling.mobile.core.filing.ListingPriceUtils.primaryPriceLine(listing)
                                val details = listOfNotNull(
                                    ir.divarfiling.mobile.core.filing.ListingPriceUtils.transactionLabel(listing).takeUnless { it == "نامشخص" },
                                    listing.area?.takeIf { it > 0 }?.let { "$it متر" },
                                    price?.let { "${it.label}: ${it.value}" },
                                )
                                if (details.isNotEmpty()) Text(details.joinToString(" · "), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            }
                        }
                        if (state.hasMore) item {
                            androidx.compose.material3.TextButton(onClick = { viewModel.load(append = true) }, enabled = !state.loadingMore, modifier = Modifier.fillMaxWidth()) {
                                Text(if (state.loadingMore) "در حال دریافت…" else if (state.error != null) "تلاش مجدد" else "نمایش آگهی‌های بیشتر")
                            }
                        }
                    }
                }
            }
        }
    }
}
