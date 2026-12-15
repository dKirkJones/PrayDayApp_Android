package com.djmakes.prayday.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djmakes.prayday.data.ServiceSlot
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

val FilledGreen = Color(0xFF2E9E4F)
val NeededRed = Color(0xFFD93636)

private val dateFormat = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy")

/* ---------------------------------------------------------------- */
/* First launch: enter your name                                     */
/* ---------------------------------------------------------------- */
@Composable
fun NameEntryScreen(modifier: Modifier = Modifier, onContinue: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Deacon Service Sign-Up", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Pray Over Services", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your full name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { onContinue(name) }, enabled = name.isNotBlank()) {
            Text("Continue")
        }
    }
}

/* ---------------------------------------------------------------- */
/* Tab 1: open dates with a checkbox on the right                    */
/* ---------------------------------------------------------------- */
@Composable
fun SignUpScreen(
    available: List<ServiceSlot>,
    modifier: Modifier = Modifier,
    onSignUp: (LocalDate) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Dates needing someone", style = MaterialTheme.typography.titleLarge)
            Text(
                "Tap the box to sign up for that Sunday.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (available.isEmpty()) {
            item { Text("Every date is filled. Thank you!") }
        }
        items(available, key = { it.date.toString() }) { slot ->
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(6.dp)).background(NeededRed))
                    Spacer(Modifier.size(12.dp))
                    Text(slot.date.format(dateFormat), Modifier.weight(1f))
                    Checkbox(checked = false, onCheckedChange = { if (it) onSignUp(slot.date) })
                }
            }
        }
    }
}

/* ---------------------------------------------------------------- */
/* Tab 2: my dates + what is still open                              */
/* ---------------------------------------------------------------- */
@Composable
fun MyDatesScreen(
    userName: String,
    mine: List<ServiceSlot>,
    openCount: Int,
    modifier: Modifier = Modifier,
    onCancel: (LocalDate) -> Unit,
    onSwitchUser: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Hi, $userName", style = MaterialTheme.typography.titleLarge)
                    Text("$openCount dates still need someone")
                }
               // TextButton(onClick = onSwitchUser) { Text("Not you?") }
            }
            Spacer(Modifier.height(8.dp))
            Text("Dates I'm serving", style = MaterialTheme.typography.titleMedium)
        }
        if (mine.isEmpty()) {
            item { Text("You haven't signed up yet. Visit the Sign Up tab.") }
        }
        items(mine, key = { it.date.toString() }) { slot ->
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(6.dp)).background(FilledGreen))
                    Spacer(Modifier.size(12.dp))
                    Text(slot.date.format(dateFormat), Modifier.weight(1f))
                    // Checked box = serving. Uncheck to give the date back.
                    Checkbox(checked = true, onCheckedChange = { if (!it) onCancel(slot.date) })
                }
            }
        }
    }
}

/* ---------------------------------------------------------------- */
/* Tab 3: Master calendar (green = filled, red = needed)             */
/* ---------------------------------------------------------------- */
@Composable
fun CalendarScreen(slots: List<ServiceSlot>, modifier: Modifier = Modifier) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    val byDate = remember(slots) { slots.associateBy { it.date } }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = { month = month.minusMonths(1) }) { Text("<") }
            Text(
                "${month.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())} ${month.year}",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedButton(onClick = { month = month.plusMonths(1) }) { Text(">") }
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                Text(
                    it,
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        // Sunday = 7 in java.time, so % 7 makes Sunday the first column.
        val leadingBlanks = month.atDay(1).dayOfWeek.value % 7
        val cells: List<LocalDate?> =
            List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }

        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                for (i in 0 until 7) {
                    DayCell(week.getOrNull(i), byDate, Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp).background(FilledGreen))
            Text("  Filled     ")
            Box(
                Modifier
                    .size(14.dp)
                    .border(1.5.dp, NeededRed, RoundedCornerShape(2.dp))
            )
            Text("  Needs someone")
        }
    }
}

@Composable
private fun DayCell(date: LocalDate?, byDate: Map<LocalDate, ServiceSlot>, modifier: Modifier) {
    val slot = date?.let { byDate[it] }
    val isFilled = slot?.isFilled == true
    val isNeeded = slot != null && !slot.isFilled

    val cellModifier = modifier
        .padding(2.dp)
        .height(62.dp)
        .clip(RoundedCornerShape(8.dp))
        .then(
            when {
                isFilled -> Modifier.background(FilledGreen)
                isNeeded -> Modifier.border(1.5.dp, NeededRed, RoundedCornerShape(8.dp))
                else -> Modifier
            }
        )

    Box(
        modifier = cellModifier,
        contentAlignment = Alignment.Center
    ) {
        if (date != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    date.dayOfMonth.toString(),
                    color = if (isFilled) Color.White else MaterialTheme.colorScheme.onSurface
                )
                if (isFilled) {
                    Text(
                        formatDeaconDisplayName(slot.deaconName),
                        color = Color.White,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (isNeeded) {
                    Text(
                        "Open",
                        color = NeededRed,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun formatDeaconDisplayName(fullName: String?): String {
    if (fullName.isNullOrBlank()) return ""
    val parts = fullName.trim().split("\\s+".toRegex())
    if (parts.size <= 1) return parts[0]
    val firstName = parts[0]
    val lastInitial = parts.last().take(1).uppercase()
    return "$firstName $lastInitial."
}