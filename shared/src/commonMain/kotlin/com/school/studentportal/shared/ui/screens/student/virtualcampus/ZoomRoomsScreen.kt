package com.school.studentportal.shared.ui.screens.student.virtualcampus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.data.model.UserRole
import com.school.studentportal.shared.ui.components.AppScaffold

@Composable
fun ZoomRoomsScreen(
    userRole: UserRole,
    onBack: () -> Unit = {},
    onJoinRoom: (String) -> Unit
) {
    // Mock Data
    val rooms = listOf(
        mapOf("id" to "ROOM-1", "code" to "CS401", "title" to "Advanced Algorithms Lecture", "time" to "Today, 10:00 AM"),
        mapOf("id" to "ROOM-2", "code" to "CS405", "title" to "Mobile App Lab", "time" to "Today, 02:00 PM")
    )
    
    val isStaff = userRole == UserRole.STAFF

    AppScaffold(
        title = "Zoom Rooms (Live)",
        showTopBar = false,
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Schedule", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                if (isStaff) {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.VideoCameraFront, contentDescription = "Schedule Meeting")
                    }
                }
            }
            
            LazyColumn(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(rooms) { room ->
                    Card(
                        modifier = Modifier.fillMaxWidth(), 
                        colors = CardDefaults.cardColors(containerColor = Color.White), 
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("${room["code"]} - ${room["title"]}", fontWeight = FontWeight.Bold)
                            Text("Starts: ${room["time"]}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Button(
                                onClick = { onJoinRoom(room["id"]!!) }, 
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                            ) { 
                                Text("Join Room") 
                            }
                        }
                    }
                }
            }
        }
    }
}
