package com.matchdaymedia.app.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object UkDateTimeFormatter {
    private val ukZone = ZoneId.of("Europe/London")
    private val isoDate = DateTimeFormatter.ISO_LOCAL_DATE
    private val ukDate = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val ukTime = DateTimeFormatter.ofPattern("HH:mm")
    private val acceptedDateFormats = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("d/M/yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yy"),
        DateTimeFormatter.ofPattern("d/M/yy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("d-M-yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yy"),
        DateTimeFormatter.ofPattern("d-M-yy"),
    )
    private val acceptedDateTimeFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
        DateTimeFormatter.ofPattern("d/M/yyyy HH:mm"),
        DateTimeFormatter.ofPattern("dd/MM/yy HH:mm"),
        DateTimeFormatter.ofPattern("d/M/yy HH:mm"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"),
        DateTimeFormatter.ofPattern("d-M-yyyy HH:mm"),
        DateTimeFormatter.ofPattern("dd-MM-yy HH:mm"),
        DateTimeFormatter.ofPattern("d-M-yy HH:mm"),
    )

    fun defaultIsoDateToday(): String = LocalDate.now(ukZone).format(isoDate)
    fun defaultKickoff(): String = "14:00"

    fun toUkDateDisplay(input: String): String {
        val parsed = acceptedDateFormats.firstNotNullOfOrNull { formatter ->
            runCatching { LocalDate.parse(input.trim(), formatter) }.getOrNull()
        } ?: return input
        return parsed.format(ukDate)
    }

    fun toStorageIsoDate(input: String): String {
        val parsed = acceptedDateFormats.firstNotNullOfOrNull { formatter ->
            runCatching { LocalDate.parse(input.trim(), formatter) }.getOrNull()
        } ?: return input
        return parsed.format(isoDate)
    }

    fun toUkTimeDisplay(input: String): String {
        val parsed = runCatching { LocalTime.parse(input.trim(), ukTime) }.getOrNull() ?: return input
        return parsed.format(ukTime)
    }

    fun toEpochMillis(dateInput: String, timeInput: String? = null): Long? {
        val normalizedInput = normalize(dateInput)
        if (normalizedInput.isBlank()) return null

        val datePart = DATE_REGEX.find(normalizedInput)?.value ?: normalizedInput
        val inlineTime = TIME_REGEX.find(normalizedInput)?.value
        val fallbackTime = timeInput?.trim().orEmpty()
        val resolvedTime = inlineTime ?: fallbackTime
        val combined = if (resolvedTime.isBlank()) datePart else "$datePart $resolvedTime"

        acceptedDateTimeFormats.firstNotNullOfOrNull { formatter ->
            runCatching { LocalDateTime.parse(combined, formatter) }.getOrNull()
        }?.let { dateTime ->
            return dateTime.atZone(ukZone).toInstant().toEpochMilli()
        }

        val date = acceptedDateFormats.firstNotNullOfOrNull { formatter ->
            runCatching { LocalDate.parse(datePart, formatter) }.getOrNull()
        } ?: return null
        val time = runCatching { LocalTime.parse(resolvedTime.ifBlank { "00:00" }, ukTime) }
            .getOrElse { LocalTime.MIDNIGHT }

        return date.atTime(time).atZone(ukZone).toInstant().toEpochMilli()
    }

    private fun normalize(value: String): String {
        return value.replace('\n', ' ').replace(Regex("\\s+"), " ").trim()
    }

    private val DATE_REGEX =
        Regex("""\b\d{1,2}[/-]\d{1,2}[/-]\d{2,4}\b|\b\d{1,2}\s+[A-Za-z]{3,9}\s+\d{2,4}\b""")
    private val TIME_REGEX = Regex("""\b\d{1,2}:\d{2}\b""")
}
