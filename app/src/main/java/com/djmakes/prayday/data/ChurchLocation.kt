package com.djmakes.prayday.data

enum class ChurchLocation(val id: String, val label: String) {
    NORTH_ARLINGTON("north_arlington", "North Arlington"),
    PIONEER("pioneer", "Pioneer"),
    SOUTH_OAKS("south_oaks", "South Oaks"),
    GRAND_PRAIRIE("grand_prairie", "Grand Prairie");

    companion object {
        fun fromId(id: String?) = values().firstOrNull { it.id == id }
    }
}

sealed interface LocationState {
    data object Loading : LocationState
    data object Missing : LocationState
    data class Loaded(val location: ChurchLocation) : LocationState
}