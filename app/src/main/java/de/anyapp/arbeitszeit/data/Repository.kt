package de.anyapp.arbeitszeit.data

import android.content.Context
import androidx.room.withTransaction
import de.anyapp.arbeitszeit.data.local.*
import de.anyapp.arbeitszeit.domain.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class Repository(private val db: AppDatabase) {
    val bookings: Flow<List<Booking>> = db.bookings().observeAll().map { list ->
        list.map { Booking(it.id, it.kind, it.timestamp, it.localDate, it.note, it.deleted, it.changedAt, it.originId) }
    }
    val corrections: Flow<List<CorrectionEntry>> = db.corrections().observeAll().map { list ->
        list.map { CorrectionEntry(it.id, it.bookingId, it.changedAt, it.reason, it.previousKind, it.previousTimestamp, it.newKind, it.newTimestamp) }
    }
    val absences: Flow<List<Absence>> = db.absences().observeAll().map { list ->
        list.map { Absence(it.id, it.date, it.type, it.creditedMinutes, it.note) }
    }

    suspend fun addBooking(kind: BookingKind, timestamp: Instant, zone: ZoneId = ZoneId.of("Europe/Berlin"), note: String = ""): Long =
        db.bookings().insert(BookingEntity(
            kind = kind,
            timestamp = timestamp,
            localDate = timestamp.atZone(zone).toLocalDate(),
            note = note,
            changedAt = Instant.now()
        ))

    suspend fun correctBooking(
        id: Long,
        previousKind: BookingKind,
        previousTimestamp: Instant,
        newKind: BookingKind,
        newTimestamp: Instant,
        reason: String
    ) {
        val now = Instant.now()
        db.corrections().insert(CorrectionEntity(
            bookingId = id,
            changedAt = now,
            reason = reason,
            previousKind = previousKind,
            previousTimestamp = previousTimestamp,
            newKind = newKind,
            newTimestamp = newTimestamp
        ))
        val existing = db.bookings().getAllIncludingDeleted().firstOrNull { it.id == id } ?: return
        db.bookings().update(existing.copy(
            kind = newKind,
            timestamp = newTimestamp,
            localDate = newTimestamp.atZone(ZoneId.of("Europe/Berlin")).toLocalDate(),
            changedAt = now,
            originId = existing.originId ?: existing.id
        ))
    }

    suspend fun deleteBooking(id: Long) =
        db.bookings().softDelete(id, Instant.now().toEpochMilli())

    suspend fun addAbsence(date: LocalDate, type: AbsenceType, minutes: Int, note: String = "") =
        db.absences().insert(AbsenceEntity(date = date, type = type, creditedMinutes = minutes, note = note))

    suspend fun rawBookings(): List<BookingEntity> = db.bookings().getAllIncludingDeleted()
    suspend fun rawCorrections(): List<CorrectionEntity> = db.corrections().getAll()
    suspend fun rawAbsences(): List<AbsenceEntity> = db.absences().getAll()
    suspend fun restoreBackup(document: BackupDocument) {
        withTransaction(db) {
            db.clearAllTables()
            document.bookings.forEach { db.bookings().insert(it.copy(id = 0)) }
            document.corrections.forEach { db.corrections().insert(it.copy(id = 0)) }
            document.absences.forEach { db.absences().insert(it.copy(id = 0)) }
        }
    }
}
