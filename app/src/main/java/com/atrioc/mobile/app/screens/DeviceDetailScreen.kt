package com.atrioc.mobile.app.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atrioc.mobile.app.data.Device
import com.atrioc.mobile.app.data.DeviceStatus
import com.atrioc.mobile.app.data.viewmodels.DeviceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
  deviceId: String,
  viewModel: DeviceViewModel,
  onBack: () -> Unit
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val device = state.selectedDevice ?: state.devices.find { it.id == deviceId }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Device Details") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        }
      )
    }
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentAlignment = Alignment.Center
    ) {
      device?.let {
        DeviceDetailsContent(
          device = it,
          isUpdating = state.isUpdatingStatus,
          errorMessage = state.error,
          onStatusChange = { newStatus ->
            viewModel.updateDeviceStatus(device, newStatus)
          }
        )
      } ?: run {
        // If device not found, try to select it
        LaunchedEffect(deviceId) {
          // Assuming we can find it in the list, but if not, maybe load individually
          // For now, just show loading
        }
        CircularProgressIndicator()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailsContent(
  device: Device,
  isUpdating: Boolean,
  errorMessage: String?,
  onStatusChange: (DeviceStatus) -> Unit
) {
  var expanded by remember { mutableStateOf(false) }
  var selectedStatus by remember { mutableStateOf(device.status) }
  var showConfirmDialog by remember { mutableStateOf(false) }

  LaunchedEffect(device) {
    selectedStatus = device.status
  }

  val saveEnabled = selectedStatus != device.status

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
  ) {
    Text(
      text = device.customName ?: "Device ${device.serialNumber}",
      style = MaterialTheme.typography.headlineSmall
    )
    Spacer(modifier = Modifier.height(8.dp))

    Text("Serial number: ${device.serialNumber}")
    Text("Battery level: ${device.batteryLevel ?: "N/A"}%")
    Text("Last seen: ${device.lastSeenAt ?: "N/A"}")

    Spacer(modifier = Modifier.height(16.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(16.dp))

    Text("Status Management", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded }
    ) {
      OutlinedTextField(
        value = selectedStatus.statusName,
        onValueChange = {},
        readOnly = true,
        label = { Text("Current status") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        modifier = Modifier
          .menuAnchor()
          .fillMaxWidth()
      )

      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false }
      ) {
        DeviceStatus.entries.forEach { statusOption ->
          DropdownMenuItem(
            text = { Text(statusOption.statusName) },
            onClick = {
              expanded = false
              selectedStatus = statusOption
            }
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
      onClick = { showConfirmDialog = true },
      enabled = saveEnabled && !isUpdating,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(if (saveEnabled) "Save" else "No changes")
    }

    if (isUpdating) {
      Spacer(modifier = Modifier.height(16.dp))
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }

    if (errorMessage != null) {
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = errorMessage,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium
      )
    }
  }

  if (showConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showConfirmDialog = false },
      title = { Text("Confirm Status Change") },
      text = {
        Text("Are you sure you want to change the status to ${selectedStatus.statusName}?")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onStatusChange(selectedStatus)
            showConfirmDialog = false
          }
        ) {
          Text("Confirm")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showConfirmDialog = false }
        ) {
          Text("Cancel")
        }
      }
    )
  }
}
