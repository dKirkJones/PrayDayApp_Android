package com.djmakes.prayday.repository


import com.djmakes.prayday.data.ChurchLocation
import com.djmakes.prayday.data.Deacon
import com.djmakes.prayday.data.ServiceSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters


/** Local-only test data so you can try the app in the emulator immediately. */
class InMemoryServiceRepository : ServiceRepository {

    private val states = ChurchLocation.values().associateWith {
        MutableStateFlow(generateSundays(weeks = 26))
    }

    override fun slots(location: ChurchLocation): Flow<List<ServiceSlot>> {
        return states[location]?.asStateFlow() ?: MutableStateFlow(emptyList())
    }

    override suspend fun signUp(location: ChurchLocation, date: LocalDate, deacon: Deacon): Boolean {
        var success = false
        states[location]?.update { list ->
            list.map { slot ->
                if (slot.date == date && !slot.isFilled) {
                    success = true
                    slot.copy(deaconId = deacon.id, deaconName = deacon.name)
                } else slot
            }
        }
        return success
    }

    override suspend fun cancel(location: ChurchLocation, date: LocalDate, deacon: Deacon): Boolean {
        var success = false
        states[location]?.update { list ->
            list.map { slot ->
                if (slot.date == date && slot.deaconId == deacon.id) {
                    success = true
                    slot.copy(deaconId = null, deaconName = null)
                } else slot
            }
        }
        return success
    }

    private fun generateSundays(weeks: Int): List<ServiceSlot> {
        val first = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        val fakeNames = listOf("John Smith", "David Lee", "Mark Allen")
        return (0 until weeks).map { i ->
            val date = first.plusWeeks(i.toLong())
            // Pre-fill a few dates so the calendar shows green and red right away.
            if (i % 5 == 1) {
                val name = fakeNames[(i / 5) % fakeNames.size]
                ServiceSlot(date, name.lowercase(), name)
            } else ServiceSlot(date)
        }
    }
}
