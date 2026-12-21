package ir.divarfiling.mobile.feature.crm.imports

import ir.divarfiling.mobile.core.network.CrmImportColumnDto
import ir.divarfiling.mobile.core.network.CrmImportTemplateData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import java.security.MessageDigest
import java.util.Base64

class CrmTemplateContractTest {
    private val headers = listOf("نام", "تلفن", "نوع ملک", "بودجه تا (تومان)", "محله‌های مورد نظر") +
        (1..48).map { "ستون $it" }
    private val bytes = byteArrayOf(0x50, 0x4b, 0x03, 0x04, 0x01)
    private val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
    private val template = CrmImportTemplateData(
        kind = "contacts",
        schemaVersion = 2,
        columnCount = 53,
        columns = headers.map { CrmImportColumnDto(header = it) },
        csvContent = "\uFEFF" + headers.joinToString(",") + "\r\n",
        xlsxFilename = CONTACT_XLSX_FILENAME,
        xlsxContentBase64 = Base64.getEncoder().encodeToString(bytes),
        xlsxSha256 = digest,
    )

    @Test fun savesOnlyVerifiedPayload() {
        assertArrayEquals(bytes, contactTemplateBytes(template, excel = true))
        assertEquals(template.csvContent, contactTemplateBytes(template, excel = false).toString(Charsets.UTF_8))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsLegacyTemplate() {
        contactTemplateBytes(template.copy(schemaVersion = null, columnCount = 13), excel = false)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMismatchedHeaders() {
        contactTemplateBytes(template.copy(csvContent = "نام,تلفن"), excel = false)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCorruptWorkbook() {
        contactTemplateBytes(template.copy(xlsxSha256 = "bad"), excel = true)
    }
}
