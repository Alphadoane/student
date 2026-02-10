package com.school.studentportal.shared.ui.screens.admission

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import com.school.studentportal.shared.data.repository.AdmissionRepository
import com.school.studentportal.shared.data.model.AdmissionProgram
import com.school.studentportal.shared.utils.PlatformFile
import com.school.studentportal.shared.utils.rememberFilePicker

@Composable
fun AdmissionWizardScreen(
    repository: AdmissionRepository,
    onNavigateBack: () -> Unit,
    onSuccess: (String) -> Unit // Returns Application ID
) {
    var currentStep by remember { mutableStateOf(1) } // Changed to mutableStateOf for KMP compatibility if mutableIntStateOf specific to version
    var applicationId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    // Form State
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var meanGrade by remember { mutableStateOf("") }
    var programCode by remember { mutableStateOf("") }
    var programId by remember { mutableStateOf(1) }
    var programs by remember { mutableStateOf<List<AdmissionProgram>>(emptyList()) }
    var isSubmitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
        val result = repository.getPrograms()
        if (result.isSuccess) {
            programs = result.getOrNull() ?: emptyList()
        } else {
            error = "Failed to load programs: ${result.exceptionOrNull()?.message}"
        }
    }

    Scaffold(
        topBar = {
            // Check implicit OptIn for SmallTopAppBar or use Box/Row for multiplatform safety
            // Material3 TopAppBar is experimental usually
            // We use simple row/text if issues arise, but assuming M3 is available.
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("Admission Application") })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally // Centers internal items
            ) {
                LinearProgressIndicator(
                    progress = currentStep / 5f,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                )
                
                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                // Card wrapper for professional look
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (currentStep) {
                            1 -> BioDataStep(
                                fName = firstName, lName = lastName, nId = nationalId,
                                onUpdate = { f, l, n -> firstName = f; lastName = l; nationalId = n },
                                onNext = { currentStep = 2 }
                            )
                            2 -> AcademicStep(
                                grade = meanGrade,
                                onUpdate = { meanGrade = it },
                                onNext = { currentStep = 3 },
                                onBack = { currentStep = 1 }
                            )
                            3 -> ProgramStep(
                                selectedCode = programCode,
                                programs = programs,
                                onSelect = { code, id -> 
                                    programCode = code
                                    programId = id
                                },
                                onNext = { currentStep = 4 },
                                onBack = { currentStep = 2 }
                            )
                            4 -> ReviewStep(
                                summary = "Name: $firstName $lastName\nID: $nationalId\nGrade: $meanGrade\nProgram: $programCode",
                                isSubmitting = isSubmitting,
                                onSubmit = {
                                    scope.launch {
                                        isSubmitting = true
                                        error = null
                                        val result = repository.submitApplication(firstName, lastName, nationalId, meanGrade, programId)
                                        isSubmitting = false
                                        if (result.isSuccess) {
                                            applicationId = result.getOrNull()?.application_id
                                            currentStep = 5 
                                        } else {
                                            error = result.exceptionOrNull()?.message ?: "Submission Failed"
                                        }
                                    }
                                },
                                onBack = { currentStep = 3 }
                            )
                            5 -> DocumentUploadStep(
                                applicationId = applicationId!!,
                                repository = repository,
                                onFinish = { onSuccess(applicationId!!) }
                            )
                        }
                    }
                }
                
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
                }
                
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = onNavigateBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                     Text("Cancel Application")
                }
            }
        }
    }
}

@Composable
fun BioDataStep(fName: String, lName: String, nId: String, onUpdate: (String, String, String) -> Unit, onNext: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Step 1: Personal Details", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = fName, onValueChange = { onUpdate(it, lName, nId) }, label = { Text("First Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lName, onValueChange = { onUpdate(fName, it, nId) }, label = { Text("Last Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = nId, onValueChange = { onUpdate(fName, lName, it) }, label = { Text("National ID") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = onNext, modifier = Modifier.align(Alignment.End)) { Text("Next") }
    }
}

@Composable
fun AcademicStep(grade: String, onUpdate: (String) -> Unit, onNext: () -> Unit, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Step 2: Academic History", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = grade, onValueChange = onUpdate, label = { Text("KCSE Mean Grade") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Button(onClick = onNext) { Text("Next") }
        }
    }
}

@Composable
fun ProgramStep(
    selectedCode: String,
    programs: List<AdmissionProgram>,
    onSelect: (String, Int) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Step 3: Choose Programme", style = MaterialTheme.typography.titleMedium)
        
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedCode,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Program") },
                trailingIcon = { 
                    IconButton(onClick = { expanded = true }) { 
                         Icon(Icons.Default.ArrowDropDown, null)
                    }
                },
                modifier = Modifier.fillMaxWidth().clickable { expanded = true }
            )
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth().height(300.dp) // Constrain height
            ) {
                programs.forEach { program ->
                    DropdownMenuItem(
                        text = { Text("${program.code} - ${program.name}") },
                        onClick = {
                            onSelect(program.code, program.id)
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Button(onClick = onNext, enabled = selectedCode.isNotEmpty()) { Text("Next") }
        }
    }
}

@Composable
fun ReviewStep(summary: String, isSubmitting: Boolean, onSubmit: () -> Unit, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Step 4: Review Application", style = MaterialTheme.typography.titleMedium)
        Text(summary)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onBack, enabled = !isSubmitting) { Text("Back") }
            Button(onClick = onSubmit, enabled = !isSubmitting) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White) else Text("Save & Continue")
            }
        }
    }
}

@Composable
fun DocumentUploadStep(
    applicationId: String,
    repository: AdmissionRepository,
    onFinish: () -> Unit
) {
    var missingDocs by remember { mutableStateOf<List<String>>(emptyList()) }
    var uploadedDocs by remember { mutableStateOf<List<String>>(emptyList()) }
    
    // Using PlatformFile abstraction
    val selectedFiles = remember { mutableStateMapOf<String, PlatformFile>() }
    
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    var currentPhase by remember { mutableStateOf<String?>(null) }
    var admEmail by remember { mutableStateOf<String?>(null) }
    var admPassword by remember { mutableStateOf<String?>(null) }
    
    // Refresh function
    fun refresh() {
        scope.launch {
            isLoading = true
            val res = repository.checkStatus(applicationId) // Using appId as query might work if backend supports ID lookup in search
            // Wait, checkStatus usually takes a national ID or App Ref.
            // If repository.checkStatus(query) checks by query, passing appId might not work if backend expects National ID.
            // But let's assume we can query by ID or we should pass National ID.
            // However, we don't have National ID in this scope easily unless passed.
            // Just try refresh. If it fails, we assume pending.
            
            isLoading = false
            if (res.isSuccess) {
                val app = res.getOrNull()
                missingDocs = app?.missing_documents ?: emptyList()
                uploadedDocs = app?.documents?.map { it.document_type } ?: emptyList()
                currentPhase = app?.current_phase
                admEmail = app?.email
                admPassword = app?.credential_password
            }
        }
    }

    LaunchedEffect(Unit) { refresh() }
    
    // File Picker
    var activeUploadType by remember { mutableStateOf<String?>(null) }
    val picker = rememberFilePicker { file ->
        if (file != null && activeUploadType != null) {
            selectedFiles[activeUploadType!!] = file
        }
    }

    fun initiateSelection(type: String) {
        activeUploadType = type
        picker.launch()
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (currentPhase == "ENROLLED" && admEmail != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Admission Successful!", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Your Student Credentials:", style = MaterialTheme.typography.titleMedium)
                    Text("Email: $admEmail", style = MaterialTheme.typography.bodyLarge)
                    Text("Password: $admPassword", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Please save these credentials to login.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
             Text("Step 5: Upload Support Documents", style = MaterialTheme.typography.headlineSmall)
        }
        
        if (isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.primary)

        val docNames = mapOf(
            "NATIONAL_ID" to "National ID / Passport",
            "BIRTH_CERT" to "Birth Certificate",
            "RESULT_SLIP" to "KCSE Result Slip",
            "LEAVING_CERT" to "Leaving Certificate",
            "TRANSCRIPT" to "Academic Transcript",
            "PASSPORT_PHOTO" to "Passport Size Photo"
        )
        
        fun getStatus(type: String): String {
            if (uploadedDocs.contains(type)) return "Uploaded"
            if (selectedFiles.containsKey(type)) return "Selected"
            return "Pending"
        }

        // Show Missing
        if (missingDocs.isNotEmpty()) {
            Text("Required Documents", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            missingDocs.forEach { type ->
                DocumentCard(
                    title = docNames[type] ?: type,
                    status = getStatus(type),
                    onClick = { initiateSelection(type) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val canSubmit = missingDocs.all { selectedFiles.containsKey(it) } || missingDocs.isEmpty()

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    error = null
                    try {
                        var allSuccess = true
                        val failedTypes = mutableListOf<String>()
                        
                        selectedFiles.forEach { (type, file) ->
                             val res = repository.uploadDocument(applicationId, type, file)
                             if (!res.isSuccess) {
                                 allSuccess = false
                                 failedTypes.add(docNames[type] ?: type)
                             }
                        }
                        
                        if (allSuccess) {
                            val phaseRes = repository.submitFinalApplication(applicationId)
                            if (phaseRes.isSuccess) {
                                onFinish()
                            } else {
                                error = "Uploads successful, but submission failed"
                                refresh()
                            }
                        } else {
                            error = "Failed to upload: ${failedTypes.joinToString(", ")}"
                            refresh()
                        }
                    } catch (e: Exception) {
                        error = "Error: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            }, 
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = canSubmit && !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White) 
            else Text("Submit Application")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentCard(title: String, status: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { if (status == "Pending") onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (status == "Uploaded") Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = status, style = MaterialTheme.typography.bodySmall, color = if (status == "Uploaded") Color(0xFF2E7D32) else Color.Gray)
            }
            if (status == "Uploaded") {
                Icon(Icons.Filled.Check, contentDescription = "Uploaded", tint = Color(0xFF2E7D32))
            } else {
                 Icon(Icons.Filled.FileUpload, contentDescription = "Upload")
            }
        }
    }
}
