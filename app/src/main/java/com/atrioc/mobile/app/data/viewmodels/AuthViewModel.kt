package com.atrioc.mobile.app.data.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atrioc.mobile.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthState(
  val loginInput: String = "",
  val passwordInput: String = "",
  val isLoading: Boolean = false,
  val error: String? = null,
  val isAuthenticated: Boolean = false
)

class AuthViewModel : ViewModel() {

  private val repository = AuthRepository()

  private val _state = MutableStateFlow(AuthState())
  val state: StateFlow<AuthState> = _state.asStateFlow()

  init {
    if (repository.isLoggedIn()) {
      _state.update { it.copy(isAuthenticated = true) }
    }
  }

  fun updateLogin(login: String) {
    _state.update { it.copy(loginInput = login, error = null) }
  }

  fun updatePassword(password: String) {
    _state.update { it.copy(passwordInput = password, error = null) }
  }

  fun login() {
    val currentLogin = _state.value.loginInput
    val currentPassword = _state.value.passwordInput

    if (currentLogin.isBlank() || currentPassword.isBlank()) {
      _state.update { it.copy(error = "Fill all the required fields") }
      return
    }

    _state.update { it.copy(isLoading = true, error = null) }

    viewModelScope.launch {
      val result = repository.login(currentLogin, currentPassword)

      result.fold(
        onSuccess = {
          _state.update { it.copy(isLoading = false, isAuthenticated = true) }
        },
        onFailure = { exception ->
          _state.update {
            it.copy(isLoading = false, error = exception.message ?: "Authorization error")
          }
        }
      )
    }
  }

  fun logout() {
    repository.logout()
    _state.update { AuthState() }
  }
}