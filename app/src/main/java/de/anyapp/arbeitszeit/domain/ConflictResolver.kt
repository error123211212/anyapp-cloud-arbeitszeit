package de.anyapp.arbeitszeit.domain

import java.time.Instant

enum class ChangeSource { LOCAL, CLOUD }

data class SyncRecord<T>(
    val data: T,
    val updatedAt: Instant,
    val source: ChangeSource,
    val revision: String
)

object ConflictResolver {
    fun <T> lastWriterWins(local: SyncRecord<T>, remote: SyncRecord<T>): SyncRecord<T> =
        if (!remote.updatedAt.isBefore(local.updatedAt)) remote else local

    fun mergeBookings(local: List<SyncRecord<Booking>>, remote: List<SyncRecord<Booking>>): List<SyncRecord<Booking>> =
        (local + remote).groupBy { it.revision }.map { (_, candidates) ->
            candidates.maxBy { it.updatedAt }
        }
}
