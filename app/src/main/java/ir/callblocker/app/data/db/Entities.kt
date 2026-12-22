package ir.callblocker.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** قانون بلاک (لیست سیاه): پیش‌شماره یا شماره کامل، برای تماس/پیامک/هر دو */
@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val value: String,       // نرمال‌شده
    val display: String,     // همان ورودی کاربر
    val matchType: String,   // PREFIX | EXACT
    val channel: String,     // CALL | SMS | ANY
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

/** لیست سفید: هرگز بلاک نمی‌شود؛ اولویت مطلق نسبت به قوانین */
@Entity(tableName = "whitelist")
data class WhitelistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val value: String,
    val display: String,
    val matchType: String,
    val channel: String = "ANY",
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

/** تاریخچه تماس‌های بلاک‌شده */
@Entity(tableName = "blocked_calls")
data class BlockedCallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val rule: String,
    val timestamp: Long
)

/** تاریخچه پیامک‌های بلاک‌شده (متن در صورت فعال بودن ذخیره متن) */
@Entity(tableName = "blocked_sms")
data class BlockedSmsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val rule: String,
    val timestamp: Long,
    val body: String?
)
