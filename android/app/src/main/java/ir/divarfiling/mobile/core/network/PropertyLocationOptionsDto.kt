package ir.divarfiling.mobile.core.network

import kotlinx.serialization.Serializable

@Serializable
data class PropertyLocationOptionsDto(
    val cities: List<String> = emptyList(),
    val neighborhoods: List<String> = emptyList(),
    val streets: List<String> = emptyList(),
)
