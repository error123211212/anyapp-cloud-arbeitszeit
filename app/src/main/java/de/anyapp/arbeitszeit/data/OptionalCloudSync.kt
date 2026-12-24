package de.anyapp.arbeitszeit.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import de.anyapp.arbeitszeit.data.local.BookingEntity

object OptionalCloudSync {
    private val auth get() = FirebaseAuth.getInstance()
    private val firestore get() = FirebaseFirestore.getInstance()

    fun signInAvailable(): Boolean = try {
        FirebaseAuth.getInstance()
        true
    } catch (_: Exception) {
        false
    }

    fun uploadBookings(bookings: List<BookingEntity>, onFailure: (Exception) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        val batch = firestore.batch()
        bookings.forEach { booking ->
            val ref = firestore.collection("users").document(uid)
                .collection("bookings").document(booking.revision)
            val data = hashMapOf(
                "kind" to booking.kind.name,
                "timestamp" to booking.timestamp.toEpochMilli(),
                "changedAt" to booking.changedAt.toEpochMilli(),
                "deleted" to booking.deleted,
                "revision" to booking.revision
            )
            batch.set(ref, data)
        }
        batch.commit().addOnFailureListener(onFailure)
    }
}
