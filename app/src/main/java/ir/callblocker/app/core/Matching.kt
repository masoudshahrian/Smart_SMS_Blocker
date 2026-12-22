package ir.callblocker.app.core

/**
 * نرمال‌سازی شماره تلفن.
 * فرمت‌های ورودی: 09421234567 ، +989421234567 ، 00989421234567 ، 989421234567
 * (رقم‌های فارسی/عربی هم پذیرفته می‌شوند)
 * فرمت خروجی استاندارد: 09421234567
 */
object Matching {

    fun normalize(raw: String): String {
        val sb = StringBuilder()
        var plus = false
        for (c in raw.trim()) {
            if (c == '+' && sb.isEmpty()) plus = true
            digitChar(c)?.let { sb.append(it) }
        }
        val s = (if (plus) "+" else "") + sb.toString()
        return when {
            s.startsWith("+98") && s.length > 3 -> "0" + s.substring(3)
            s.startsWith("0098") && s.length > 4 -> "0" + s.substring(4)
            s.startsWith("98") && s.length == 12 -> "0" + s.substring(2)
            else -> s
        }
    }

    /** اعتبارسنجی ورودی کاربر: حداقل ۳ رقم (بدون احتساب صفر ابتدایی) */
    fun validEntry(raw: String): Boolean =
        normalize(raw).removePrefix("0").length >= 3

    private fun digitChar(c: Char): Char? = when (c) {
        in '0'..'9' -> c
        in '۰'..'۹' -> '0' + (c - '۰')
        in '٠'..'٩' -> '0' + (c - '٠')
        else -> null
    }
}
