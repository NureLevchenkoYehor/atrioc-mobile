package com.atrioc.mobile.app.data.storage

import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.atrioc.mobile.app.App

object TokenManager {
  private const val PREFS_NAME = "secure_prefs"
  private const val TOKEN_KEY = "access_token"

  private val masterKey = MasterKey.Builder(App.context)
    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
    .build()

  private val sharedPreferences = EncryptedSharedPreferences.create(
    App.context,
    PREFS_NAME,
    masterKey,
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
  )

  fun saveToken(token: String) {
    sharedPreferences.edit { putString(TOKEN_KEY, token) }
  }

  fun getToken(): String? {
    return sharedPreferences.getString(TOKEN_KEY, null)
  }

  fun clearToken() {
    sharedPreferences.edit { remove(TOKEN_KEY) }
  }
}