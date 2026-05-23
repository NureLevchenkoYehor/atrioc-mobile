package com.atrioc.mobile.app.data

data class PageResponse<T>(
  val data: List<T>,
  val meta: PageResponseMeta
)

data class PageResponseMeta(
  val total: Int,
  val skip: Int,
  val take: Int
)

data class LoginResponse(
  val accessToken: String
)

data class LocationResponse(
  val locationId: String,
  val coordinates: Coordinates
)

data class DeviceResponse(
  val id: String,
  val modelId: String,
  val serialNumber: String,
  val status: DeviceStatus,
  val customName: String? = null,
  val batteryLevel: Int? = null,
  val lastSeenAt: String? = null,
  val isActive: Boolean,
  val location: LocationResponse? = null
)

data class DeviceModelResponse(
  val id: String,
  val name: String
)

data class DeviceCountResponse(
  val deviceCount: Int
)

data class ProfileResponse(
  val id: String,
  val login: String,
  val role: ProfileRole,
  val name: String? = null,
  val surname: String? = null,
  val phone: String? = null,
  val email: String? = null,
)
