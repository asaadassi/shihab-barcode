package dev.fabik.bluetoothhid.shihab

import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.ExperimentalMaterial3Api
import app.shihab.shared.locale.ShihabDates
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Scan dates on screen: in Arabic the Levantine month names and 0-9 digits from the shared table
 * ("13 تشرين الأول 2026 14:05", the time isolated left to right); in English the phone's short format, as upstream.
 * Always the phone's own time zone, since a scan time is local to the person scanning.
 */
object BarcodeDates {
    private val time = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

    private fun arabic() = Locale.getDefault().language == "ar"

    fun dateTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val instant = Instant.ofEpochMilli(millis)
        if (!arabic()) return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
            .withLocale(Locale.getDefault()).withZone(zone).format(instant)
        return "${ShihabDates.longDate(millis / 1000, zone)} \u2066${time.withZone(zone).format(instant)}\u2069"
    }

    fun date(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        if (!arabic()) return DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
            .withLocale(Locale.getDefault()).withZone(zone).format(Instant.ofEpochMilli(millis))
        return ShihabDates.longDate(millis / 1000, zone)
    }

    /**
     * The Material date picker's month titles and selected dates. Its own Arabic formatter writes Egyptian month
     * names ("أكتوبر"); in Arabic these come from the shared Levantine table instead ("تشرين الأول 2026"), in English
     * the picker's default. The picker's millis are UTC midnights, so they are read in UTC.
     * Belongs in shihab-android next to ShihabDates (see the report of audit L-133); kept here until it moves there.
     */
    @OptIn(ExperimentalMaterial3Api::class)
    class PickerFormatter : DatePickerFormatter {
        private val fallback by lazy { DatePickerDefaults.dateFormatter() }

        override fun formatMonthYear(monthMillis: Long?, locale: Locale): String? {
            if (monthMillis == null) return null
            if (locale.language != "ar") return fallback.formatMonthYear(monthMillis, locale)
            val d = Instant.ofEpochMilli(monthMillis).atZone(ZoneOffset.UTC).toLocalDate()
            return "${ShihabDates.MONTHS[d.monthValue - 1]} ${d.year}"
        }

        override fun formatDate(dateMillis: Long?, locale: Locale, forContentDescription: Boolean): String? {
            if (dateMillis == null) return null
            if (locale.language != "ar") return fallback.formatDate(dateMillis, locale, forContentDescription)
            return ShihabDates.longDate(dateMillis / 1000, ZoneOffset.UTC)
        }
    }
}
