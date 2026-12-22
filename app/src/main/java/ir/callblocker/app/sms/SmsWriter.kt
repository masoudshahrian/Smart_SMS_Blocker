package ir.callblocker.app.sms

import android.content.ContentValues
import android.content.Context
import android.provider.Telephony

/**
 * نوشتن پیامک در provider سیستم.
 * توجه: نوشتن فقط زمانی مجاز است که برنامه «اپ پیامک پیش‌فرض» باشد؛
 * در غیر این صورت سیستم اجازه نوشتن نمی‌دهد.
 */
object SmsWriter {

    fun writeInbox(context: Context, address: String, body: String, timestamp: Long) {
        val values = ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            put(Telephony.Sms.DATE, timestamp)
            put(Telephony.Sms.READ, 0)
            put(Telephony.Sms.SEEN, 0)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
        }
        try {
            context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
        } catch (e: Exception) {
            // نقش پیش‌فرض در دست نیست یا مقدار نامعتبر است؛ نادیده گرفته می‌شود
        }
    }

    fun writeSent(context: Context, address: String, body: String, timestamp: Long) {
        val values = ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            put(Telephony.Sms.DATE, timestamp)
            put(Telephony.Sms.READ, 1)
            put(Telephony.Sms.SEEN, 1)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
        }
        try {
            context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
        } catch (e: Exception) {
        }
    }
}
