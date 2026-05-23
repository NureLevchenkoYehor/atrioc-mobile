package com.atrioc.mobile.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atrioc.mobile.app.data.viewmodels.ProfileViewModel

@Composable
fun ProfileScreen(
  viewModel: ProfileViewModel,
  onLogout: () -> Unit
) {
  val state by viewModel.state.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Text(
      text = "Profile",
      style = MaterialTheme.typography.headlineMedium,
      modifier = Modifier.padding(bottom = 32.dp)
    )

    if (state.isLoading) {
      CircularProgressIndicator()
    } else if (state.error != null) {
      Text(
        text = "Error: ${state.error}",
        color = MaterialTheme.colorScheme.error
      )
    } else {
      state.profile?.let { profile ->
        Card(
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(16.dp)
          ) {
            Text("Login: ${profile.login}")
            Text("Role: ${profile.role.roleName}")
            profile.name?.let { Text("Name: $it") }
            profile.surname?.let { Text("Surname: $it") }
            profile.phone?.let { Text("Phone: $it") }
            profile.email?.let { Text("Email: $it") }
          }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
          onClick = onLogout,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error
          )
        ) {
          Text("Logout")
        }
      }
    }
  }
}
