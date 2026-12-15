package com.djmakes.prayday.data

import java.time.LocalDate

/** A person who can sign up. Phase 1 uses the typed name as the id. */
data class Deacon(val id: String, val name: String)

/** One Sunday "Pray Over Services" slot. */
data class ServiceSlot(
    val date: LocalDate,
    val deaconId: String? = null,
    val deaconName: String? = null
) {
    val isFilled: Boolean get() = deaconId != null
}
