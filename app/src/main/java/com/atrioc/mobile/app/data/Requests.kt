package com.atrioc.mobile.app.data

import com.google.gson.annotations.SerializedName

enum class SortOrder(val orderName: String, val apiValue: String) {
  @SerializedName("asc")
  ASCENDING("Ascending", "asc"),

  @SerializedName("desc")
  DESCENDING("Descending", "desc");

  override fun toString(): String = apiValue
}

data class LoginRequest(
  val login: String,
  val password: String
)

data class UpdateDeviceStatusRequest(
  val status: DeviceStatus
)

enum class DeviceSortOption(val optionName: String, val apiValue: String) {

  @SerializedName("modelName")
  MODEL_NAME("Model name", "modelName"),

  @SerializedName("serialNumber")
  SERIAL_NUMBER("Serial number", "serialNumber"),

  @SerializedName("customName")
  CUSTOM_NAME("Custom name", "customName"),

  @SerializedName("batteryLevel")
  BATTERY_LEVEL("Battery level", "batteryLevel");

  override fun toString(): String = apiValue
}

enum class DeviceModelSortOption(val optionName: String, val apiValue: String) {
  @SerializedName("name")
  NAME("By name", "name");

  override fun toString(): String = apiValue
}

// NOTE: it seems like Retrofit doesn't work well with query params objects
//data class GetPageRequest<TSortOption : Enum<TSortOption>>(
//  val skip: Int = 0,
//  val take: Int = 100,
//  val sortOrder: SortOrder,
//  val sortOption: TSortOption
//)
