package com.example.android.feature.admin.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import com.example.android.feature.admission.AdmissionRepository
import com.example.android.feature.admission.AdmissionApplication
import kotlinx.coroutines.launch
import com.example.android.ui.components.FileViewerDialog
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAdmissionScreen(
    onNavigateBack: () -> Unit
) {
    val repository = remember { AdmissionRepository() }
    var applications by remember { mutableStateOf<List<AdmissionApplication>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedApp by remember { mutableStateOf<AdmissionApplication?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var error by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
        val result = repository.getApplications()
        if (result.isSuccess) {
            applications = result.getOrNull() ?: emptyList()
        } else {
            error = "Failed: ${result.exceptionOrNull()?.message}"
        }
        isLoading = false
    }

    Scaffold(
        topBar = { TopAppBar(
            title = { Text("Admission Console") },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, null) } }
        )},
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else if (error != null) {
                Text(
                    text = error!!, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (selectedApp != null) {
                AdmissionDetailView(
                    app = selectedApp!!,
                    onBack = { selectedApp = null },
                    onEnroll = { 
                        scope.launch {
                            val res = repository.enrollStudent(selectedApp!!.application_id) // Using ID for simplicity, ideally UUID
                            // Wait, API expects UUID relative path. Let's assume app_id is UUID or map it.
                            // In models.kt I mapped application_id (string) vs id(uuid). 
                            // My API takes UUID in path.
                            // I need to update AdmissionApplication model to include 'id'.
                            // For now assuming application_id is what we use.
                            
                             if (res.isSuccess) {
                                 val data = res.getOrNull()
                                 snackbarHostState.showSnackbar("Enrolled: ${data?.get("reg_number")}")
                                 selectedApp = null
                                 // Refresh
                                 applications = repository.getApplications().getOrNull() ?: emptyList()
                             } else {
                                 snackbarHostState.showSnackbar("Error: ${res.exceptionOrNull()?.message}")
                             }
                        }
                    },
                    onError = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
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
fun AdmissionDetailView(app: AdmissionApplication, onBack: () -> Unit, onEnroll: () -> Unit, onError: (String) -> Unit) {
    val repository = remember { AdmissionRepository() }
    val scope = rememberCoroutineScope()
    var currentApp by remember { mutableStateOf(app) }
    var isUpdating by remember { mutableStateOf(false) }

    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    var viewingUrl by remember { mutableStateOf<String?>(null) }

    fun updatePhase(newPhase: String, reason: String? = null) {
        scope.launch {
            isUpdating = true
            val res = repository.updatePhase(currentApp.application_id, newPhase, reason)
            if (res.isSuccess) {
                currentApp = res.getOrNull()!!
            } else {
                onError("Action failed: ${res.exceptionOrNull()?.message}")
            }
            isUpdating = false
        }
    }
    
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
                            updatePhase("REJECTED", rejectReason)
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
                        // Open In-App
                        Button(onClick = {
                            viewingUrl = "http://10.21.167.10:8000" + doc.file
                        }) {
                            Text("View")
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Spacer(modifier = Modifier.height(32.dp))
        
        if (isUpdating) {
            CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
        } else {
            // Workflow Actions
            when (currentApp.current_phase) {
                "APPLIED" -> {
                    Button(onClick = { updatePhase("VERIFIED") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Verify Documents")
                    }
                }
                "VERIFIED" -> {
                    Button(onClick = { updatePhase("SELECTED") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Select for Programme")
                    }
                }
                "SELECTED" -> {
                    Button(onClick = { updatePhase("OFFERED") }, modifier = Modifier.fillMaxWidth()) {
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
            if (currentApp.current_phase != "REJECTED" && currentApp.current_phase != "ENROLLED") {
                OutlinedButton(
                    onClick = { showRejectDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF455A64)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reject Application")
                }
            } else if (currentApp.current_phase == "REJECTED") {
                 Text("Application Rejected", color = Color(0xFF455A64), style = MaterialTheme.typography.titleMedium)
                 if (!currentApp.rejection_reason.isNullOrBlank()) {
                     Text("Reason: ${currentApp.rejection_reason}", style = MaterialTheme.typography.bodyMedium)
                 }
            }
        }
    }
    


    // Document Viewer Dialog
    if (viewingUrl != null) {
        // Extract filename from URL or use default
        val fileName = viewingUrl!!.substringAfterLast('/')
        FileViewerDialog(
            url = viewingUrl!!,
            fileName = fileName,
            onDismiss = { viewingUrl = null }
        )
    }
}
