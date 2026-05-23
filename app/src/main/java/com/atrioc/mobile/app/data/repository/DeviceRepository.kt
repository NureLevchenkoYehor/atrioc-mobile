package com.atrioc.mobile.app.data.repository

import com.atrioc.mobile.app.data.Device
import com.atrioc.mobile.app.data.DeviceModel
import com.atrioc.mobile.app.data.DeviceModelResponse
import com.atrioc.mobile.app.data.DeviceSortOption
import com.atrioc.mobile.app.data.DeviceStatus
import com.atrioc.mobile.app.data.SortOrder
import com.atrioc.mobile.app.data.UpdateDeviceStatusRequest
import com.atrioc.mobile.app.data.api.ApiClient
import java.io.IOException

class DeviceRepository {
  private val apiService = ApiClient.apiService

  suspend fun getDevices(
    page: Int? = null,
    limit: Int? = null,
    name: String? = null,
    serial: String? = null,
    status: DeviceStatus? = null,
    active: String? = null,
    modelId: String? = null,
    sortOrder: SortOrder? = null,
    sortBy: DeviceSortOption? = null
  ): Result<List<Device>> {
    return try {
      val takeValue = limit ?: 20
      val skipValue = if (page != null) (page - 1) * takeValue else 0

      val getDevicesResponse = apiService.getDevices(
        skipValue, takeValue, name, serial, status, active, modelId, sortOrder, sortBy
      )

      if (!getDevicesResponse.isSuccessful) {
        val errorMessage = when (getDevicesResponse.code()) {
          400 -> "Bad request"
          in 500..599 -> "Internal server error. Please try again later"
          else -> "Unknown network error (Code: ${getDevicesResponse.code()})"
        }
        return Result.failure(Exception(errorMessage))
      }
      val devicePage = getDevicesResponse.body()
        ?: return Result.failure(Exception("Empty response from the server"))

      val getDeviceModelsResponse = apiService.getDeviceModels()
      if (!getDeviceModelsResponse.isSuccessful) {
        val errorMessage = when (getDeviceModelsResponse.code()) {
          400 -> "Bad request"
          in 500..599 -> "Internal server error. Please try again later"
          else -> "Unknown network error (Code: ${getDeviceModelsResponse.code()})"
        }
        return Result.failure(Exception(errorMessage))
      }

      val deviceModelPage = getDeviceModelsResponse.body()
        ?: return Result.failure(Exception("Empty response from the server"))

      val modelsMap = deviceModelPage.data.associateBy { it.id }

      val devices = devicePage.data.map { deviceResponse ->
        val modelResponse = modelsMap[deviceResponse.modelId]
          ?: DeviceModelResponse(id = deviceResponse.modelId, name = "Unknown Model")

        Device(
          id = deviceResponse.id,
          model = DeviceModel(
            id = modelResponse.id,
            name = modelResponse.name
          ),
          serialNumber = deviceResponse.serialNumber,
          status = deviceResponse.status,
          customName = deviceResponse.customName,
          batteryLevel = deviceResponse.batteryLevel,
          lastSeenAt = deviceResponse.lastSeenAt,
          isActive = deviceResponse.isActive,
          location = deviceResponse.location?.coordinates
        )
      }.toList()

      Result.success(devices)
    } catch (e: IOException) {
      Result.failure(Exception("Unable to connect to the server"))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun updateDeviceStatus(
    device: Device,
    newStatus: DeviceStatus
  ): Result<Device> {
    return try {
      val request = UpdateDeviceStatusRequest(newStatus)
      val response = apiService.updateDeviceStatus(device.id, request)

      if (!response.isSuccessful) {
        return Result.failure(Exception("Update error: code ${response.code()}"))
      }

      Result.success(device.copy(status = newStatus))
    } catch (e: IOException) {
      Result.failure(Exception("Unable to connect to the server"))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}