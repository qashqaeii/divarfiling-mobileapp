package ir.divarfiling.mobile.feature.filing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.MobileApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListingImageHealthViewModel @Inject constructor(private val api: MobileApi) : ViewModel() {
    private val reported = LinkedHashSet<String>()

    fun report(token: String) {
        if (!token.matches(Regex("[A-Za-z0-9_-]{1,100}")) || !reported.add(token)) return
        if (reported.size > 512) reported.remove(reported.first())
        viewModelScope.launch {
            try {
                api.reportListingImageFailure(token, mapOf("signal" to "image_load_failed"))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Best effort only; never interrupt browsing or retry automatically.
            }
        }
    }
}
