package ir.divarfiling.mobile.feature.postcall.presentation

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.notifications.NotificationCatalog
import ir.divarfiling.mobile.feature.postcall.PostCallAssistantActivity
import ir.divarfiling.mobile.feature.postcall.PostCallCallMetadata
import ir.divarfiling.mobile.feature.postcall.PostCallLogic
import ir.divarfiling.mobile.feature.postcall.PostCallSessionPolicy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostCallNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun showPostCallNotification(metadata: PostCallCallMetadata): Boolean {
        ensureChannel()
        val intent = PostCallAssistantActivity.intent(
            context,
            metadata,
            fromNotification = true,
        )
        val pending = PendingIntent.getActivity(
            context,
            pendingIntentRequestCode(metadata),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = notificationTitle(metadata.callEndKind)
        val hint = notificationActionHint(metadata.callEndKind)
        val notification = NotificationCompat.Builder(context, NotificationCatalog.CHANNEL_POST_CALL)
            .setSmallIcon(R.drawable.ic_stat_divarfiling)
            .setColor(context.getColor(R.color.notification_brand))
            .setContentTitle(title)
            .setContentText(hint)
            .setStyle(NotificationCompat.BigTextStyle().bigText(hint))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setOnlyAlertOnce(true)
            .addAction(0, if (metadata.callEndKind == PostCallLogic.CallEndKind.Missed) "ثبت پیگیری" else "ثبت نتیجه تماس", pending)
            .setSubText("دستیار فایلینگ دیوار")
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        return notify(metadata, notification)
    }

    fun showKeyguardSafeNotification(metadata: PostCallCallMetadata): Boolean {
        ensureChannel()
        val intent = PostCallAssistantActivity.intent(context, metadata, fromNotification = true)
        val pending = PendingIntent.getActivity(
            context,
            pendingIntentRequestCode(metadata),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, NotificationCatalog.CHANNEL_POST_CALL)
            .setSmallIcon(R.drawable.ic_stat_divarfiling)
            .setColor(context.getColor(R.color.notification_brand))
            .setContentTitle("تماس پایان یافت")
            .setContentText("برای ثبت نتیجه تماس، پس از بازکردن قفل وارد شوید")
            .setStyle(NotificationCompat.BigTextStyle().bigText("برای ثبت نتیجه تماس، پس از بازکردن قفل وارد شوید"))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setOnlyAlertOnce(true)
            .setSubText("دستیار فایلینگ دیوار")
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        return notify(metadata, notification)
    }

    fun cancelFor(metadata: PostCallCallMetadata) {
        NotificationManagerCompat.from(context).cancel(notificationId(metadata))
    }

    /** سازگاری با مسیرهای قدیمی — شناسه ثابت قبلی. */
    fun cancel() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_LEGACY)
    }

    private fun notify(metadata: PostCallCallMetadata, notification: android.app.Notification): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return try {
            manager.notify(notificationId(metadata), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = android.app.NotificationChannel(
            NotificationCatalog.CHANNEL_POST_CALL,
            "دستیار پس از تماس",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "یادآور ثبت مخاطب یا یادداشت بعد از تماس"
        }
        manager.createNotificationChannel(channel)
    }

    private fun notificationActionHint(kind: PostCallLogic.CallEndKind): String = when (kind) {
        PostCallLogic.CallEndKind.Missed -> "زمان تماس مجدد را انتخاب کنید"
        PostCallLogic.CallEndKind.Outgoing -> "نتیجه تماس یا مخاطب جدید را ثبت کنید"
        PostCallLogic.CallEndKind.Answered -> "نتیجه گفتگو را در CRM ثبت کنید"
        PostCallLogic.CallEndKind.Ignored -> "اطلاعات تماس را بررسی کنید"
    }

    private fun notificationTitle(kind: PostCallLogic.CallEndKind): String = when (kind) {
        PostCallLogic.CallEndKind.Missed -> "تماس بی‌پاسخ"
        PostCallLogic.CallEndKind.Outgoing -> "تماس خروجی پایان یافت"
        PostCallLogic.CallEndKind.Answered -> "تماس پایان یافت"
        PostCallLogic.CallEndKind.Ignored -> "تماس پایان یافت"
    }

    private fun notificationId(metadata: PostCallCallMetadata): Int =
        NOTIFICATION_ID_BASE + (pendingIntentRequestCode(metadata) and 0x3FFF)

    private fun pendingIntentRequestCode(metadata: PostCallCallMetadata): Int =
        PostCallSessionPolicy.eventIdentity(metadata).hashCode()

    companion object {
        private const val NOTIFICATION_ID_BASE = 910_042
        private const val NOTIFICATION_ID_LEGACY = NOTIFICATION_ID_BASE
    }
}
