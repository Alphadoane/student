package com.example.android.ui.screens.admission

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.android.data.repository.AdmissionRepository
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionWizardScreen(
    onNavigateBack: () -> Unit,
    onSuccess: (String) -> Unit // Returns Application ID
) {
    var currentStep by remember { mutableIntStateOf(1) }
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
    var programs by remember { mutableStateOf<List<com.example.android.data.model.AdmissionProgram>>(emptyList()) }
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
                progress = { currentStep / 4f },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            )
            
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            when (currentStep) {
                1 -> BioDataStep(
                    fName = firstName, lName = lastName, nId = nationalId, em = email,
                    onUpdate = { f, l, n, e -> firstName = f; lastName = l; nationalId = n; email = e },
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
                            isSubmitting = true
                            error = null
                            val result = repository.submitApplication(firstName, lastName, nationalId, email, meanGrade, programId)
                            isSubmitting = false
                            if (result.isSuccess) {
                                onSuccess(result.getOrNull()?.application_id ?: "Unknown")
                            } else {
                                error = result.exceptionOrNull()?.message ?: "Submission Failed"
                            }
                        }
                    },
                    onBack = { currentStep = 3 }
                )
            }
            
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
fun BioDataStep(fName: String, lName: String, nId: String, em: String, onUpdate: (String, String, String, String) -> Unit, onNext: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Step 1: Personal Details", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = fName, onValueChange = { onUpdate(it, lName, nId, em) }, label = { Text("First Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lName, onValueChange = { onUpdate(fName, it, nId, em) }, label = { Text("Last Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = nId, onValueChange = { onUpdate(fName, lName, it, em) }, label = { Text("National ID") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = em, onValueChange = { onUpdate(fName, lName, nId, it) }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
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
    programs: List<com.example.android.data.model.AdmissionProgram>,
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
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White) else Text("Submit Application")
            }
        }
    }
}
