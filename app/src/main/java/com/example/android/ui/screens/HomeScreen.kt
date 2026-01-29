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
import kotlinx.coroutines.async
import com.example.android.ui.screens.admin.AdminDashboardScreen
import com.example.android.ui.screens.staff.StaffDashboardScreen
import com.example.android.ui.screens.support.SupportDashboardScreen
import com.example.android.ui.components.LoadingView
import com.example.android.ui.components.ErrorView
import com.example.android.ui.components.GamerProfileCard
import com.example.android.ui.components.DashboardCard

@Composable
fun HomeScreen(
    passedUserId: String? = null,
    initialUser: User? = null,
    onLogout: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    viewModel: com.example.android.ui.viewmodel.HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val uiState by viewModel.uiState.collectAsState()
    
    // Initialize ViewModel once
    LaunchedEffect(initialUser) {
        if (initialUser != null) {
            viewModel.init(initialUser)
        }
    }

    // Use uiState.user, uiState.feeData, etc.

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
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
                        text = uiState.user?.firstName ?: "Member",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    // Role Badge
                    if (uiState.user != null) {
                        Surface(
                            color = when(uiState.user!!.role) {
                                UserRole.ADMIN -> Color(0xFF455A64)
                                UserRole.STAFF -> Color(0xFF1976D2)
                                UserRole.TECHNICAL_SUPPORT -> Color(0xFF388E3C)
                                UserRole.STUDENT -> Color(0xFFFFA000)
                            },
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = uiState.user!!.role.name.replace("_", " "),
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
                        .background(Color(0xFFECEFF1), CircleShape)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Logout",
                        tint = Color(0xFF455A64)
                    )
                }
            }
            

            if (uiState.isLoading && uiState.user == null) {
                LoadingView()
            } else {
                uiState.user?.let { currentUser ->
                    when (currentUser.role) {
                        UserRole.STUDENT -> StudentDashboard(currentUser, uiState.feeData, uiState.courses, onNavigate)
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
        color = MaterialTheme.colorScheme.secondary
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Next: Data Structures", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("11:00 AM � Hall B", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = 0.4f, modifier = Modifier.fillMaxWidth().height(6.dp), color = MaterialTheme.colorScheme.secondary, trackColor = Color.LightGray)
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
            color = MaterialTheme.colorScheme.primary, 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("virtual_campus") }
        )
        // App 2: My Courses
        QuickAppCard(
            title = "My Courses", 
            icon = Icons.Default.School, 
            color = MaterialTheme.colorScheme.primary, 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("vc_my_courses") }
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // App 3: Campus Life
        QuickAppCard(
            title = "Campus Life", 
            icon = Icons.Default.Event, 
            color = MaterialTheme.colorScheme.secondary, 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("student_campus_life") }
        )
        // App 4: Health (Replaces Essentials)
        QuickAppCard(
            title = "Health", 
            icon = Icons.Default.LocalHospital, 
            color = MaterialTheme.colorScheme.tertiary, 
            modifier = Modifier.weight(1f),
            onClick = { onNavigate(Routes.HEALTH) }
        )
    }

    // 4. Finance Summary
    DashboardCard(
        title = "Finance",
        icon = Icons.Default.AttachMoney,
        color = MaterialTheme.colorScheme.tertiary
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
                Text("$currency ${String.format("%,.0f", balance)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = Color(0xFF1D3762))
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
