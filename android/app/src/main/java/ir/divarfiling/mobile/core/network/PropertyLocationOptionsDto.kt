package ir.divarfiling.mobile.core.network

import kotlinx.serialization.Serializable

@Serializable
data class PropertyLocationOptionsDto(
    val cities: List<String> = emptyList(),
    val neighborhoods: List<String> = emptyList(),
    val streets: List<String> = emptyList(),
    val locations: List<PropertyLocationRow>? = null,
)

@Serializable
data class PropertyLocationRow(val city: String = "", val neighborhood: String = "", val street: String = "")

internal fun propertyLocationKey(value: String): String = value
    .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')
    .filterNot { it.isWhitespace() || it == '\u200c' }.lowercase()

internal fun PropertyLocationOptionsDto.neighborhoodsFor(city: String): List<String> =
    if (city.isBlank()) neighborhoods else locations.orEmpty()
        .filter { propertyLocationKey(it.city) == propertyLocationKey(city) }
        .map { it.neighborhood }.filter { it.isNotBlank() }.distinctBy(::propertyLocationKey)

internal fun PropertyLocationOptionsDto.streetsFor(city: String, neighborhood: String): List<String> =
    if (city.isBlank() && neighborhood.isBlank()) streets else locations.orEmpty()
        .filter { (city.isBlank() || propertyLocationKey(it.city) == propertyLocationKey(city)) &&
            (neighborhood.isBlank() || propertyLocationKey(it.neighborhood) == propertyLocationKey(neighborhood)) }
        .map { it.street }.filter { it.isNotBlank() }.distinctBy(::propertyLocationKey)
