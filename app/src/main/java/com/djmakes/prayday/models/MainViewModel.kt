package com.djmakes.prayday.models

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.djmakes.prayday.data.ChurchLocation
import com.djmakes.prayday.data.Deacon
import com.djmakes.prayday.data.LocationState
import com.djmakes.prayday.data.ServiceSlot
import com.djmakes.prayday.repository.FirestoreServiceRepository
import com.djmakes.prayday.repository.ServiceRepository
import com.djmakes.prayday.repository.UserProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val auth = FirebaseAuth.getInstance()

    // Shared calendars in Firestore (one per location).
    private val repo: ServiceRepository = FirestoreServiceRepository()
    private val profileRepo = UserProfileRepository()

    /* ---------------- signed-in user ---------------- */

    private val _user = MutableStateFlow(auth.currentUser?.toDeacon())
    val user: StateFlow<Deacon?> = _user.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { a ->
        _user.value = a.currentUser?.toDeacon()
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
    }

    /* ---------------- location + calendar data ---------------- */

    val locationState: StateFlow<LocationState> =
        _user.map { it?.id }
            .distinctUntilChanged()
            .flatMapLatest { id ->
                if (id == null) flowOf(LocationState.Loading)
                else profileRepo.location(id).onStart { emit(LocationState.Loading) }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, LocationState.Loading)

    val slots: StateFlow<List<ServiceSlot>> =
        locationState
            .flatMapLatest { s ->
                if (s is LocationState.Loaded) repo.slots(s.location) else flowOf(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val currentLocation: ChurchLocation?
        get() = (locationState.value as? LocationState.Loaded)?.location

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun signUp(date: LocalDate) {
        val me = _user.value ?: return
        val loc = currentLocation ?: return
        viewModelScope.launch {
            val ok = repo.signUp(loc, date, me)
            _message.value = if (ok) "You're signed up!" else "Sorry, that date was just taken."
        }
    }

    fun cancel(date: LocalDate) {
        val me = _user.value ?: return
        val loc = currentLocation ?: return
        viewModelScope.launch {
            val ok = repo.cancel(loc, date, me)
            _message.value = if (ok) "Date released." else "Couldn't release that date."
        }
    }

    /** For existing accounts that never picked a location. */
    fun chooseLocation(location: ChurchLocation) {
        val me = _user.value ?: return
        viewModelScope.launch {
            try {
                profileRepo.setLocation(me.id, me.name, location)
            } catch (e: Exception) {
                _message.value = "Couldn't save your location. Please try again."
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun clearAuthNotice() {
        _authNotice.value = null
    }

    /* ---------------- sign in / out ---------------- */

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authNotice = MutableStateFlow<String?>(null)
    val authNotice: StateFlow<String?> = _authNotice.asStateFlow()

    fun signIn(email: String, password: String) = runAuth {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    fun createAccount(
        name: String,
        email: String,
        password: String,
        location: ChurchLocation
    ) = runAuth {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val newUser = result.user ?: error("Account creation failed.")
        newUser.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
        ).await()
        profileRepo.setLocation(newUser.uid, name.trim(), location)
        _user.value = auth.currentUser?.toDeacon()
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _authNotice.value = "Type your email above first."
            return
        }
        viewModelScope.launch {
            _authNotice.value = try {
                auth.sendPasswordResetEmail(email.trim()).await()
                "If that email has an account, a reset link is on its way."
            } catch (e: Exception) {
                "Couldn't send reset email. Check the address."
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _authNotice.value = null
    }

    private fun runAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _authBusy.value = true
            _authNotice.value = null
            try {
                block()
            } catch (e: Exception) {
                val errorCode = (e as? com.google.firebase.auth.FirebaseAuthException)?.errorCode ?: ""
                val msg = e.message ?: ""
                _authNotice.value = when {
                    msg.contains("Wrong email", ignoreCase = true) ->
                        "Wrong email, please create an account."

                    errorCode.contains("user-not-found", ignoreCase = true) ||
                    msg.contains("no user record", ignoreCase = true) ||
                    msg.contains("user-not-found", ignoreCase = true) ->
                        "Email not found. Create an account."

                    errorCode.contains("wrong-password", ignoreCase = true) ||
                    errorCode.contains("invalid-credential", ignoreCase = true) ||
                    msg.contains("password", ignoreCase = true) || 
                    msg.contains("credential", ignoreCase = true) || 
                    msg.contains("malformed", ignoreCase = true) || 
                    msg.contains("expired", ignoreCase = true) ->
                        "Incorrect password. Please check your password."

                    else -> msg.ifBlank { "Something went wrong. Please try again." }
                }
            } finally {
                _authBusy.value = false
            }
        }
    }

    private fun FirebaseUser.toDeacon() =
        Deacon(id = uid, name = displayName?.takeIf { it.isNotBlank() } ?: email ?: "Deacon")
}
