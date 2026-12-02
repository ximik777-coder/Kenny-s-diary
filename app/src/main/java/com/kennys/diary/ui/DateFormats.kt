package com.kennys.diary.ui

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ruLocale: Locale = Locale("ru")

private val fullDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)

private val shortDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy", ruLocale)

private val monthFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("LLLL yyyy", ruLocale)

fun formatFullDate(date: LocalDate): String =
    fullDateFormatter.format(date).replaceFirstChar { it.uppercase(ruLocale) }

fun formatShortDate(date: LocalDate): String = shortDateFormatter.format(date)

fun formatMonth(month: YearMonth): String =
    monthFormatter.format(month).replaceFirstChar { it.uppercase(ruLocale) }

fun formatEpochDay(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)
