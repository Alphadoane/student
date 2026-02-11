package com.school.studentportal.shared.data.repository

import com.school.studentportal.shared.data.model.*
import com.school.studentportal.shared.data.network.SharedApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdminRepository(private val api: SharedApiService) {

    private val _users = MutableStateFlow<List<UserDto>>(emptyList())
    val users: StateFlow<List<UserDto>> = _users.asStateFlow()

    private val _stats = MutableStateFlow<AdminStatsResponse?>(null)
    val stats: StateFlow<AdminStatsResponse?> = _stats.asStateFlow()

    private val _elections = MutableStateFlow<List<Election>>(emptyList())
    val elections: StateFlow<List<Election>> = _elections.asStateFlow()

    suspend fun refreshUsers(): Result<List<UserDto>> {
        val result = api.getUsers()
        if (result.isSuccess) {
            _users.value = result.getOrNull() ?: emptyList()
        }
        return result
    }

    suspend fun refreshStats(): Result<AdminStatsResponse> {
        val result = api.getAdminStats()
        if (result.isSuccess) {
            _stats.value = result.getOrNull()
        }
        return result
    }

    suspend fun refreshElections(): Result<List<Election>> {
        val result = api.getElections()
        if (result.isSuccess) {
            _elections.value = result.getOrNull() ?: emptyList()
        }
        return result
    }

    suspend fun createElection(title: String, description: String, endDate: String): Result<Election> {
        return api.createElection(ElectionRequest(title, description, endDate))
    }

    suspend fun addCandidate(electionId: Int, name: String, slogan: String): Result<Candidate> {
        return api.addCandidate(electionId, CandidateRequest(name, slogan))
    }
}
