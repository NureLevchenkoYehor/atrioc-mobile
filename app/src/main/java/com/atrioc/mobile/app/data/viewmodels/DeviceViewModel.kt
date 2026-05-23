package com.atrioc.mobile.app.data.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atrioc.mobile.app.data.Device
import com.atrioc.mobile.app.data.DeviceSortOption
import com.atrioc.mobile.app.data.DeviceStatus
import com.atrioc.mobile.app.data.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeviceListState(
  val devices: List<Device> = emptyList(),
  val isLoading: Boolean = false,
  val error: String? = null,
  val endReached: Boolean = false,
  val selectedDevice: Device? = null,
  val isUpdatingStatus: Boolean = false,
  val searchName: String = "",
  val searchSerial: String = "",
  val filterStatus: DeviceStatus? = null,
  val filterActive: Boolean? = null,
  val filterModelId: String? = null,
  val sortBy: DeviceSortOption = DeviceSortOption.MODEL_NAME,
  val mapZoom: Double = 13.0,
  val mapCenterLat: Double = 49.4444,
  val mapCenterLon: Double = 32.0597
)

class DeviceViewModel : ViewModel() {

  private val repository = DeviceRepository()

  private val _state = MutableStateFlow(DeviceListState())
  val state: StateFlow<DeviceListState> = _state.asStateFlow()

  private var currentPage = 1
  private val limit = 20

  init {
    loadDevices()
  }

  fun loadDevices() {
    if (_state.value.isLoading) return

    _state.update { it.copy(isLoading = true, error = null) }

    viewModelScope.launch {
      val result = repository.getDevices(
        page = currentPage,
        limit = limit,
        name = _state.value.searchName.takeIf { it.isNotBlank() },
        serial = _state.value.searchSerial.takeIf { it.isNotBlank() },
        status = _state.value.filterStatus,
        active = _state.value.filterActive?.toString(),
        modelId = _state.value.filterModelId,
        sortBy = _state.value.sortBy
      )

      result.fold(
        onSuccess = { newDevices ->
          currentPage++

          _state.update { currentState ->
            currentState.copy(
              devices = if (currentPage == 2) newDevices else currentState.devices + newDevices,
              isLoading = false,
              endReached = newDevices.isEmpty() || newDevices.size < limit
            )
          }
        },
        onFailure = { exception ->
          _state.update {
            it.copy(isLoading = false, error = exception.message ?: "Unknown error")
          }
        }
      )
    }
  }

  fun refreshDevices() {
    currentPage = 1
    _state.update { it.copy(devices = emptyList(), endReached = false) }
    loadDevices()
  }

  fun updateSearchName(name: String) {
    _state.update { it.copy(searchName = name) }
  }

  fun updateSearchSerial(serial: String) {
    _state.update { it.copy(searchSerial = serial) }
  }

  fun updateFilterStatus(status: DeviceStatus?) {
    _state.update { it.copy(filterStatus = status) }
  }

  fun updateFilterActive(active: Boolean?) {
    _state.update { it.copy(filterActive = active) }
  }

  fun updateFilterModelId(modelId: String?) {
    _state.update { it.copy(filterModelId = modelId) }
  }

  fun updateSortBy(sortBy: DeviceSortOption) {
    _state.update { it.copy(sortBy = sortBy) }
  }

  fun selectDevice(device: Device?) {
    _state.update { it.copy(selectedDevice = device) }
  }

  fun updateDeviceStatus(device: Device, newStatus: DeviceStatus) {
    if (_state.value.isUpdatingStatus) return

    _state.update { it.copy(isUpdatingStatus = true) }

    viewModelScope.launch {
      val result = repository.updateDeviceStatus(device, newStatus)

      result.fold(
        onSuccess = { updatedDevice ->
          _state.update { currentState ->
            val updatedList = currentState.devices.map {
              if (it.id == updatedDevice.id) updatedDevice else it
            }

            currentState.copy(
              devices = updatedList,
              selectedDevice = updatedDevice,
              isUpdatingStatus = false
            )
          }
        },
        onFailure = { exception ->
          _state.update {
            it.copy(isUpdatingStatus = false, error = exception.message)
          }
        }
      )
    }
  }
  
  fun saveMapState(zoom: Double, lat: Double, lon: Double) {
    _state.update {
      it.copy(
        mapZoom = zoom,
        mapCenterLat = lat,
        mapCenterLon = lon
      )
    }
  }
}