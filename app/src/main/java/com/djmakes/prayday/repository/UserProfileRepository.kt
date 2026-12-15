package com.djmakes.prayday.repository

import com.djmakes.prayday.data.ChurchLocation
import com.djmakes.prayday.data.LocationState
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.MetadataChanges

class UserProfileRepository {
    private val users = FirebaseFirestore.getInstance().collection("users")

    fun location(uid: String): Flow<LocationState> = callbackFlow {
        val reg = users.document(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snap, error ->
            if (error != null || snap == null) {
                trySend(LocationState.Missing)
                return@addSnapshotListener
            }
            // Our own write hasn't reached the server yet. Wait, so the
            // security rules can see the profile before we open the calendar.
            if (snap.metadata.hasPendingWrites()) {
                trySend(LocationState.Loading)
                return@addSnapshotListener
            }
            val loc = ChurchLocation.fromId(snap.getString("location"))
            trySend(if (loc == null) LocationState.Missing else LocationState.Loaded(loc))
        }
        awaitClose { reg.remove() }
    }

    suspend fun setLocation(uid: String, name: String, location: ChurchLocation) {
        users.document(uid)
            .set(mapOf("name" to name, "location" to location.id))
            .await()
    }
}