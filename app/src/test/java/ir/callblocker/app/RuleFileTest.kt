package ir.callblocker.app

import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.MatchType
import ir.callblocker.app.core.RuleFile
import ir.callblocker.app.core.RuleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleFileTest {

    @Test
    fun parse_plainAndStructuredLines() {
        val text = """
            # کامنت
            0942
            09121234567

            PREFIX|CALL|0941
            EXACT|SMS|09351234567
            BOGUS|CALL|12345
            garbage|line|with|four|parts
        """.trimIndent()

        val specs = RuleFile.parse(text, MatchType.EXACT, Channel.ANY)

        assertEquals(4, specs.size)
        // خط ساده با نوع پیش‌فرض
        assertTrue(specs.any { it.value == "0942" && it.type == MatchType.EXACT && it.channel == Channel.ANY })
        assertTrue(specs.any { it.value == "09121234567" })
        // خط ساختاریافته
        assertTrue(specs.any { it.value == "0941" && it.type == MatchType.PREFIX && it.channel == Channel.CALL })
        assertTrue(specs.any { it.value == "09351234567" && it.type == MatchType.EXACT && it.channel == Channel.SMS })
    }

    @Test
    fun parse_deduplicates() {
        val text = "0942\n0942\n0942"
        val specs = RuleFile.parse(text, MatchType.PREFIX, Channel.ANY)
        assertEquals(1, specs.size)
    }

    @Test
    fun roundTrip_serializeAndParse() {
        val rules = listOf(
            RuleSpec("0942", MatchType.PREFIX, Channel.ANY),
            RuleSpec("09121234567", MatchType.EXACT, Channel.CALL)
        )
        val text = RuleFile.serialize(rules)
        val parsed = RuleFile.parse(text, MatchType.EXACT, Channel.ANY)
        assertEquals(
            rules.map { it.value to it.type to it.channel },
            parsed.map { it.value to it.type to it.channel }
        )
    }
}
