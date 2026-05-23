package com.atrioc.mobile.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.atrioc.mobile.app.data.viewmodels.AuthViewModel
import com.atrioc.mobile.app.screens.LoginScreen
import com.atrioc.mobile.app.screens.MainScreen

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    setContent {
      MaterialTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          AppNavigation()
        }
      }
    }
  }
}

@Composable
fun AppNavigation() {
  val navController = rememberNavController()

  NavHost(navController = navController, startDestination = "login") {
    composable("login") {
      val authViewModel: AuthViewModel = viewModel()
      LoginScreen(
        viewModel = authViewModel,
        onLoginSuccess = {
          navController.navigate("main") {
            popUpTo("login") { inclusive = true }
          }
        }
      )
    }

    composable("main") {
      MainScreen(
        onLogout = {
          navController.navigate("login") {
            popUpTo("main") { inclusive = true }
          }
        }
      )
    }
  }
}