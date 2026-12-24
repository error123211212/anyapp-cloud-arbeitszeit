package de.anyapp.arbeitszeit.data

import android.content.ContentResolver
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import de.anyapp.arbeitszeit.data.local.BookingEntity
import de.anyapp.arbeitszeit.data.local.CorrectionEntity
import de.anyapp.arbeitszeit.data.local.AbsenceEntity
import java.time.Instant
import java.time.LocalDate

data class BackupDocument(
    val formatVersion: Int = 1,
    val createdAt: String = Instant.now().toString(),
    val bookings: List<BookingEntity>,
    val corrections: List<CorrectionEntity>,
    val absences: List<AbsenceEntity>
)

object BackupManager {
    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(Instant::class.java, object : com.google.gson.JsonSerializer<Instant>, com.google.gson.JsonDeserializer<Instant> {
            override fun serialize(src: Instant, typeOfSrc: java.lang.reflect.Type, context: com.google.gson.JsonSerializationContext) =
                com.google.gson.JsonPrimitive(src.toString())
            override fun deserialize(json: com.google.gson.JsonElement, typeOfT: java.lang.reflect.Type, context: com.google.gson.JsonDeserializationContext) =
                Instant.parse(json.asString)
        })
        .registerTypeAdapter(LocalDate::class.java, object : com.google.gson.JsonSerializer<LocalDate>, com.google.gson.JsonDeserializer<LocalDate> {
            override fun serialize(src: LocalDate, typeOfSrc: java.lang.reflect.Type, context: com.google.gson.JsonSerializationContext) =
                com.google.gson.JsonPrimitive(src.toString())
            override fun deserialize(json: com.google.gson.JsonElement, typeOfT: java.lang.reflect.Type, context: com.google.gson.JsonDeserializationContext) =
                LocalDate.parse(json.asString)
        })
        .create()

    suspend fun create(repository: Repository): String = gson.toJson(
        BackupDocument(
            bookings = repository.rawBookings(),
            corrections = repository.rawCorrections(),
            absences = repository.rawAbsences()
        )
    )

    fun parse(json: String): BackupDocument {
        val document = gson.fromJson(json, BackupDocument::class.java)
        require(document.formatVersion == 1) { "Nicht unterstützte Backup-Version" }
        return document
    }

    fun write(contentResolver: ContentResolver, uri: Uri, json: String) {
        contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
    }
}
