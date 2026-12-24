package de.anyapp.arbeitszeit.domain

import java.time.LocalDate
import java.time.Month

object NrwHolidays {
    fun of(year: Int): Map<LocalDate, String> {
        val easter = easterSunday(year)
        val result = mutableMapOf(
            LocalDate.of(year, 1, 1) to "Neujahr",
            easter.plusDays(1) to "Ostermontag",
            LocalDate.of(year, 5, 1) to "Tag der Arbeit",
            easter.plusDays(39) to "Christi Himmelfahrt",
            easter.plusDays(50) to "Pfingstmontag",
            LocalDate.of(year, 10, 3) to "Tag der Deutschen Einheit",
            LocalDate.of(year, 11, 1) to "Allerheiligen",
            LocalDate.of(year, 12, 25) to "1. Weihnachtstag",
            LocalDate.of(year, 12, 26) to "2. Weihnachtstag"
        )
        val corpusChristi = easter.plusDays(60)
        result[corpusChristi] = "Fronleichnam"
        return result
    }

    fun easterSunday(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }

    fun isHoliday(date: LocalDate): Boolean = of(date.year).containsKey(date)
}
