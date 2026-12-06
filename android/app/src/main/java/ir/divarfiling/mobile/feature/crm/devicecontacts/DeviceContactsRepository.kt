package ir.divarfiling.mobile.feature.crm.devicecontacts

import android.Manifest
import android.content.ContentProviderOperation
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class DeviceContact(
    val id: Long,
    val name: String,
    val phones: List<String>,
) {
    val phoneKeys: Set<String> get() = phones.mapNotNull(::contactPhoneKey).toSet()
}

internal enum class DeviceContactWriteResult { Created, AlreadyExists, Invalid }

/** Access is explicitly initiated by the caller; no background reads or writes. */
internal class DeviceContactsRepository(context: Context) {
    private val context = context.applicationContext
    private val resolver = this.context.contentResolver

    private fun requirePermission(permission: String) {
        check(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            "دسترسی مخاطبین داده نشده است."
        }
    }

    suspend fun read(): List<DeviceContact> = withContext(Dispatchers.IO) { readInternal() }

    private fun readInternal(): List<DeviceContact> {
        requirePermission(Manifest.permission.READ_CONTACTS)
        val phone = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
        val names = linkedMapOf<Long, String>()
        val numbers = linkedMapOf<Long, MutableList<String>>()
        val cursor = resolver.query(phone, projection, null, null, null)
            ?: error("خواندن مخاطبین گوشی ناموفق بود.")
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val number = it.getString(2).orEmpty().trim()
                if (contactPhoneKey(number) == null) continue
                names[id] = it.getString(1).orEmpty()
                numbers.getOrPut(id) { mutableListOf() }.add(number)
            }
        }
        return numbers.map { (id, values) ->
            DeviceContact(id, names[id].orEmpty().ifBlank { values.first() }, values.distinctBy(::contactPhoneKey))
        }.sortedBy { it.name }
    }

    suspend fun insertIfMissing(name: String, phones: List<String>): DeviceContactWriteResult = withContext(Dispatchers.IO) {
        requirePermission(Manifest.permission.WRITE_CONTACTS)
        val valid = phones.filter { contactPhoneKey(it) != null }.distinctBy(::contactPhoneKey)
        if (valid.isEmpty()) return@withContext DeviceContactWriteResult.Invalid
        val keys = valid.mapNotNull(::contactPhoneKey).toSet()
        if (readInternal().any { it.phoneKeys.any(keys::contains) }) return@withContext DeviceContactWriteResult.AlreadyExists
        val ops = arrayListOf(
            ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                .build(),
            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name.ifBlank { valid.first() })
                .build(),
        )
        valid.forEach { number ->
            ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, number)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER)
                .build())
        }
        resolver.applyBatch(ContactsContract.AUTHORITY, ops)
        DeviceContactWriteResult.Created
    }
}
