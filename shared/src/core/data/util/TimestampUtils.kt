package org.example.berva.core.data.util

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

object TimestampUtils {
    fun startOfDay(timestamp: Long = Clock.System.now().toEpochMilliseconds()): Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.atStartOfDayIn(zone).toEpochMilliseconds()
    }

    //
    fun endOfDay(timestamp: Long = Clock.System.now().toEpochMilliseconds()): Long {
        val zone = TimeZone.currentSystemDefault()
        val date = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds() - 1
    }
}