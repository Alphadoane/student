package com.example.android.data.repository

import android.content.Context
import com.example.android.data.network.ApiService
import com.example.android.data.network.LoginRequest
import com.example.android.data.network.NetworkModule
import com.example.android.data.prefs.UserPrefs

import kotlinx.coroutines.flow.first

class AuthRepository(private val context: Context) {
    private val api: ApiService by lazy { NetworkModule.createApiService(context) }
    private val userPrefs: UserPrefs = UserPrefs(context)
    
    suspend fun signUp(email: String, password: String, fullName: String, admissionNo: String? = null): Result<Any?> {
         return Result.failure(Exception("Self-registration is disabled. Please contact the administrator."))
    }
    
    suspend fun login(email: String, password: String): Result<Pair<String, com.example.android.data.network.ProfileResponse?>> {
        return try {
            val response = api.login(LoginRequest(username = email, password = password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    // Save access token
                    userPrefs.setAuthToken(body.access)
                    Result.success(Pair(body.access, body.user))
                } else {
                    Result.failure(Exception("Login failed: Empty response body"))
                }
            } else {
                Result.failure(Exception("Login failed: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
             val errorMessage = when {
                e.message?.contains("ConnectException") == true -> "Network error. Check connection."
                else -> e.message ?: "Login failed"
            }
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun logout() {
        userPrefs.setAuthToken(null)
    }
    
    suspend fun getCurrentToken(): String? {
         return userPrefs.authToken.first().takeIf { !it.isNullOrBlank() }
    }
    
    suspend fun isLoggedIn(): Boolean {
        return getCurrentToken() != null
    }
}
