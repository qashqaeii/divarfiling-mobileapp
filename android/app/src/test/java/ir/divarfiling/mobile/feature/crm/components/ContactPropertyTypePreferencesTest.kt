package ir.divarfiling.mobile.feature.crm.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactPropertyTypePreferencesTest {
    @Test
    fun selectingTwoTypesKeepsBothAndClearsLegacySingleValue() {
        val one = ContactEditPrefsState().withPropertyTypes(listOf("آپارتمان"))
        assertEquals(listOf("آپارتمان"), one.propertyTypes)
        assertEquals("آپارتمان", one.propertyType)

        val two = one.withPropertyTypes(one.propertyTypes + "ویلا")
        assertEquals(listOf("آپارتمان", "ویلا"), two.propertyTypes)
        assertEquals("", two.propertyType)
    }

    @Test
    fun deselectionAndNormalizationDoNotDiscardOtherChoices() {
        val three = ContactEditPrefsState().withPropertyTypes(
            listOf("آپارتمان", "ویلا", "زمین", "ویلا")
        )
        assertEquals(listOf("آپارتمان", "ویلا", "زمین"), three.propertyTypes)
        val remaining = three.withPropertyTypes(three.propertyTypes - "ویلا")
        assertEquals(listOf("آپارتمان", "زمین"), remaining.propertyTypes)
        assertEquals("", remaining.propertyType)
        assertTrue(remaining.withPropertyTypes(emptyList()).propertyTypes.isEmpty())
    }

    @Test
    fun multiValueApiPayloadWinsOverLegacySingleValue() {
        assertEquals(
            listOf("آپارتمان", "ویلا"),
            resolveContactPropertyTypes(listOf("آپارتمان", "ویلا"), "آپارتمان")
        )
        assertEquals(
            listOf("ویلا"),
            resolveContactPropertyTypes(null, "ویلا")
        )
    }
}
