package com.atrioc.mobile.app.data.repository

import com.atrioc.mobile.app.data.Profile
import com.atrioc.mobile.app.data.api.ApiClient
import java.io.IOException

class ProfileRepository {
  private val apiService = ApiClient.apiService

  suspend fun getProfile(): Result<Profile> {
    return try {
      val response = apiService.getProfile()

      if (!response.isSuccessful) {
        return Result.failure(Exception("Loading error: code ${response.code()}"))
      }

      val body =
        response.body() ?: return Result.failure(Exception("Empty response from the server"))

      Result.success(
        Profile(
          id = body.id,
          email = body.email,
          phone = body.phone,
          login = body.login,
          role = body.role,
          name = body.name,
          surname = body.surname,
        )
      )
    } catch (e: IOException) {
      Result.failure(Exception("Unable to connect to the server"))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}