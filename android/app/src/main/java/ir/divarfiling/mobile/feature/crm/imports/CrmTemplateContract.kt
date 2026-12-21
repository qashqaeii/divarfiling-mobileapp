package ir.divarfiling.mobile.feature.crm.imports

import ir.divarfiling.mobile.core.network.CrmImportTemplateData
import java.security.MessageDigest
import java.util.Base64

internal const val CONTACT_TEMPLATE_VERSION = 2
internal const val CONTACT_TEMPLATE_COLUMNS = 53
internal const val CONTACT_XLSX_FILENAME = "mizkar-contacts-template-v2.xlsx"
internal const val CONTACT_CSV_FILENAME = "mizkar-contacts-template-v2.csv"
private const val MAX_TEMPLATE_BYTES = 2 * 1024 * 1024
private const val OLD_TEMPLATE_ERROR = "قالب قدیمی مخاطبین از سرور دریافت شد. ابتدا سرور فایلینگ را به نسخه جدید به‌روزرسانی کنید."

internal fun contactTemplateBytes(template: CrmImportTemplateData, excel: Boolean): ByteArray {
    val headers = template.columns.map { it.header }
    require(template.kind == "contacts" &&
        template.schemaVersion == CONTACT_TEMPLATE_VERSION &&
        template.columnCount == CONTACT_TEMPLATE_COLUMNS &&
        headers.size == CONTACT_TEMPLATE_COLUMNS &&
        headers.toSet().size == CONTACT_TEMPLATE_COLUMNS &&
        headers.containsAll(listOf("نام", "تلفن", "نوع ملک", "بودجه تا (تومان)", "محله‌های مورد نظر"))
    ) { OLD_TEMPLATE_ERROR }
    val csvHeader = template.csvContent.removePrefix("\uFEFF").lineSequence().firstOrNull()
    require(csvHeader == headers.joinToString(",")) { "ستون‌های قالب با نسخه جدید مطابقت ندارند." }
    if (!excel) {
        return template.csvContent.toByteArray(Charsets.UTF_8).also {
            require(it.size in 1..MAX_TEMPLATE_BYTES) { "حجم قالب نامعتبر است." }
        }
    }
    val encoded = template.xlsxContentBase64
    require(!encoded.isNullOrBlank() && encoded.length <= MAX_TEMPLATE_BYTES * 2 &&
        template.xlsxFilename == CONTACT_XLSX_FILENAME) { OLD_TEMPLATE_ERROR }
    val bytes = Base64.getDecoder().decode(encoded)
    require(bytes.size in 4..MAX_TEMPLATE_BYTES && bytes[0] == 0x50.toByte() &&
        bytes[1] == 0x4b.toByte() && bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()) {
        "فایل اکسل معتبر نیست."
    }
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
    require(digest == template.xlsxSha256) { "فایل اکسل ناقص است؛ دوباره تلاش کنید." }
    return bytes
}
