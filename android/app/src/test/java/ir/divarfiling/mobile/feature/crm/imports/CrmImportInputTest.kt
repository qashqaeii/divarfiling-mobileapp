package ir.divarfiling.mobile.feature.crm.imports

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream

class CrmImportInputTest {
    @Test fun onlySupportedExtensionsAreAccepted() {
        assertTrue(supportedImportFilename("list.CSV"))
        assertTrue(supportedImportFilename("list.xlsx"))
        assertFalse(supportedImportFilename("list.xls"))
        assertFalse(supportedImportFilename("list.csv.exe"))
    }

    @Test fun boundedReadRejectsEmptyAndOversizedFiles() {
        assertArrayEquals(byteArrayOf(1, 2, 3), readBoundedImport(ByteArrayInputStream(byteArrayOf(1, 2, 3)), 3))
        assertThrows(IllegalArgumentException::class.java) { readBoundedImport(ByteArrayInputStream(ByteArray(4)), 3) }
        assertThrows(IllegalArgumentException::class.java) { readBoundedImport(ByteArrayInputStream(ByteArray(0)), 3) }
    }
}
