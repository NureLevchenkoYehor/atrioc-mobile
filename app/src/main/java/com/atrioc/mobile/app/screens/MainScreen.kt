package com.atrioc.mobile.app.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.atrioc.mobile.app.data.viewmodels.AuthViewModel
import com.atrioc.mobile.app.data.viewmodels.DeviceViewModel
import com.atrioc.mobile.app.data.viewmodels.ProfileViewModel

sealed class Screen(val route: String, val label: String) {
  object Map : Screen("map", "Map")
  object Devices : Screen("devices", "Devices")
  object Profile : Screen("profile", "Profile")
}

val screens = listOf(
  Screen.Map,
  Screen.Devices,
  Screen.Profile
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onLogout: () -> Unit) {
  val navController = rememberNavController()
  val deviceViewModel: DeviceViewModel = viewModel()
  val profileViewModel: ProfileViewModel = viewModel()
  val authViewModel: AuthViewModel = viewModel()

  Scaffold(
    bottomBar = {
      NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        screens.forEach { screen ->
          NavigationBarItem(
            icon = { /* Add icons if needed */ },
            label = { Text(screen.label) },
            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
            onClick = {
              navController.navigate(screen.route) {
                // Pop up to the start destination of the graph to
                // avoid building up a large stack of destinations
                // on the back stack as users select items
                popUpTo(navController.graph.findStartDestination().id) {
                  saveState = true
                }
                // Avoid multiple copies of the same destination when
                // reselecting the same item
                launchSingleTop = true
                // Restore state when reselecting a previously selected item
                restoreState = true
              }
            }
          )
        }
      }
    }
  ) { innerPadding ->
    NavHost(
      navController,
      startDestination = Screen.Map.route,
      Modifier.padding(innerPadding)
    ) {
      composable(Screen.Map.route) {
        MapScreen(
          viewModel = deviceViewModel,
          onDeviceClick = { deviceId ->
            navController.navigate("device/$deviceId")
          }
        )
      }
      composable(Screen.Devices.route) {
        DevicesListScreen(
          viewModel = deviceViewModel,
          onDeviceClick = { deviceId ->
            navController.navigate("device/$deviceId")
          }
        )
      }
      composable("device/{deviceId}") { backStackEntry ->
        val deviceId = backStackEntry.arguments?.getString("deviceId") ?: ""
        DeviceDetailScreen(
          deviceId = deviceId,
          viewModel = deviceViewModel,
          onBack = { navController.popBackStack() }
        )
      }
      composable(Screen.Profile.route) {
        ProfileScreen(
          viewModel = profileViewModel,
          onLogout = {
            authViewModel.logout()
            onLogout()
          }
        )
      }
    }
  }
}