package ir.callblocker.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * محدودیت شناخته‌شده MMS:
 * این برنامه پیامک چندرسانه‌ای (MMS) را پردازش یا ذخیره نمی‌کند. اگر نقش
 * «اپ پیامک پیش‌فرض» را داشته باشید، MMSها دریافت نمی‌شوند. در صورت نیاز به MMS،
 * نقش را از تنظیمات سیستم به برنامه پیامک اصلی خود برگردانید (فیلتر تماس و حالت
 * تشخیصی پیامک همچنان کار می‌کنند).
 */
class MmsDeliverReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // no-op عمدی
    }
}
