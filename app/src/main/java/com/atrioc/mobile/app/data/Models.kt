package com.atrioc.mobile.app.data

import com.google.gson.annotations.SerializedName

data class Coordinates(
  val longitude: Double,
  val latitude: Double
)

data class DeviceModel(
  val id: String,
  val name: String
)

enum class DeviceStatus(val statusName: String, val apiValue: String) {
  @SerializedName("in_stock")
  IN_STOCK("In stock", "in_stock"),

  @SerializedName("deployed")
  DEPLOYED("Deployed", "deployed"),

  @SerializedName("fixing")
  FIXING("Fixing", "fixing"),

  @SerializedName("decommissioned")
  DECOMMISSIONED("Decommissioned", "decommissioned");

  override fun toString(): String = apiValue
}

data class Device(
  val id: String,
  val model: DeviceModel,
  val serialNumber: String,
  val status: DeviceStatus,
  val customName: String? = null,
  val batteryLevel: Int? = null,
  val lastSeenAt: String? = null,
  val isActive: Boolean,
  val location: Coordinates? = null
)

enum class ProfileRole(val roleName: String, val apiValue: String) {
  @SerializedName("superadmin")
  SUPER_ADMIN("Superadmin", "superadmin"),

  @SerializedName("admin")
  ADMIN("Admin", "admin");

  override fun toString(): String = apiValue
}

data class Profile(
  val id: String,
  val login: String,
  val role: ProfileRole,
  val name: String? = null,
  val surname: String? = null,
  val phone: String? = null,
  val email: String? = null,
)