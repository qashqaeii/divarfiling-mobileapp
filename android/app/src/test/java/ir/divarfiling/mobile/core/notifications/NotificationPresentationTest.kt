package ir.divarfiling.mobile.core.notifications

import androidx.core.app.NotificationCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPresentationTest {
    @Test
    fun categoriesReflectNotificationPurpose() {
        assertEquals(NotificationCompat.CATEGORY_REMINDER, NotificationCatalog.androidCategory("reminder_call"))
        assertEquals(NotificationCompat.CATEGORY_MESSAGE, NotificationCatalog.androidCategory("support_reply"))
        assertEquals(NotificationCompat.CATEGORY_STATUS, NotificationCatalog.androidCategory("license_expiry"))
        assertEquals(NotificationCompat.CATEGORY_STATUS, NotificationCatalog.androidCategory(null))
    }

    @Test
    fun contextualActionsUseClearPersianLabels() {
        assertEquals("مشاهده پیگیری", NotificationCatalog.actionLabel("reminder_visit"))
        assertEquals("مشاهده فایل", NotificationCatalog.actionLabel("customer_match"))
        assertEquals("مشاهده پاسخ", NotificationCatalog.actionLabel("support_reply"))
        assertEquals("مدیریت اشتراک", NotificationCatalog.actionLabel("license_expiry"))
        assertEquals("مشاهده جزئیات", NotificationCatalog.actionLabel(null))
        assertTrue(NotificationCatalog.actionLabel("unknown").isNotBlank())
    }
}
