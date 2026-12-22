package ir.callblocker.app.sms

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.SmsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * «پاسخ از طریق پیامک» (پاسخ سریع از تاریخچه تماس و اعلان‌ها).
 * کلاس کمکی سیستم (HeadlessSmsSendService) جزو SDK عمومی نیست،
 * پس این سرویس مستقیماً با SmsManager پیاده شده است.
 */
class RespondViaMessageService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val i = intent ?: return START_NOT_STICKY
        val data = i.data ?: return START_NOT_STICKY
        val dest = data.schemeSpecificPart ?: return START_NOT_STICKY
        val msg = i.getStringExtra(Intent.EXTRA_TEXT) ?: return START_NOT_STICKY

        scope.launch {
            try {
                val sms = getSystemService(SmsManager::class.java)
                sms?.sendTextMessage(
                    dest,
                    null,
                    msg,
                    SmsStatusReceiver.sentPendingIntent(applicationContext, dest, msg),
                    null
                )
            } catch (e: Exception) {
                // ارسال ممکن نشد (مثلاً مجوز SEND_SMS داده نشده)
            } finally {
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }
}
