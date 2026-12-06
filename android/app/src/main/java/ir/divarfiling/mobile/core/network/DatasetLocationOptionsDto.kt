package ir.divarfiling.mobile.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class DatasetLocationOptionsDto(
    val neighborhoods: List<String> = emptyList(),
    val streets: List<String> = emptyList(),
    @SerialName("street_counts") val streetCounts: Map<String, Int> = emptyMap(),
)
