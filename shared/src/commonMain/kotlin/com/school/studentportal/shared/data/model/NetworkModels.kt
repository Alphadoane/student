package com.school.studentportal.shared.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class LoginRequest(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String
)

@Serializable
data class LoginResponse(
    val access: String,
    val refresh: String,
    val user: ProfileResponse? = null
)

@Serializable
data class ProfileResponse(
    val id: String,
    val admission_no: String? = null,
    val full_name: String? = null,
    val email: String? = null,
    val role: String? = null,
    val course: String? = null
)

@Serializable
data class ImpersonationRequest(
    @SerialName("email") val email: String
)

@Serializable
data class ChangePasswordRequest(
    val old_password: String,
    val new_password: String
)

@Serializable
data class PasswordResetRequest(val email: String)

@Serializable
data class PasswordResetVerify(val email: String, val otp_code: String, val new_password: String)

@Serializable
data class ApiResponse(val detail: String)

@Serializable
data class UserDto(
    val id: String,
    val first_name: String,
    val last_name: String,
    val email: String,
    val role: String
)

@Serializable
data class AdminStatsResponse(
    val total_users: Int,
    val students: Int,
    val staff: Int,
    val active_elections: Int,
    val pending_tickets: Int,
    val db_status: String
)

@Serializable
data class ElectionListResponse(val elections: List<Election>)

@Serializable
data class Election(
    val id: Int,
    val title: String,
    val description: String,
    val start_date: String,
    val end_date: String,
    val is_active: Boolean,
    val candidates: List<Candidate> = emptyList()
)

@Serializable
data class Candidate(
    val id: Int,
    val name: String,
    val position: String,
    val bio: String,
    val votes: Int,
    val slogan: String? = null
)

@Serializable
data class ElectionRequest(
    val title: String,
    val description: String,
    val end_date: String
)

@Serializable
data class CandidateRequest(
    val name: String,
    val slogan: String
)

@Serializable
data class CourseOption(
    val code: String,
    val name: String
)

@Serializable
data class LecturerOption(
    val employee_id: String,
    val name: String
)

@Serializable
data class AllocateLectureRequest(
    val course_code: String,
    val employee_id: String,
    val day: String,
    val start_time: String,
    val end_time: String,
    val venue: String
)

@Serializable
data class AllocationOptionsResponse(
    val courses: List<CourseOption>,
    val lecturers: List<LecturerOption>
)

@Serializable
data class SupportTicketItem(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val priority: String,
    val created_at: String
)

@Serializable
data class SupportTicketsResponse(val items: List<SupportTicketItem>)

@Serializable
data class TicketDetailsResponse(
    val id: Int,
    val title: String,
    val description: String
)

@Serializable
data class TicketReplyRequest(val message: String)

@Serializable
data class CreateTicketRequest(
    val title: String,
    val description: String,
    val category: String,
    val priority: String
)

@Serializable
data class TicketMessage(
    val id: Int,
    val message: String,
    val sender: String,
    val created_at: String
)

@Serializable
data class AcademicCourse(
    val id: Int,
    val code: String,
    val title: String,
    val description: String? = null,
    val credits: Int,
    val is_enrolled: Boolean = false,
    val semester: String? = null
)

@Serializable
data class EnrollmentResponse(
    val enrollment_id: Int,
    val status: String,
    val date: String
)

@Serializable
data class ExamResult(
    val id: Int,
    val course_code: String,
    val course_title: String,
    val grade: String,
    val score: Int,
    val semester: String,
    val academic_year: String
)

@Serializable
data class TimetableEntry(
    val id: Int,
    val course_code: String,
    val course_title: String,
    val day: String,
    val start_time: String,
    val end_time: String,
    val venue: String,
    val lecturer: String? = null
)

@Serializable
data class CourseRegistrationRequest(
    val course_ids: List<Int>
)

// Staff Models
@Serializable
data class StaffCourse(
    val id: Int,
    val code: String,
    val title: String,
    val student_count: Int = 0,
    val semester: String? = null
)

@Serializable
data class StudentGrade(
    val student_id: String,
    val student_name: String,
    val course_code: String,
    val grade: String? = null,
    val score: Int? = null
)

@Serializable
data class SubmitGradesRequest(
    val course_id: Int,
    val grades: List<StudentGradeUpdate>
)

@Serializable
data class StudentGradeUpdate(
    val student_id: String,
    val score: Int
)

@Serializable
data class ContentUploadRequest(
    val course_id: Int,
    val title: String,
    val content_type: String, // e.g., "PDF", "LINK", "VIDEO"
    val content_url: String? = null,
    val description: String? = null
)

// Virtual Campus / Zoom
@Serializable
data class ZoomRoom(
    val id: String,
    val course_code: String,
    val course_title: String,
    val start_time: String?,
    val join_url: String,
    val host_url: String? = null,
    val is_host: Boolean = false
)

@Serializable
data class ZoomRoomListResponse(val rooms: List<ZoomRoom>)

@Serializable
data class CreateZoomRoomRequest(
    val course_code: String,
    val title: String,
    val start_time: String
)
@Serializable
data class StkPushRequest(
    val amount: Double? = null,
    val payment_type: String = "FULL"
)

@Serializable
data class PaystackInitResponse(
    @SerialName("authorization_url") val authorizationUrl: String,
    @SerialName("access_code") val accessCode: String,
    val reference: String
)

@Serializable
data class FeeBalanceResponse(
    val balance: Double
)
