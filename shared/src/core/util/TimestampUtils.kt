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
import org.example.berva.core.domain.model.AppLanguage
import kotlin.time.Clock
import kotlin.time.Instant

object TimestampUtils {

    fun now(): Long = Clock.System.now().toEpochMilliseconds()

    fun zone(): TimeZone = TimeZone.currentSystemDefault()

    fun date(timestamp: Long, zone: TimeZone): LocalDate = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date

    fun isToday(timestamp: Long): Boolean = startOfDay(timestamp) == startOfDay(now())

    fun startOfDay(timestamp: Long = now()): Long {
        val zone = zone()
        val date = date(timestamp, zone)
        return date.atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun endOfDay(timestamp: Long = now()): Long {
        val zone = zone()
        val date = date(timestamp, zone)
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds() - 1
    }

    fun nextDay(timestamp: Long = now()) : Long {
        val zone = zone()
        val date = date(timestamp, zone)
        return date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun previousDay(timestamp: Long = now()) : Long {
        val zone = zone()
        val date = date(timestamp, zone)
        return date.minus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
    }


    fun isCurrentWeek(timestamp: Long): Boolean = startOfWeek(timestamp) == startOfWeek(now())

    fun currentDayOfWeekIndex(): Int {
        val zone = zone()
        return Instant.fromEpochMilliseconds(now()).toLocalDateTime(zone).date.dayOfWeek.ordinal
    }

    fun startOfWeek(timestamp: Long = now()): Long {
        val zone = zone()
        val localDate = date(timestamp, zone)
        val daysFromMonday = localDate.dayOfWeek.ordinal
        val monday = localDate.minus(daysFromMonday, DateTimeUnit.DAY)
        return monday.atStartOfDayIn(zone).toEpochMilliseconds()
    }

    fun endOfWeek(timestamp: Long = now()): Long {
        val zone = zone()
        val monday = Instant.fromEpochMilliseconds(startOfWeek(timestamp)).toLocalDateTime(zone).date
        val sunday = monday.plus(6, DateTimeUnit.DAY)
        return endOfDay(sunday.atStartOfDayIn(zone).toEpochMilliseconds())
    }


    private val RUSSIAN_MONTHS = MonthNames(
        listOf("Янв", "Февр", "Мар", "Апр", "Мая", "Июн", "Июл", "Авг", "Сент", "Окт", "Нояб", "Дек")
    )
    private val BELARUSIAN_MONTHS = MonthNames(
        listOf("Студз", "Лют", "Сак", "Крас", "Траў", "Чэрв", "Ліп", "Жнів", "Вер", "Кастр", "Ліст", "Снеж")
    )

    private val RUSSIAN_DAYS_OF_WEEK = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
    private val BELARUSIAN_DAYS_OF_WEEK = listOf("ПН", "АЎ", "СР", "ЧЦ", "ПТ", "СБ", "НД")
    private val ENGLISH_DAYS_OF_WEEK = listOf("M", "T", "W", "T", "F", "S", "S")

    fun shortDayOfWeekNames(language: AppLanguage? = null): List<String> {
        val currentLang = language ?: AppLanguage.fromSystemLocale()
        return when (currentLang) {
            AppLanguage.RUSSIAN -> RUSSIAN_DAYS_OF_WEEK
            AppLanguage.BELARUSIAN -> BELARUSIAN_DAYS_OF_WEEK
            AppLanguage.ENGLISH -> ENGLISH_DAYS_OF_WEEK
        }
    }

    fun timestampToString(timestamp: Long, language: AppLanguage? = null): String {
        val zone = zone()
        val localDate = Instant.fromEpochMilliseconds(timestamp)
            .toLocalDateTime(zone)
            .date
        val currentLang = language ?: AppLanguage.fromSystemLocale()
        val monthNames = when (currentLang) {
            AppLanguage.RUSSIAN -> RUSSIAN_MONTHS
            AppLanguage.BELARUSIAN -> BELARUSIAN_MONTHS
            AppLanguage.ENGLISH -> MonthNames.ENGLISH_ABBREVIATED
        }
        return localDate.format(
            LocalDate.Format {
                day()
                chars(" ")
                monthName(monthNames)
                chars(". ")
                year()
            }
        )
    }

//  just for calendar:

//    from local time to utc
    fun utcMidnightFromLocal(localTimestamp: Long): Long {
        val zone = zone()
        val localDate = Instant.fromEpochMilliseconds(localTimestamp).toLocalDateTime(zone).date
        return localDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    }

//    from utc to local time
    fun localStartOfDayFromUtc(utcTimestamp: Long): Long {
        val utcDate = Instant.fromEpochMilliseconds(utcTimestamp).toLocalDateTime(TimeZone.UTC).date
        val zone = zone()
        return utcDate.atStartOfDayIn(zone).toEpochMilliseconds()
    }

}