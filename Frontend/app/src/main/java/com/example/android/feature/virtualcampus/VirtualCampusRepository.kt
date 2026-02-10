package com.example.android.feature.virtualcampus

import android.content.Context
import com.example.android.core.data.network.ApiService
import com.example.android.core.data.network.NetworkModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Virtual Campus Repository
 * Handles Zoom Rooms, Attendance, and Library.
 */
class VirtualCampusRepository(context: Context? = null) {

    private val api: ApiService by lazy {
        NetworkModule.apiInstance ?: throw IllegalStateException("API not initialized. Call StudentRepository.init(context)")
    }
    
    // Data Class for Book (Moved here)
    data class Book(
        val title: String,
        val author: String,
        val callNumber: String,
        val status: String,
        val color: Long
    )

    data class UserProfile(
        val id: String,
        val name: String,
        val email: String,
        val role: String = "student"
    )

    suspend fun getUserProfile(type: String): com.example.android.core.data.network.ProfileResponse? {
        return try {
            val res = api.getProfile()
            if (res.isSuccessful) res.body() else null
        } catch (e: Exception) { null }
    }

    suspend fun getUpcomingActivities(userId: String): Map<String, List<Map<String, Any>>>? {
        return try {
            val res = api.getTimetable()
            if (res.isSuccessful && res.body() != null) {
                val lectures = res.body()!!.items.map {
                    mapOf(
                        "id" to it.id.toString(),
                        "title" to it.courseName,
                        "course" to it.courseCode,
                        "time" to it.startTime,
                        "venue" to it.venue,
                        "day" to it.dayOfWeek
                    )
                }
                // No real "assignments" for staff in the timetable API yet, 
                // but we can return empty list or mock based on courses.
                mapOf(
                    "classes" to lectures,
                    "assignments" to emptyList()
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getLectures(): List<ApiService.Lecture> {
        return try {
            val res = api.getTimetable()
            if (res.isSuccessful) res.body()?.items ?: emptyList() else emptyList()
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getEnrolledCoursesDetails(userId: String): List<Map<String, Any>> {
        // Mock implementation
        return listOf(
            mapOf(
                "code" to "CS401",
                "name" to "Advanced Algorithms",
                "lecturer" to "Dr. Smith",
                "time" to "Mon 10:00 AM",
                "venue" to "Room 301",
                "color" to 0xFF1E88E5
            ),
            mapOf(
                "code" to "SE302",
                "name" to "Software Engineering",
                "lecturer" to "Prof. Johnson",
                "time" to "Tue 2:00 PM",
                "venue" to "Lab 2",
                "color" to 0xFF43A047
            )
        )
    }

    suspend fun getUnitContent(courseCode: String): Map<String, Any>? {
        // Mock implementation
        return mapOf(
            "title" to "Advanced Algorithms",
            "announcements" to listOf("Midterm exam next week", "Assignment 3 released"),
            "modules" to listOf(
                mapOf(
                    "title" to "Data Structures Review",
                    "resources" to listOf("Lecture Notes.pdf", "Introduction Video")
                ),
                mapOf(
                    "title" to "Graph Algorithms",
                    "resources" to listOf("Dijkstra's Algorithm.pdf")
                )
            )
        )
    }

    fun getZoomRooms(): Flow<List<Map<String, Any>>> = flow {
        try {
            val res = api.getZoomRooms()
            if (res.isSuccessful) {
                val list = res.body()?.rooms?.map { 
                    mapOf(
                        "id" to it.id,
                        "course_code" to it.course_code,
                        "course_title" to it.course_title,
                        "start_time" to (it.start_time ?: ""),
                        "join_url" to it.join_url,
                        "host_url" to (it.host_url ?: ""),
                        "is_host" to it.is_host
                    )
                } ?: emptyList()
                emit(list)
            } else {
                emit(emptyList())
            }
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    suspend fun createZoomRoom(courseCode: String, title: String, startTime: String): Result<String> {
        return try {
            val res = api.createZoomRoom(ApiService.CreateZoomRoomRequest(courseCode, title, startTime))
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.joinUrl)
            } else {
                Result.failure(Exception("Failed to create room: ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinMeeting(meetingId: String, userId: String, userName: String): Result<Unit> = Result.success(Unit)

    fun observeParticipants(meetingId: String): Flow<List<Map<String, Any>>> = emptyFlow()

    suspend fun getLibraryBooks(category: String): List<Book> {
        return emptyList()
    }
}
