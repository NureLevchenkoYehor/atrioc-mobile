package com.atrioc.mobile.app.data.api

import com.atrioc.mobile.app.data.DeviceModelResponse
import com.atrioc.mobile.app.data.DeviceModelSortOption
import com.atrioc.mobile.app.data.DeviceResponse
import com.atrioc.mobile.app.data.DeviceSortOption
import com.atrioc.mobile.app.data.DeviceStatus
import com.atrioc.mobile.app.data.LoginRequest
import com.atrioc.mobile.app.data.LoginResponse
import com.atrioc.mobile.app.data.PageResponse
import com.atrioc.mobile.app.data.ProfileResponse
import com.atrioc.mobile.app.data.SortOrder
import com.atrioc.mobile.app.data.UpdateDeviceStatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
  @POST("auth/login")
  suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

  @GET("profiles/me")
  suspend fun getProfile(): Response<ProfileResponse>

  // NOTE: using enums instead of strings may be a bad idea
  @GET("devices")
  suspend fun getDevices(
    @Query("skip") skip: Int? = null,
    @Query("take") take: Int? = null,
    @Query("name") name: String? = null,
    @Query("serial") serial: String? = null,
    @Query("status") status: DeviceStatus? = null,
    @Query("active") active: String? = null,
    @Query("modelId") modelId: String? = null,
    @Query("sortOrder") sortOrder: SortOrder? = null,
    @Query("sortBy") sortBy: DeviceSortOption? = null,
  ): Response<PageResponse<DeviceResponse>>

  @PATCH("devices/{id}")
  suspend fun updateDeviceStatus(
    @Path("id") id: String,
    @Body request: UpdateDeviceStatusRequest
  ): Response<DeviceResponse>

  @GET("device-models")
  suspend fun getDeviceModels(
    @Query("skip") skip: Int? = null,
    @Query("take") take: Int? = null,
    @Query("search") search: String? = null,
    @Query("sortOrder") sortOrder: SortOrder? = null,
    @Query("sortBy") sortBy: DeviceModelSortOption? = null,
  ): Response<PageResponse<DeviceModelResponse>>
}
