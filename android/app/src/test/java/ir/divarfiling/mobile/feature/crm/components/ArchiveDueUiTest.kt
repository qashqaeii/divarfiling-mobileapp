package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.ui.graphics.Color
import ir.divarfiling.mobile.core.network.ArchiveDueStatusDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveDueUiTest {

    @Test
    fun archiveDueFilter_fromApiValue_mapsKnownTiers() {
        assertEquals(ArchiveDueFilter.PAST, ArchiveDueFilter.fromApiValue("past"))
        assertEquals(ArchiveDueFilter.TODAY, ArchiveDueFilter.fromApiValue("today"))
        assertEquals(ArchiveDueFilter.NONE, ArchiveDueFilter.fromApiValue("none"))
        assertEquals(ArchiveDueFilter.ALL, ArchiveDueFilter.fromApiValue(null))
    }

    @Test
    fun archiveDueColorFromStatus_usesServerHex() {
        val status = ArchiveDueStatusDto(color = "#dc2626", tier = 1, tone = "past")
        assertEquals(Color(0xFFDC2626), archiveDueColorFromStatus(status))
    }
}