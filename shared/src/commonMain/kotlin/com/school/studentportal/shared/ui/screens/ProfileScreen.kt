package com.school.studentportal.shared.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.data.model.User
import com.school.studentportal.shared.ui.components.AppScaffold
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(user: User?, onLogout: () -> Unit) {
    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("User profiles not loaded")
        }
        return
    }

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showPasswordDialog by remember { mutableStateOf(false) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var isChanging by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }

    AppScaffold(
        title = "Profile",
        showTopBar = false,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Profile Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val regLabel = if (user.role.name == "STAFF") "Employee ID" else "Registration Number"
                    ProfileItem(regLabel, user.regNumber ?: "N/A")
                    ProfileItem("Full Name", user.fullName)
                    ProfileItem("Email", user.email)
                    ProfileItem("Role", user.role.name)
                    user.department?.let { 
                        val deptLabel = if (user.role.name == "STAFF") "Department" else "Course"
                        ProfileItem(deptLabel, it) 
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showPasswordDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
            ) {
                Text("Change Password")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { 
                Text("Logout") 
            }
        }

        if (showPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showPasswordDialog = false },
                title = { Text("Change Password") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = oldPassword, 
                            onValueChange = { oldPassword = it },
                            label = { Text("Old Password") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                        )
                        OutlinedTextField(
                            value = newPassword, 
                            onValueChange = { newPassword = it },
                            label = { Text("New Password") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isChanging = true
                            scope.launch {
                                // Mock change password
                                kotlinx.coroutines.delay(1000)
                                isChanging = false
                                snackbarHostState.showSnackbar("Password Changed Successfully (Mock)")
                                showPasswordDialog = false
                                oldPassword = ""
                                newPassword = ""
                            }
                        },
                        enabled = !isChanging && oldPassword.isNotBlank() && newPassword.isNotBlank()
                    ) {
                        if (isChanging) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White) else Text("Change")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Divider(modifier = Modifier.padding(top = 8.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
    }
}
