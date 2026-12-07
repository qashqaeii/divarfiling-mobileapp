package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PropertyLocationCatalogTest {
    @Test fun decimalMapMoneyIsAccepted() {
        assertEquals(570000000L, Json.decodeFromString(MapMoneyLongSerializer, "570000000.0"))
        assertEquals(570000000L, Json.decodeFromString(MapMoneyLongSerializer, "570000000"))
        assertNull(Json.decodeFromString(MapMoneyLongSerializer, "null"))
        assertNull(Json.decodeFromString(MapMoneyLongSerializer, "999999999999999999999"))
    }
    @Test fun streetsFollowCityAndNeighborhood() {
        val catalog = PropertyLocationOptionsDto(
            streets = listOf("الف", "ب", "ج"),
            neighborhoods = listOf("پونک", "ونک"),
            locations = listOf(PropertyLocationRow("تهران", "پونک", "الف"), PropertyLocationRow("تهران", "ونک", "ب"), PropertyLocationRow("کرج", "پونک", "ج"))
        )
        assertEquals(listOf("الف", "ب", "ج"), catalog.streetsFor("", ""))
        assertEquals(listOf("الف", "ب"), catalog.streetsFor("تهران", ""))
        assertEquals(listOf("الف"), catalog.streetsFor("تهران", "پونك"))
        assertEquals(listOf("الف", "ج"), catalog.streetsFor("", "پونک"))
        assertEquals(listOf("پونک", "ونک"), catalog.neighborhoodsFor("تهران"))
    }
}
