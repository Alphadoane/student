package com.school.studentportal.shared.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.ui.components.AppScaffold
import kotlinx.coroutines.launch

// Mock Data Models
data class AdmissionApplication(
    val application_id: String,
    val first_name: String,
    val last_name: String,
    val national_id: String,
    var current_phase: String, // APPLIED, VERIFIED, SELECTED, OFFERED, ENROLLED, REJECTED
    val documents: List<Document> = emptyList(),
    val rejection_reason: String? = null
)

data class Document(
    val document_type: String,
    val is_verified: Boolean,
    val file: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAdmissionScreen(
    onNavigateBack: () -> Unit
) {
    // Mock Data Source
    var applications by remember { mutableStateOf(
        listOf(
            AdmissionApplication("APP001", "John", "Doe", "12345678", "APPLIED", listOf(Document("KCSE Result Slip", true, ""))),
            AdmissionApplication("APP002", "Jane", "Smith", "87654321", "VERIFIED", listOf(Document("National ID", true, ""))),
            AdmissionApplication("APP003", "Alice", "Johnson", "11223344", "SELECTED", listOf(Document("Birth Certificate", false, "")))
        )
    ) }
    
    var isLoading by remember { mutableStateOf(false) } // Initially false for mock
    var selectedApp by remember { mutableStateOf<AdmissionApplication?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else if (selectedApp != null) {
                AdmissionDetailView(
                    app = selectedApp!!,
                    onBack = { selectedApp = null },
                    onEnroll = { 
                         scope.launch {
                             // Mock Enroll
                             snackbarHostState.showSnackbar("Enrolled: ${selectedApp?.first_name}")
                             selectedApp?.current_phase = "ENROLLED"
                             selectedApp = null // Return to list
                         }
                    },
                    onError = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    onUpdatePhase = { phase, reason ->
                        selectedApp?.current_phase = phase
                        // In real app, update list state too if needed
                        scope.launch { snackbarHostState.showSnackbar("Updated to $phase") }
                    }
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(applications) { app ->
                        ApplicationCard(app) { selectedApp = app }
                    }
                }
            }
        }
    }
}

@Composable
fun ApplicationCard(app: AdmissionApplication, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(app.application_id, fontWeight = FontWeight.Bold)
                Text(app.current_phase, color = Color.Blue)
            }
            Text("${app.first_name} ${app.last_name}")
            Text("ID: ${app.national_id}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun AdmissionDetailView(
    app: AdmissionApplication, 
    onBack: () -> Unit, 
    onEnroll: () -> Unit, 
    onError: (String) -> Unit,
    onUpdatePhase: (String, String?) -> Unit
) {
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Reject Application") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Reason for Rejection") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(
                    onClick = { 
                        if (rejectReason.isNotBlank()) {
                            onUpdatePhase("REJECTED", rejectReason)
                            showRejectDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF455A64))
                ) { Text("Reject") }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier
        .padding(16.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
    ) {
        Button(onClick = onBack) { Text("Back") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Application Details", style = MaterialTheme.typography.headlineSmall)
        Text("ID: ${app.application_id}")

        if (app.documents.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Uploaded Documents", style = MaterialTheme.typography.titleMedium)
            app.documents.forEach { doc ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(doc.document_type, fontWeight = FontWeight.Bold)
                            if (doc.is_verified) {
                                Text("Verified", color = Color.Green, style = MaterialTheme.typography.bodySmall)
                            } else {
                                Text("Pending Verification", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = { /* Mock View */ }) {
                            Text("View")
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Workflow Actions
        when (app.current_phase) {
            "APPLIED" -> {
                Button(onClick = { onUpdatePhase("VERIFIED", null) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Verify Documents")
                }
            }
            "VERIFIED" -> {
                Button(onClick = { onUpdatePhase("SELECTED", null) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Select for Programme")
                }
            }
            "SELECTED" -> {
                Button(onClick = { onUpdatePhase("OFFERED", null) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Send Offer Letter")
                }
            }
            "OFFERED" -> {
                Button(
                    onClick = onEnroll,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Approve & Enroll Student")
                }
            }
            "ENROLLED" -> {
                Text("Student Enrolled", color = Color.Green, style = MaterialTheme.typography.titleMedium)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        if (app.current_phase != "REJECTED" && app.current_phase != "ENROLLED") {
            OutlinedButton(
                onClick = { showRejectDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF455A64)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reject Application")
            }
        } else if (app.current_phase == "REJECTED") {
             Text("Application Rejected", color = Color(0xFF455A64), style = MaterialTheme.typography.titleMedium)
        }
    }
}
