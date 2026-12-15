package com.djmakes.prayday.repository

import com.djmakes.prayday.data.ChurchLocation
import com.djmakes.prayday.data.Deacon
import com.djmakes.prayday.data.ServiceSlot
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * The ONLY thing the rest of the app knows about data storage.
 * Phase 1: InMemoryServiceRepository (runs on one emulator).
 * Phase 2: FirestoreServiceRepository (shared by every phone in real time).
 * Swapping is a one-line change in MainViewModel.
 */
interface ServiceRepository {
    /** Live list of all Sunday slots, sorted by date. */
//    val slots: Flow<List<ServiceSlot>>
//    /** Returns false if someone else already took the date. */
//    suspend fun signUp(date: LocalDate, deacon: Deacon): Boolean
//    /** Only the deacon who holds the date can release it. */
//    suspend fun cancel(date: LocalDate, deacon: Deacon): Boolean

        fun slots(location: ChurchLocation): Flow<List<ServiceSlot>>
        suspend fun signUp(location: ChurchLocation, date: LocalDate, deacon: Deacon): Boolean
        suspend fun cancel(location: ChurchLocation, date: LocalDate, deacon: Deacon): Boolean

}