package com.example.android.data.repository

import android.content.Context
import com.example.android.data.prefs.UserPrefs
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(private val context: Context) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val userPrefs: UserPrefs = UserPrefs(context)
    
    suspend fun signUp(email: String, password: String, fullName: String, admissionNo: String? = null): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            
            if (user != null) {
                // Return success immediately, actual user profile creation in Firestore 
                // should ideally happen via a Cloud Function trigger on auth creation,
                // or we can explicitly create it here if we inject FirestoreRepository.
                // For this refactor, we will rely on the UI/signup flow to call 
                // FirestoreRepository.updateUserProfile or createProfile separately,
                // or we can trust the previous implementation approach which was minimalist.
                
                // Let's assume we want to be safe and just return success.
                val tokenResult = user.getIdToken(false).await()
                userPrefs.setAuthToken(tokenResult.token)
                Result.success(user)
            } else {
                Result.failure(Exception("Failed to create user"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            
            if (user != null) {
                val tokenResult = user.getIdToken(false).await()
                val token = tokenResult.token
                if (token != null && token.isNotBlank()) {
                    userPrefs.setAuthToken(token)
                    Result.success(token)
                } else {
                    Result.failure(Exception("Failed to get authentication token"))
                }
            } else {
                Result.failure(Exception("Login failed"))
            }
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("invalid-email") == true -> "Invalid email address"
                e.message?.contains("user-not-found") == true -> "No account found with this email"
                e.message?.contains("wrong-password") == true -> "Incorrect password"
                e.message?.contains("network") == true -> "Network error. Please check your connection"
                else -> e.message ?: "Login failed. Please try again"
            }
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun logout() {
        auth.signOut()
        userPrefs.setAuthToken(null)
    }
    
    suspend fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }
    
    suspend fun getCurrentToken(): String? {
        return try {
            auth.currentUser?.getIdToken(false)?.await()?.token
        } catch (e: Exception) {
            userPrefs.authToken.first()
        }
    }
    
    suspend fun isLoggedIn(): Boolean {
        return auth.currentUser != null || getCurrentToken() != null
    }
    
    fun getCurrentUserSync(): FirebaseUser? {
        return auth.currentUser
    }
}





