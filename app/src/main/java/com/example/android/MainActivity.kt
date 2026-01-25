package com.example.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.android.ui.theme.AndroidTheme
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Surface
import androidx.lifecycle.lifecycleScope
import com.example.android.data.local.DatabaseModule
import com.example.android.data.local.ProfileEntity
import com.example.android.data.repository.AuthRepository
import com.example.android.data.model.User
import com.example.android.data.model.UserRole
import timber.log.Timber

// Import the new screen files
import com.example.android.ui.screens.LoginScreen

import com.example.android.ui.screens.HomeScreen
import com.example.android.ui.screens.ProfileScreen
import com.example.android.ui.screens.AcademicsScreen
import com.example.android.ui.screens.FinanceScreen
import com.example.android.ui.screens.VirtualCampusScreen
import com.example.android.ui.screens.LibraryScreen
import com.example.android.ui.screens.SimpleScreen
import com.example.android.ui.screens.VotingSystemScreen
import com.example.android.ui.screens.academics.CourseRegistrationScreen
import com.example.android.ui.screens.academics.CourseWorkScreen
import com.example.android.ui.screens.academics.ExamCardScreen
import com.example.android.ui.screens.academics.ExamAuditScreen
import com.example.android.ui.screens.academics.ExamResultScreen
import com.example.android.ui.screens.academics.AcademicLeaveScreen
import com.example.android.ui.screens.academics.ClearanceScreen
import com.example.android.ui.screens.academics.AcademicInsightsScreen
import com.example.android.ui.screens.virtualcampus.ZoomRoomsScreen
import com.example.android.ui.components.RollingWheelMenu
import com.example.android.ui.components.ChatOverlay
import androidx.compose.material3.Icon
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ArrowBack
import com.example.android.ui.screens.ComplaintScreen
import com.example.android.ui.screens.admin.AdminElectionScreen
import com.example.android.ui.screens.admission.AdmissionWizardScreen
import com.example.android.ui.screens.staff.StaffLecturesScreen
import com.example.android.ui.screens.virtualcampus.VCDashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.i("Timber initialized in debug build")
        }
        enableEdgeToEdge()
        // Initialize API immediately
        com.example.android.data.network.NetworkModule.createApiService(this)
        
        setContent {
            AndroidTheme {
                var isAuthenticated by rememberSaveable { mutableStateOf(false) }
                var isApplying by rememberSaveable { mutableStateOf(false) }
                var initialUser by remember { mutableStateOf<User?>(null) }
                val authRepository = AuthRepository(this)
                // Repositories are now instantiated in screens as needed (Modular architecture)
                
                // Check if user is already logged in
                LaunchedEffect(Unit) {
                    val loggedIn = authRepository.isLoggedIn()
                    if (loggedIn) {
                        isAuthenticated = true // Optimistic update
                        authRepository.getProfile().onSuccess { p ->
                             initialUser = User(
                                id = p.id,
                                email = p.email ?: "",
                                firstName = p.full_name?.split(" ")?.firstOrNull() ?: "",
                                lastName = p.full_name?.split(" ")?.drop(1)?.joinToString(" ") ?: "",
                                role = UserRole.fromString(p.role),
                                regNumber = p.admission_no,
                                course = p.course
                            )
                        }.onFailure {
                            // If profile fetch fails (e.g. token expired), logout
                            authRepository.logout()
                            isAuthenticated = false
                        }
                    }
                }
                
                if (isApplying) {
                    AdmissionWizardScreen(
                        onNavigateBack = { isApplying = false },
                        onSuccess = { appId -> 
                            isApplying = false
                            // Optional: Show success dialog/toast logic here
                        }
                    )
                } else if (!isAuthenticated) {
                    LoginScreen(
                        onLogin = { email, password, onError, onComplete ->
                            if (email == "APPLY") {
                                isApplying = true
                                onComplete()
                            } else {
                                lifecycleScope.launch {
                                authRepository.login(email, password)
                                    .onSuccess { result -> 
                                        // result is Pair<String, ProfileResponse?>
                                        isAuthenticated = true 
                                        result.second?.let { p ->
                                            initialUser = User(
                                                id = p.id,
                                                email = p.email ?: "",
                                                firstName = p.full_name?.split(" ")?.firstOrNull() ?: "",
                                                lastName = p.full_name?.split(" ")?.drop(1)?.joinToString(" ") ?: "",
                                                role = UserRole.fromString(p.role),
                                                regNumber = p.admission_no,
                                                course = p.course
                                            )
                                        }
                                    }
                                    .onFailure { exception ->
                                        onError(exception.message ?: "Login failed")
                                    }
                                onComplete()
                            }
                        }
                    },
                        onSignUp = { email, password, fullName, admissionNo, onError, onComplete ->
                           // ... keep existing
                            lifecycleScope.launch {
                                authRepository.signUp(email, password, fullName, admissionNo)
                                    .onSuccess { isAuthenticated = true }
                                    .onFailure { exception ->
                                        onError(exception.message ?: "Sign up failed")
                                    }
                                onComplete()
                            }
                        }
                    )
                } else {
                    val navController = rememberNavController()
                    AppScaffoldWithDrawer(
                        navController = navController,
                        initialUser = initialUser,
                        onLogout = { 
                            lifecycleScope.launch {
                                authRepository.logout()
                                isAuthenticated = false
                                initialUser = null
                            }
                        },
                        onImpersonate = { targetEmail ->
                            lifecycleScope.launch {
                                authRepository.impersonateUser(targetEmail)
                                    .onSuccess { result ->
                                        // result.first is token, second is profile
                                        // Update state with new user
                                        result.second?.let { p ->
                                            initialUser = User(
                                                id = p.id,
                                                email = p.email ?: "",
                                                firstName = p.full_name?.split(" ")?.firstOrNull() ?: "",
                                                lastName = p.full_name?.split(" ")?.drop(1)?.joinToString(" ") ?: "",
                                                role = UserRole.fromString(p.role),
                                                regNumber = p.admission_no,
                                                course = p.course
                                            )
                                            // Reset Navigation to Home (now as the new user)
                                            navController.navigate(Routes.HOME) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    }
                                    .onFailure { e ->
                                        android.util.Log.e("Impersonate", "Failed", e)
                                        // Optional: Show toast or snackbar
                                    }
                            }
                        }
                    )
                }
            }
        }
    }
}






@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffoldWithDrawer(navController: NavHostController, initialUser: User? = null, onLogout: () -> Unit, onImpersonate: (String) -> Unit) {
    // Show loading if user data is missing but expected (handled by parent logic, but good to check)
    if (initialUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator(color = Color(0xFF1D3762))
        }
        return
    }
    
    val role = initialUser.role ?: UserRole.STUDENT
    
    // For Admin, remove the drawer/outer scaffold completely
    if (role == UserRole.ADMIN) {
        AppNavHost(
            navController = navController,
            initialUser = initialUser,
            onLogout = onLogout,
            onImpersonate = onImpersonate,
            modifier = Modifier.fillMaxSize()
        )
        return
    }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    // Dynamic Menu Items (Admin removed from here as it bypasses this)
    val items = when (role) {
        UserRole.STAFF -> listOf(
            "Home" to Routes.HOME,
            "Profile" to Routes.PROFILE,
            "My Courses" to "staff_courses",
            "Virtual Campus" to Routes.VIRTUAL_CAMPUS,
            "Library" to Routes.LIBRARY,
            "Complaints" to Routes.COMPLAINTS
        )
        else -> listOf( // Student and others
            "Home" to Routes.HOME,
            "Profile" to Routes.PROFILE,
            "Academics" to Routes.ACADEMICS,
            "Finance" to Routes.FINANCE,
            "Virtual Campus" to Routes.VIRTUAL_CAMPUS,
            "Library" to Routes.LIBRARY,
            "Complaints" to Routes.COMPLAINTS,
            "Voting System" to Routes.VOTING
        )
    }

    var isChatOpen by rememberSaveable { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Student Portal",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp, start = 16.dp)
                )
                RollingWheelMenu(
                    items = items,
                    currentRoute = currentRoute,
                    onItemClick = { route ->
                        scope.launch { drawerState.close() }
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(Routes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = items.firstOrNull { it.second == currentRoute }?.first ?: "Home")
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Text("=")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { isChatOpen = !isChatOpen },
                    containerColor = Color(0xFF1D3762),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Chat")
                }
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize()) {
                AppNavHost(
                    navController = navController,
                    initialUser = initialUser,
                    onLogout = onLogout,
                    onImpersonate = onImpersonate,
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                )
                
                ChatOverlay(isVisible = isChatOpen, onDismiss = { isChatOpen = false })
            }
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, initialUser: User? = null, onLogout: () -> Unit, onImpersonate: (String) -> Unit, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) { 
             when (initialUser?.role) {
                 UserRole.ADMIN -> {
                     com.example.android.ui.screens.admin.AdminDashboardScreen(
                         user = initialUser, 
                         onNavigate = { 
                             if (it == "logout") {
                                 onLogout()
                             } else {
                                 navController.navigate(it) 
                             }
                         }
                     )
                 }
                 UserRole.STAFF -> {
                     com.example.android.ui.screens.staff.StaffDashboardScreen(
                         user = initialUser,
                         onNavigate = { navController.navigate(it) }
                     )
                 }
                 else -> {
                     HomeScreen(initialUser = initialUser, onLogout = onLogout, onNavigate = { navController.navigate(it) }) 
                 }
             }
        }
        composable(Routes.PROFILE) { 
            if (initialUser?.role == UserRole.ADMIN) {
                com.example.android.ui.components.AppScaffold(
                    title = "Profile",
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                ) {
                     ProfileScreen(onLogout = onLogout)
                }
            } else {
                ProfileScreen(onLogout = onLogout) 
            }
        }
        composable(Routes.ACADEMICS) { AcademicsScreen(onNavigate = { navController.navigate(it) }) }
        composable(Routes.FINANCE) { FinanceScreen(onNavigate = { navController.navigate(it) }) }
        composable(Routes.VIRTUAL_CAMPUS) { VirtualCampusScreen(user = initialUser, onNavigate = { navController.navigate(it) }) }
        composable(Routes.VC_DASHBOARD) { VCDashboardScreen() }
        composable(Routes.VC_MY_COURSES) { com.example.android.ui.screens.virtualcampus.VCMyCoursesScreen(onCourseClick = { navController.navigate(Routes.VC_UNIT_CONTENT.replace("{courseId}", it)) }) }
        composable(Routes.VC_LECTURES) { 
             if (initialUser?.role == UserRole.STAFF) {
                 StaffLecturesScreen(onNavigateBack = { navController.popBackStack() })
             } else {
                 SimpleScreen("Lectures") 
             }
        }
        composable(Routes.VC_ZOOM_ROOMS) { 
            ZoomRoomsScreen(
                userRole = initialUser?.role ?: UserRole.STUDENT,
                onJoinRoom = { navController.navigate(Routes.VC_MEETING_ROOM.replace("{roomId}", it)) }
            ) 
        }
        composable(
            route = Routes.VC_MEETING_ROOM,
            arguments = listOf(androidx.navigation.navArgument("roomId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            com.example.android.ui.screens.virtualcampus.MeetingScreen(
                meetingId = roomId,
                onLeave = { navController.popBackStack() }
            )
        }
        composable(Routes.LIBRARY) { LibraryScreen() }
        // composable(Routes.CHAT) { ChatScreen() } // Removed in favor of Overlay

        composable(Routes.VOTING) { VotingSystemScreen() }

        // Academics sub-destinations
        composable(Routes.ACADEMICS_COURSE_REG) { CourseRegistrationScreen() }
        composable(Routes.ACADEMICS_COURSE_WORK) { CourseWorkScreen() }
        composable(Routes.ACADEMICS_EXAM_CARD) { ExamCardScreen() }
        composable(Routes.ACADEMICS_EXAM_AUDIT) { ExamAuditScreen() }
        composable(Routes.ACADEMICS_EXAM_RESULT) { ExamResultScreen() }
        composable(Routes.ACADEMICS_ACADEMIC_LEAVE) { AcademicLeaveScreen() }
        composable(Routes.ACADEMICS_CLEARANCE) { ClearanceScreen() }
        composable(Routes.ACADEMICS_INSIGHTS) { AcademicInsightsScreen() }

        // Finance sub-destinations
        composable(Routes.FINANCE_FEE_PAYMENT) { com.example.android.ui.screens.finance.FeePaymentScreen() }
        composable(Routes.FINANCE_VIEW_BALANCE) { com.example.android.ui.screens.finance.ViewBalanceScreen(onPayNow = { navController.navigate(Routes.FINANCE_FEE_PAYMENT) }) }
        composable(Routes.FINANCE_RECEIPTS) { com.example.android.ui.screens.finance.ReceiptsScreen() }

        // Virtual Campus sub-destinations
        composable(Routes.VC_DASHBOARD) { com.example.android.ui.screens.virtualcampus.VCDashboardScreen() }
        composable(Routes.VC_MY_COURSES) { 
            com.example.android.ui.screens.virtualcampus.VCMyCoursesScreen(
                onCourseClick = { courseId -> navController.navigate("student_course_detail/$courseId") }
            ) 
        }
        composable(
            route = Routes.VC_UNIT_CONTENT,
            arguments = listOf(androidx.navigation.navArgument("courseId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            com.example.android.ui.screens.virtualcampus.UnitContentScreen(
                courseCode = courseId, 
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.VC_LECTURES) { SimpleScreen("Lectures") }

        // Student 360 Routes
        composable("student_timetable") { com.example.android.ui.screens.student.TimetableScreen() }
        composable("student_campus_life") { com.example.android.ui.screens.student.CampusLifeScreen() }
        composable("student_essentials") { com.example.android.ui.screens.student.StudentEssentialsScreen() }
        composable(
            route = "student_course_detail/{courseId}",
            arguments = listOf(androidx.navigation.navArgument("courseId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            com.example.android.ui.screens.student.CourseDetailScreen(
                courseId = courseId, 
                onBack = { navController.popBackStack() }
            )
        }

        // Complaint Route
        composable(Routes.COMPLAINTS) { ComplaintScreen() }

        // Admin Routes
        composable("admin_semesters") { 
            com.example.android.ui.screens.admin.AdminSemesterScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_units") { 
            com.example.android.ui.screens.admin.AdminCourseMgmtScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_broadcast") { 
            com.example.android.ui.screens.admin.AdminBroadcastScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_finance") { 
            com.example.android.ui.screens.admin.AdminFinanceScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_audit") { 
            com.example.android.ui.screens.admin.AdminAuditScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }

        // Staff Routes
        composable("staff_courses") {
            com.example.android.ui.screens.staff.StaffCoursesScreen(
                onNavigate = { navController.navigate(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "staff_grading/{unitCode}",
            arguments = listOf(androidx.navigation.navArgument("unitCode") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val unitCode = backStackEntry.arguments?.getString("unitCode") ?: ""
            com.example.android.ui.screens.staff.StaffGradingScreen(
                unitCode = unitCode,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "staff_content/{unitCode}",
            arguments = listOf(androidx.navigation.navArgument("unitCode") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val unitCode = backStackEntry.arguments?.getString("unitCode") ?: ""
            com.example.android.ui.screens.staff.StaffContentUploadScreen(
                unitCode = unitCode,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("staff_student_lookup") {
             com.example.android.ui.screens.staff.StaffStudentLookupScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Admin Routes (Extended)
         composable("admin_create_user") {
             com.example.android.ui.screens.admin.AdminUserMgmtScreen(
                 onNavigateBack = { navController.popBackStack() },
                 onImpersonate = onImpersonate
             )
         }
         composable("admin_manage_roles") {
             com.example.android.ui.screens.admin.AdminUserMgmtScreen(
                 onNavigateBack = { navController.popBackStack() },
                 onImpersonate = onImpersonate
             )
         }
         composable("admin_create_zoom") {
             com.example.android.ui.screens.admin.AdminZoomMgmtScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("admin_create_election") { 
              AdminElectionScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("admin_programs") { 
              com.example.android.ui.screens.admin.AdminProgramsScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("admin_admissions") {
              com.example.android.ui.screens.admin.AdminAdmissionScreen(onNavigateBack = { navController.popBackStack() })
         }
         // Duplicate admin_audit removed

         // Support Routes
         composable("support_tickets") {
             com.example.android.ui.screens.support.SupportTicketScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("support_user_lookup") {
             com.example.android.ui.screens.support.SupportUserLookupScreen(onNavigateBack = { navController.popBackStack() })
         }
    }
}
@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    AndroidTheme {
        HomeScreen()
    }
}
