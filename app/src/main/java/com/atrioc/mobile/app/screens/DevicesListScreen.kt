package com.atrioc.mobile.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.atrioc.mobile.app.data.DeviceSortOption
import com.atrioc.mobile.app.data.DeviceStatus
import com.atrioc.mobile.app.data.viewmodels.DeviceListState
import com.atrioc.mobile.app.data.viewmodels.DeviceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicesListScreen(
  viewModel: DeviceViewModel,
  onDeviceClick: (Device) -> Unit
) {
  val state by viewModel.state.collectAsStateWithLifecycle()

  var showFilters by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Devices") },
        actions = {
          TextButton(onClick = { showFilters = !showFilters }) {
            Text(if (showFilters) "Hide filters" else "Show filters")
          }
        }
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      if (showFilters) {
        SearchAndFilters(
          state = state,
          onSearchNameChange = viewModel::updateSearchName,
          onSearchSerialChange = viewModel::updateSearchSerial,
          onStatusFilterChange = viewModel::updateFilterStatus,
          onActiveFilterChange = viewModel::updateFilterActive,
          onSortByChange = viewModel::updateSortBy,
          onApplyFilters = viewModel::refreshDevices
        )
      }

      // == DEVICE LIST ==
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
      ) {
        items(state.devices) { device ->
          DeviceListItem(
            device = device,
            onClick = { onDeviceClick(device) }
          )
          Spacer(modifier = Modifier.height(8.dp))
        }

        if (state.error != null) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Error: ${state.error}",
                color = MaterialTheme.colorScheme.error
              )
            }
          }
        } else if (state.isLoading) {
          item {
            Box(
              modifier = Modifier.fillMaxWidth(),
              contentAlignment = Alignment.Center
            ) {
              CircularProgressIndicator()
            }
          }
        }

        if (!state.endReached && !state.isLoading) {
          item {
            LaunchedEffect(Unit) {
              viewModel.loadDevices()
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAndFilters(
  state: DeviceListState,
  onSearchNameChange: (String) -> Unit,
  onSearchSerialChange: (String) -> Unit,
  onStatusFilterChange: (DeviceStatus?) -> Unit,
  onActiveFilterChange: (Boolean?) -> Unit,
  onSortByChange: (DeviceSortOption) -> Unit,
  onApplyFilters: () -> Unit
) {
  var expandedStatus by remember { mutableStateOf(false) }
  var activeExpanded by remember { mutableStateOf(false) }
  var sortExpanded by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp)
  ) {
    // == SEARCH BARS ==
    OutlinedTextField(
      value = state.searchName,
      onValueChange = onSearchNameChange,
      label = { Text("Search by name") },
      modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
      value = state.searchSerial,
      onValueChange = onSearchSerialChange,
      label = { Text("Search by serial") },
      modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    // == FILTERS ROW ==
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      // == STATUS FILTER ==
      ExposedDropdownMenuBox(
        expanded = expandedStatus,
        onExpandedChange = { expandedStatus = !expandedStatus }
      ) {
        OutlinedTextField(
          value = state.filterStatus?.statusName ?: "All Status",
          onValueChange = {},
          readOnly = true,
          label = { Text("Status") },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
          modifier = Modifier
            .weight(1f)
            .menuAnchor()
        )

        ExposedDropdownMenu(
          expanded = expandedStatus,
          onDismissRequest = { expandedStatus = false }
        ) {
          DropdownMenuItem(
            text = { Text("All Status") },
            onClick = {
              onStatusFilterChange(null)
              expandedStatus = false
            }
          )
          DeviceStatus.values().forEach { status ->
            DropdownMenuItem(
              text = { Text(status.statusName) },
              onClick = {
                onStatusFilterChange(status)
                expandedStatus = false
              }
            )
          }
        }
      }

      ExposedDropdownMenuBox(
        expanded = activeExpanded,
        onExpandedChange = { activeExpanded = !activeExpanded }
      ) {
        OutlinedTextField(
          value = when (state.filterActive) {
            true -> "Active"
            false -> "Inactive"
            null -> "All"
          },
          onValueChange = {},
          readOnly = true,
          label = { Text("Active") },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = activeExpanded) },
          modifier = Modifier
            .weight(1f)
            .menuAnchor()
        )

        ExposedDropdownMenu(
          expanded = activeExpanded,
          onDismissRequest = { activeExpanded = false }
        ) {
          DropdownMenuItem(
            text = { Text("All") },
            onClick = {
              onActiveFilterChange(null)
              activeExpanded = false
            }
          )
          DropdownMenuItem(
            text = { Text("Active") },
            onClick = {
              onActiveFilterChange(true)
              activeExpanded = false
            }
          )
          DropdownMenuItem(
            text = { Text("Inactive") },
            onClick = {
              onActiveFilterChange(false)
              activeExpanded = false
            }
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    ExposedDropdownMenuBox(
      expanded = sortExpanded,
      onExpandedChange = { sortExpanded = !sortExpanded }
    ) {
      OutlinedTextField(
        value = state.sortBy.optionName,
        onValueChange = {},
        readOnly = true,
        label = { Text("Sort by") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded) },
        modifier = Modifier
          .fillMaxWidth()
          .menuAnchor()
      )
      ExposedDropdownMenu(
        expanded = sortExpanded,
        onDismissRequest = { sortExpanded = false }
      ) {
        DeviceSortOption.entries.forEach { option ->
          DropdownMenuItem(
            text = { Text(option.optionName) },
            onClick = {
              onSortByChange(option)
              sortExpanded = false
            }
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
      onClick = onApplyFilters,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text("Apply Filters")
    }
  }
}

@Composable
fun DeviceListItem(
  device: Device,
  onClick: () -> Unit
) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp)
    ) {
      Text(
        text = device.customName ?: "Device ${device.serialNumber}",
        style = MaterialTheme.typography.titleMedium
      )
      Text("Model: ${device.model.name}")
      Text("Serial: ${device.serialNumber}")
    }
  }
}