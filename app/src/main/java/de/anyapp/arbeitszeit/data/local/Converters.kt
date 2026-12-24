package de.anyapp.arbeitszeit.data.local

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate

class Converters {
    @TypeConverter fun instantFromEpoch(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)
    @TypeConverter fun instantToEpoch(value: Instant?): Long? = value?.toEpochMilli()
    @TypeConverter fun dateFromIso(value: String?): LocalDate? = value?.let(LocalDate::parse)
    @TypeConverter fun dateToIso(value: LocalDate?): String? = value?.toString()
}
