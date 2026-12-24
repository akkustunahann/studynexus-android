package com.example.ctis487_project.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateUtil {
    private val fmt = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH)
    private val full = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    fun today(): Long = LocalDate.now().toEpochDay()
    fun monday(epoch: Long = today()): Long = LocalDate.ofEpochDay(epoch)
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay()
    fun span(week: Long): String = "${short(week)} – ${full(week + 6)}"
    fun short(epoch: Long): String = LocalDate.ofEpochDay(epoch).format(fmt)
    fun full(epoch: Long): String = LocalDate.ofEpochDay(epoch).format(full)
    fun dayOfWeek(epoch: Long): Int = LocalDate.ofEpochDay(epoch).dayOfWeek.value
    fun dayName(day: Int): String = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        .getOrElse(day - 1) { "Mon" }
}
