package com.school.studentportal.shared.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.data.model.CourseOption
import com.school.studentportal.shared.data.model.LecturerOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAllocationScreen(onNavigateBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var courses by remember { mutableStateOf<List<CourseOption>>(emptyList()) }
    var lecturers by remember { mutableStateOf<List<LecturerOption>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Form State
    var selectedCourse by remember { mutableStateOf<CourseOption?>(null) }
    var selectedLecturer by remember { mutableStateOf<LecturerOption?>(null) }
    var day by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }

    // Dropdown expansion state
    var courseExpanded by remember { mutableStateOf(false) }
    var lecturerExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Mock API Call
        delay(500)
        courses = listOf(
            CourseOption("CS101", "Intro to CS"),
            CourseOption("MATH101", "Calculus I"),
            CourseOption("ENG101", "Communication Skills")
        )
        lecturers = listOf(
            LecturerOption("EMP001", "Dr. Albus Dumbledore"),
            LecturerOption("EMP002", "Prof. Minerva McGonagall"),
            LecturerOption("EMP003", "Prof. Severus Snape")
        )
        isLoading = false
    }

    // No AppScaffold, use Box/Column. Parent Drawer provides header.
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp) // Form width
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Allocate Course", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Course Dropdown
                    ExposedDropdownMenuBox(
                        expanded = courseExpanded,
                        onExpandedChange = { courseExpanded = !courseExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCourse?.let { "${it.code} - ${it.name}" } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Course") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = courseExpanded,
                            onDismissRequest = { courseExpanded = false }
                        ) {
                            courses.forEach { course ->
                                DropdownMenuItem(
                                    text = { Text("${course.code} - ${course.name}") },
                                    onClick = {
                                        selectedCourse = course
                                        courseExpanded = false
                                    }
                                )
                            }
                        }
                    }
    
                    Spacer(modifier = Modifier.height(16.dp))
    
                    // Lecturer Dropdown
                    ExposedDropdownMenuBox(
                        expanded = lecturerExpanded,
                        onExpandedChange = { lecturerExpanded = !lecturerExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedLecturer?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Lecturer") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = lecturerExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = lecturerExpanded,
                            onDismissRequest = { lecturerExpanded = false }
                        ) {
                            lecturers.forEach { lecturer ->
                                DropdownMenuItem(
                                    text = { Text(lecturer.name) },
                                    onClick = {
                                        selectedLecturer = lecturer
                                        lecturerExpanded = false
                                    }
                                )
                            }
                        }
                    }
    
                    Spacer(modifier = Modifier.height(16.dp))
    
                    OutlinedTextField(
                        value = day,
                        onValueChange = { day = it },
                        label = { Text("Day of Week (e.g. Monday)") },
                        modifier = Modifier.fillMaxWidth()
                    )
    
                    Spacer(modifier = Modifier.height(16.dp))
    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("Start Time (HH:MM)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("End Time (HH:MM)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
    
                    Spacer(modifier = Modifier.height(16.dp))
    
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text("Venue") },
                        modifier = Modifier.fillMaxWidth()
                    )
    
                    Spacer(modifier = Modifier.height(24.dp))
    
                    Button(
                        onClick = {
                            scope.launch {
                                if (selectedCourse != null && selectedLecturer != null) {
                                    delay(500) // Mock Network
                                    snackbarHostState.showSnackbar("Allocation successful")
                                    // onNavigateBack() // Stay on screen or go back? Usually stay or clear
                                    selectedCourse = null
                                    selectedLecturer = null
                                    day = ""
                                    startTime = ""
                                    endTime = ""
                                    venue = ""
                                } else {
                                    snackbarHostState.showSnackbar("Please select Course and Lecturer")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Allocate Lecturer")
                    }
                }
            }
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter))
    }
}
