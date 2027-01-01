package ir.divarfiling.mobile.feature.crm.imports

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.CrmImportTemplateData
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.core.network.toApiFailure
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.InputStream
import javax.inject.Inject

private const val MAX_BYTES = 2 * 1024 * 1024

internal fun supportedImportFilename(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase() in setOf("csv", "xlsx")

internal fun readBoundedImport(input: InputStream, maxBytes: Int = MAX_BYTES): ByteArray {
    require(maxBytes > 0)
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        if (count == 0) continue
        require(out.size() <= maxBytes - count) { "حجم فایل بیش از حد مجاز است." }
        out.write(buffer, 0, count)
    }
    require(out.size() > 0) { "فایل خالی است." }
    return out.toByteArray()
}

enum class CrmImportKind(val key: String, val label: String, val template: String, val templateFilename: String) {
    CONTACTS("contacts", "مخاطبین", "نام,تلفن,تلفن دوم,ایمیل,نوع,وضعیت,اولویت,شهر,منطقه,یادداشت", CONTACT_CSV_FILENAME),
    PROPERTIES("properties", "املاک من", "عنوان,نوع ملک,نوع معامله,شهر,منطقه,محله,متراژ (متر),قیمت فروش (تومان),رهن (تومان),اجاره ماهانه (تومان),یادداشت", "divar-filing-properties-template.csv")
}

@Serializable
data class CrmImportResult(
    val created: Int = 0,
    val skipped: Int = 0,
    val duplicates: Int? = null,
    @SerialName("invalid_rows") val invalidRows: Int? = null,
    @SerialName("visible_created") val visibleCreated: Int? = null,
    @SerialName("total_rows") val totalRows: Int = 0,
    val errors: List<String> = emptyList(),
    val replayed: Boolean = false,
)

@Serializable
data class ZonkanSheet(val name: String, val total: Int, val eligible: Int, val excluded: Int, val supported: Boolean)
@Serializable
data class ZonkanInspection(val sheets: List<ZonkanSheet>)

data class CrmImportUiState(
    val kind: CrmImportKind = CrmImportKind.CONTACTS,
    val zonkan: Boolean = false,
    val sheets: List<ZonkanSheet> = emptyList(),
    val selectedSheets: Set<String> = emptySet(),
    val uri: Uri? = null,
    val filename: String = "",
    val selecting: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val result: CrmImportResult? = null,
    val templateBusy: Boolean = false,
    val templateMessage: String? = null,
    val templateReadyFilename: String? = null,
)

@HiltViewModel
class CrmImportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: MobileApi,
    private val json: Json,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val initialKind = CrmImportKind.entries.firstOrNull { it.key == savedStateHandle.get<String>("kind") } ?: CrmImportKind.CONTACTS
    private val mutable = MutableStateFlow(CrmImportUiState(kind = initialKind))
    val state = mutable.asStateFlow()
    private var preparedTemplate: ByteArray? = null
    private var selectedFileBytes: ByteArray? = null

    fun chooseKind(kind: CrmImportKind) {
        if (mutable.value.busy || mutable.value.selecting || mutable.value.templateBusy || mutable.value.kind == kind) return
        selectedFileBytes = null
        mutable.value = CrmImportUiState(kind = kind)
    }

    fun chooseSource(zonkan: Boolean) {
        val current = mutable.value
        if (current.busy || current.selecting || current.templateBusy || current.zonkan == zonkan) return
        selectedFileBytes = null
        mutable.value = CrmImportUiState(kind = current.kind, zonkan = zonkan)
    }

    fun selectAllSheets(selected: Boolean) {
        mutable.update { state ->
            if (state.busy || state.selecting || state.result != null) state
            else state.copy(selectedSheets = if (selected) state.sheets.filter { it.supported && it.eligible > 0 }.map { it.name }.toSet() else emptySet())
        }
    }

    fun toggleSheet(name: String) {
        mutable.update { state ->
            if (state.busy || state.selecting || state.result != null || state.sheets.none { it.name == name && it.supported && it.eligible > 0 }) state
            else state.copy(selectedSheets = if (name in state.selectedSheets) state.selectedSheets - name else state.selectedSheets + name)
        }
    }

    fun select(uri: Uri) {
        if (mutable.value.busy || mutable.value.selecting || mutable.value.templateBusy) return
        selectedFileBytes = null
        mutable.update { it.copy(selecting = true, uri = null, filename = "", result = null, error = null, sheets = emptyList(), selectedSheets = emptySet()) }
        viewModelScope.launch {
            try {
                val name = withContext(Dispatchers.IO) {
                    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                        require(cursor.moveToFirst()) { "فایل قابل خواندن نیست." }
                        val n = cursor.getString(0).orEmpty().substringAfterLast('/').substringAfterLast('\\')
                        if (!cursor.isNull(1)) require(cursor.getLong(1) in 1..MAX_BYTES.toLong()) { "حجم فایل باید حداکثر ۲ مگابایت باشد." }
                        n
                    } ?: error("فایل قابل خواندن نیست.")
                }
                require(supportedImportFilename(name)) { "فقط فایل CSV یا XLSX انتخاب کنید." }
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { readBoundedImport(it) }
                        ?: error("فایل قابل خواندن نیست.")
                }
                if (mutable.value.zonkan) {
                    require(name.endsWith(".xlsx", ignoreCase = true)) { "خروجی زونکن باید XLSX باشد." }
                    val part = MultipartBody.Part.createFormData("file", name, bytes.toRequestBody("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".toMediaType()))
                    val response = api.importCrmFile(mutable.value.kind.key, part, "false".toRequestBody("text/plain".toMediaType()),
                        source = "zonkan".toRequestBody("text/plain".toMediaType()), inspect = "true".toRequestBody("text/plain".toMediaType()))
                    if (!response.ok) error(response.error ?: "بررسی برگه‌ها ناموفق بود.")
                    val sheets = response.requireData<ZonkanInspection>(json).sheets
                    mutable.update { it.copy(sheets = sheets, selectedSheets = sheets.filter { sheet -> sheet.supported && sheet.eligible > 0 }.map { sheet -> sheet.name }.toSet()) }
                }
                selectedFileBytes = bytes
                mutable.update { it.copy(uri = uri, filename = name) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.update { it.copy(error = e.message ?: "فایل قابل خواندن نیست.") } }
            finally { mutable.update { it.copy(selecting = false) } }
        }
    }

    fun prepareTemplate(excel: Boolean = false) {
        val snapshot = mutable.value
        if (snapshot.busy || snapshot.selecting || snapshot.templateBusy) return
        mutable.update { it.copy(templateBusy = true, templateMessage = null, error = null) }
        viewModelScope.launch {
            try {
                val contacts = snapshot.kind == CrmImportKind.CONTACTS
                val response = api.getCrmImportTemplate(snapshot.kind.key, if (contacts) CONTACT_TEMPLATE_VERSION else null)
                if (!response.ok) error(response.error ?: "دریافت قالب نمونه ناموفق بود.")
                val template = response.requireData<CrmImportTemplateData>(json)
                val bytes = if (contacts) contactTemplateBytes(template, excel)
                    else template.csvContent.toByteArray(Charsets.UTF_8)
                require(bytes.isNotEmpty() && bytes.size <= MAX_BYTES) { "محتوای قالب نامعتبر است." }
                preparedTemplate = bytes
                mutable.update { it.copy(templateReadyFilename = if (contacts && excel) CONTACT_XLSX_FILENAME else snapshot.kind.templateFilename) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                preparedTemplate = null
                mutable.update { it.copy(templateBusy = false, templateReadyFilename = null, error = e.message ?: "دریافت قالب ناموفق بود.") }
            }
        }
    }

    fun consumeTemplatePicker() {
        mutable.update { it.copy(templateReadyFilename = null) }
    }

    fun savePreparedTemplate(uri: Uri?) {
        val bytes = preparedTemplate
        preparedTemplate = null
        if (uri == null || bytes == null) {
            mutable.update { it.copy(templateBusy = false, templateReadyFilename = null) }
            return
        }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                        output.write(bytes)
                        output.flush()
                    } ?: error("ذخیره فایل انجام نشد.")
                }
                mutable.update { it.copy(templateMessage = if (it.kind == CrmImportKind.CONTACTS)
                    "قالب جدید ۵۳ ستونه با موفقیت ذخیره شد." else "قالب استاندارد با موفقیت ذخیره شد.") }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.update { it.copy(error = e.message ?: "ذخیره قالب ناموفق بود.") } }
            finally { mutable.update { it.copy(templateBusy = false, templateReadyFilename = null) } }
        }
    }

    fun submit() {
        val snapshot = mutable.value
        if (snapshot.uri == null) return
        val bytes = selectedFileBytes ?: return
        if (snapshot.busy || snapshot.selecting || snapshot.templateBusy || snapshot.result != null || (snapshot.zonkan && snapshot.selectedSheets.isEmpty())) return
        mutable.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                val ext = snapshot.filename.substringAfterLast('.').lowercase()
                val mime = if (ext == "csv") "text/csv" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                val part = MultipartBody.Part.createFormData("file", snapshot.filename.substringAfterLast('/').substringAfterLast('\\'), bytes.toRequestBody(mime.toMediaType()))
                val response = api.importCrmFile(snapshot.kind.key, part, "true".toRequestBody("text/plain".toMediaType()),
                    source = if (snapshot.zonkan) "zonkan".toRequestBody("text/plain".toMediaType()) else null,
                    selectedSheets = if (snapshot.zonkan) json.encodeToString(kotlinx.serialization.builtins.ListSerializer(String.serializer()), snapshot.selectedSheets.sorted()).toRequestBody("text/plain".toMediaType()) else null)
                if (!response.ok) mutable.update { it.copy(error = response.error ?: "ورود فایل ناموفق بود.") }
                else mutable.update { it.copy(result = response.requireData<CrmImportResult>(json)) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val failure = e.toApiFailure("نتیجه ورود فایل مشخص نیست؛ ارسال مجدد همان فایل تکراری ثبت نمی‌کند.")
                mutable.update { it.copy(error = failure.message) }
            } finally { mutable.update { it.copy(busy = false) } }
        }
    }

    fun reset() {
        val current = mutable.value
        if (!current.busy && !current.selecting && !current.templateBusy) {
            selectedFileBytes = null
            mutable.value = CrmImportUiState(kind = current.kind, zonkan = current.zonkan)
        }
    }
}
