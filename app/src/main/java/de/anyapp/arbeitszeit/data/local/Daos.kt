package de.anyapp.arbeitszeit.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE deleted = 0 ORDER BY timestamp")
    fun observeAll(): Flow<List<BookingEntity>>
    @Query("SELECT * FROM bookings WHERE deleted = 0 AND timestamp >= :fromMillis AND timestamp < :toMillis ORDER BY timestamp")
    suspend fun inRangeMillis(fromMillis: Long, toMillis: Long): List<BookingEntity>
    @Query("SELECT * FROM bookings ORDER BY timestamp")
    suspend fun getAllIncludingDeleted(): List<BookingEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BookingEntity): Long
    @Update suspend fun update(entity: BookingEntity)
    @Query("UPDATE bookings SET deleted = 1, changedAt = :changedAt WHERE id = :id")
    suspend fun softDelete(id: Long, changedAt: Long)
}

@Dao
interface CorrectionDao {
    @Query("SELECT * FROM corrections ORDER BY changedAt DESC")
    fun observeAll(): Flow<List<CorrectionEntity>>
    @Query("SELECT * FROM corrections ORDER BY changedAt")
    suspend fun getAll(): List<CorrectionEntity>
    @Insert suspend fun insert(entity: CorrectionEntity): Long
}

@Dao
interface AbsenceDao {
    @Query("SELECT * FROM absences ORDER BY date")
    fun observeAll(): Flow<List<AbsenceEntity>>
    @Query("SELECT * FROM absences WHERE date = :date")
    suspend fun onDate(date: LocalDate): List<AbsenceEntity>
    @Query("SELECT * FROM absences ORDER BY date")
    suspend fun getAll(): List<AbsenceEntity>
    @Insert suspend fun insert(entity: AbsenceEntity): Long
    @Delete suspend fun delete(entity: AbsenceEntity)
}
