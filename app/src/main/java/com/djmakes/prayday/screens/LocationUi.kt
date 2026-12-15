package com.djmakes.prayday.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.djmakes.prayday.data.ChurchLocation

@Composable
fun LocationSelector(
    selected: ChurchLocation?,
    onSelect: (ChurchLocation) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        ChurchLocation.values().forEach { loc ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(selected = selected == loc, role = Role.RadioButton) { onSelect(loc) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selected == loc, onClick = null)
                Spacer(Modifier.width(12.dp))
                Text(loc.label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun LocationPickerScreen(
    modifier: Modifier = Modifier,
    onConfirm: (ChurchLocation) -> Unit,
    onSignOut: () -> Unit
) {
    var selected by remember { mutableStateOf<ChurchLocation?>(null) }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Choose your location", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("You'll see and sign up on your location's calendar.")
        Spacer(Modifier.height(16.dp))
        LocationSelector(selected, onSelect = { selected = it })
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { selected?.let(onConfirm) },
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continue") }
        TextButton(onClick = onSignOut) { Text("Sign out") }
    }
}
