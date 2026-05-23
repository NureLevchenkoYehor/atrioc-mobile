package com.atrioc.mobile.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atrioc.mobile.app.data.viewmodels.AuthViewModel

@Composable
fun LoginScreen(
  viewModel: AuthViewModel,
  onLoginSuccess: () -> Unit
) {
  val state by viewModel.state.collectAsStateWithLifecycle()

  LaunchedEffect(state.isAuthenticated) {
    if (state.isAuthenticated) {
      onLoginSuccess()
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Text(
      text = "Login",
      style = MaterialTheme.typography.headlineMedium,
      modifier = Modifier.padding(bottom = 32.dp)
    )

    // == LOGIN FIELD ==
    OutlinedTextField(
      value = state.loginInput,
      onValueChange = { viewModel.updateLogin(it) },
      label = { Text("Username") },
      modifier = Modifier.fillMaxWidth(),
      enabled = !state.isLoading
    )

    Spacer(modifier = Modifier.height(16.dp))

    // == PASSWORD FIELD ==
    OutlinedTextField(
      value = state.passwordInput,
      onValueChange = { viewModel.updatePassword(it) },
      label = { Text("Password") },
      visualTransformation = PasswordVisualTransformation(),
      modifier = Modifier.fillMaxWidth(),
      enabled = !state.isLoading
    )

    // == ERROR ==
    state.error?.let {
      Text(
        text = it,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(top = 8.dp)
      )
    }

    Spacer(modifier = Modifier.height(32.dp))

    // == LOGIN BUTTON ==
    Button(
      onClick = { viewModel.login() },
      modifier = Modifier.fillMaxWidth(),
      enabled = !state.isLoading
    ) {
      if (state.isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(24.dp),
          color = MaterialTheme.colorScheme.onPrimary,
          strokeWidth = 2.dp
        )
      } else {
        Text("Login")
      }
    }
  }
}