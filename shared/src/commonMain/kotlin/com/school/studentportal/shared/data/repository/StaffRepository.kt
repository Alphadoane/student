package com.school.studentportal.shared.data.repository

import com.school.studentportal.shared.data.model.*
import com.school.studentportal.shared.data.network.SharedApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StaffRepository(private val api: SharedApiService) {

    private val _assignedCourses = MutableStateFlow<List<StaffCourse>>(emptyList())
    val assignedCourses: StateFlow<List<StaffCourse>> = _assignedCourses.asStateFlow()

    suspend fun refreshStaffCourses(): Result<List<StaffCourse>> {
        val result = api.getStaffCourses()
        if (result.isSuccess) {
            _assignedCourses.value = result.getOrNull() ?: emptyList()
        }
        return result
    }

    suspend fun getCourseStudents(courseId: Int): Result<List<StudentGrade>> {
        return api.getCourseStudents(courseId)
    }

    suspend fun submitGrades(courseId: Int, grades: List<StudentGradeUpdate>): Result<ApiResponse> {
        return api.submitGrades(SubmitGradesRequest(courseId, grades))
    }

    suspend fun uploadContent(courseId: Int, title: String, type: String, url: String, desc: String?): Result<ApiResponse> {
        return api.uploadContent(ContentUploadRequest(courseId, title, type, url, desc))
    }
}
