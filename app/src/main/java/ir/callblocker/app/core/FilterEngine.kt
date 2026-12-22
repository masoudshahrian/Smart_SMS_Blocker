package ir.callblocker.app.core

import ir.callblocker.app.ui.Fa
/** کانال اعمال قانون: فقط تماس، فقط پیامک، یا هر دو */
enum class Channel { CALL, SMS, ANY }

/** نوع تطابق قانون */
enum class MatchType { PREFIX, EXACT }

/** قانون قابل ارزیابی (مستقل از لایه داده؛ برای تست واحد) */
data class RuleSpec(
    val value: String,
    val type: MatchType,
    val channel: Channel,
    val enabled: Boolean = true
)

/** نتیجه ارزیابی */
data class Verdict(
    val blocked: Boolean,
    val matchedRule: String? = null,
    val whitelisted: Boolean = false
)

/**
 * موتور فیلتر — کاملاً مستقل از اندروید تا با تست واحد پوشش داده شود.
 * اولویت: لیست سفید > قوانین بلاک؛ شماره ناشناس فقط در صورت فعال بودن گزینه مربوط بلاک می‌شود.
 */
object FilterEngine {

    fun evaluate(
        rawNumber: String?,
        channel: Channel,
        rules: List<RuleSpec>,
        whitelist: List<RuleSpec>,
        blockUnknown: Boolean = false
    ): Verdict {
        // شماره نامشخص/مخفی (فقط برای تماس معنا دارد)
        if (rawNumber.isNullOrBlank()) {
            return if (blockUnknown && channel == Channel.CALL) {
                Verdict(true, Fa.UNKNOWN)
            } else {
                Verdict(false)
            }
        }

        val n = Matching.normalize(rawNumber)
        val nShort = n.removePrefix("0")

        // ۱) لیست سفید اولویت مطلق دارد
        for (w in whitelist) {
            if (!w.enabled || !applies(w.channel, channel)) continue
            if (matches(n, nShort, w)) return Verdict(false, whitelisted = true)
        }

        // ۲) قوانین بلاک
        for (r in rules) {
            if (!r.enabled || !applies(r.channel, channel)) continue
            if (matches(n, nShort, r)) return Verdict(true, r.value)
        }

        return Verdict(false)
    }

    private fun applies(ruleChannel: Channel, event: Channel): Boolean =
        ruleChannel == Channel.ANY || ruleChannel == event

    private fun matches(n: String, nShort: String, rule: RuleSpec): Boolean {
        val v = rule.value
        val vShort = v.removePrefix("0")
        return when (rule.type) {
            MatchType.PREFIX -> n.startsWith(v) || nShort.startsWith(vShort)
            MatchType.EXACT -> n == v || nShort == vShort
        }
    }
}
