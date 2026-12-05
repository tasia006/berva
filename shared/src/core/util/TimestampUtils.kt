package org.example.berva.core.util

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

object TimestampUtils {

    fun timestampToString(timestamp: Long): String {
        val zone = TimeZone.currentSystemDefault()
        val localDate = Instant.fromEpochMilliseconds(timestamp)
            .toLocalDateTime(zone)
            .date
        return localDate.format(
            LocalDate.Format {
                day()
                chars(" ")
                monthName(MonthNames.ENGLISH_ABBREVIATED)
                chars(" ")
                year()
            }
        )
    }

    fun nextDay(timestamp: Long = Clock.System.now().toEpochMilliseconds()) : Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun previousDay(timestamp: Long = Clock.System.now().toEpochMilliseconds()) : Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.minus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun startOfDay(timestamp: Long = Clock.System.now().toEpochMilliseconds()): Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun endOfDay(timestamp: Long = Clock.System.now().toEpochMilliseconds()): Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds() - 1
    }
}