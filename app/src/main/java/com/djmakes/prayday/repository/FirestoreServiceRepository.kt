package com.djmakes.prayday.repository

import com.djmakes.prayday.data.ChurchLocation
import com.djmakes.prayday.data.Deacon
import com.djmakes.prayday.data.ServiceSlot
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Shared calendar stored in Firestore.
 *
 * Only FILLED dates exist as documents: collection "slots", document id = "2026-10-18",
 * fields deaconId + deaconName. Open dates simply have no document, so there is
 * nothing to seed. Signing up creates the document, releasing a date deletes it.
 * The security rules (firestore.rules) make sure nobody can take a filled date
 * or release someone else's date.
 */
class FirestoreServiceRepository(private val weeks: Int = 26) : ServiceRepository {

    private val db = FirebaseFirestore.getInstance()

    private fun col(location: ChurchLocation) =
        db.collection("locations").document(location.id).collection("slots")

    override fun slots(location: ChurchLocation): Flow<List<ServiceSlot>> = callbackFlow {
        val registration = col(location).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            trySend(buildSlots(snapshot.documents.associateBy { it.id }))
        }
        awaitClose { registration.remove() }
    }

    override suspend fun signUp(location: ChurchLocation, date: LocalDate, deacon: Deacon): Boolean = try {
        col(location).document(date.toString())
            .set(mapOf("deaconId" to deacon.id, "deaconName" to deacon.name))
            .await()
        true
    } catch (e: Exception) { false }

    override suspend fun cancel(location: ChurchLocation, date: LocalDate, deacon: Deacon): Boolean = try {
        col(location).document(date.toString()).delete().await()
        true
    } catch (e: Exception) { false }

    // buildSlots(...) stays as is
    private fun buildSlots(filled: Map<String, DocumentSnapshot>): List<ServiceSlot> {
        val first = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        return (0 until weeks).map { i ->
            val date = first.plusWeeks(i.toLong())
            val doc = filled[date.toString()]
            ServiceSlot(
                date = date,
                deaconId = doc?.getString("deaconId"),
                deaconName = doc?.getString("deaconName")
            )
        }
    }
}
