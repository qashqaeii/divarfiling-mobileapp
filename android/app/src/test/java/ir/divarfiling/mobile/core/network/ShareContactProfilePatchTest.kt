package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test

class ShareContactProfilePatchTest {
    @Test fun onlyChangedContactFieldsAreSent() {
        val existing = ShareContactProfile(agencyCity = "تهران", consultantPhotoUrl = "https://example.com/image.jpg")
        assertEquals(setOf("agency_city"), existing.copy(agencyCity = "رامسر").changesFrom(existing).keys)
        assertTrue(existing.changesFrom(existing).isEmpty())
    }

    @Test fun clearingLocationSendsBothExplicitNulls() {
        val existing = ShareContactProfile(officeLocation = ShareOfficeLocation(35.0, 51.0))
        val location = existing.copy(officeLocation = ShareOfficeLocation()).changesFrom(existing)["office_location"]!!.jsonObject
        assertEquals(JsonNull, location["latitude"])
        assertEquals(JsonNull, location["longitude"])
    }
}
