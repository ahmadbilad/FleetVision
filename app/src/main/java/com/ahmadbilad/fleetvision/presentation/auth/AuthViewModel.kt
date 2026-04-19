package com.ahmadbilad.fleetvision.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmadbilad.fleetvision.domain.repository.AuthRepository
import com.ahmadbilad.fleetvision.domain.util.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,   // Navigates to Map
    val isRegisterSuccess: Boolean = false, // Navigates to Login & Shows Toast
    val isPasswordResetSuccess: Boolean = false,
    val userRole: String? = null,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState(error = "Please fill in all fields.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> _authState.value = AuthState(isLoginSuccess = true, userRole = result.data)
                is AuthResult.Error -> _authState.value = AuthState(error = result.message)
                else -> {}
            }
        }
    }



    fun register(fullName: String, email: String, password: String, confirmPass: String, role: String) {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState(error = "Please fill in all fields.")
            return
        }
        if (password != confirmPass) {
            _authState.value = AuthState(error = "Passwords do not match.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            when (val result = repository.register(fullName, email, password, role)) {
                is AuthResult.Success -> _authState.value = AuthState(isRegisterSuccess = true)
                is AuthResult.Error -> _authState.value = AuthState(error = result.message)
                else -> {}
            }
        }
    }

    fun googleLogin(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            when (val result = repository.googleLogin(idToken)) {
                is AuthResult.Success -> _authState.value = AuthState(isLoginSuccess = true, userRole = result.data)
                is AuthResult.Error -> _authState.value = AuthState(error = result.message)
                else -> {}
            }
        }
    }

    fun googleSignUp(idToken: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            when (val result = repository.googleSignUp(idToken, role)) {
                is AuthResult.Success -> _authState.value = AuthState(isRegisterSuccess = true)
                is AuthResult.Error -> _authState.value = AuthState(error = result.message)
                else -> {}
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState(error = "Please enter your email address.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)
            when (val result = repository.sendPasswordResetEmail(email)) {
                is AuthResult.Success -> _authState.value = AuthState(isPasswordResetSuccess = true)
                is AuthResult.Error -> _authState.value = AuthState(error = result.message)
                else -> {}
            }
        }
    }

    fun logout() = repository.logout()

    fun resetState() {
        _authState.value = AuthState()
    }


}