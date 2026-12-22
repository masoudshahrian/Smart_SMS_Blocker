package ir.callblocker.app.sms

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import ir.callblocker.app.MainActivity
import ir.callblocker.app.R
import ir.callblocker.app.ui.Fa

/**
 * اعلان پیامک‌های «مجاز» در حالت فیلتر کامل.
 * چون وقتی برنامه اپ پیامک پیش‌فرض است، اعلان‌دهنده خود برنامه هستیم:
 * پیام‌های مجاز باید مثل همیشه اعلان و صدا داشته باشند؛ پیام‌های بلاک‌شده
 * عمداً هیچ اعلانی نمی‌گیرند (همان چیزی که کاربر می‌خواهد).
 */
object SmsNotifier {

    private const val CHANNEL_ID = "allowed_sms"

    fun notifyAllowed(context: Context, address: String, body: String) {
        // اعلان در اندروید ۱۳+ نیازمند مجوز POST_NOTIFICATIONS است
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        ensureChannel(nm)

        val pi = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).setPackage(context.packageName),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(address.ifBlank { Fa.NOTIF_ALLOWED_TITLE })
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        nm.notify(address.hashCode().coerceAtLeast(1), notification)
    }

    private fun ensureChannel(nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    Fa.NOTIF_CHANNEL_ALLOWED,
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
    }
}
