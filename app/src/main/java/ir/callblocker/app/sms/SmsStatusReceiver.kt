package ir.callblocker.app.sms

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** وضعیت ارسال پیامک‌های «پاسخ سریع»؛ پیام موفق در صندوق ارسالی‌ها ثبت می‌شود */
class SmsStatusReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val address = intent.getStringExtra(EXTRA_ADDRESS) ?: return
        val body = intent.getStringExtra(EXTRA_BODY) ?: return
        if (intent.action == ACTION_SMS_SENT && resultCode == Activity.RESULT_OK) {
            SmsWriter.writeSent(context, address, body, System.currentTimeMillis())
        }
    }

    companion object {
        const val ACTION_SMS_SENT = "ir.callblocker.app.SMS_SENT"
        const val ACTION_SMS_DELIVERED = "ir.callblocker.app.SMS_DELIVERED"
        const val EXTRA_ADDRESS = "address"
        const val EXTRA_BODY = "body"

        fun sentPendingIntent(context: Context, address: String, body: String): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                (address + body).hashCode(),
                Intent(context, SmsStatusReceiver::class.java)
                    .setAction(ACTION_SMS_SENT)
                    .setPackage(context.packageName)
                    .putExtra(EXTRA_ADDRESS, address)
                    .putExtra(EXTRA_BODY, body),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
    }
}
