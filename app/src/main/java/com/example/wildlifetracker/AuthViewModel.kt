package com.example.wildlifetracker//handles logic registration, and session management


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    // Connect to our new central Supabase client
    private val auth = SupabaseNetwork.client.auth

    // Supabase uses a String for the user ID instead of FirebaseUser
    private val _currentUser = MutableStateFlow<String?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    init {
        // Automatically check if they are already logged in when the app starts
        viewModelScope.launch {
            auth.sessionStatus.collect {
                _currentUser.value = auth.currentUserOrNull()?.id
            }
        }
    }

    fun clearError() { _authError.value = null }

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Email and Password cannot be empty."
            return
        }
        viewModelScope.launch {
            try {
                auth.signInWith(Email) {
                    this.email = email
                    this.password = pass
                }
                onSuccess()
            } catch (e: Exception) {
                _authError.value = e.message ?: "Login failed"
            }
        }
    }

    fun signUp(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Email and Password cannot be empty."
            return
        }
        viewModelScope.launch {
            try {
                auth.signUpWith(Email) {
                    this.email = email
                    this.password = pass
                }
                onSuccess()
            } catch (e: Exception) {
                _authError.value = e.message ?: "Sign up failed"
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                auth.signOut()
                onSuccess()
            } catch (e: Exception) {
                _authError.value = "Failed to log out"
            }
        }
    }
}