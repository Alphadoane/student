package com.school.studentportal.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.school.studentportal.shared.ui.screens.LoginScreen
import com.school.studentportal.shared.ui.screens.HomeScreen
import com.school.studentportal.shared.ui.viewmodel.DashboardUiState
import com.school.studentportal.shared.data.model.User
import com.school.studentportal.shared.data.model.UserRole
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import com.school.studentportal.shared.data.network.TokenManager
import com.school.studentportal.shared.data.network.SharedApiService
import com.school.studentportal.shared.data.repository.AuthRepository
import com.school.studentportal.shared.data.repository.AcademicsRepository
import com.school.studentportal.shared.data.repository.AdminRepository
import com.school.studentportal.shared.data.repository.StaffRepository
import com.school.studentportal.shared.data.repository.FinanceRepository
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import com.school.studentportal.shared.ui.Routes
import com.school.studentportal.shared.ui.components.AppScaffoldWithDrawer
import com.school.studentportal.shared.ui.screens.student.StudentEssentialsScreen
import com.school.studentportal.shared.ui.screens.student.CampusLifeScreen
import com.school.studentportal.shared.ui.screens.student.TimetableScreen
import com.school.studentportal.shared.ui.screens.admin.AdminAdmissionScreen
import com.school.studentportal.shared.ui.screens.admin.AdminProgramsScreen
import com.school.studentportal.shared.ui.screens.admin.AdminAllocationScreen
import com.school.studentportal.shared.ui.screens.admin.AdminFinanceScreen
import com.school.studentportal.shared.ui.screens.admin.AdminUserMgmtScreen
import com.school.studentportal.shared.ui.screens.admin.AdminBroadcastScreen
import com.school.studentportal.shared.ui.screens.admin.AdminElectionScreen
import com.school.studentportal.shared.ui.screens.admin.AdminAuditScreen
import com.school.studentportal.shared.ui.screens.ProfileScreen
import com.school.studentportal.shared.ui.screens.AcademicsScreen
import com.school.studentportal.shared.ui.screens.LibraryScreen
import com.school.studentportal.shared.ui.screens.VotingSystemScreen
import com.school.studentportal.shared.ui.screens.ComplaintScreen
import com.school.studentportal.shared.ui.screens.student.finance.FinanceScreen
import com.school.studentportal.shared.ui.screens.student.finance.FeePaymentScreen
import com.school.studentportal.shared.ui.screens.student.finance.ViewBalanceScreen
import com.school.studentportal.shared.ui.screens.student.finance.ReceiptsScreen
import com.school.studentportal.shared.ui.screens.student.virtualcampus.VirtualCampusScreen
import com.school.studentportal.shared.ui.screens.student.virtualcampus.VCDashboardScreen
import com.school.studentportal.shared.ui.screens.student.virtualcampus.VCMyCoursesScreen
import com.school.studentportal.shared.ui.screens.student.virtualcampus.MeetingScreen
import com.school.studentportal.shared.ui.screens.student.virtualcampus.ZoomRoomsScreen
import com.school.studentportal.shared.ui.screens.student.virtualcampus.UnitContentScreen
import com.school.studentportal.shared.ui.screens.student.academics.CourseRegistrationScreen
import com.school.studentportal.shared.ui.screens.student.academics.ExamResultScreen
import com.school.studentportal.shared.ui.screens.student.academics.ExamCardScreen
import com.school.studentportal.shared.ui.screens.student.academics.AcademicInsightsScreen
import com.school.studentportal.shared.ui.screens.PlaceholderScreen
import com.school.studentportal.shared.ui.screens.admin.AdminDashboardScreen
import com.school.studentportal.shared.ui.screens.staff.StaffDashboardScreen
import com.school.studentportal.shared.ui.screens.staff.StaffCoursesScreen
import com.school.studentportal.shared.ui.screens.staff.StaffGradingScreen
import com.school.studentportal.shared.ui.screens.staff.StaffStudentLookupScreen
import com.school.studentportal.shared.ui.screens.staff.StaffContentUploadScreen
import com.school.studentportal.shared.ui.screens.staff.StaffLecturesScreen

@Composable
fun App() {
    MaterialTheme {
        val scope = rememberCoroutineScope()
        
        // Dependencies (Manually injected for now)
        val tokenManager = remember { TokenManager() }
        val apiService = remember { SharedApiService(tokenManager) }
        val authRepository = remember { AuthRepository(apiService, tokenManager) }
        val academicsRepository = remember { AcademicsRepository(apiService) }
        val adminRepository = remember { AdminRepository(apiService) }
        val staffRepository = remember { StaffRepository(apiService) }
        val financeRepository = remember { FinanceRepository(apiService) }

        var currentScreen by remember { mutableStateOf("login") }
        
        // Observe user state from repository
        val user by authRepository.currentUser.collectAsState()
        
        // Check session on startup
        LaunchedEffect(Unit) {
            if (authRepository.checkSession()) {
                currentScreen = com.school.studentportal.shared.ui.Routes.HOME
            }
        }
        
        when (currentScreen) {
            "login" -> {
                LoginScreen(
                    onLogin = { email, password, onError, onSuccess ->
                        if (email == "APPLY") {
                            currentScreen = "admission_wizard"
                        } else {
                            scope.launch {
                                val result = authRepository.login(email, password)
                                if (result.isSuccess) {
                                    onSuccess()
                                    currentScreen = com.school.studentportal.shared.ui.Routes.HOME
                                } else {
                                    onError(result.exceptionOrNull()?.message ?: "Login failed")
                                }
                            }
                        }
                    },
                    onSignUp = { _, _, _, _, onError, onSuccess ->
                        // Reuse admission wizard or show dialog
                         currentScreen = "admission_wizard"
                    },
                    onRequestPasswordReset = { _, cb -> cb(Result.success("Code sent")) },
                    onVerifyPasswordReset = { _, _, _, cb -> cb(Result.success("Reset success")) },
                    onCheckApplicationStatus = { _, cb -> cb(Result.failure(Exception("Not impl"))) }
                )
            }
            "admission_wizard" -> {
                val admissionRepository = remember { com.school.studentportal.shared.data.repository.AdmissionRepository(apiService) }
                com.school.studentportal.shared.ui.screens.admission.AdmissionWizardScreen(
                    repository = admissionRepository,
                    onNavigateBack = { currentScreen = "login" },
                    onSuccess = { appId -> 
                        // Maybe show success or navigate back
                        currentScreen = "login"
                    }
                )
            }

            else -> {
                user?.let { currentUser ->
                    var backRoute by remember(currentScreen) {
                        mutableStateOf<(() -> Unit)?>(
                            when {
                                currentScreen.startsWith(Routes.FINANCE) && currentScreen != Routes.FINANCE -> {{ currentScreen = Routes.FINANCE }}
                                currentScreen.startsWith("vc_") && currentScreen != Routes.VIRTUAL_CAMPUS -> {{ currentScreen = Routes.VIRTUAL_CAMPUS }}
                                currentScreen.startsWith(Routes.ACADEMICS) && currentScreen != Routes.ACADEMICS -> {{ currentScreen = Routes.ACADEMICS }}
                                currentScreen != Routes.HOME -> {{ currentScreen = Routes.HOME }}
                                else -> null
                            }
                        )
                    }

                    AppScaffoldWithDrawer(
                        user = currentUser,
                        currentRoute = currentScreen,
                        onNavigate = { dest -> currentScreen = dest },
                        onBack = backRoute
                    ) { 
                        // The sub-screens will now be rendered inside the content Box of AppScaffoldWithDrawer
                        // Some screens still have AppScaffold which we should ideally remove to avoid double bars.
                        // For now, let's at least provide the navigation logic.
                        when (currentScreen) {
                            Routes.HOME -> {
                                if (currentUser.role == UserRole.STAFF) {
                                    StaffDashboardScreen(
                                        user = currentUser, 
                                        repository = staffRepository,
                                        onNavigate = { dest -> currentScreen = dest }
                                    )
                                } else {
                                    HomeScreen(
                                        uiState = DashboardUiState(user = currentUser, courses = emptyList(), feeData = mapOf("balance" to 10000.0)),
                                        staffRepository = staffRepository,
                                        adminRepository = adminRepository,
                                        onLogout = { 
                                            scope.launch {
                                                authRepository.logout()
                                                currentScreen = "login" 
                                            }
                                        },
                                        onNavigate = { dest -> currentScreen = dest }
                                    )
                                }
                            }
                            "staff_courses" -> {
                                StaffCoursesScreen(
                                    repository = staffRepository,
                                    onNavigate = { dest -> currentScreen = dest },
                                    onNavigateBack = { currentScreen = Routes.HOME }
                                )
                            }
                            "staff_lectures" -> {
                                StaffLecturesScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "staff_student_lookup" -> {
                                StaffStudentLookupScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "admin_admissions" -> {
                                AdminAdmissionScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "admin_programs" -> {
                                AdminProgramsScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "admin_units" -> {
                                val adminRepo = remember { com.school.studentportal.shared.data.repository.AdminRepository(apiService) }
                                com.school.studentportal.shared.ui.screens.admin.AdminCourseMgmtScreen(
                                    repository = adminRepo,
                                    onNavigateBack = { currentScreen = com.school.studentportal.shared.ui.Routes.HOME }
                                )
                            }
                            "admin_semesters" -> {
                                val adminRepo = remember { com.school.studentportal.shared.data.repository.AdminRepository(apiService) }
                                com.school.studentportal.shared.ui.screens.admin.AdminSemesterScreen(
                                    repository = adminRepo,
                                    onNavigateBack = { currentScreen = com.school.studentportal.shared.ui.Routes.HOME }
                                )
                            }
                            "admin_zoom" -> {
                                val vcRepo = remember { com.school.studentportal.shared.data.repository.VirtualCampusRepository(apiService) }
                                com.school.studentportal.shared.ui.screens.admin.AdminZoomMgmtScreen(
                                    repository = vcRepo,
                                    onNavigateBack = { currentScreen = com.school.studentportal.shared.ui.Routes.HOME }
                                )
                            }
                            "admin_allocation" -> {
                                AdminAllocationScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "admin_finance" -> {
                                AdminFinanceScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            Routes.ADMIN_USER_MGMT -> {
                                AdminUserMgmtScreen(
                                    repository = adminRepository,
                                    onNavigateBack = { currentScreen = Routes.HOME },
                                    onImpersonate = { email -> 
                                        // TODO: Implement impersonation in AuthRepository
                                        // val user = ... 
                                        currentScreen = Routes.HOME
                                    }
                                )
                            }
                            "admin_broadcast" -> {
                                AdminBroadcastScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            Routes.ADMIN_ELECTION -> {
                                AdminElectionScreen(
                                    repository = adminRepository,
                                    onNavigateBack = { currentScreen = Routes.HOME }
                                )
                            }
                            "admin_audit" -> {
                                AdminAuditScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "student_timetable" -> {
                                TimetableScreen(
                                    repository = academicsRepository,
                                    onNavigateBack = { currentScreen = Routes.HOME }
                                )
                            }
                            "student_campus_life" -> {
                                CampusLifeScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            Routes.HEALTH -> {
                                StudentEssentialsScreen(onNavigateBack = { currentScreen = Routes.HOME })
                            }
                            "admin_dashboard" -> {
                                if (currentUser != null) {
                                    AdminDashboardScreen(
                                        user = currentUser,
                                        repository = adminRepository,
                                        onNavigate = { dest -> currentScreen = dest },
                                        onLogout = { 
                                            scope.launch {
                                                authRepository.logout()
                                                currentScreen = "login"
                                            }
                                        }
                                    )
                                }
                            }
                            Routes.PROFILE -> {
                                ProfileScreen(
                                    user = currentUser, 
                                    onLogout = { 
                                        scope.launch {
                                            authRepository.logout()
                                            currentScreen = "login"
                                        }
                                    }
                                )
                            }
                            Routes.ACADEMICS -> {
                                AcademicsScreen(onNavigate = { dest -> currentScreen = dest })
                            }
                            Routes.ACADEMICS_COURSE_REG -> {
                                CourseRegistrationScreen(
                                    repository = academicsRepository,
                                    onBack = { currentScreen = Routes.ACADEMICS }
                                )
                            }
                            Routes.ACADEMICS_EXAM_RESULT -> {
                                ExamResultScreen(
                                    repository = academicsRepository,
                                    onBack = { currentScreen = Routes.ACADEMICS }
                                )
                            }
                            Routes.ACADEMICS_EXAM_CARD -> {
                                ExamCardScreen(onBack = { currentScreen = Routes.ACADEMICS })
                            }
                            Routes.ACADEMICS_INSIGHTS -> {
                                AcademicInsightsScreen(onBack = { currentScreen = Routes.ACADEMICS })
                            }
                            Routes.LIBRARY -> {
                                LibraryScreen()
                            }
                            Routes.VOTING -> {
                                VotingSystemScreen()
                            }
                            Routes.COMPLAINTS -> {
                                ComplaintScreen()
                            }
                            Routes.FINANCE -> {
                                FinanceScreen(onNavigate = { dest -> currentScreen = dest })
                            }
                            Routes.FINANCE_FEE_PAYMENT -> {
                                FeePaymentScreen(
                                    repository = financeRepository,
                                    onBack = { currentScreen = Routes.FINANCE }
                                )
                            }
                            Routes.FINANCE_VIEW_BALANCE -> {
                                ViewBalanceScreen(onBack = { currentScreen = Routes.FINANCE }, onPayNow = { currentScreen = Routes.FINANCE_FEE_PAYMENT })
                            }
                            Routes.FINANCE_RECEIPTS -> {
                                ReceiptsScreen(onBack = { currentScreen = Routes.FINANCE })
                            }
                            Routes.VIRTUAL_CAMPUS -> {
                                VirtualCampusScreen(user = currentUser, onNavigate = { dest -> currentScreen = dest })
                            }
                            Routes.VC_DASHBOARD -> {
                                VCDashboardScreen(user = currentUser, onBack = { currentScreen = Routes.VIRTUAL_CAMPUS })
                            }
                            Routes.VC_MY_COURSES -> {
                                VCMyCoursesScreen(onCourseClick = { id -> currentScreen = "${Routes.VC_UNIT_CONTENT.replace("{courseId}", id)}" }, onBack = { currentScreen = Routes.VIRTUAL_CAMPUS })
                            }
                            Routes.VC_ZOOM_ROOMS, Routes.VC_LECTURES -> {
                                ZoomRoomsScreen(userRole = currentUser.role, onBack = { currentScreen = Routes.VIRTUAL_CAMPUS }, onJoinRoom = { id -> currentScreen = "${Routes.VC_MEETING_ROOM.replace("{roomId}", id)}" })
                            }
                            else -> {
                                when {
                                    currentScreen.startsWith("vc_unit_content/") -> {
                                        val courseId = currentScreen.substringAfter("vc_unit_content/")
                                        UnitContentScreen(courseCode = courseId, onBack = { currentScreen = Routes.VC_MY_COURSES })
                                    }
                                    currentScreen.startsWith("vc_meeting_room/") -> {
                                        val roomId = currentScreen.substringAfter("vc_meeting_room/")
                                        MeetingScreen(meetingId = roomId, onLeave = { currentScreen = Routes.VC_ZOOM_ROOMS })
                                    }
                                    currentScreen.startsWith("staff_grading/") -> {
                                        val courseId = currentScreen.substringAfter("staff_grading/")
                                        StaffGradingScreen(
                                            courseId = courseId,
                                            repository = staffRepository,
                                            onNavigateBack = { currentScreen = "staff_courses" }
                                        )
                                    }
                                    currentScreen.startsWith("staff_content/") -> {
                                        val courseId = currentScreen.substringAfter("staff_content/")
                                        StaffContentUploadScreen(
                                            courseId = courseId,
                                            repository = staffRepository,
                                            onNavigateBack = { currentScreen = "staff_courses" }
                                        )
                                    }
                                    else -> {
                                        PlaceholderScreen(
                                            route = currentScreen,
                                            onBack = { currentScreen = Routes.HOME }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } ?: run {
                    currentScreen = "login"
                }
            }
        }
    }
}
