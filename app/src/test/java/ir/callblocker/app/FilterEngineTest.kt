package ir.callblocker.app

import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.FilterEngine
import ir.callblocker.app.core.MatchType
import ir.callblocker.app.core.RuleSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * تست‌های موتور فیلتر — معادل سناریوهای ۱ تا ۷ درخواستی:
 *   ۱) تماس 09421234567 بلاک شود
 *   ۲) تماس 09121234567 مجاز باشد
 *   ۳) تماس شماره دستی‌بلاک قطع شود
 *   ۴) پیامک 09421234567 فیلتر شود
 *   ۵) پیامک شماره دستی‌بلاک فیلتر شود
 *   ۶) پیامک شماره لیست‌سفید مجاز باشد حتی با تطبیق پیش‌شماره
 *   ۷) خاموش‌کردن قانون 0942 → مجاز شدن همان پیش‌شماره
 */
class FilterEngineTest {

    private val defaultRules = listOf(
        RuleSpec("0942", MatchType.PREFIX, Channel.ANY)
    )

    @Test
    fun test1_callFrom0942_isBlocked() {
        val v = FilterEngine.evaluate("09421234567", Channel.CALL, defaultRules, emptyList())
        assertTrue(v.blocked)
        assertEquals("0942", v.matchedRule)
    }

    @Test
    fun test1b_internationalFormat_isBlocked() {
        val v = FilterEngine.evaluate("+989421234567", Channel.CALL, defaultRules, emptyList())
        assertTrue(v.blocked)
    }

    @Test
    fun test2_callFrom0912_isAllowed() {
        val v = FilterEngine.evaluate("09121234567", Channel.CALL, defaultRules, emptyList())
        assertFalse(v.blocked)
        assertFalse(v.whitelisted)
    }

    @Test
    fun test3_exactBlockedNumber_isRejected() {
        val rules = defaultRules + RuleSpec("09121234567", MatchType.EXACT, Channel.CALL)
        assertTrue(FilterEngine.evaluate("09121234567", Channel.CALL, rules, emptyList()).blocked)
        // فرمت بین‌المللی همان شماره هم بلاک می‌شود
        assertTrue(FilterEngine.evaluate("+989121234567", Channel.CALL, rules, emptyList()).blocked)
        // شماره دیگری با همان پیش‌شماره بلاک نمی‌شود (تطابق دقیق)
        assertFalse(FilterEngine.evaluate("09121234568", Channel.CALL, rules, emptyList()).blocked)
    }

    @Test
    fun test4_smsFrom0942_isFiltered() {
        val v = FilterEngine.evaluate("09421234567", Channel.SMS, defaultRules, emptyList())
        assertTrue(v.blocked)
    }

    @Test
    fun test5_smsFromManuallyBlocked_isFiltered() {
        val rules = defaultRules + RuleSpec("09351234567", MatchType.EXACT, Channel.SMS)
        assertTrue(FilterEngine.evaluate("09351234567", Channel.SMS, rules, emptyList()).blocked)
        // قانون فقط-پیامک روی تماس اثر ندارد
        assertFalse(FilterEngine.evaluate("09351234567", Channel.CALL, rules, emptyList()).blocked)
    }

    @Test
    fun test6_whitelistedSms_isAllowedDespitePrefixRule() {
        val wl = listOf(RuleSpec("09421234567", MatchType.EXACT, Channel.ANY))
        val v = FilterEngine.evaluate("09421234567", Channel.SMS, defaultRules, wl)
        assertFalse(v.blocked)
        assertTrue(v.whitelisted)
    }

    @Test
    fun test7_disabledRule_allowsCallsAndSms() {
        val rules = listOf(RuleSpec("0942", MatchType.PREFIX, Channel.ANY, enabled = false))
        assertFalse(FilterEngine.evaluate("09421234567", Channel.CALL, rules, emptyList()).blocked)
        assertFalse(FilterEngine.evaluate("09421234567", Channel.SMS, rules, emptyList()).blocked)
    }

    @Test
    fun unknownCall_blockedOnlyWhenOptionEnabled() {
        assertFalse(
            FilterEngine.evaluate(null, Channel.CALL, defaultRules, emptyList(), blockUnknown = false).blocked
        )
        assertTrue(
            FilterEngine.evaluate(null, Channel.CALL, defaultRules, emptyList(), blockUnknown = true).blocked
        )
        assertTrue(
            FilterEngine.evaluate("", Channel.CALL, defaultRules, emptyList(), blockUnknown = true).blocked
        )
    }

    @Test
    fun unknownSms_neverBlockedAsUnknown() {
        // گزینه «بلاک ناشناس» فقط برای تماس است
        assertFalse(
            FilterEngine.evaluate(null, Channel.SMS, defaultRules, emptyList(), blockUnknown = true).blocked
        )
    }

    @Test
    fun callOnlyRule_doesNotAffectSms() {
        val rules = listOf(RuleSpec("0942", MatchType.PREFIX, Channel.CALL))
        assertFalse(FilterEngine.evaluate("09421234567", Channel.SMS, rules, emptyList()).blocked)
        assertTrue(FilterEngine.evaluate("09421234567", Channel.CALL, rules, emptyList()).blocked)
    }

    @Test
    fun whitelistPrefix_allowsWholeRange() {
        val wl = listOf(RuleSpec("0912", MatchType.PREFIX, Channel.ANY))
        val rules = listOf(RuleSpec("09", MatchType.PREFIX, Channel.ANY))
        val v = FilterEngine.evaluate("09121234567", Channel.CALL, rules, wl)
        assertFalse(v.blocked)
        assertTrue(v.whitelisted)
    }
}
