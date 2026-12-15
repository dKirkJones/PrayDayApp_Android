package com.djmakes.prayday.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.djmakes.prayday.data.ServiceSlot
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val homeDateFormat = DateTimeFormatter.ofPattern("EEEE, MMMM d")

/** Landing screen: your next date, what still needs filling, overall progress. */
@Composable
fun HomeScreen(
    userName: String,
    myId: String,
    slots: List<ServiceSlot>,
    modifier: Modifier = Modifier,
    onSeeOpenDates: () -> Unit,
    onSeeMyDates: () -> Unit
) {
    val today = LocalDate.now()
    val nextMine = slots
        .filter { it.deaconId == myId && !it.date.isBefore(today) }
        .minByOrNull { it.date }
    val myCount = slots.count { it.deaconId == myId }
    val openSlots = slots.filter { !it.isFilled }
    val filledCount = slots.size - openSlots.size
    val progress = if (slots.isEmpty()) 0f else filledCount.toFloat() / slots.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Welcome, ${userName.substringBefore(" ")}",
            style = MaterialTheme.typography.headlineMedium
        )
        Text("Pray Over Services", style = MaterialTheme.typography.titleMedium)

        // --- Your next date ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(6.dp)).background(FilledGreen))
                    Spacer(Modifier.size(8.dp))
                    Text("Your next date", style = MaterialTheme.typography.titleSmall)
                }
                if (nextMine != null) {
                    Text(
                        nextMine.date.format(homeDateFormat),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("You're serving $myCount ${if (myCount == 1) "date" else "dates"} in total.")
                    OutlinedButton(onClick = onSeeMyDates) { Text("See my dates") }
                } else {
                    Text("You haven't signed up for an upcoming date yet.")
                    Button(onClick = onSeeOpenDates) { Text("Pick a date") }
                }
            }
        }

        // --- What still needs someone ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(6.dp)).background(NeededRed))
                    Spacer(Modifier.size(8.dp))
                    Text("Needs someone", style = MaterialTheme.typography.titleSmall)
                }
                if (openSlots.isEmpty()) {
                    Text("Every date is filled. Thank you!")
                } else {
                    Text(
                        "${openSlots.size} open ${if (openSlots.size == 1) "date" else "dates"}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Next open: ${openSlots.first().date.format(homeDateFormat)}")
                    Button(onClick = onSeeOpenDates) { Text("See open dates") }
                }
            }
        }

        // --- Overall progress ---
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Next ${slots.size} Sundays", style = MaterialTheme.typography.titleSmall)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text("$filledCount of ${slots.size} filled")
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
