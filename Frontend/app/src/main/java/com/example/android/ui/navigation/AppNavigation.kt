package com.example.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.android.Routes
import com.example.android.feature.auth.User
import com.example.android.feature.auth.UserRole
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

// Import all screens
import com.example.android.feature.auth.LoginScreen
import com.example.android.ui.screens.HomeScreen
import com.example.android.ui.screens.HealthScreen
import com.example.android.feature.profile.ProfileScreen
import com.example.android.feature.academics.uiScreen
import com.example.android.feature.finance.uiScreen
import com.example.android.feature.virtualcampus.uiScreen
import com.example.android.ui.screens.LibraryScreen
import com.example.android.ui.screens.SimpleScreen
import com.example.android.feature.voting.VotingSystemScreen
import com.example.android.feature.academics.ui.*
import com.example.android.feature.virtualcampus.ui.*
import com.example.android.feature.admin.ui.*
import com.example.android.ui.screens.staff.*
import com.example.android.ui.screens.student.*
import com.example.android.feature.finance.ui.*
import com.example.android.feature.support.ui.*
import com.example.android.feature.support.ComplaintScreen

@Composable
fun AppNavHost(navController: NavHostController, initialUser: User? = null, onLogout: () -> Unit, onImpersonate: (String) -> Unit, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) { 
             when (initialUser?.role) {
                 UserRole.ADMIN -> {
                     AdminDashboardScreen(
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
                     StaffDashboardScreen(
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
        composable(Routes.VC_MY_COURSES) { VCMyCoursesScreen(onCourseClick = { navController.navigate(Routes.VC_UNIT_CONTENT.replace("{courseId}", it)) }) }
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
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            MeetingScreen(
                meetingId = roomId,
                onLeave = { navController.popBackStack() }
            )
        }
        composable(Routes.LIBRARY) { LibraryScreen() }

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
        composable(Routes.FINANCE_FEE_PAYMENT) { FeePaymentScreen() }
        composable(Routes.FINANCE_VIEW_BALANCE) { ViewBalanceScreen(onPayNow = { navController.navigate(Routes.FINANCE_FEE_PAYMENT) }) }
        composable(Routes.FINANCE_RECEIPTS) { ReceiptsScreen() }

        // Virtual Campus sub-destinations
        composable(Routes.VC_DASHBOARD) { VCDashboardScreen() }
        composable(Routes.VC_MY_COURSES) { 
            VCMyCoursesScreen(
                onCourseClick = { courseId -> navController.navigate("student_course_detail/$courseId") }
            ) 
        }
        composable(
            route = Routes.VC_UNIT_CONTENT,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            UnitContentScreen(
                courseCode = courseId, 
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.VC_LECTURES) { SimpleScreen("Lectures") }

        // Student 360 Routes
        composable("student_timetable") { TimetableScreen() }
        composable("student_campus_life") { CampusLifeScreen() }
        composable("student_essentials") { StudentEssentialsScreen() }
        composable(
            route = "student_course_detail/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            CourseDetailScreen(
                courseId = courseId, 
                onBack = { navController.popBackStack() }
            )
        }

        // Complaint Route
        composable(Routes.COMPLAINTS) { ComplaintScreen() }
        
        // Health Route
        composable(Routes.HEALTH) { 
            HealthScreen(onNavigateBack = { navController.popBackStack() }) 
        }

        // Admin Routes
        composable("admin_semesters") { 
            AdminSemesterScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_units") { 
            AdminCourseMgmtScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_broadcast") { 
            AdminBroadcastScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_finance") { 
            AdminFinanceScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }
        composable("admin_audit") { 
            AdminAuditScreen(
                onNavigateBack = { navController.popBackStack() }
            ) 
        }

        // Staff Routes
        composable("staff_courses") {
            StaffCoursesScreen(
                onNavigate = { navController.navigate(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "staff_grading/{unitCode}",
            arguments = listOf(navArgument("unitCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val unitCode = backStackEntry.arguments?.getString("unitCode") ?: ""
            StaffGradingScreen(
                unitCode = unitCode,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "staff_content/{unitCode}",
            arguments = listOf(navArgument("unitCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val unitCode = backStackEntry.arguments?.getString("unitCode") ?: ""
            StaffContentUploadScreen(
                unitCode = unitCode,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("staff_student_lookup") {
             StaffStudentLookupScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Admin Routes (Extended)
         composable("admin_create_user") {
             AdminUserMgmtScreen(
                 onNavigateBack = { navController.popBackStack() },
                 onImpersonate = onImpersonate
             )
         }
         composable("admin_manage_roles") {
             AdminUserMgmtScreen(
                 onNavigateBack = { navController.popBackStack() },
                 onImpersonate = onImpersonate
             )
         }
         composable("admin_create_zoom") {
             AdminZoomMgmtScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("admin_create_election") { 
              AdminElectionScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("admin_programs") { 
              AdminProgramsScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("admin_admissions") {
              AdminAdmissionScreen(onNavigateBack = { navController.popBackStack() })
         }

         // Support Routes
         composable("support_tickets") {
             SupportTicketScreen(onNavigateBack = { navController.popBackStack() })
         }
         composable("support_user_lookup") {
             SupportUserLookupScreen(onNavigateBack = { navController.popBackStack() })
         }
    }
}
