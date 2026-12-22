package ir.callblocker.app.core

/**
 * قالب فایل وارد/صادر کردن قوانین.
 * فرمت هر خط: `TYPE|CHANNEL|VALUE` (خروجی خود برنامه)
 * یا فقط یک مقدار ساده مثل `0942` (فایل دستی کاربر؛ نوع و کانال پیش‌فرض اعمال می‌شود)
 * خطوط خالی و خطوط `#` توضیح هستند.
 */
object RuleFile {

    const val HEADER = "# SmartBlocker rules export"

    fun parse(
        text: String,
        defaultType: MatchType,
        defaultChannel: Channel
    ): List<RuleSpec> {
        val out = LinkedHashMap<String, RuleSpec>()
        for (line in text.lineSequence()) {
            val l = line.trim()
            if (l.isEmpty() || l.startsWith("#")) continue
            val parts = l.split('|')
            val spec = when (parts.size) {
                3 -> {
                    val type = when (parts[0].trim().uppercase()) {
                        "PREFIX" -> MatchType.PREFIX
                        "EXACT" -> MatchType.EXACT
                        else -> null
                    }
                    val ch = when (parts[1].trim().uppercase()) {
                        "CALL" -> Channel.CALL
                        "SMS" -> Channel.SMS
                        "ANY" -> Channel.ANY
                        else -> null
                    }
                    if (type == null || ch == null) null
                    else RuleSpec(Matching.normalize(parts[2]), type, ch)
                }
                1 -> RuleSpec(Matching.normalize(l), defaultType, defaultChannel)
                else -> null
            } ?: continue
            if (Matching.validEntry(spec.value)) {
                out[key(spec)] = spec
            }
        }
        return out.values.toList()
    }

    fun serialize(rules: List<RuleSpec>): String =
        buildString {
            appendLine(HEADER)
            appendLine("# TYPE|CHANNEL|VALUE")
            for (r in rules) {
                appendLine("${r.type.name}|${r.channel.name}|${r.value}")
            }
        }

    private fun key(s: RuleSpec) = "${s.value}|${s.type.name}|${s.channel.name}"
}
