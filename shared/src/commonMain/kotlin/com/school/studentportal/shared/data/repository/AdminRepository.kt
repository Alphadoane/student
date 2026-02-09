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

    // Curriculum & Units (Mocked for parity with Android app)
    suspend fun getUnits(): List<Map<String, Any>> = listOf(
        mapOf("code" to "CS101", "title" to "Intro to CS", "department" to "Computer Science"),
        mapOf("code" to "MATH101", "title" to "Calculus I", "department" to "Mathematics")
    )

    suspend fun createUnit(code: String, title: String, department: String): Result<String> = Result.success(code)
    
    suspend fun assignLecturerToUnit(unitCode: String, lecturerId: String, lecturerName: String): Result<Unit> = Result.success(Unit)

    // Semesters (Mocked)
    suspend fun getSemesters(): List<Map<String, Any>> = listOf(
        mapOf("id" to "1", "name" to "Jan-Apr 2024", "startDate" to "2024-01-08", "endDate" to "2024-04-26", "isActive" to true),
        mapOf("id" to "2", "name" to "Sep-Dec 2023", "startDate" to "2023-09-04", "endDate" to "2023-12-15", "isActive" to false)
    )

    suspend fun createSemester(name: String, startDate: String, endDate: String): Result<String> = Result.success("stub_id")
    
    suspend fun endSemester(id: String): Result<Unit> = Result.success(Unit)
}
