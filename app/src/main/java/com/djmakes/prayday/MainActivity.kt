package com.djmakes.prayday
// keep your existing package line here

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djmakes.prayday.data.LocationState
import com.djmakes.prayday.models.MainViewModel
import com.djmakes.prayday.screens.AuthScreen
import com.djmakes.prayday.screens.CalendarScreen
import com.djmakes.prayday.screens.HomeScreen
import com.djmakes.prayday.screens.LocationPickerScreen
import com.djmakes.prayday.screens.MyDatesScreen
import com.djmakes.prayday.screens.SignUpScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme { DeaconApp() }
        }
    }
}

private data class TabItem(val title: String, val icon: ImageVector)

private val tabItems = listOf(
    TabItem("Home", Icons.Default.Home),
    TabItem("Sign Up", Icons.Default.Edit),
    TabItem("My Dates", Icons.Default.Person),
    TabItem("Calendar", Icons.Default.DateRange)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeaconApp(vm: MainViewModel = viewModel()) {
    val user by vm.user.collectAsState()
    val slots by vm.slots.collectAsState()
    val message by vm.message.collectAsState()
    val authBusy by vm.authBusy.collectAsState()
    val authNotice by vm.authNotice.collectAsState()
    val locState by vm.locationState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var tab by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmSignOut by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    // 1) Not signed in -> sign in / create account
    val me = user
    if (me == null) {
        Scaffold { padding ->
            AuthScreen(
                busy = authBusy,
                notice = authNotice,
                modifier = Modifier.padding(padding),
                onSignIn = vm::signIn,
                onCreateAccount = vm::createAccount,
                onForgotPassword = vm::resetPassword,
                onClearNotice = vm::clearAuthNotice
            )
        }
        return
    }

    // 2) Signed in, but profile still loading (or being written during account creation)
    if (locState is LocationState.Loading ||
        (locState is LocationState.Missing && authBusy)
    ) {
        Scaffold { padding ->
            Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    // 3) Existing account with no location yet -> pick one
    if (locState is LocationState.Missing) {
        Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
            LocationPickerScreen(
                modifier = Modifier.padding(padding),
                onConfirm = vm::chooseLocation,
                onSignOut = vm::signOut
            )
        }
        return
    }

    // 4) Normal app
    val location = (locState as LocationState.Loaded).location
    val available = slots.filter { !it.isFilled }
    val mine = slots.filter { it.deaconId == me.id }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Deacon Days")
                        Text(location.label, style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Signed in as ${me.name}") },
                                onClick = {},
                                enabled = false
                            )
                            DropdownMenuItem(
                                text = { Text("Location: ${location.label}") },
                                onClick = {},
                                enabled = false
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Sign out") },
                                onClick = {
                                    menuOpen = false
                                    confirmSignOut = true
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) }
                    )
                }
            }
        }
    ) { padding ->
        val mod = Modifier.padding(padding)

        if (slots.isEmpty()) {
            // First load from Firestore: show a spinner instead of an empty list.
            Box(mod.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when (tab) {
                0 -> HomeScreen(
                    userName = me.name,
                    myId = me.id,
                    slots = slots,
                    modifier = mod,
                    onSeeOpenDates = { tab = 1 },
                    onSeeMyDates = { tab = 2 }
                )
                1 -> SignUpScreen(available, mod, onSignUp = vm::signUp)
                2 -> MyDatesScreen(
                    userName = me.name,
                    mine = mine,
                    openCount = available.size,
                    modifier = mod,
                    onCancel = vm::cancel,
                    onSwitchUser = vm::signOut
                )
                else -> CalendarScreen(slots, mod)
            }
        }
    }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Sign out?") },
            text = { Text("You'll need to sign in again to sign up for dates.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmSignOut = false
                    tab = 0
                    vm.signOut()
                }) { Text("Sign out") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) { Text("Cancel") }
            }
        )
    }
}