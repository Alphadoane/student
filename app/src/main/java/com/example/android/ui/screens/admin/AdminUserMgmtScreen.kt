package com.example.android.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.android.data.model.UserRole
import com.example.android.data.repository.AdminRepository
import com.example.android.ui.components.AppScaffold
import com.example.android.ui.components.DashboardCard
import com.example.android.ui.components.InfoRow
import kotlinx.coroutines.launch

@Composable
fun AdminUserMgmtScreen(
    repository: AdminRepository = remember { AdminRepository() },
    onNavigateBack: () -> Unit,
    onImpersonate: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<com.example.android.data.model.User?>(null) }
    var isSearching by remember { mutableStateOf(false) }

    // Create User State
    var showCreateDialog by remember { mutableStateOf(false) }
    var newEmail by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf(UserRole.STUDENT) }

    AppScaffold(
        title = "User Management",
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }, containerColor = Color(0xFFC62828)) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add User", tint = Color.White)
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by Email or Reg No") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = {
                        if (searchQuery.isNotBlank()) {
                            isSearching = true
                            scope.launch {
                                searchResult = repository.searchUser(searchQuery)
                                isSearching = false
                            }
                        }
                    }) {
                        Icon(Icons.Default.Search, null)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isSearching) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Results
            if (searchResult != null) {
                DashboardCard(
                    title = searchResult!!.fullName,
                    icon = Icons.Default.Person,
                    color = Color(0xFF1976D2)
                ) {
                    InfoRow("Email", searchResult!!.email)
                    InfoRow("Role", searchResult!!.role.name)
                    InfoRow("Reg No", searchResult!!.regNumber ?: "N/A")
                    
                    Button(
                        onClick = { /* Reset Password or Edit logic */ },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Icon(Icons.Default.LockReset, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Password")
                    }

                    // Impersonate Button
                    Button(
                        onClick = { onImpersonate(searchResult!!.email) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)) // Orange
                    ) {
                        Icon(Icons.Default.Login, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Login As User")
                    }
                }
            } else if (searchQuery.isNotBlank() && !isSearching) {
                Text("No user found.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
        
        if (showCreateDialog) {
            var regNo by remember { mutableStateOf("") }
            
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = { Text("Create New User") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Full Name") })
                        OutlinedTextField(value = newEmail, onValueChange = { newEmail = it }, label = { Text("Email") })
                        
                        Text("Role:", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            UserRole.entries.forEach { role ->
                                FilterChip(
                                    selected = newRole == role,
                                    onClick = { newRole = role },
                                    label = { Text(role.name.take(3)) }
                                )
                            }
                        }
                        
                        if (newRole == UserRole.STUDENT) {
                            OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Reg Number (Optional)") })
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        scope.launch {
                            val result = repository.createUser(newName, newEmail, newRole, if (newRole == UserRole.STUDENT) regNo.ifBlank { null } else null)
                            if (result.isSuccess) {
                                // show success (toast etc, for now just close)
                                showCreateDialog = false
                            } else {
                                // show error
                                // In a real app we'd expose error state to UI
                            }
                        }
                    }) { Text("Create") }
                },
                dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
            )
        }
    }
}
