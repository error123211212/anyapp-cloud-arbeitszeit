package de.anyapp.arbeitszeit.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.Duration
import java.time.DayOfWeek
import java.time.Month

enum class BookingKind { WORK_START, WORK_END, BREAK_START, BREAK_END }

data class Booking(
    val id: Long = 0,
    val kind: BookingKind,
    val timestamp: Instant,
    val localDate: LocalDate,
    val note: String = "",
    val deleted: Boolean = false,
    val changedAt: Instant = Instant.now(),
    val originId: Long? = null
)

data class CorrectionEntry(
    val id: Long = 0,
    val bookingId: Long,
    val changedAt: Instant,
    val reason: String,
    val previousKind: BookingKind?,
    val previousTimestamp: Instant?,
    val newKind: BookingKind?,
    val newTimestamp: Instant?
)

enum class AbsenceType { HOLIDAY, SICKNESS, VACATION, COMPENSATORY_TIME }

data class Absence(
    val id: Long = 0,
    val date: LocalDate,
    val type: AbsenceType,
    val creditedMinutes: Int,
    val note: String = ""
)

enum class ScheduleType { FLEXIBLE, FIXED, ROTATING, INDIVIDUAL }

data class WorkSchedule(
    val type: ScheduleType = ScheduleType.FIXED,
    val targetMinutesByWeekday: Map<DayOfWeek, Int> = DayOfWeek.entries.associateWith { 480 },
    val individualOverrides: Map<LocalDate, Int> = emptyMap(),
    val rotatingPattern: List<Int> = emptyList(),
    val patternAnchor: LocalDate = LocalDate.of(2024, 1, 1)
)

data class WorkInterval(val start: Instant, val end: Instant)
data class BreakInterval(val start: Instant, val end: Instant?)

data class WorkDayResult(
    val date: LocalDate,
    val workIntervals: List<WorkInterval>,
    val breaks: List<BreakInterval>,
    val workMinutes: Long,
    val targetMinutes: Int,
    val balanceMinutes: Long,
    val incomplete: Boolean,
    val duplicate: Boolean,
    val legalBreakWarning: String?
) {
    val overtimeMinutes: Long get() = balanceMinutes
}

object TimeCalculations {
    fun calculateDay(
        date: LocalDate,
        bookings: List<Booking>,
        schedule: WorkSchedule,
        absences: List<Absence> = emptyList(),
        nightAssignmentStartDay: Boolean = true,
        zone: ZoneId = ZoneId.of("Europe/Berlin")
    ): WorkDayResult {
        val dayStart = date.atStartOfDay(zone).toInstant()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
        val relevant = bookings.filter { !it.deleted &&
            (if (nightAssignmentStartDay) it.localDate == date
             else it.timestamp >= dayStart && it.timestamp < dayEnd)
        }.sortedBy { it.timestamp }

        val workIntervals = mutableListOf<WorkInterval>()
        val breaks = mutableListOf<BreakInterval>()
        var workStart: Instant? = null
        var breakStart: Instant? = null
        var incomplete = false
        var duplicate = false

        for (booking in relevant) {
            when (booking.kind) {
                BookingKind.WORK_START -> {
                    if (workStart != null) duplicate = true else workStart = booking.timestamp
                    breakStart?.let {
                        breaks += BreakInterval(it, booking.timestamp)
                        breakStart = null
                    }
                }
                BookingKind.WORK_END -> {
                    val start = workStart
                    if (start == null) duplicate = true
                    else if (booking.timestamp >= start) {
                        workIntervals += WorkInterval(start, booking.timestamp)
                        workStart = null
                    } else duplicate = true
                    breakStart?.let { breaks += BreakInterval(it, booking.timestamp); breakStart = null }
                }
                BookingKind.BREAK_START -> {
                    if (breakStart != null) duplicate = true
                    else if (workStart == null) duplicate = true
                    else breakStart = booking.timestamp
                }
                BookingKind.BREAK_END -> {
                    val start = breakStart
                    if (start == null) duplicate = true
                    else if (booking.timestamp >= start) {
                        breaks += BreakInterval(start, booking.timestamp)
                        breakStart = null
                    } else duplicate = true
                }
            }
        }
        if (workStart != null) incomplete = true
        if (breakStart != null) { breaks += BreakInterval(breakStart!!, null); incomplete = true }

        val elapsedWork = workIntervals.sumOf { maxOf(0, Duration.between(it.start, it.end).seconds) }
        val breakSeconds = breaks.mapNotNull { it.end?.let { end -> Duration.between(it.start, end).seconds.coerceAtLeast(0) } }.sum()
        val workMinutes = ((elapsedWork - breakSeconds) / 60).coerceAtLeast(0)

        val target = targetMinutes(date, schedule)
        val credited = absences.filter { it.date == date }.sumOf { it.creditedMinutes }
        val effectiveTarget = target + credited
        val warning = legalBreakWarning(workMinutes, breakSeconds / 60)
        return WorkDayResult(
            date = date,
            workIntervals = workIntervals,
            breaks = breaks,
            workMinutes = workMinutes,
            targetMinutes = effectiveTarget,
            balanceMinutes = workMinutes - effectiveTarget,
            incomplete = incomplete,
            duplicate = duplicate,
            legalBreakWarning = warning
        )
    }

    fun targetMinutes(date: LocalDate, schedule: WorkSchedule): Int =
        schedule.individualOverrides[date]
            ?: when (schedule.type) {
                ScheduleType.ROTATING -> {
                    if (schedule.rotatingPattern.isEmpty()) 0
                    else {
                        val days = java.time.temporal.ChronoUnit.DAYS.between(schedule.patternAnchor, date)
                        schedule.rotatingPattern[Math.floorMod(days, schedule.rotatingPattern.size.toLong()).toInt()]
                    }
                }
                ScheduleType.INDIVIDUAL -> schedule.individualOverrides[date] ?: 0
                else -> schedule.targetMinutesByWeekday[date.dayOfWeek] ?: 0
            }

    fun legalBreakWarning(workMinutes: Long, breakMinutes: Long): String? = when {
        workMinutes > 9 * 60 && breakMinutes < 45 -> "Mindestens 45 Minuten Pause erforderlich."
        workMinutes > 6 * 60 && breakMinutes < 30 -> "Mindestens 30 Minuten Pause erforderlich."
        else -> null
    }

    fun splitNightShift(
        start: Instant,
        end: Instant,
        zone: ZoneId = ZoneId.of("Europe/Berlin")
    ): Map<LocalDate, WorkInterval> {
        if (end <= start) return emptyMap()
        val result = mutableMapOf<LocalDate, WorkInterval>()
        var cursor = start
        while (cursor < end) {
            val local = java.time.ZonedDateTime.ofInstant(cursor, zone)
            val next = local.toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
            val segmentEnd = if (next < end) next else end
            val date = local.toLocalDate()
            val previous = result[date]
            result[date] = if (previous == null) WorkInterval(cursor, segmentEnd)
            else WorkInterval(previous.start, segmentEnd)
            cursor = segmentEnd
        }
        return result
    }

    fun overlapMinutes(a: WorkInterval, b: WorkInterval): Long =
        Duration.between(maxOf(a.start, b.start), minOf(a.end, b.end)).seconds.coerceAtLeast(0) / 60
}
