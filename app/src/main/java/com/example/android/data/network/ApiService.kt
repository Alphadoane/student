package com.example.android.data.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Url

@Serializable
data class LoginRequest(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String
) {
    override fun toString(): String = "LoginRequest(username='$username')"
}

@Serializable
data class ImpersonationRequest(
    @SerialName("email") val email: String
)

@Serializable
data class LoginResponse(
    val access: String,
    val refresh: String,
    val user: ProfileResponse? = null
) {
    override fun toString(): String = "LoginResponse(access=***, refresh=***, user=$user)"
}

@Serializable
data class ProfileResponse(
    val id: String,
    val admission_no: String? = null,
    val full_name: String,
    val email: String,
    val role: String? = null,
    val course: String? = null
)

@Serializable
data class UserDto(val id: String, val name: String, val email: String)


interface ApiService {
    @POST("auth/login")
    @Headers("Content-Type: application/json", "Accept: application/json")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/impersonate")
    @Headers("Content-Type: application/json", "Accept: application/json")
    suspend fun impersonate(@Body request: ImpersonationRequest): Response<LoginResponse>
    
    @GET("profile/me")
    suspend fun getProfile(): Response<ProfileResponse>

    @GET("users")
    suspend fun getUsers(): Response<List<UserDto>>
    
    @GET("admin/stats")
    suspend fun getAdminStats(): Response<com.example.android.data.model.AdminStats>

    @POST("admin/broadcast/send")
    suspend fun sendBroadcast(@Body request: BroadcastRequest): Response<Unit>

    @POST("auth/register")
    suspend fun createUser(@Body request: com.example.android.data.model.CreateUserRequest): Response<com.example.android.data.model.CreateUserResponse>

    // Voting
    @GET("voting/elections")
    suspend fun getElections(): Response<com.example.android.data.model.ElectionListResponse>

    @POST("voting/elections")
    suspend fun createElection(@Body request: com.example.android.data.model.ElectionRequest): Response<com.example.android.data.model.Election>

    @POST("voting/elections/{id}/candidates")
    suspend fun addCandidate(@Path("id") electionId: Int, @Body request: com.example.android.data.model.CandidateRequest): Response<com.example.android.data.model.Candidate>

    @POST("voting/elections/{id}/vote")
    suspend fun castVote(@Path("id") electionId: Int, @Body request: com.example.android.data.model.VoteRequest): Response<Unit>
    
    @GET("voting/elections/{id}/results")
    suspend fun getElectionResults(@Path("id") electionId: Int): Response<com.example.android.data.model.ElectionResultsResponse>

    // Voting
    @Serializable
    data class ElectionResponse(val id: String, val title: String)

    @Serializable
    data class ElectionsListResponse(val elections: List<ElectionResponse>)

    @Serializable
    data class CreateElectionRequest(val title: String)

    @Serializable
    data class ElectionDetailResponse(val id: String, val title: String, val candidates: List<CandidateDto> = emptyList(), val results: Map<String, Int>? = null)

    @Serializable
    data class CandidateDto(val name: String)

    @Serializable
    data class AddCandidateRequest(val name: String)

    @Serializable
    data class CastVoteRequest(val candidate: String)

    @Serializable
    data class VoteResultItem(val candidate: String, val votes: Int)

    @Serializable
    data class VoteResultsResponse(val results: List<VoteResultItem>)

    @GET("voting/elections")
    suspend fun listElections(): Response<ElectionsListResponse>

    @POST("voting/elections")
    suspend fun createElection(@Body request: CreateElectionRequest): Response<ElectionResponse>

    @GET("voting/elections/{id}")
    suspend fun getElection(@Path("id") id: String): Response<ElectionDetailResponse>

    @POST("voting/elections/{id}/candidates")
    suspend fun addCandidate(@Path("id") id: String, @Body request: AddCandidateRequest): Response<Map<String, String>>

    @POST("voting/elections/{id}/vote")
    suspend fun castVote(@Path("id") id: String, @Body request: CastVoteRequest): Response<Map<String, String>>

    @GET("voting/elections/{id}/results")
    suspend fun getResults(@Path("id") id: String): Response<VoteResultsResponse>

    // Virtual Campus - Zoom Rooms
    @Serializable
    data class ZoomRoom(
        val id: String,
        val course_code: String,
        val course_title: String,
        val start_time: String,
        val join_url: String,
    )

    @Serializable
    data class ZoomRoomsResponse(val rooms: List<ZoomRoom>)

    @GET("virtual/zoom-rooms")
    suspend fun getZoomRooms(): Response<ZoomRoomsResponse>

    // Attendance
    @Serializable
    data class MarkAttendanceRequest(val course_id: String? = null)

    @Serializable
    data class AttendanceSummary(val present: Int, val enrolled: Int)

    @POST("virtual/zoom-rooms/{roomId}/attendance/mark")
    suspend fun markAttendance(@Path("roomId") roomId: String, @Body request: MarkAttendanceRequest = MarkAttendanceRequest()): Response<Map<String, String>>

    @GET("virtual/zoom-rooms/{roomId}/attendance/summary")
    suspend fun getAttendanceSummary(@Path("roomId") roomId: String, @retrofit2.http.Query("course_id") courseId: String? = null, @retrofit2.http.Query("date") date: String? = null): Response<AttendanceSummary>

    // Academics - Course Registration
    @Serializable
    data class CourseRegistrationItem(
        val course_code: String,
        val course_name: String,
        val credits: Int,
        val semester: String,
        val status: String
    )

    @Serializable
    data class CourseRegistrationResponse(val items: List<CourseRegistrationItem>)

    @GET("academics/course-registration")
    suspend fun getCourseRegistration(): Response<CourseRegistrationResponse>

    // Academics - Course Work
    @Serializable
    data class CourseWorkItem(
        val course_code: String,
        val assignment: String,
        val marks: Double,
        val max_marks: Double,
        val due_date: String,
        val status: String
    )
    @Serializable
    data class CourseWorkResponse(val items: List<CourseWorkItem>)
    @GET("academics/course-work")
    suspend fun getCourseWork(): Response<CourseWorkResponse>

    // Academics - Exam Card
    @Serializable
    data class ExamCardItem(
        val id: String? = null,
        val course_code: String,
        val course_name: String,
        val date: String? = null,
        val start_time: String? = null,
        val end_time: String? = null,
        val venue: String? = null
    )
    @Serializable
    data class ExamCardResponse(val items: List<ExamCardItem>)
    @GET("academics/exam-card")
    suspend fun getExamCard(): Response<ExamCardResponse>

    // Academics - Exam Audit
    @Serializable
    data class ExamAuditItem(
        val course_code: String,
        val audit_note: String,
        val status: String
    )
    @Serializable
    data class ExamAuditResponse(val items: List<ExamAuditItem>)
    @GET("academics/exam-audit")
    suspend fun getExamAudit(): Response<ExamAuditResponse>

    // Academics - Exam Result
    @Serializable
    data class ExamResultItem(
        val course_code: String,
        val course_name: String,
        val score: Double,
        val grade_letter: String,
        val approved: Boolean
    )
    @Serializable
    data class ExamResultResponse(val items: List<ExamResultItem>)
    @GET("academics/result")
    suspend fun getExamResult(): Response<ExamResultResponse>

    // Academics - Academic Leave
    @Serializable
    data class AcademicLeaveItem(
        val request_id: String? = null,
        val start_date: String? = null,
        val end_date: String? = null,
        val status: String? = null
    )
    @Serializable
    data class AcademicLeaveResponse(val items: List<AcademicLeaveItem>)
    @GET("academics/academic-leave")
    suspend fun getAcademicLeave(): Response<AcademicLeaveResponse>

    // Academics - Clearance
    @Serializable
    data class ClearanceItem(
        val department: String? = null,
        val status: String? = null,
            val remark: String? = null
    )
    @Serializable
    data class ClearanceResponse(val items: List<ClearanceItem>)
    @GET("academics/clearance")
    suspend fun getClearance(): Response<ClearanceResponse>

    // Finance
    @Serializable
    data class FinanceBalanceResponse(val balance: Double)
    
    @GET("finance/view-balance")
    suspend fun getFeeBalance(): Response<FinanceBalanceResponse>

    @Serializable
    data class ReceiptItem(
        val receipt_no: String,
        val amount: Double,
        val date: String,
        val description: String
    )
    @Serializable
    data class ReceiptsResponse(val receipts: List<ReceiptItem>)
    
    @GET("finance/receipts")
    suspend fun getReceipts(): Response<ReceiptsResponse>

    // Support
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
    data class CreateTicketRequest(
        val title: String,
        val description: String,
        val category: String,
        val priority: String
    )

    @GET("support/tickets")
    suspend fun getSupportTickets(): Response<SupportTicketsResponse>
    
    @GET("support/tickets/{id}")
    suspend fun getTicketDetails(@Path("id") id: String): Response<com.example.android.data.model.TicketDetailsResponse>

    @POST("support/tickets")
    suspend fun createSupportTicket(@Body request: CreateTicketRequest): Response<SupportTicketItem>
    
    @POST("support/tickets/{id}")
    suspend fun replyToTicket(@Path("id") id: String, @Body request: com.example.android.data.model.TicketReplyRequest): Response<com.example.android.data.model.TicketMessage>
    
    @POST("support/tickets/{id}/status")
    suspend fun updateTicketStatus(@Path("id") id: String, @Body request: com.example.android.data.model.UpdateTicketStatusRequest): Response<com.example.android.data.model.Ticket>

    // Admission
    @GET("admission/programs")
    suspend fun getPrograms(): Response<List<com.example.android.data.model.AdmissionProgram>>

    @POST("admission/apply")
    suspend fun applyAdmission(@Body request: com.example.android.data.model.ApplyRequest): Response<com.example.android.data.model.AdmissionApplication>

    @GET("admission/status")
    suspend fun checkStatus(@retrofit2.http.Query("q") query: String): Response<com.example.android.data.model.AdmissionApplication>

    @GET("admission/list")
    suspend fun getApplications(@retrofit2.http.Query("phase") phase: String? = null): Response<List<com.example.android.data.model.AdmissionApplication>>
    
    @POST("admission/programs/create")
    suspend fun createProgram(@Body program: com.example.android.data.model.AdmissionProgram): Response<com.example.android.data.model.AdmissionProgram>
    
    @PUT("admission/programs/{id}")
    suspend fun updateProgram(@Path("id") id: Int, @Body program: com.example.android.data.model.AdmissionProgram): Response<com.example.android.data.model.AdmissionProgram>
    
    @DELETE("admission/programs/{id}")
    suspend fun deleteProgram(@Path("id") id: Int): Response<Unit>

    @POST("admission/enroll/{id}")
    suspend fun enrollStudent(@Path("id") id: String): Response<Map<String, String>>

    @POST("admission/phase/{id}")
    suspend fun updatePhase(@Path("id") id: String, @Body body: Map<String, String>): Response<com.example.android.data.model.AdmissionApplication>

    @POST("admission/submit/{id}")
    suspend fun submitApplication(@Path("id") id: String): Response<Map<String, String>>

    @retrofit2.http.Multipart
    @POST("admission/upload/{id}")
    suspend fun uploadDocument(
        @Path("id") id: String,
        @retrofit2.http.Part file: okhttp3.MultipartBody.Part,
        @retrofit2.http.Part("document_type") type: okhttp3.RequestBody
    ): Response<Map<String, String>>

    @POST("auth/password/change")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<Map<String, String>>

    @POST("admin/users/{id}/reset-password")
    suspend fun resetUserPassword(@Path("id") id: String): Response<Map<String, String>>
}

@Serializable
data class BroadcastRequest(
    val title: String,
    val message: String,
    val target_audience: String
)

@Serializable
data class ChangePasswordRequest(
    val old_password: String,
    val new_password: String
)
