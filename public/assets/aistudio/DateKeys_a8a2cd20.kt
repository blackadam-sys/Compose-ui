package com.fabulouslife.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateKeys {
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE
    fun today(): String = LocalDate.now().format(iso)
    fun date(date: LocalDate): String = date.format(iso)
    fun readableToday(): String = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
}
