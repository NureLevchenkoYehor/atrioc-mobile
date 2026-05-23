package com.atrioc.mobile.app.data.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atrioc.mobile.app.data.Profile
import com.atrioc.mobile.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
  val profile: Profile? = null,
  val isLoading: Boolean = false,
  val error: String? = null
)

class ProfileViewModel : ViewModel() {

  private val repository = ProfileRepository()

  private val _state = MutableStateFlow(ProfileState())
  val state: StateFlow<ProfileState> = _state.asStateFlow()

  init {
    loadProfile()
  }

  fun loadProfile() {
    _state.update { it.copy(isLoading = true, error = null) }

    viewModelScope.launch {
      val result = repository.getProfile()

      result.fold(
        onSuccess = { profile ->
          _state.update { it.copy(profile = profile, isLoading = false) }
        },
        onFailure = { exception ->
          _state.update {
            it.copy(isLoading = false, error = exception.message ?: "Unknown error")
          }
        }
      )
    }
  }
}
