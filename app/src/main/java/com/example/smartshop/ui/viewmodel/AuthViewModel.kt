package com.example.smartshop.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.userProfileChangeRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

data class LoginState(
    val isSuccess: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
) : ViewModel() {

    val name = mutableStateOf("")
    val email = mutableStateOf("")
    val password = mutableStateOf("")

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState

    fun login() {
        viewModelScope.launch {
            if (email.value.isBlank() || password.value.isBlank()) {
                _loginState.value = LoginState(error = "Email and password cannot be empty.")
                return@launch
            }
            _loginState.value = LoginState(isLoading = true)
            try {
                auth.signInWithEmailAndPassword(email.value, password.value).await()
                _loginState.value = LoginState(isSuccess = true)
            } catch (e: Exception) {
                _loginState.value = LoginState(error = e.message)
            }
        }
    }

    fun register() {
        viewModelScope.launch {
            if (name.value.isBlank() || email.value.isBlank() || password.value.isBlank()) {
                _loginState.value = LoginState(error = "All fields are required.")
                return@launch
            }
            _loginState.value = LoginState(isLoading = true)
            try {
                val result = auth.createUserWithEmailAndPassword(email.value, password.value).await()
                val user = result.user
                val profileUpdates = userProfileChangeRequest {
                    displayName = name.value
                }
                user?.updateProfile(profileUpdates)?.await()
                _loginState.value = LoginState(isSuccess = true)
            } catch (e: Exception) {
                _loginState.value = LoginState(error = e.message)
            }
        }
    }

    fun signInWithGoogleToken(idToken: String) {
        viewModelScope.launch {
            _loginState.value = LoginState(isLoading = true)
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                _loginState.value = LoginState(isSuccess = true)
            } catch (e: Exception) {
                _loginState.value = LoginState(error = e.message)
            }
        }
    }
}

// Custom await extension function to handle the Firebase Task
suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T {
    return suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception!!)
            }
        }
    }
}
