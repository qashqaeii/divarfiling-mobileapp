package ir.divarfiling.mobile.feature.crm.devicecontacts

import android.Manifest
import android.content.ContentProviderOperation
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

internal data class DeviceContact(
    val id: Long,
    val name: String,
    val phones: List<String>,
) {
    val phoneKeys: Set<String> get() = phones.mapNotNull(::contactPhoneKey).toSet()
}

internal enum class DeviceContactWriteResult { Created, AlreadyExists, Invalid, Unconfirmed }

internal class DeviceContactWriteUnconfirmed : Exception("نتیجه ذخیره هنوز مشخص نیست؛ پیش از تلاش مجدد دفترچه تلفن را بررسی کنید.")

/** Binder writes can block even after coroutine cancellation. Keep one process-wide worker
 * and never queue another write while an earlier operation is still outstanding. */
private object ContactWriteWorker {
    private val busy = AtomicBoolean(false)
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "df-contact-writer").apply { isDaemon = true }
    }

    suspend fun <T : Any> run(block: () -> T): T {
        if (!busy.compareAndSet(false, true)) throw DeviceContactWriteUnconfirmed()
        return withTimeoutOrNull(15_000L) {
            suspendCancellableCoroutine<T> { continuation ->
                try {
                    executor.execute {
                        val result = try { Result.success(block()) }
                        catch (e: Exception) { Result.failure(e) }
                        finally { busy.set(false) }
                        continuation.resumeWith(result)
                    }
                } catch (e: Exception) {
                    busy.set(false)
                    continuation.resumeWith(Result.failure(e))
                }
            }
        } ?: throw DeviceContactWriteUnconfirmed()
    }
}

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

    suspend fun complete(target: TransferCandidate, additions: List<String>) = ContactWriteWorker.run {
        requirePermission(Manifest.permission.WRITE_CONTACTS)
        val all = readInternal()
        val current = all.singleOrNull { it.id == target.id } ?: error("مخاطب تغییر کرده است.")
        check(current.phoneKeys == target.phones.mapNotNull(::contactPhoneKey).toSet()) { "دوباره مقایسه کنید." }
        val valid = additions.filter { contactPhoneKey(it) != null && contactPhoneKey(it) !in current.phoneKeys }.distinctBy(::contactPhoneKey)
        val keys = valid.mapNotNull(::contactPhoneKey).toSet()
        check(all.none { it.id != current.id && it.phoneKeys.any((keys + current.phoneKeys)::contains) }) { "شماره با مخاطب دیگری مشترک است." }
        if (valid.isEmpty()) return@run Unit
        val candidates = mutableListOf<Long>()
        resolver.query(ContactsContract.RawContacts.CONTENT_URI, arrayOf(ContactsContract.RawContacts._ID), "${ContactsContract.RawContacts.CONTACT_ID}=? AND ${ContactsContract.RawContacts.DELETED}=0 AND ${ContactsContract.RawContacts.ACCOUNT_TYPE} IS NULL",
            arrayOf(current.id.toString()), null)?.use { while (it.moveToNext()) candidates.add(it.getLong(0)) }
        val rawId = candidates.singleOrNull() ?: error("برای جلوگیری از تغییر حساب همگام‌شده، فقط مخاطب محلی یکتا قابل تکمیل است.")
        val ops = ArrayList(valid.map { number ->
            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValue(ContactsContract.Data.RAW_CONTACT_ID, rawId)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, number)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_OTHER).build()
        })
        resolver.applyBatch(ContactsContract.AUTHORITY, ops)
        Unit
    }

    suspend fun insertIfMissing(name: String, phones: List<String>): DeviceContactWriteResult = ContactWriteWorker.run {
        requirePermission(Manifest.permission.WRITE_CONTACTS)
        val valid = phones.filter { contactPhoneKey(it) != null }.distinctBy(::contactPhoneKey)
        if (valid.isEmpty()) return@run DeviceContactWriteResult.Invalid
        val keys = valid.mapNotNull(::contactPhoneKey).toSet()
        if (readInternal().any { it.phoneKeys.any(keys::contains) }) return@run DeviceContactWriteResult.AlreadyExists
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
        val result = resolver.applyBatch(ContactsContract.AUTHORITY, ops)
        if (result.size != ops.size || result.firstOrNull()?.uri == null) DeviceContactWriteResult.Unconfirmed
        else DeviceContactWriteResult.Created
    }
}
