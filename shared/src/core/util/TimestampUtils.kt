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

    fun now(): Long = Clock.System.now().toEpochMilliseconds()

    fun isToday(timestamp: Long): Boolean = startOfDay(timestamp) == startOfDay(now())

    fun startOfDay(timestamp: Long = now()): Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun endOfDay(timestamp: Long = now()): Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds() - 1
    }

    fun nextDay(timestamp: Long = now()) : Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun previousDay(timestamp: Long = now()) : Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.minus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
    }


    fun isCurrentWeek(timestamp: Long): Boolean = startOfWeek(timestamp) == startOfWeek(now())

    fun currentDayOfWeekIndex(): Int {
        val zone = TimeZone.currentSystemDefault()
        return Instant.fromEpochMilliseconds(now()).toLocalDateTime(zone).date.dayOfWeek.ordinal
    }

    fun startOfWeek(timestamp: Long = now()): Long {
        val zone = TimeZone.currentSystemDefault()
        val localDate = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        val daysFromMonday = localDate.dayOfWeek.ordinal
        val monday = localDate.minus(daysFromMonday, DateTimeUnit.DAY)
        return monday.atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun endOfWeek(timestamp: Long = now()): Long {
        val zone = TimeZone.currentSystemDefault()
        val monday = Instant.fromEpochMilliseconds(startOfWeek(timestamp)).toLocalDateTime(zone).date
        val sunday = monday.plus(6, DateTimeUnit.DAY)
        return endOfDay(sunday.atStartOfDayIn(zone).toEpochMilliseconds())
    }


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

//  just for calendar:

//    from local time to utc
    fun utcMidnightFromLocal(localTimestamp: Long): Long {
        val zone = TimeZone.currentSystemDefault()
        val localDate = Instant.fromEpochMilliseconds(localTimestamp).toLocalDateTime(zone).date
        return localDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    }

//    from utc to local time
    fun localStartOfDayFromUtc(utcTimestamp: Long): Long {
        val utcDate = Instant.fromEpochMilliseconds(utcTimestamp).toLocalDateTime(TimeZone.UTC).date
        val zone = TimeZone.currentSystemDefault()
        return utcDate.atStartOfDayIn(zone).toEpochMilliseconds()
    }

}