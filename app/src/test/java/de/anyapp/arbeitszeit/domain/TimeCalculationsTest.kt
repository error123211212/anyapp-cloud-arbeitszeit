package de.anyapp.arbeitszeit.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.*

class TimeCalculationsTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private val date = LocalDate.of(2026, 1, 5)
    private val schedule = WorkSchedule(
        targetMinutesByWeekday = mapOf(DayOfWeek.MONDAY to 480)
    )

    private fun instant(hour: Int, minute: Int = 0, date: LocalDate = this.date) =
        date.atTime(hour, minute).atZone(zone).toInstant()

    @Test fun normalDay() {
        val result = TimeCalculations.calculateDay(date, listOf(
            Booking(kind = BookingKind.WORK_START, timestamp = instant(8), localDate = date),
            Booking(kind = BookingKind.WORK_END, timestamp = instant(17), localDate = date)
        ), schedule)
        assertEquals(540, result.workMinutes)
        assertEquals(60, result.balanceMinutes)
        assertFalse(result.incomplete)
    }

    @Test fun multipleBlocksAndBreak() {
        val result = TimeCalculations.calculateDay(date, listOf(
            Booking(kind = BookingKind.WORK_START, timestamp = instant(8), localDate = date),
            Booking(kind = BookingKind.BREAK_START, timestamp = instant(12), localDate = date),
            Booking(kind = BookingKind.BREAK_END, timestamp = instant(12, 30), localDate = date),
            Booking(kind = BookingKind.WORK_END, timestamp = instant(17), localDate = date)
        ), schedule)
        assertEquals(510, result.workMinutes)
        assertFalse(result.legalBreakWarning?.isNotEmpty() == true)
    }

    @Test fun incompleteAndDuplicateAreDetected() {
        val result = TimeCalculations.calculateDay(date, listOf(
            Booking(kind = BookingKind.WORK_START, timestamp = instant(8), localDate = date)
        ), schedule)
        assertTrue(result.incomplete)
        val duplicate = TimeCalculations.calculateDay(date, listOf(
            Booking(kind = BookingKind.WORK_START, timestamp = instant(8), localDate = date),
            Booking(kind = BookingKind.WORK_START, timestamp = instant(9), localDate = date),
            Booking(kind = BookingKind.WORK_END, timestamp = instant(17), localDate = date)
        ), schedule)
        assertTrue(duplicate.duplicate)
    }

    @Test fun nightShiftSplitAtMidnight() {
        val start = LocalDate.of(2026, 1, 5).atTime(22, 0).atZone(zone).toInstant()
        val end = LocalDate.of(2026, 1, 6).atTime(6, 0).atZone(zone).toInstant()
        val split = TimeCalculations.splitNightShift(start, end, zone)
        assertEquals(120, Duration.between(split[LocalDate.of(2026,1,5)]!!.start, split[LocalDate.of(2026,1,5)]!!.end).toMinutes())
        assertEquals(360, Duration.between(split[LocalDate.of(2026,1,6)]!!.start, split[LocalDate.of(2026,1,6)]!!.end).toMinutes())
    }

    @Test fun summerAndWinterTimeUseInstantIntervals() {
        val summerDate = LocalDate.of(2026, 3, 29)
        val start = summerDate.atTime(2, 0).atZone(zone).toInstant()
        val end = summerDate.atTime(4, 0).atZone(zone).toInstant()
        assertEquals(60, Duration.between(start, end).toMinutes())
        val winterDate = LocalDate.of(2026, 10, 25)
        val winterStart = winterDate.atTime(2, 0).atZone(zone).withEarlierOffsetAtOverlap().toInstant()
        val winterEnd = winterDate.atTime(3, 0).atZone(zone).withLaterOffsetAtOverlap().toInstant()
        assertTrue(Duration.between(winterStart, winterEnd).toMinutes() in 59..61)
    }

    @Test fun individualAndRotatingTargets() {
        val individual = WorkSchedule(type = ScheduleType.INDIVIDUAL, individualOverrides = mapOf(date to 375))
        assertEquals(375, TimeCalculations.targetMinutes(date, individual))
        val rotating = WorkSchedule(
            type = ScheduleType.ROTATING,
            rotatingPattern = listOf(480, 300, 0),
            patternAnchor = date
        )
        assertEquals(480, TimeCalculations.targetMinutes(date, rotating))
        assertEquals(300, TimeCalculations.targetMinutes(date.plusDays(1), rotating))
    }

    @Test fun vacationAndIllnessCredits() {
        val result = TimeCalculations.calculateDay(
            date,
            emptyList(),
            schedule,
            listOf(Absence(date = date, type = AbsenceType.VACATION, creditedMinutes = 480))
        )
        assertEquals(480, result.targetMinutes)
        assertEquals(-480, result.balanceMinutes)
    }

    @Test fun nrwHolidays() {
        assertTrue(NrwHolidays.isHoliday(LocalDate.of(2026, 1, 1)))
        assertEquals("Fronleichnam", NrwHolidays.of(2026)[LocalDate.of(2026, 6, 4)])
    }

    @Test fun legalBreakMinimum() {
        assertNotNull(TimeCalculations.legalBreakWarning(390, 29))
        assertNotNull(TimeCalculations.legalBreakWarning(550, 44))
        assertNull(TimeCalculations.legalBreakWarning(390, 30))
    }

    @Test fun conflictResolverUsesLatestRevision() {
        val now = Instant.parse("2026-01-01T10:00:00Z")
        val old = SyncRecord(Booking(kind = BookingKind.WORK_START, timestamp = now, localDate = date), now, ChangeSource.LOCAL, "a")
        val remote = SyncRecord(old.data.copy(note = "cloud"), now.plusSeconds(60), ChangeSource.CLOUD, "a")
        assertEquals("cloud", ConflictResolver.lastWriterWins(old, remote).data.note)
        assertEquals(1, ConflictResolver.mergeBookings(listOf(old), listOf(remote)).size)
    }
}
