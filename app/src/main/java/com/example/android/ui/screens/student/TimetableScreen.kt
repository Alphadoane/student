package com.example.android.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.ui.components.AppScaffold

@Composable
fun TimetableScreen() {
    AppScaffold(title = "My Day") {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Today, 12th Oct", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            
            item {
                TimetableItem("09:00 AM", "Intro to Java", "Lab 3", Color(0xFF1976D2), true)
            }
            item {
                TimetableItem("11:00 AM", "Data Structures", "Hall B", Color(0xFF00796B), false)
            }
            item {
                TimetableItem("02:00 PM", "System Analysis", "Room 101", Color(0xFFE65100), false)
            }
            
            item {
                 Text("Tomorrow", style = MaterialTheme.typography.titleMedium, color = Color.Gray, modifier = Modifier.padding(top = 16.dp))
            }
             item {
                TimetableItem("10:00 AM", "Ethics", "Online", Color(0xFF5E35B1), false)
            }
        }
    }
}

@Composable
fun TimetableItem(time: String, title: String, venue: String, color: Color, isCurrent: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(70.dp)) {
            Text(time, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = if (isCurrent) color else Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (isCurrent) Color.White else Color.Black)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = if (isCurrent) Color.White.copy(alpha = 0.8f) else Color.Gray, modifier = Modifier.size(14.dp))
                    Text(venue, style = MaterialTheme.typography.bodySmall, color = if (isCurrent) Color.White.copy(alpha = 0.8f) else Color.Gray)
                }
            }
        }
    }
}
