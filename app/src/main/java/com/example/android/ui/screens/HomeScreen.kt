package com.example.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android.data.model.User
import com.example.android.data.model.UserRole
import com.example.android.data.repository.AcademicsRepository
import com.example.android.Routes
import kotlinx.coroutines.launch
import com.example.android.ui.screens.admin.AdminDashboardScreen
import com.example.android.ui.screens.staff.StaffDashboardScreen
import com.example.android.ui.screens.support.SupportDashboardScreen
import com.example.android.ui.components.LoadingView
import com.example.android.ui.components.ErrorView
import com.example.android.ui.components.GamerProfileCard
import com.example.android.ui.components.DashboardCard

@Composable
fun HomeScreen(
    repository: AcademicsRepository = remember { AcademicsRepository() },
    passedUserId: String? = null,
    initialUser: User? = null,
    onLogout: () -> Unit = {},
    onNavigate: (String) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    
    // State
    var userId by remember { mutableStateOf(passedUserId ?: initialUser?.id) }
    var user by remember { mutableStateOf<User?>(initialUser) }
    var feeData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var courses by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var diagnosticResult by remember { mutableStateOf("Loading...") }

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope() 
    LaunchedEffect(Unit) {
        com.example.android.util.NotificationHelper.createNotificationChannel(context)
        if (userId == null && user == null) {
            try {
                // Fetch "me" only if we don't have a user already
                val me = repository.getUserProfile("me")
                if (me != null) {
                    userId = me.id
                    user = me // We already have the user, set it
                }
            } catch (e: Exception) {
                // Handle
            }
        }
    }

    LaunchedEffect(userId) {
        val currentUserId = userId
        if (currentUserId != null) {
            loading = true
            try {
                // Diag check
                diagnosticResult = repository.diagnoseUser(currentUserId)
                
                // If we didn't set user above, fetch it now (or refresh it)
                if (user == null) {
                    user = repository.getUserProfile(currentUserId)
                }
                // Only fetch student-specific data if the user is a student
                if (user?.role == UserRole.STUDENT) {
                    feeData = repository.getFeeBalance(currentUserId)
                    courses = repository.getCourseRegistration(currentUserId)
                    
                    if (courses.isEmpty()) {
                         android.widget.Toast.makeText(context, "No enrolled courses found.", android.widget.Toast.LENGTH_LONG).show()
                    }
                    
                    // Listen for real-time assignment updates
                    launch {
                        var previousListSize = 0
                        repository.observeAssignments(currentUserId).collect { assignments ->
                            if (assignments.size > previousListSize && previousListSize != 0) {
                                // New assignment detected!
                                com.example.android.util.NotificationHelper.showAssignmentNotification(
                                    context, 
                                    "New Assignment Posted", 
                                    "You have a new task: ${assignments.first()["title"]}"
                                )
                            }
                            previousListSize = assignments.size
                        }
                    }
                }
            } catch (e: Exception) {
                // Handle error
                println("Error loading home screen data: ${e.message}")
            } finally {
                loading = false
            }
        } else {
            diagnosticResult = "No Auth User ID (Not Logged In?)"
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F7FA)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Good Morning,",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                    Text(
                        text = user?.firstName ?: "Member",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D3762)
                    )
                    // Role Badge
                    if (user != null) {
                        Surface(
                            color = when(user!!.role) {
                                UserRole.ADMIN -> Color(0xFFD32F2F)
                                UserRole.STAFF -> Color(0xFF1976D2)
                                UserRole.TECHNICAL_SUPPORT -> Color(0xFF388E3C)
                                UserRole.STUDENT -> Color(0xFFFFA000)
                            },
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = user!!.role.name.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = { onLogout() },
                    modifier = Modifier
                        .background(Color(0xFFFFEBEE), CircleShape)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Logout",
                        tint = Color(0xFFD32F2F)
                    )
                }
            }
            
            // --- DEBUG: REMOVE AFTER FIXING ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("DEBUG INFO", fontWeight = FontWeight.Bold, color = Color.Red)
                    Text("Auth ID: ${userId ?: "null"}", fontSize = 10.sp)
                    Text("Diagnostic: $diagnosticResult", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("Firestore ID: ${user?.id ?: "null"}", fontSize = 10.sp)
                    Text("Email: ${user?.email}", fontSize = 10.sp)
                    Text("Role (Parsed): ${user?.role}", fontSize = 10.sp)
                    
                    if (diagnosticResult.contains("FAILURE") || diagnosticResult.contains("ERROR")) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val currentUserId = userId 
                                if (currentUserId != null) {
                                    val email = user?.email ?: "admin@kca.ac.ke"
                                    // Use component scope + try-catch to avoid crash
                                    scope.launch {
                                        try {
                                            diagnosticResult = "Attempting Fix..."
                                            repository.createDevAdminProfile(currentUserId, email)
                                            // Force UI Refresh
                                            diagnosticResult = "SUCCESS! Reloading..."
                                            onNavigate(Routes.HOME) // Refresh
                                        } catch (e: Exception) {
                                            diagnosticResult = "ERROR FIXING: ${e.message}"
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("?? FIX MISSING PROFILE", color = Color.White)
                        }
                    }
                }
            }
            // ----------------------------------

            if (loading) {
                LoadingView()
            } else {
                user?.let { currentUser ->
                    when (currentUser.role) {
                        UserRole.STUDENT -> StudentDashboard(currentUser, feeData, courses, onNavigate)
                        UserRole.STAFF -> StaffDashboardScreen(currentUser, onNavigate)
                        UserRole.ADMIN -> AdminDashboardScreen(currentUser, onNavigate)
                        UserRole.TECHNICAL_SUPPORT -> SupportDashboardScreen(currentUser, onNavigate)
                    }
                } ?: ErrorView("User profile not found. Please contact support.")
            }
            
            // Spacer(modifier = Modifier.height(64.dp)) // FAB space handled by AppScaffold usually, but here we are in a customized view.
        }
    }
}

// --- Dashboard Variants ---

@Composable
fun StudentDashboard(
    user: User, 
    feeData: Map<String, Any>?, 
    courses: List<Map<String, Any>>, 
    onNavigate: (String) -> Unit
) {
    // 1. Student Profile
    GamerProfileCard(
        name = user.fullName,
        regNo = user.regNumber ?: "N/A",
        course = user.course ?: "Computer Science",
        gpa = 3.8
    )

    // 2. My Day (Hero Section)
    DashboardCard(
        title = "My Day",
        icon = Icons.Default.Schedule,
        color = Color(0xFF1565C0)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Next: Data Structures", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("11:00 AM • Hall B", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = 0.4f, modifier = Modifier.fillMaxWidth().height(6.dp), color = Color(0xFF1565C0), trackColor = Color.LightGray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(onClick = { onNavigate("student_timetable") }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                Text("View")
            }
        }
    }

    // 3. Student 360 Apps (Grid)
    Text("Quick Access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
    
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // App 1: Virtual Campus
        QuickAppCard(
            title = "Virtual Campus", 
            icon = Icons.Default.Videocam, 
            color = Color(0xFFD81B60), 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("virtual_campus") }
        )
        // App 2: My Courses
        QuickAppCard(
            title = "My Courses", 
            icon = Icons.Default.School, 
            color = Color(0xFF00695C), 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("vc_my_courses") }
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // App 3: Campus Life
        QuickAppCard(
            title = "Campus Life", 
            icon = Icons.Default.Event, 
            color = Color(0xFFE91E63), 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("student_campus_life") }
        )
        // App 4: Essentials
        QuickAppCard(
            title = "Essentials", 
            icon = Icons.Default.DirectionsBus, 
            color = Color(0xFFE65100), 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("student_essentials") }
        )
    }

    // 4. Finance Summary
    DashboardCard(
        title = "Finance",
        icon = Icons.Default.AttachMoney,
        color = Color(0xFFE65100)
    ) {
        val currency = feeData?.get("currency") as? String ?: "KES"
        val balance = (feeData?.get("balance") as? Number)?.toDouble() ?: 0.0

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Outstanding Balance", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("$currency ${String.format("%,.0f", balance)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = Color(0xFFD32F2F))
            }
            Button(onClick = { onNavigate(Routes.FINANCE) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Black)) {
                Text("Pay Now")
            }
        }
    }
}

@Composable
fun QuickAppCard(title: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(110.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
