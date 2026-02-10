package com.example.android.feature.admission.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.android.feature.admission.AdmissionRepository
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionWizardScreen(
    onNavigateBack: () -> Unit,
    onSuccess: (String) -> Unit // Returns Application ID
) {
    var currentStep by remember { mutableIntStateOf(1) }
    var applicationId by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { AdmissionRepository() }
    
    // Form State
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var meanGrade by remember { mutableStateOf("") }
    var programCode by remember { mutableStateOf("") }
    var programId by remember { mutableIntStateOf(1) } // Default ID for safety
    var programs by remember { mutableStateOf<List<com.example.android.feature.admission.AdmissionProgram>>(emptyList()) }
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
            TopAppBar(title = { Text("Admission Application") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            LinearProgressIndicator(
                progress = { currentStep / 5f },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            )
            
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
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
            
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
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
        Button(onClick = onNext, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) { Text("Next") }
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
    programs: List<com.example.android.feature.admission.AdmissionProgram>,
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
                         Icon(androidx.compose.material.icons.Icons.Default.ArrowDropDown, null)
                    }
                },
                modifier = Modifier.fillMaxWidth().clickable { expanded = true }
            )
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth().height(300.dp)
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
    
    // Local selection state: Type -> Uri
    val selectedFiles = remember { mutableStateMapOf<String, android.net.Uri>() }
    
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    var currentPhase by remember { mutableStateOf<String?>(null) }
    var admEmail by remember { mutableStateOf<String?>(null) }
    var admPassword by remember { mutableStateOf<String?>(null) }
    var admRegNumber by remember { mutableStateOf<String?>(null) }

    // Refresh function
    fun refresh() {
        scope.launch {
            isLoading = true
            val res = repository.checkStatus(applicationId)
            isLoading = false
            if (res.isSuccess) {
                val app = res.getOrNull()
                missingDocs = app?.missing_documents ?: emptyList()
                uploadedDocs = app?.documents?.map { it.document_type } ?: emptyList()
                currentPhase = app?.current_phase
                admEmail = app?.email
                admPassword = app?.credential_password
                admRegNumber = app?.student_reg_number
            }
        }
    }

    LaunchedEffect(Unit) { refresh() }
    
    // File Picker
    var activeUploadType by remember { mutableStateOf<String?>(null) }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
             activeUploadType?.let { type ->
                 selectedFiles[type] = it
             }
        }
    }

    // Permission Handler
    val permissionString = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        android.Manifest.permission.READ_MEDIA_IMAGES
    } else {
        android.Manifest.permission.READ_EXTERNAL_STORAGE
    }
    
    var pendingType by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted && pendingType != null) {
            activeUploadType = pendingType
            launcher.launch("*/*")
        } else {
            error = "Permission denied. Cannot access files."
        }
        pendingType = null
    }

    fun initiateSelection(type: String) {
        val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(context, permissionString)
        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            activeUploadType = type
            launcher.launch("*/*")
        } else {
            pendingType = type
            permissionLauncher.launch(permissionString)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (currentPhase == "ENROLLED" && admEmail != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Admission Successful!", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Your Student Credentials:", style = MaterialTheme.typography.titleMedium)

                     Text("Email: $admEmail", style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text("Password: $admPassword", style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Please save these credentials to login.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
             Text("Step 5: Upload Support Documents", style = MaterialTheme.typography.headlineSmall)
             Text("Select files for each section. They will be uploaded when you submit.", style = MaterialTheme.typography.bodyMedium)
             Text("Accepted formats: PDF, JPG, PNG. Max size: 10MB.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
        
        if (isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.primary)

        val docNames = mapOf(
            "NATIONAL_ID" to "National ID / Passport",
            "BIRTH_CERT" to "Birth Certificate",
            "RESULT_SLIP" to "KCSE Result Slip",
            "LEAVING_CERT" to "Leaving Certificate",
            "TRANSCRIPT" to "Academic Transcript",
            "PASSPORT_PHOTO" to "Passport Size Photo",
            "MEDICAL_REPORT" to "Medical Report",
            "PASSPORT" to "International Passport",
            "STUDENT_VISA" to "Student Visa",
            "EQUIVALENCE_LETTER" to "Equivalence Letter"
        )
        
        // Helper to determine status
        fun getStatus(type: String): String {
            if (uploadedDocs.contains(type)) return "Uploaded"
            if (selectedFiles.containsKey(type)) return "Ready to Upload"
            return "Pending"
        }

        // Show Missing (Pending or Selected)
        if (missingDocs.isNotEmpty()) {
            Text("Required Documents", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            missingDocs.forEach { type ->
                DocumentCard(
                    title = docNames[type] ?: type,
                    status = getStatus(type),
                    onClick = { initiateSelection(type) }
                )
            }
        } else if (uploadedDocs.isNotEmpty() && missingDocs.isEmpty()) {
            Text("All requirements met.", color = Color.Green)
        }
        
        // Show Uploaded
        if (uploadedDocs.isNotEmpty()) {
             Divider()
             Text("Uploaded Documents", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
             uploadedDocs.forEach { type ->
                 DocumentCard(
                    title = docNames[type] ?: type,
                    status = "Uploaded",
                    onClick = { /* View? */ }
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
                        // 1. Upload Loop
                        var allSuccess = true
                        val failedTypes = mutableListOf<String>()
                        
                        selectedFiles.forEach { (type, uri) ->
                            try {
                                 val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
                                 val extension = android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "bin"
                                 val inputStream = context.contentResolver.openInputStream(uri)
                                 val file = java.io.File(context.cacheDir, "upload_${type}_${System.currentTimeMillis()}.$extension") 
                                 inputStream?.use { input ->
                                     file.outputStream().use { output ->
                                         input.copyTo(output)
                                     }
                                 }

                                 
                                 val res = repository.uploadDocument(applicationId, type, file, mimeType)
                                 if (!res.isSuccess) {
                                     allSuccess = false
                                     failedTypes.add(docNames[type] ?: type)
                                 }
                            } catch (e: Exception) {
                                allSuccess = false
                                failedTypes.add(docNames[type] ?: type)
                            }
                        }
                        
                        // 2. If success, update phase
                        if (allSuccess) {
                            val phaseRes = repository.submitFinalApplication(applicationId)
                            if (phaseRes.isSuccess) {
                                onFinish()
                            } else {
                                error = "Uploads successful, but submission failed: ${phaseRes.exceptionOrNull()?.message}"
                                refresh() // Refresh to show uploads are done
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
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = status, style = MaterialTheme.typography.bodySmall, color = if (status == "Uploaded") Color(0xFF2E7D32) else Color.Gray)
            }
            if (status == "Uploaded") {
                Icon(androidx.compose.material.icons.Icons.Filled.Check, contentDescription = "Uploaded", tint = Color(0xFF2E7D32))
            } else {
                 Icon(androidx.compose.material.icons.Icons.Filled.FileUpload, contentDescription = "Upload")
            }
        }
    }
}
