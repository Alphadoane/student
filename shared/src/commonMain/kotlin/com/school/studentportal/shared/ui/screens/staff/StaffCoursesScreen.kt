package com.school.studentportal.shared.ui.screens.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.ui.components.DashboardCard
import com.school.studentportal.shared.ui.components.InfoRow
import kotlinx.coroutines.delay

import com.school.studentportal.shared.data.repository.StaffRepository
import com.school.studentportal.shared.data.model.StaffCourse

@Composable
fun StaffCoursesScreen(
    repository: StaffRepository,
    onNavigate: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val assignedCourses by repository.assignedCourses.collectAsState()
    var isRefreshing by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        isRefreshing = true
        repository.refreshStaffCourses()
        isRefreshing = false
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column {
            Text("My Assigned Courses", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isRefreshing) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (assignedCourses.isEmpty()) {
                        item { Text("No courses assigned to you yet. Contact Admin.") }
                    }

                    items(assignedCourses) { unit ->
                        DashboardCard(
                            title = "${unit.code} - ${unit.title}",
                            icon = Icons.Default.Class,
                            color = Color(0xFF1565C0)
                        ) {
                            InfoRow("Semester", unit.semester ?: "-")
                            InfoRow("Students Enrolled", unit.student_count.toString())
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Grade Button
                                Button(
                                    onClick = { onNavigate("staff_grading/${unit.id}") },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Grade, null)
                                        Text("Grade")
                                    }
                                }
                                // Material Button
                                Button(
                                    onClick = { onNavigate("staff_content/${unit.id}") },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00)),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.UploadFile, null)
                                        Text("Materials")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
