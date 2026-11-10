package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PropertyDto must keep a numeric frontage width for edit-form arithmetic and
 * detail formatting. Django agency-space previews may contain a decimal value
 * represented as either a JSON number or a JSON string.
 */
class PropertyFrontageWidthSerializationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun crmPropertyWidthRemainsNumericForEditingAndFormatting() {
        val property = json.decodeFromString<PropertyDto>(
            """{"id":42,"title":"ملک تست","frontage_width":12.5}"""
        )
        val width: Double = requireNotNull(property.frontageWidth)
        assertEquals(12.5, width, 0.0)
        assertEquals(0.5, width % 1.0, 0.0)
        assertEquals(12, width.toInt())
    }

    @Test
    fun agencySpaceWidthSupportsDecimalFromDjangoAsStringOrNumber() {
        val quoted = json.decodeFromString<AgencySpacePropertyPreviewDto>(
            """{"id":22,"frontage_width":"12.5"}"""
        )
        val numeric = json.decodeFromString<AgencySpacePropertyPreviewDto>(
            """{"id":22,"frontage_width":12.5}"""
        )
        assertEquals("12.5", quoted.frontageWidth?.toString()?.trim('"'))
        assertEquals("12.5", numeric.frontageWidth?.toString()?.trim('"'))
    }
}
