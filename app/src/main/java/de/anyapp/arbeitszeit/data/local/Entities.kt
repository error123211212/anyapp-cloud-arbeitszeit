package de.anyapp.arbeitszeit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import de.anyapp.arbeitszeit.domain.AbsenceType
import de.anyapp.arbeitszeit.domain.BookingKind
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: BookingKind,
    val timestamp: Instant,
    val localDate: LocalDate,
    val note: String = "",
    val deleted: Boolean = false,
    val changedAt: Instant,
    val originId: Long? = null,
    val revision: String = java.util.UUID.randomUUID().toString()
)

@Entity(tableName = "corrections")
data class CorrectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: Long,
    val changedAt: Instant,
    val reason: String,
    val previousKind: BookingKind?,
    val previousTimestamp: Instant?,
    val newKind: BookingKind?,
    val newTimestamp: Instant?
)

@Entity(tableName = "absences")
data class AbsenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val type: AbsenceType,
    val creditedMinutes: Int,
    val note: String = ""
)
