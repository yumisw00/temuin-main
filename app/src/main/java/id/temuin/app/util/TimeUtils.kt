package id.temuin.app.util

import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object TimeUtils {

    private val JAKARTA_ZONE = ZoneId.of("Asia/Jakarta")
    private val INDONESIA_LOCALE = Locale("id", "ID")

    private val DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIA_LOCALE)
    private val DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm 'WIB'", INDONESIA_LOCALE)

    fun parseInstant(isoString: String): Instant? {
        return try {
            OffsetDateTime.parse(isoString).toInstant()
        } catch (_: Exception) {
            try {
                Instant.parse(isoString)
            } catch (_: Exception) {
                null
            }
        }
    }

    /**
     * Menghasilkan teks waktu relatif bahasa Indonesia:
     * - < 1 menit: "Baru saja"
     * - < 60 menit: "X menit lalu"
     * - < 24 jam: "X jam lalu"
     * - Kemarin: "Kemarin"
     * - 2..6 hari: "X hari lalu"
     * - >= 7 hari: "d MMM yyyy"
     */
    fun formatRelativeTime(isoString: String, now: Instant = Instant.now()): String {
        val instant = parseInstant(isoString) ?: return isoString
        val duration = Duration.between(instant, now)
        val seconds = duration.seconds

        if (seconds < 60) return "Baru saja"
        val minutes = seconds / 60
        if (minutes < 60) return "$minutes menit lalu"

        val hours = minutes / 60
        if (hours < 24) return "$hours jam lalu"

        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        val nowZoned = now.atZone(JAKARTA_ZONE)
        val days = ChronoUnit.DAYS.between(zonedDateTime.toLocalDate(), nowZoned.toLocalDate())

        return when {
            days == 1L -> "Kemarin"
            days in 2..6 -> "$days hari lalu"
            else -> zonedDateTime.format(DATE_FORMATTER)
        }
    }

    /**
     * Menghasilkan teks waktu relatif deskriptif dalam minggu/bulan/tahun:
     * - < 1 menit: "baru saja"
     * - < 60 menit: "X menit lalu"
     * - < 24 jam: "X jam lalu"
     * - Kemarin: "kemarin"
     * - 2..6 hari: "X hari lalu"
     * - 7..29 hari: "X minggu lalu"
     * - 30..364 hari: "X bulan lalu"
     * - >= 365 hari: "X tahun lalu"
     */
    fun formatRelativeTimeDescriptive(isoString: String, now: Instant = Instant.now()): String {
        val instant = parseInstant(isoString) ?: return isoString
        val duration = Duration.between(instant, now)
        val seconds = duration.seconds

        if (seconds < 60) return "baru saja"
        val minutes = seconds / 60
        if (minutes < 60) return "$minutes menit lalu"

        val hours = minutes / 60
        if (hours < 24) return "$hours jam lalu"

        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        val nowZoned = now.atZone(JAKARTA_ZONE)
        val days = ChronoUnit.DAYS.between(zonedDateTime.toLocalDate(), nowZoned.toLocalDate())

        return when {
            days == 1L -> "kemarin"
            days in 2..6 -> "$days hari lalu"
            days in 7..29 -> "${days / 7} minggu lalu"
            days in 30..364 -> "${days / 30} bulan lalu"
            else -> "${days / 365} tahun lalu"
        }
    }

    /**
     * Menghasilkan teks waktu relatif singkat untuk notifikasi (misal: "15m", "1j", "2h", "3h"):
     * - < 1 menit: "1m"
     * - < 60 menit: "${minutes}m"
     * - < 24 jam: "${hours}j"
     * - 1..6 hari: "${days}h"
     * - >= 7 hari: "d MMM"
     */
    fun formatShortRelativeTime(isoString: String, now: Instant = Instant.now()): String {
        val instant = parseInstant(isoString) ?: return isoString
        val duration = Duration.between(instant, now)
        val seconds = duration.seconds

        if (seconds < 60) return "1m"
        val minutes = seconds / 60
        if (minutes < 60) return "${minutes}m"

        val hours = minutes / 60
        if (hours < 24) return "${hours}j"

        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        val nowZoned = now.atZone(JAKARTA_ZONE)
        val days = ChronoUnit.DAYS.between(zonedDateTime.toLocalDate(), nowZoned.toLocalDate())

        return when {
            days in 1..6 -> "${days}h"
            else -> zonedDateTime.format(DATE_FORMATTER)
        }
    }

    /**
     * Menghasilkan format tanggal lengkap bahasa Indonesia:
     * Contoh: "20 Okt 2023, 08:30 WIB"
     */
    fun formatDateTime(isoString: String): String {
        val instant = parseInstant(isoString) ?: return isoString
        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        return zonedDateTime.format(DATE_TIME_FORMATTER)
    }

    /**
     * Format tanggal dari epoch millis ke "d MMM yyyy"
     * Contoh: "20 Okt 2023"
     */
    fun formatDate(millis: Long): String {
        val instant = Instant.ofEpochMilli(millis)
        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        return zonedDateTime.format(DATE_FORMATTER)
    }

    /**
     * Format jam dan menit ke "HH:mm WIB"
     * Contoh: "08:30 WIB"
     */
    fun formatTime(hour: Int, minute: Int): String {
        val formattedHour = hour.toString().padStart(2, '0')
        val formattedMinute = minute.toString().padStart(2, '0')
        return "$formattedHour:$formattedMinute WIB"
    }

    /**
     * Menggabungkan tanggal dan jam menjadi ISO-8601 string dengan timezone Jakarta (+07:00)
     */
    fun toIsoOffsetString(dateMillis: Long, hour: Int, minute: Int): String {
        val instant = Instant.ofEpochMilli(dateMillis)
        val localDate = instant.atZone(JAKARTA_ZONE).toLocalDate()
        val localTime = java.time.LocalTime.of(hour, minute, 0)
        val zonedDateTime = java.time.ZonedDateTime.of(localDate, localTime, JAKARTA_ZONE)
        return zonedDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    }

    /**
     * Menghasilkan format jam saja: "HH:mm WIB"
     */
    fun formatTimeOnly(isoString: String): String {
        val instant = parseInstant(isoString) ?: return isoString
        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        return zonedDateTime.format(DateTimeFormatter.ofPattern("HH:mm 'WIB'", INDONESIA_LOCALE))
    }

    /**
     * Menghasilkan format jam saja untuk chat: "HH:mm"
     */
    fun formatChatTime(isoString: String): String {
        val instant = parseInstant(isoString) ?: return isoString
        val zonedDateTime = instant.atZone(JAKARTA_ZONE)
        return zonedDateTime.format(DateTimeFormatter.ofPattern("HH:mm", INDONESIA_LOCALE))
    }

    /**
     * Menghitung sisa detik dari sekarang ke waktu target
     */
    fun getSecondsUntil(isoString: String): Long {
        val target = parseInstant(isoString) ?: return 0
        val now = Instant.now()
        return Duration.between(now, target).seconds.coerceAtLeast(0)
    }
}
