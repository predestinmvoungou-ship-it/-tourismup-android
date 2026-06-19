package com.tourismup.rca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourismup.rca.data.local.entity.UserEntity
import com.tourismup.rca.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val isLoggedIn = authRepository.isLoggedIn
    val currentUserId = authRepository.currentUserId

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            currentUserId.collect { userId ->
                userId?.let {
                    _currentUser.value = authRepository.getCurrentUser()
                }
            }
        }
    }

    // ========== INSCRIPTION ==========
    fun register(name: String, phone: String, email: String?, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = AuthState.Loading

            // Validation
            when {
                name.isBlank() -> {
                    _authState.value = AuthState.Error("Veuillez entrer votre nom")
                    _isLoading.value = false
                    return@launch
                }
                phone.isBlank() || phone.length < 8 -> {
                    _authState.value = AuthState.Error("Numéro de téléphone invalide")
                    _isLoading.value = false
                    return@launch
                }
                password.length < 6 -> {
                    _authState.value = AuthState.Error("Le mot de passe doit faire au moins 6 caractères")
                    _isLoading.value = false
                    return@launch
                }
                password != confirmPassword -> {
                    _authState.value = AuthState.Error("Les mots de passe ne correspondent pas")
                    _isLoading.value = false
                    return@launch
                }
            }

            val result = authRepository.register(name, phone, email, password)
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated(user)
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(error.message ?: "Erreur d'inscription")
                }
            )
            _isLoading.value = false
        }
    }

    // ========== CONNEXION ==========
    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = AuthState.Loading

            when {
                phone.isBlank() -> {
                    _authState.value = AuthState.Error("Veuillez entrer votre numéro")
                    _isLoading.value = false
                    return@launch
                }
                password.isBlank() -> {
                    _authState.value = AuthState.Error("Veuillez entrer votre mot de passe")
                    _isLoading.value = false
                    return@launch
                }
            }

            val result = authRepository.login(phone, password)
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated(user)
                },
                onFailure = { error ->
                    _authState.value = AuthState.Error(error.message ?: "Téléphone ou mot de passe incorrect")
                }
            )
            _isLoading.value = false
        }
    }

    // ========== DÉCONNEXION ==========
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _currentUser.value = null
            _authState.value = AuthState.Idle
        }
    }

    // ========== PROFIL ==========
    fun updateProfile(name: String?, email: String?) {
        viewModelScope.launch {
            _currentUser.value?.let { user ->
                authRepository.updateProfile(user.id, name, email, null)
                _currentUser.value = authRepository.getCurrentUser()
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Authenticated(val user: UserEntity) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}
