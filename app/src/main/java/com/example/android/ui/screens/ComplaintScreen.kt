package com.example.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android.data.repository.SupportRepository
import com.example.android.data.repository.AuthRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ComplaintScreen() {
    val context = LocalContext.current
    val authRepo = remember { AuthRepository(context) }
    val firestoreRepo = remember { SupportRepository() }
    val scope = rememberCoroutineScope()
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Submit Complaint", "My Complaints")
    
    var userId by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
        // We fetch the profile using "me" which the repository handles via token
        val user = firestoreRepo.getUserProfile("me")
        userId = user?.id
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (userId != null) {
            if (selectedTab == 0) {
                SubmitComplaintTab(userId!!, firestoreRepo) {
                    selectedTab = 1 // Switch to list after submission
                }
            } else {
                ComplaintListTab(userId!!, firestoreRepo)
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitComplaintTab(userId: String, repo: SupportRepository, onSuccess: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Academic") }
    var isSubmitting by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    val categories = listOf("Academic", "Administrative", "Hostel", "Finance", "Other")
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text("Submit a New Complaint", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = { 
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.ExpandMore, contentDescription = "Expand")
                    }
                },
                modifier = Modifier.fillMaxWidth().clickable { expanded = true }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            category = cat
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            maxLines = 10
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        if (message.isNotEmpty()) {
            Text(message, color = if (message.startsWith("Success")) Color(0xFF006400) else Color.Red)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (title.isBlank() || description.isBlank()) {
                    message = "Please fill all fields"
                    return@Button
                }
                isSubmitting = true
                scope.launch {
                    repo.submitComplaint(userId, title, description, category)
                        .onSuccess {
                            isSubmitting = false
                            message = "Success! Complaint submitted."
                            title = ""
                            description = ""
                            onSuccess()
                        }
                        .onFailure {
                            isSubmitting = false
                            message = "Error: ${it.message}"
                        }
                }
            },
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isSubmitting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Submit Complaint")
        }
    }
}

@Composable
fun ComplaintListTab(userId: String, repo: SupportRepository) {
    val complaintsState = repo.getComplaints(userId).collectAsState(initial = emptyList())
    val complaints = complaintsState.value
    
    if (complaints.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No complaints found.", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(complaints) { complaint ->
                ComplaintItem(complaint)
            }
        }
    }
}

@Composable
fun ComplaintItem(complaint: Map<String, Any>) {
    var expanded by remember { mutableStateOf(false) }
    val title = complaint["title"] as? String ?: "No Title"
    val status = complaint["status"] as? String ?: "Pending"
    val description = complaint["description"] as? String ?: ""
    val resolution = complaint["resolution_note"] as? String ?: ""
    
    val dateStr = complaint["created_at"] as? String ?: ""
    // created_at from Django is likely ISO format or similar, e.g. "2023-10-27T10:00:00Z"
    // For now we just display it, or try basic formatting
    val date = if (dateStr.length >= 10) dateStr.substring(0, 10) else dateStr

    val statusColor = when(status) {
        "Resolved" -> Color(0xFF4CAF50)
        "In Progress" -> Color(0xFFFF9800)
        "Rejected" -> Color(0xFFB00020)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp).clickable { expanded = !expanded }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(date, fontSize = 12.sp, color = Color.Gray)
                }
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        status, 
                        color = statusColor, 
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            if (expanded) {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Description:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(description, fontSize = 14.sp, color = Color.Black.copy(alpha = 0.8f))
                
                if (resolution.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Resolution Note:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1D3762))
                    Text(resolution, fontSize = 14.sp, color = Color.Black.copy(alpha = 0.8f))
                }
            }
        }
    }
}
