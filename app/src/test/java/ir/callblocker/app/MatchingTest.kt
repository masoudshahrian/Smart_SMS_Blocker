package ir.callblocker.app

import ir.callblocker.app.core.Matching
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchingTest {

    @Test
    fun normalize_supportedFormats() {
        assertEquals("09421234567", Matching.normalize("09421234567"))
        assertEquals("09421234567", Matching.normalize("+989421234567"))
        assertEquals("09421234567", Matching.normalize("00989421234567"))
        assertEquals("09421234567", Matching.normalize("989421234567"))
        assertEquals("09421234567", Matching.normalize("+98 942 123 4567"))
        assertEquals("09421234567", Matching.normalize("0942-123-4567"))
    }

    @Test
    fun normalize_persianAndArabicDigits() {
        assertEquals("09421234567", Matching.normalize("۰۹۴۲۱۲۳۴۵۶۷"))
        assertEquals("09421234567", Matching.normalize("٠٩٤٢١٢٣٤٥٦٧"))
    }

    @Test
    fun normalize_edgeCases() {
        assertEquals("", Matching.normalize(""))
        assertEquals("", Matching.normalize("abc"))
        assertEquals("12345", Matching.normalize("12345"))
        // «98» فقط وقتی پیش‌شماره کشور است که طول کل ۱۲ رقم باشد
        assertEquals("98123", Matching.normalize("98123"))
    }

    @Test
    fun validEntry_rules() {
        assertTrue(Matching.validEntry("0942"))
        assertTrue(Matching.validEntry("942"))
        assertTrue(Matching.validEntry("+989421234567"))
        assertFalse(Matching.validEntry("09"))
        assertFalse(Matching.validEntry("12"))
        assertFalse(Matching.validEntry("سلام"))
    }
}
