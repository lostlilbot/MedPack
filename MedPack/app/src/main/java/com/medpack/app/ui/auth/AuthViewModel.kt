package com.medpack.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.medpack.app.data.repository.AuthRepository
import com.medpack.app.domain.model.User
import com.medpack.app.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val needsRoleSelection: Boolean = false,
    val user: User? = null,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true)
            authRepository.currentUser.collect { user ->
                if (user != null) {
                    // Check if user has role
                    val userResult = authRepository.getUserById(user.uid)
                    userResult.onSuccess { fullUser ->
                        _authState.value = AuthState(
                            isLoading = false,
                            isAuthenticated = true,
                            needsRoleSelection = fullUser.role == UserRole.BUYER && fullUser.salespersonName.isEmpty(),
                            user = fullUser
                        )
                    }.onFailure {
                        _authState.value = AuthState(
                            isLoading = false,
                            isAuthenticated = true,
                            needsRoleSelection = true,
                            user = user
                        )
                    }
                } else {
                    _authState.value = AuthState(isLoading = false)
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            authRepository.signInWithGoogle(idToken)
                .onSuccess { user ->
                    // Check if role needs to be selected
                    val userResult = authRepository.getUserById(user.uid)
                    userResult.onSuccess { fullUser ->
                        _authState.value = AuthState(
                            isLoading = false,
                            isAuthenticated = true,
                            needsRoleSelection = fullUser.role == UserRole.BUYER && fullUser.salespersonName.isEmpty(),
                            user = fullUser
                        )
                    }.onFailure {
                        _authState.value = AuthState(
                            isLoading = false,
                            isAuthenticated = true,
                            needsRoleSelection = true,
                            user = user
                        )
                    }
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Login failed"
                    )
                }
        }
    }

    fun updateUserRole(role: UserRole, salespersonName: String = "") {
        viewModelScope.launch {
            val currentUser = _authState.value.user ?: return@launch
            
            val updatedUser = currentUser.copy(
                role = role,
                salespersonName = salespersonName
            )
            
            authRepository.updateUserProfile(updatedUser)
                .onSuccess {
                    _authState.value = _authState.value.copy(
                        user = updatedUser,
                        needsRoleSelection = false
                    )
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        error = exception.message
                    )
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _authState.value = AuthState()
        }
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}
