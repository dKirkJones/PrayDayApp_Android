package com.djmakes.prayday.screens
// keep your existing package line here

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.djmakes.prayday.data.ChurchLocation

/** Sign in, or create an account (name + location + email + password). */
@Composable
fun AuthScreen(
    busy: Boolean,
    notice: String?,
    modifier: Modifier = Modifier,
    onSignIn: (email: String, password: String) -> Unit,
    onCreateAccount: (name: String, email: String, password: String, location: ChurchLocation) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onClearNotice: () -> Unit = {}
) {
    var createMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var location by remember { mutableStateOf<ChurchLocation?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Deacon Service Sign-Up", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            if (createMode) "Create your account" else "Sign in",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(24.dp))

        if (createMode) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; onClearNotice() },
                label = { Text("Your full name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Your location",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start)
            )
            LocationSelector(location, onSelect = { location = it; onClearNotice() })
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; onClearNotice() },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; onClearNotice() },
            label = { Text("Password (6+ characters)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        val canSubmit = !busy &&
                email.trim().isNotEmpty() &&
                password.length >= 6 &&
                (!createMode || (name.trim().isNotEmpty() && location != null))

        Button(
            onClick = {
                if (createMode) onCreateAccount(name, email, password, location!!)
                else onSignIn(email, password)
            },
            enabled = canSubmit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (busy) "Please wait..." else if (createMode) "Create account" else "Sign in")
        }

        if (notice != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = notice,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { createMode = !createMode; onClearNotice() }) {
            Text(if (createMode) "I already have an account" else "New here? Create an account")
        }
        if (!createMode) {
            TextButton(onClick = { onForgotPassword(email) }) { Text("Forgot password?") }
        }
    }
}
