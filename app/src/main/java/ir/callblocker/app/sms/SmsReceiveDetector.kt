package ir.callblocker.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import ir.callblocker.app.BlockerApp
import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.Diagnostics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * حالت «تشخیصی» پیامک (بدون نقش اپ پیامک پیش‌فرض):
 * پیام‌های تطبیق‌یافته در تاریخچه داخل برنامه ثبت می‌شوند، اما محدودیت خود اندروید:
 * چون برنامه اپ پیامک پیش‌فرض نیست، پیام همچنان در صندوق پیامک سیستم هم دیده می‌شود
 * و امکان حذف آن از صندوق وجود ندارد.
 */
class SmsReceiveDetector : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val app = BlockerApp.get(context)
        // اگر اپ پیامک پیش‌فرض باشیم، مسیر اصلی SMS_DELIVER است؛ از ثبت تکراری پرهیز می‌شود
        if (Diagnostics.smsFullFilterOperational(context)) return

        val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val address = msgs.firstOrNull()?.originatingAddress ?: return
        val body = msgs.joinToString(separator = "") { it.displayMessageBody ?: "" }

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
                }
            } finally {
                pending.finish()
            }
        }
    }
}
