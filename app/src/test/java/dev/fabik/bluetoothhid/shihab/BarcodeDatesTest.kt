package dev.fabik.bluetoothhid.shihab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

class BarcodeDatesTest {
    private val arabic = Locale.forLanguageTag("ar-u-nu-latn")
    private val formatter = BarcodeDates.PickerFormatter()

    private fun utcMillis(y: Int, m: Int, d: Int) =
        LocalDate.of(y, m, d).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    @Test
    fun monthTitlesUseLevantineNames() {
        assertEquals("تشرين الأول 2026", formatter.formatMonthYear(utcMillis(2026, 10, 1), arabic))
        assertEquals("كانون الثاني 2027", formatter.formatMonthYear(utcMillis(2027, 1, 1), arabic))
    }

    @Test
    fun selectedDatesUseLevantineNamesAndUtcDay() {
        // The picker's millis are UTC midnights: the day must not shift with the phone's time zone.
        assertEquals("13 تشرين الأول 2026", formatter.formatDate(utcMillis(2026, 10, 13), arabic, false))
        assertEquals("1 آب 2026", formatter.formatDate(utcMillis(2026, 8, 1), arabic, true))
    }

    @Test
    fun nothingSelectedIsNull() {
        assertNull(formatter.formatDate(null, arabic, false))
        assertNull(formatter.formatMonthYear(null, arabic))
    }
}
