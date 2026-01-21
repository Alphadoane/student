package com.example.android.data.repository

import com.example.android.data.model.User
import com.example.android.data.model.UserRole
import com.google.firebase.firestore.FirebaseFirestore

import com.google.firebase.firestore.Query
import com.google.firebase.firestore.FirebaseFirestoreSettings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    init {
        // Enable Offline Persistence (Robustness)
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        try {
            db.firestoreSettings = settings
        } catch (e: Exception) {
            // Settings might already be set, ignore
        }
    }

    // Profile
    suspend fun getUserProfile(userId: String): User? {
        return try {
            val snapshot = db.collection("users").document(userId).get().await()
            if (snapshot.exists()) {
                val data = snapshot.data ?: return null
                User(
                    id = userId,
                    email = data["email"] as? String ?: "",
                    firstName = data["firstName"] as? String ?: "",
                    lastName = data["lastName"] as? String ?: "",
                    role = UserRole.fromString(data["role"] as? String),
                    regNumber = data["regNumber"] as? String,
                    course = data["course"] as? String,
                    department = data["department"] as? String
                )
            } else {
                null
            }
        } catch (e: Exception) {
            println("❌ [FirestoreRepository] Error fetching user profile: ${e.message}")
            null
        }
    }
    
    suspend fun updateUserProfile(userId: String, data: Map<String, Any>): Result<Unit> {
        return try {
            // Protect role updates - in a real app, this should be enforced by security rules
            // or a cloud function. For now, we trust the client logic to not send 'role' 
            // unless authorized (e.g. Admin).
            db.collection("users").document(userId).set(data, com.google.firebase.firestore.SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // DIAGNOSTIC TOOL
    suspend fun diagnoseUser(userId: String): String {
        return try {
            val docRef = db.collection("users").document(userId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                "SUCCESS: Found Doc. Role=[${snapshot.getString("role")}], Email=[${snapshot.getString("email")}]"
            } else {
                "FAILURE: Doc 'users/$userId' does not exist."
            }
        } catch (e: Exception) {
            "ERROR: ${e.message}"
        }
    }
    
    // DEV TOOL: FIX MISSING PROFILE
    suspend fun createDevAdminProfile(userId: String, email: String) {
        val adminData = hashMapOf(
            "id" to userId,
            "email" to email,
            "firstName" to "Admin",
            "lastName" to "User",
            "role" to "ADMIN",
            "regNumber" to "ADMIN001",
            "department" to "ICT",
            "createdAt" to com.google.firebase.Timestamp.now()
        )
        db.collection("users").document(userId).set(adminData).await()
    }
    
    // Virtual Campus - Zoom Rooms (Real-time)
    fun getZoomRooms(): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("zoom_rooms")
            .orderBy("start_time", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                val rooms = snapshot?.documents?.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                trySend(rooms)
            }
        awaitClose { listener.remove() }
    }
    
    // Academics: Course Registration
    suspend fun getCourseRegistration(userId: String): List<Map<String, Any>> {
        return try {
            db.collection("course_registration")
                .whereEqualTo("user_id", userId)
                .get().await().documents.map { it.data ?: emptyMap() }
        } catch (e: Exception) {
             // In production, log error or rethrow
            emptyList()
        }
    }
    
    // Assignments (Real-time)
    fun observeAssignments(userId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("assignments")
            //.whereEqualTo("courseId", "...") // Filter by student's courses in real app
            .orderBy("due", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    return@addSnapshotListener
                }
                val assignments = snapshot?.documents?.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                trySend(assignments)
            }
        awaitClose { listener.remove() }
    }

    // Virtual Campus: Upcoming Activities
    suspend fun getUpcomingActivities(userId: String): Map<String, List<Map<String, Any>>> {
        return try {
            // Simplified: Fetch from a single 'activities' collection
             val snapshot = db.collection("activities").get().await()
             val activities = snapshot.documents.map { it.data ?: emptyMap() }
             
             // Group manually for demo structure
             val classes = activities.filter { it["type"] == "class" }
             val assignments = activities.filter { it["type"] == "assignment" }
             
             mapOf("classes" to classes, "assignments" to assignments)
        } catch (e: Exception) {
            mapOf("classes" to emptyList(), "assignments" to emptyList())
        }
    }

    suspend fun getEnrolledCoursesDetails(userId: String): List<Map<String, Any>> {
        return try {
            db.collection("courses").get().await().documents.map { it.data ?: emptyMap() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUnitContent(courseCode: String): Map<String, Any> {
       return try {
            val doc = db.collection("course_content").document(courseCode).get().await()
            doc.data ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    // Meeting / Virtual Campus Real-time
    suspend fun joinMeeting(meetingId: String, userId: String, userName: String): Result<Unit> {
        return try {
             val participant = hashMapOf(
                 "id" to userId,
                 "name" to userName,
                 "video" to true,
                 "audio" to true,
                 "hand_raised" to false,
                 "color" to kotlin.random.Random.nextLong(0xFFFFFFFF)
             )
             db.collection("meetings").document(meetingId).collection("participants").document(userId).set(participant).await()
             Result.success(Unit)
        } catch (e: Exception) {
             Result.failure(e)
        }
    }

    fun observeParticipants(meetingId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("meetings").document(meetingId).collection("participants")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                val participants = snapshot?.documents?.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                trySend(participants)
            }
        awaitClose { listener.remove() }
    }
    
    data class Book(
        val title: String,
        val author: String,
        val callNumber: String,
        val status: String,
        val color: Long
    )

    suspend fun getLibraryBooks(category: String): List<Book> {
        return try {
            val snapshot = db.collection("library")
                .whereEqualTo("category", category)
                .get().await()
            
            snapshot.documents.mapNotNull { doc ->
                val data = doc.data
                if (data != null) {
                    Book(
                        title = data["title"] as? String ?: "",
                        author = data["author"] as? String ?: "",
                        callNumber = data["callNumber"] as? String ?: "",
                        status = data["status"] as? String ?: "Available",
                        color = (data["color"] as? Number)?.toLong() ?: 0xFF1976D2
                    )
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Finance Payment (Write to DB)
    suspend fun processPayment(userId: String, amount: Double, method: String): Result<String> {
        return try {
            val txn = hashMapOf(
                "userId" to userId,
                "amount" to amount,
                "method" to method,
                "date" to com.google.firebase.Timestamp.now(),
                "status" to "Success", // In real world, status comes from gateway callback
                "ref" to "TXN-${System.currentTimeMillis()}"
            )
            val doc = db.collection("transactions").add(txn).await()
            Result.success("Payment successful. Ref: ${doc.id}")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getReceipts(userId: String): List<Map<String, Any>> {
         return try {
            db.collection("transactions")
                .whereEqualTo("userId", userId)
                .orderBy("date", Query.Direction.DESCENDING)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getInsights(userId: String): Map<String, Any> {
         return try {
            db.collection("insights").document(userId).get().await().data ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }
    // --- Admin: Academic Administration ---

    suspend fun createSemester(name: String, startDate: String, endDate: String): Result<String> {
        return try {
            val semester = hashMapOf(
                "name" to name,
                "startDate" to startDate,
                "endDate" to endDate,
                "isActive" to true,
                "createdAt" to com.google.firebase.Timestamp.now()
            )
            val doc = db.collection("semesters").add(semester).await()
            
            // Optional: Mark all other semesters as inactive if this is a new active one
            // In a real app, this would be a transaction or Cloud Function
            
            Result.success(doc.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSemesters(): List<Map<String, Any>> {
        return try {
            db.collection("semesters")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun endSemester(semesterId: String): Result<Unit> {
        return try {
            db.collection("semesters").document(semesterId)
                .update("isActive", false)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createUnit(code: String, title: String, department: String): Result<String> {
         return try {
            val unit = hashMapOf(
                "code" to code,
                "title" to title,
                "department" to department,
                "lecturerId" to null
            )
            // Use code as ID for uniqueness
            db.collection("units").document(code).set(unit).await()
            Result.success(code)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUnits(): List<Map<String, Any>> {
        return try {
            db.collection("units").get().await().documents.map { 
                 val data = it.data?.toMutableMap() ?: mutableMapOf()
                 data["id"] = it.id
                 data
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun assignLecturerToUnit(unitCode: String, lecturerId: String, lecturerName: String): Result<Unit> {
        return try {
            db.collection("units").document(unitCode)
                .update("lecturerId", lecturerId, "lecturerName", lecturerName)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Admin: Finance & Audit ---

    suspend fun getAllTransactions(limit: Long = 50): List<Map<String, Any>> {
        return try {
            db.collection("transactions")
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(limit)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun verifyTransaction(transactionId: String, adminId: String): Result<Unit> {
        return try {
            db.collection("transactions").document(transactionId)
                .update("status", "Verified", "verifiedBy", adminId)
                .await()
            logAudit(adminId, "VERIFY_TRANSACTION", "Verified transaction $transactionId")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logAudit(userId: String, action: String, details: String) {
        try {
            val log = hashMapOf(
                "userId" to userId,
                "action" to action,
                "details" to details,
                "timestamp" to com.google.firebase.Timestamp.now()
            )
            db.collection("audit_logs").add(log) // Fire and forget
        } catch (e: Exception) {
            // Ignore audit failure to not block user action
        }
    }

    suspend fun getAuditLogs(limit: Long = 100): List<Map<String, Any>> {
         return try {
            db.collection("audit_logs")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }
    // --- Staff: Teaching & Content ---

    suspend fun getStaffUnits(staffId: String): List<Map<String, Any>> {
        return try {
            db.collection("units")
                .whereEqualTo("lecturerId", staffId)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getEnrolledStudents(unitCode: String): List<Map<String, Any>> {
        // In a real app, join 'course_registration' with 'users'
        // Simplified: Fetch registrations, then fetch user details (or store mini-user in registration)
        return try {
             // Mocking: Return all students for now or use a proper relation if seeded
             // For this demo, we'll return a dummy list if empty, or filter users by role STUDENT
             // Better: Query specifically.
             val users = db.collection("users").whereEqualTo("role", "STUDENT").get().await()
             users.documents.map { 
                 val data = it.data?.toMutableMap() ?: mutableMapOf()
                 data["id"] = it.id
                 data
             }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateStudentGrade(studentId: String, unitCode: String, grades: Map<String, Any>): Result<Unit> {
        return try {
            val gradeDoc = hashMapOf(
                "studentId" to studentId,
                "unitCode" to unitCode,
                "grades" to grades,
                "updatedAt" to com.google.firebase.Timestamp.now()
            )
            // Use composite key or separate collection
            db.collection("grades")
                .document("${studentId}_${unitCode}")
                .set(gradeDoc)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun uploadCourseMaterial(courseId: String, title: String, type: String, uri: String, lecturerId: String): Result<Unit> {
        return try {
            val material = hashMapOf(
                "courseId" to courseId,
                "title" to title,
                "type" to type,
                "uri" to uri,
                "lecturerId" to lecturerId,
                "date" to com.google.firebase.Timestamp.now()
            )
            db.collection("course_materials").add(material).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCourseMaterials(courseId: String): List<Map<String, Any>> {
        return try {
            db.collection("course_materials")
                .whereEqualTo("courseId", courseId)
                .orderBy("date", Query.Direction.DESCENDING)
                .get().await().documents.map {
                     val data = it.data?.toMutableMap() ?: mutableMapOf()
                     data["id"] = it.id
                     data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- Student: Finance ---
    suspend fun getFeeBalance(userId: String): Map<String, Any> {
        return try {
            db.collection("fee_balances").document(userId).get().await().data ?: emptyMap()
        } catch (e: Exception) {
            mapOf("balance" to 0.0, "currency" to "KES")
        }
    }

    // --- Admin: Support ---
    suspend fun getSupportTickets(filter: String?): List<Map<String, Any>> {
        return try {
            var query: Query = db.collection("support_tickets")
            if (filter != null) {
                query = query.whereEqualTo("status", filter)
            }
            query.orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await().documents.map {
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateTicketStatus(ticketId: String, status: String, adminId: String) {
        try {
            db.collection("support_tickets").document(ticketId)
                .update("status", status, "updatedBy", adminId)
                .await()
        } catch (e: Exception) {
            // Log error
        }
    }

    suspend fun submitComplaint(userId: String, title: String, description: String, category: String): Result<Unit> {
        return try {
            val complaint = hashMapOf(
                "userId" to userId,
                "title" to title,
                "description" to description,
                "category" to category,
                "status" to "Pending",
                "created_at" to com.google.firebase.Timestamp.now()
            )
            db.collection("complaints").add(complaint).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getComplaints(userId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("complaints")
            .whereEqualTo("userId", userId)
            .orderBy("created_at", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                val complaints = snapshot?.documents?.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                trySend(complaints)
            }
        awaitClose { listener.remove() }
    }

    // --- Admin: User Search ---
    suspend fun searchUser(query: String): User? {
        return try {
            // Try by regNumber
            var snapshot = db.collection("users").whereEqualTo("regNumber", query).limit(1).get().await()
            if (snapshot.isEmpty) {
                // Try by email
                snapshot = db.collection("users").whereEqualTo("email", query).limit(1).get().await()
            }
            
            if (!snapshot.isEmpty) {
                val doc = snapshot.documents.first()
                val data = doc.data
                if (data != null) {
                    User(
                        id = doc.id,
                        email = data["email"] as? String ?: "",
                        firstName = data["firstName"] as? String ?: "",
                        lastName = data["lastName"] as? String ?: "",
                        role = UserRole.fromString(data["role"] as? String),
                        regNumber = data["regNumber"] as? String,
                        course = data["course"] as? String,
                        department = data["department"] as? String
                    )
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }
    // --- Voting System ---
    fun getElections(): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("elections")
            .orderBy("created_at", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    return@addSnapshotListener
                }
                val elections = snapshot?.documents?.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                trySend(elections)
            }
        awaitClose { listener.remove() }
    }

    fun getCandidates(electionId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = db.collection("elections").document(electionId).collection("candidates")
            .orderBy("vote_count", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    return@addSnapshotListener
                }
                val candidates = snapshot?.documents?.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = doc.id
                    data
                } ?: emptyList()
                trySend(candidates)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createElection(title: String): Result<Unit> {
        return try {
            val election = hashMapOf(
                "title" to title,
                "status" to "OPEN",
                "created_at" to com.google.firebase.Timestamp.now()
            )
            db.collection("elections").add(election).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCandidate(electionId: String, name: String): Result<Unit> {
        return try {
            val candidate = hashMapOf(
                "name" to name,
                "vote_count" to 0
            )
            db.collection("elections").document(electionId).collection("candidates").add(candidate).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hasUserVoted(electionId: String, userId: String): Boolean {
        return try {
            val doc = db.collection("elections").document(electionId)
                .collection("votes").document(userId).get().await()
            doc.exists()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun castVote(electionId: String, candidateId: String, userId: String): Result<Unit> {
        return try {
            val electionRef = db.collection("elections").document(electionId)
            val candidateRef = electionRef.collection("candidates").document(candidateId)
            val voteRef = electionRef.collection("votes").document(userId)

            db.runTransaction { transaction ->
                val voteSnapshot = transaction.get(voteRef)
                if (voteSnapshot.exists()) {
                    throw Exception("User already voted")
                }

                transaction.set(voteRef, mapOf("timestamp" to com.google.firebase.Timestamp.now()))
                transaction.update(candidateRef, "vote_count", com.google.firebase.firestore.FieldValue.increment(1))
            }.await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Academics: Results & Exams ---
    suspend fun getCourseWork(userId: String): List<Map<String, Any>> {
         return try {
            db.collection("course_work")
                .whereEqualTo("userId", userId)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getExamCard(userId: String): List<Map<String, Any>> {
         return try {
             // Mock implementation or real fetch
             // In real app, this joins courses with exam timetables
             val snapshot = db.collection("exam_cards").document(userId).collection("exams").get().await()
             if (snapshot.isEmpty) {
                 // Return mock data for demo if empty
                 listOf(
                    mapOf("course_code" to "CS101", "course_name" to "Intro to CS", "venue" to "Hall A", "exam_date" to com.google.firebase.Timestamp.now()),
                    mapOf("course_code" to "MATH201", "course_name" to "Calculus II", "venue" to "LH 3", "exam_date" to com.google.firebase.Timestamp.now())
                 )
             } else {
                 snapshot.documents.map { it.data ?: emptyMap() }
             }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getExamResult(userId: String): List<Map<String, Any>> {
         return try {
            db.collection("exam_results")
                .whereEqualTo("userId", userId)
                .get().await().documents.map { 
                    val data = it.data?.toMutableMap() ?: mutableMapOf()
                    data["id"] = it.id
                    data
                }
        } catch (e: Exception) {
            emptyList()
        }
    }
}





