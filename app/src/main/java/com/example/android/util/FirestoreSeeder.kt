package com.example.android.util

import com.example.android.data.model.User
import com.example.android.data.model.UserRole
import com.example.android.data.repository.FirestoreRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreSeeder {
    private val db = FirebaseFirestore.getInstance()

    suspend fun seedInitialData(): Result<String> {
        return try {
            // 0. Ensure Authentication (Anonymous) to bypass security rules
            // Most Firestore rules require 'request.auth != null'
            if (FirebaseAuth.getInstance().currentUser == null) {
                try {
                    FirebaseAuth.getInstance().signInAnonymously().await()
                } catch (e: Exception) {
                    // Log warning but PROCEED. 
                    // If the user set "Test Mode" (public access), the write might still work 
                    // even if Auth failed.
                    println("⚠️ [FirestoreSeeder] Anon Login Failed: ${e.message}. Attempting write without Auth...")
                }
            }

            // 1. Create Sample Users (We can't create Auth users programmatically without Admin SDK easily, 
            // but we can create the Firestore profiles which will match if the user signs up with these emails)
            // Or better, we just create the Firestore documents. The user will need to SignUp with these emails 
            // OR we rely on the fact that if they sign up, we might overwrite or they can Edit the doc.
            
            // Actually, for testing, we can creates "profiles" that will be fetched if the auth ID matches. 
            // Since we don't have the Auth UIDs yet, we can't fully link them unless we create them now.
            
            // Alternative: Create a "Demo Mode" or just create documents that can be manually linked or referenced.
            // BUT, the user asked to "write the design in it".
            
            // Let's create a set of "Standard" data that isn't user specific first.
            // e.g. Elections, Courses, Library Books.
            
            seedAllModules()

            Result.success("Global data seeded successfully.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Function to seed a specific user profile after they have logged in/signed up
    suspend fun seedUserProfile(userId: String, role: UserRole, email: String): Result<Unit> {
        return try {
            val user = when(role) {
                UserRole.STUDENT -> User(
                    id = userId,
                    email = email,
                    firstName = "Student",
                    lastName = "User",
                    role = UserRole.STUDENT,
                    regNumber = "KCA/001/2024",
                    course = "BSc. Software Development"
                )
                UserRole.STAFF -> User(
                    id = userId,
                    email = email,
                    firstName = "Dr. Staff",
                    lastName = "Member",
                    role = UserRole.STAFF,
                    regNumber = "EMP-001",
                    department = "School of Technology"
                )
                UserRole.ADMIN -> User(
                    id = userId,
                    email = email,
                    firstName = "System",
                    lastName = "Admin",
                    role = UserRole.ADMIN
                )
                UserRole.TECHNICAL_SUPPORT -> User(
                    id = userId,
                    email = email,
                    firstName = "Tech",
                    lastName = "Support",
                    role = UserRole.TECHNICAL_SUPPORT
                )
            }
            
            val userData = mapOf(
                "id" to user.id,
                "email" to user.email,
                "firstName" to user.firstName,
                "lastName" to user.lastName,
                "role" to user.role.name,
                "regNumber" to (user.regNumber ?: ""),
                "course" to (user.course ?: ""),
                "department" to (user.department ?: "")
            )
            
            db.collection("users").document(userId).set(userData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedElections() {
        val election = hashMapOf(
            "title" to "KCA Student Council 2025",
            "created_at" to com.google.firebase.Timestamp.now(),
            "status" to "OPEN"
        )
        val electionRef = db.collection("elections").add(election).await()
        
        // Candidates
        val candidates = listOf("Jane Doe", "John Smith", "Alice Wonder")
        candidates.forEach { name ->
            val candidate = hashMapOf(
                "election_id" to electionRef.id,
                "name" to name,
                "vote_count" to (10..100).random()
            )
            db.collection("candidates").add(candidate).await()
        }
    }
    
    // We can add more seeders here
    private suspend fun seedCourses() {
        val courses = listOf(
            mapOf("code" to "BSD", "name" to "BSc. Software Development", "faculty" to "Technology"),
            mapOf("code" to "BIT", "name" to "BSc. Information Technology", "faculty" to "Technology"),
            mapOf("code" to "BBA", "name" to "Bachelor of Business Admin", "faculty" to "Business")
        )

        courses.forEach { course ->
            db.collection("courses").document(course["code"] as String).set(course).await()
        }
        
        // Seed Units for BSD
        val units = listOf(
            mapOf("code" to "BSD101", "name" to "Intro to Programming", "courseId" to "BSD", "lecturer" to "Dr. Kamau"),
            mapOf("code" to "BSD102", "name" to "Database Systems", "courseId" to "BSD", "lecturer" to "Prof. Omondi"),
            mapOf("code" to "MAT201", "name" to "Discrete Math", "courseId" to "BSD", "lecturer" to "Dr. Alice")
        )
        units.forEach { unit ->
            db.collection("units").document(unit["code"] as String).set(unit).await()
        }
    }

    private suspend fun seedLibrary() {
        val books = listOf(
            mapOf("isbn" to "978-0131103627", "title" to "The C Programming Language", "author" to "Kernighan & Ritchie", "category" to "Technology", "available" to 5),
            mapOf("isbn" to "978-0132350884", "title" to "Clean Code", "author" to "Robert C. Martin", "category" to "Technology", "available" to 2),
            mapOf("isbn" to "978-0136083238", "title" to "Business Statistics", "author" to "David F. Groebner", "category" to "Business", "available" to 10)
        )
        books.forEach { book ->
            db.collection("library_books").document(book["isbn"] as String).set(book).await()
        }
    }

    private suspend fun seedFinance() {
        // Sample Fee Statements linking to students (assuming student IDs will mock match)
        val transactions = listOf(
            mapOf("studentId" to "student_1", "amount" to 50000, "type" to "Tuition Fee", "date" to "2024-01-15", "status" to "PAID"),
            mapOf("studentId" to "student_1", "amount" to 2000, "type" to "Library Fine", "date" to "2024-02-10", "status" to "PENDING"),
            mapOf("studentId" to "student_2", "amount" to 45000, "type" to "Tuition Fee", "date" to "2024-01-20", "status" to "PAID")
        )
        transactions.forEach { trans ->
            db.collection("finance_transactions").add(trans).await()
        }
    }

    private suspend fun seedSupport() {
         val tickets = listOf(
            mapOf("userId" to "student_1", "subject" to "Login Issue", "description" to "Cannot access portal", "status" to "OPEN", "priority" to "HIGH"),
            mapOf("userId" to "staff_1", "subject" to "Projector Faulty", "description" to "Room 304 projector failing", "status" to "RESOLVED", "priority" to "MEDIUM")
        )
        tickets.forEach { ticket ->
             db.collection("support_tickets").add(ticket).await()
        }
    }
    
    private suspend fun seedSampleUsers() {
        // 1. Admin User
        val adminUser = mapOf(
            "id" to "admin_user_id", // User must sign up with 'admin@kca.ac.ke' to claim this
             "email" to "admin@kca.ac.ke",
            "firstName" to "Admin",
            "lastName" to "User",
            "role" to "ADMIN",
            "regNumber" to "ADMIN001",
            "department" to "Administration"
        )
        // We use a fixed ID for the document so we can overwrite it easily. 
        // Real Auth UID will be different, but for 'profile lookup' by email (if supported) or 
        // just manual claiming, this acts as the 'approved profile'.
        // BETTER APPROACH FOR DEMO: 
        // The app login checks 'users/{uid}'. We can't know the UID before sign up.
        // TRICK: We will tell the user to Sign Up. 
        // BUT the user wants the button to "seed data". 
        // Let's create the data such that it relies on consistent IDs where possible, 
        // or just general content. 
        
        // For the purpose of this demo, since we can't create Auth users from client,
        // we will create the metadata. The Admin will need to Sign Up, and *then* we might need 
        // to manually start the seed OR we handle the 'first login' logic.
        // However, the user asked to "update seed data... when i press button".
        // So we will write this data. 
        
        db.collection("users").document("admin_placeholder").set(adminUser).await()
        
        // 2. Student User
        val studentUser = mapOf(
            "email" to "student1@kca.ac.ke",
            "firstName" to "John",
            "lastName" to "Doe",
            "role" to "STUDENT",
            "regNumber" to "22/04168",
            "course" to "Bachelor of Computer Science",
            "department" to "Technology"
        )
        db.collection("users").document("student_placeholder").set(studentUser).await()
    }

    private suspend fun seedVirtualCampus() {
        val rooms = listOf(
            mapOf("room_id" to "csc101", "course_code" to "CSC101", "course_title" to "Intro to Computing", "start_time" to com.google.firebase.Timestamp.now()),
            mapOf("room_id" to "mat201", "course_code" to "MAT201", "course_title" to "Discrete Math", "start_time" to com.google.firebase.Timestamp.now())
        )
        rooms.forEach { 
            db.collection("zoom_rooms").document(it["room_id"] as String).set(it).await()
        }
    }

    // Call all new sealers
    private suspend fun seedAllModules() {
        seedSampleUsers() 
        seedCourses()
        seedLibrary()
        seedFinance()
        seedSupport()
        seedElections()
        seedVirtualCampus()
    }
}
