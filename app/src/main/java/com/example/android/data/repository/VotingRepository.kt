package com.example.android.data.repository

import android.content.Context
import com.example.android.data.network.ApiService
import com.example.android.data.network.NetworkModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * VotingRepository
 * Handles Elections, Candidates, and Votes.
 */
class VotingRepository(context: Context? = null) {

    private val api: ApiService by lazy {
        NetworkModule.apiInstance ?: throw IllegalStateException("API not initialized. Call StudentRepository.init(context)")
    }

    fun getElections(): Flow<List<Map<String, Any>>> = flow {
        try {
            val res = api.listElections()
            if (res.isSuccessful) {
                val list = res.body()?.elections?.map {
                    mapOf("id" to it.id, "title" to it.title)
                } ?: emptyList()
                emit(list)
            } else {
                emit(emptyList())
            }
        } catch (e: Exception) { emit(emptyList()) }
    }
    
    fun getCandidates(electionId: String): Flow<List<Map<String, Any>>> = flow {
         try {
            val res = api.getElection(electionId)
            if (res.isSuccessful) {
                val list = res.body()?.candidates?.map {
                    mapOf("id" to it.name, "name" to it.name, "vote_count" to 0)
                } ?: emptyList()
                emit(list)
            } else {
                emit(emptyList())
            }
         } catch (e: Exception) { emit(emptyList()) }
    }
    
    suspend fun createElection(title: String): Result<Unit> {
        return try {
             val res = api.createElection(ApiService.CreateElectionRequest(title))
             if (res.isSuccessful) {
                 Result.success(Unit)
             } else {
                 Result.failure(Exception("Failed to create election: ${res.code()} ${res.message()}"))
             }
        } catch (e: Exception) { Result.failure(e) }
    }
    
    suspend fun addCandidate(electionId: String, name: String): Result<Unit> {
         return try {
             val res = api.addCandidate(electionId, ApiService.AddCandidateRequest(name))
             if (res.isSuccessful) {
                 Result.success(Unit)
             } else {
                 Result.failure(Exception("Failed to add candidate: ${res.code()} ${res.message()}"))
             }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun hasUserVoted(electionId: String, userId: String): Boolean = false 

    suspend fun castVote(electionId: String, candidateId: String, userId: String): Result<Unit> {
         return try {
             val res = api.castVote(electionId, ApiService.CastVoteRequest(candidate = candidateId))
             if (res.isSuccessful) {
                 Result.success(Unit)
             } else {
                 Result.failure(Exception("Failed to cast vote: ${res.code()} ${res.message()}"))
             }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getUserProfile(type: String): com.example.android.data.model.User? {
        // Mock implementation
        return com.example.android.data.model.User(id="voter1", email="student@example.com", firstName="Student", lastName="User", role=com.example.android.data.model.UserRole.STUDENT)
    }
}
