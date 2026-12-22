package ir.callblocker.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import ir.callblocker.app.BlockerApp
import ir.callblocker.app.core.Channel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * حالت «فیلتر کامل» پیامک (وقتی برنامه اپ پیامک پیش‌فرض است):
 * - پیام بلاک‌شده هرگز در صندوق پیامک سیستم نوشته نمی‌شود و فقط در تاریخچه داخل
 *   برنامه ذخیره می‌شود (در صورت فعال بودن ذخیره متن).
 * - پیام مجاز توسط خود برنامه (به‌عنوان اپ پیامک پیش‌فرض) در صندوق سیستم نوشته می‌شود
 *   تا در برنامه پیامک همیشگی‌تان دیده شود.
 */
class SmsDeliverReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return

        val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val address = msgs.firstOrNull()?.originatingAddress ?: return
        val body = msgs.joinToString(separator = "") { it.displayMessageBody ?: "" }
        val timestamp = msgs.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()

        val app = BlockerApp.get(context)
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val verdict = app.repo.decide(address, Channel.SMS)
                if (verdict.blocked) {
                    val storeBody = app.settings.storeSmsBodyOnce()
                    app.repo.recordBlockedSms(
                        address,
                        verdict.matchedRule ?: "",
                        if (storeBody) body else null
                    )
                    // عمداً در provider سیستم نوشته نمی‌شود
                } else {
                    SmsWriter.writeInbox(context, address, body, timestamp)
                    // اعلان پیام مجاز: چون اپ پیش‌فرض هستیم، اعلان‌دهنده خودمان هستیم
                    SmsNotifier.notifyAllowed(context, address, body)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
