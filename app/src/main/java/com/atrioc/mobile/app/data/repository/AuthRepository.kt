package com.atrioc.mobile.app.data.repository

import com.atrioc.mobile.app.data.LoginRequest
import com.atrioc.mobile.app.data.api.ApiClient
import com.atrioc.mobile.app.data.storage.TokenManager
import java.io.IOException

class AuthRepository {
  private val apiService = ApiClient.apiService

  suspend fun login(login: String, pass: String): Result<Unit> {
    return try {
      val request = LoginRequest(login, pass)
      val response = apiService.login(request)

      if (!response.isSuccessful) {
        val errorMessage = when (response.code()) {
          400 -> "Bad request"
          401 -> "Incorrect username or password"
          403 -> "Access denied"
          404 -> "Server not found"
          in 500..599 -> "Internal server error. Please try again later"
          else -> "Unknown network error (Code: ${response.code()})"
        }
        return Result.failure(Exception(errorMessage))
      }

      val body = response.body()
      if (body != null) {
        TokenManager.saveToken(body.accessToken)
        Result.success(Unit)
      } else {
        Result.failure(Exception("Empty response from the server"))
      }
    } catch (e: IOException) {
      Result.failure(Exception("Unable to connect to the server"))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  fun logout() {
    TokenManager.clearToken()
  }

  fun isLoggedIn(): Boolean {
    return TokenManager.getToken() != null
  }
}