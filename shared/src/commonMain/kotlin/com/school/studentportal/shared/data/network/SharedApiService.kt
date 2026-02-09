package com.school.studentportal.shared.data.network

import com.school.studentportal.shared.data.model.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class SharedApiService(private val tokenManager: TokenManager) {
    private val client = KtorClient.client

    private suspend fun authHeader(): String? {
        return tokenManager.getAccessToken()?.let { "Bearer $it" }
    }

    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = client.post("auth/login") {
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Login failed: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(): Result<ProfileResponse> {
        return try {
            val response = client.get("profile/me") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch profile"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun impersonate(email: String): Result<LoginResponse> {
        return try {
             val response = client.post("auth/impersonate") {
                authHeader()?.let { header("Authorization", it) }
                setBody(ImpersonationRequest(email))
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Impersonation failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUsers(): Result<List<UserDto>> {
        return try {
            val response = client.get("users") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch users"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdminStats(): Result<AdminStatsResponse> {
        return try {
            val response = client.get("admin/stats") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch stats"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Support
    suspend fun getSupportTickets(): Result<SupportTicketsResponse> {
        return try {
            val response = client.get("support/tickets") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch tickets"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createSupportTicket(title: String, description: String, category: String, priority: String): Result<SupportTicketItem> {
         return try {
            val response = client.post("support/tickets") {
                authHeader()?.let { header("Authorization", it) }
                setBody(CreateTicketRequest(title, description, category, priority))
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to create ticket"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Academics
    suspend fun getAvailableCourses(): Result<List<AcademicCourse>> {
        return try {
            val response = client.get("academics/courses/available") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch courses"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun enrollCourses(courseIds: List<Int>): Result<EnrollmentResponse> {
        return try {
            val response = client.post("academics/enroll") {
                authHeader()?.let { header("Authorization", it) }
                setBody(CourseRegistrationRequest(courseIds))
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Enrollment failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getExamResults(): Result<List<ExamResult>> {
        return try {
            val response = client.get("academics/results") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch results"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTimetable(): Result<List<TimetableEntry>> {
        return try {
            val response = client.get("academics/timetable") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch timetable"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Admin - Elections
    suspend fun getElections(): Result<List<Election>> {
        return try {
            val response = client.get("admin/elections") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch elections"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createElection(request: ElectionRequest): Result<Election> {
        return try {
            val response = client.post("admin/elections") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to create election"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCandidate(electionId: Int, request: CandidateRequest): Result<Candidate> {
        return try {
            val response = client.post("admin/elections/$electionId/candidates") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to add candidate"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Staff
    suspend fun getStaffCourses(): Result<List<StaffCourse>> {
        return try {
            val response = client.get("staff/courses") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch staff courses"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCourseStudents(courseId: Int): Result<List<StudentGrade>> {
        return try {
            val response = client.get("staff/courses/$courseId/students") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch students"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitGrades(request: SubmitGradesRequest): Result<ApiResponse> {
        return try {
            val response = client.post("staff/grades/submit") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to submit grades"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadContent(request: ContentUploadRequest): Result<ApiResponse> {
        return try {
            val response = client.post("staff/content/upload") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to upload content"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    // Admission
    suspend fun getPrograms(): Result<List<AdmissionProgram>> {
        return try {
            val response = client.get("admission/programs") // Check URL correctness
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch programs"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitApplication(request: ApplyRequest): Result<AdmissionApplication> {
        return try {
            val response = client.post("admission/apply") {
                 setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                 Result.failure(Exception("Submission failed: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkStatus(query: String): Result<AdmissionApplication> {
        return try {
            val response = client.get("admission/status") {
                parameter("q", query)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Application not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun finalizeApplication(appId: String): Result<Unit> {
         return try {
            val response = client.post("admission/applications/$appId/submit")
            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Final submission failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun uploadDocument(appId: String, type: String, fileBytes: ByteArray, fileName: String): Result<Unit> {
        return try {
             val response = client.submitFormWithBinaryData(
                url = "admission/applications/$appId/upload",
                formData = io.ktor.client.request.forms.formData {
                    append("type", type)
                    append("file", fileBytes, io.ktor.http.Headers.build {
                        append(io.ktor.http.HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        append(io.ktor.http.HttpHeaders.ContentType, "application/octet-stream")
                    })
                }
            )
            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Upload failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Virtual Campus
    suspend fun getZoomRooms(): Result<ZoomRoomListResponse> {
        return try {
            val response = client.get("vc/zoom/rooms") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch zoom rooms"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createZoomRoom(request: CreateZoomRoomRequest): Result<ZoomRoom> {
        return try {
            val response = client.post("vc/zoom/rooms") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to create zoom room"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Finance
    suspend fun getFeeBalance(): Result<FeeBalanceResponse> {
        return try {
            val response = client.get("finance/balance") {
                authHeader()?.let { header("Authorization", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Failed to fetch balance"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun initiateStkPush(request: StkPushRequest): Result<ApiResponse> {
        return try {
            val response = client.post("finance/stk-push") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("STK Push failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun initiatePaystackPayment(request: StkPushRequest): Result<PaystackInitResponse> {
        return try {
            val response = client.post("finance/paystack-initialize") {
                authHeader()?.let { header("Authorization", it) }
                setBody(request)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body())
            } else {
                Result.failure(Exception("Bank Payment initialization failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
