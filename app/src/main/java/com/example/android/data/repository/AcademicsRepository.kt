package com.example.android.data.repository

import android.content.Context
import com.example.android.data.network.ApiService
import com.example.android.data.network.NetworkModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber

/**
 * Academics Repository
 * Handles Course Registration, Exams, Results, and Course Work.
 */
class AcademicsRepository(context: Context? = null) {

    private val api: ApiService by lazy {
        NetworkModule.apiInstance ?: throw IllegalStateException("API not initialized. Call StudentRepository.init(context)")
    }

    suspend fun getCourseRegistration(userId: String): List<Map<String, Any>> {
        return try {
            val res = api.getCourseRegistration()
            if (res.isSuccessful) {
                res.body()?.items?.map {
                    mapOf(
                        "course_code" to it.course_code,
                        "course_name" to it.course_name,
                        "credits" to it.credits,
                        "semester" to it.semester,
                        "status" to it.status
                    )
                } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getCourseWork(userId: String): List<Map<String, Any>> {
        return try {
            val res = api.getCourseWork()
            if (res.isSuccessful) {
                res.body()?.items?.map {
                    mapOf(
                        "course_code" to it.course_code,
                        "assignment" to it.assignment,
                        "marks" to it.marks,
                        "max_marks" to it.max_marks,
                        "due_date" to it.due_date,
                        "status" to it.status
                    )
                } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) { emptyList() }
    }

    fun observeAssignments(userId: String): Flow<List<Map<String, Any>>> = flow {
         try {
            val res = api.getCourseWork()
            if (res.isSuccessful) {
                val list = res.body()?.items?.map {
                    mapOf(
                        "id" to it.course_code + "_" + it.assignment,
                        "courseId" to it.course_code,
                        "title" to it.assignment,
                        "due" to it.due_date,
                        "status" to it.status
                    )
                } ?: emptyList()
                emit(list)
            } else {
                emit(emptyList())
            }
         } catch (e: Exception) { emit(emptyList()) }
    }

    suspend fun getExamResult(userId: String): List<Map<String, Any>> {
         return try {
             val res = api.getExamResult()
             if (res.isSuccessful) {
                 res.body()?.items?.map {
                    mapOf(
                        "course_code" to it.course_code,
                        "course_name" to it.course_name,
                        "score" to it.score,
                        "grade" to it.grade_letter,
                        "status" to if(it.approved) "Published" else "Pending"
                    )
                 } ?: emptyList()
             } else {
                 emptyList()
             }
         } catch (e: Exception) { emptyList() }
    }
    
    suspend fun getExamCard(userId: String): List<Map<String, Any>> {
         return try {
             val res = api.getExamCard()
             if (res.isSuccessful) {
                 res.body()?.items?.map {
                    mapOf(
                        "course_code" to it.course_code,
                        "course_name" to it.course_name,
                        "exam_date" to (it.date ?: ""),
                        "start_time" to (it.start_time ?: ""),
                        "venue" to (it.venue ?: "")
                    )
                 } ?: emptyList()
             } else {
                 emptyList()
             }
         } catch (e: Exception) { emptyList() }
    }

    suspend fun getTimetable(): Result<List<ApiService.Lecture>> {
        return try {
            val response = api.getTimetable()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.items)
            } else {
                Result.failure(Exception("Failed to fetch timetable: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUpcomingActivities(userId: String): Map<String, List<Map<String, Any>>> {
        return mapOf("classes" to emptyList(), "assignments" to emptyList()) 
    }

    suspend fun getEnrolledCoursesDetails(userId: String): List<Map<String, Any>> = emptyList()

    suspend fun getUnitContent(courseCode: String): Map<String, Any> = emptyMap()

    suspend fun getUserProfile(type: String): com.example.android.data.model.User? {
        // Mock implementation
        return com.example.android.data.model.User(id="acad1", email="student@example.com", firstName="Student", lastName="User", role=com.example.android.data.model.UserRole.STUDENT)
    }

    suspend fun getFeeBalance(userId: String): Map<String, Any> {
         // Mock implementation for validation
         return mapOf("balance" to 0.0, "currency" to "KES")
    }

    suspend fun diagnoseUser(userId: String): String {
        return "SQL Backend Active"
    }

    suspend fun getInsights(userId: String): Map<String, Any> {
        // Mock data for insights
        return mapOf(
            "gpa_trend" to listOf(3.5, 3.6, 3.7, 3.8, 3.8),
            "risk_score" to 0.1,
            "completion_probability" to 0.95,
            "recommendations" to listOf("Keep up the good work!", "Consider taking Advanced Math.")
        )
    }

    suspend fun createDevAdminProfile(userId: String, email: String) {
        // Mock implementation for development
        // In a real app, this would likely call an API to init a profile
    }
}
