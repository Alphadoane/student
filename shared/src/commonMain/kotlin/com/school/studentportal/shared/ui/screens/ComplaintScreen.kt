package com.school.studentportal.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.ui.components.AppScaffold
import kotlinx.coroutines.launch

@Composable
fun ComplaintScreen() {
    var currentScreen by remember { mutableStateOf("list") }
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    
    val mockTickets = remember { mutableStateListOf(
        mapOf("id" to "TKT-001", "title" to "Missing Grade", "status" to "Open", "desc" to "My grade for CS101 is missing."),
        mapOf("id" to "TKT-002", "title" to "Fee Error", "status" to "Resolved", "desc" to "Payment of 5000 not reflected.")
    )}

    when (currentScreen) {
        "list" -> ComplaintListScreen(
            tickets = mockTickets,
            onTicketClick = { id -> selectedTicketId = id; currentScreen = "chat" },
            onAddTicket = { title, desc -> mockTickets.add(mapOf("id" to "TKT-003", "title" to title, "status" to "Open", "desc" to desc)) }
        )
        "chat" -> ComplaintChatScreen(
            ticketId = selectedTicketId!!,
            ticket = mockTickets.find { it["id"] == selectedTicketId },
            onBack = { currentScreen = "list" }
        )
    }
}

@Composable
fun ComplaintListScreen(tickets: List<Map<String, String>>, onTicketClick: (String) -> Unit, onAddTicket: (String, String) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AppScaffold(
        title = "Key Complaints / Suggestions",
        showTopBar = false,
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = Color(0xFF1D3762)) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tickets) { ticket ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onTicketClick(ticket["id"]!!) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ticket["title"]!!, fontWeight = FontWeight.Bold)
                            Text(ticket["status"]!!, color = if(ticket["status"] == "Open") Color(0xFF2196F3) else Color(0xFF4CAF50))
                        }
                        Text(ticket["desc"] ?: "", maxLines = 1, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("New Ticket") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.height(100.dp))
                    }
                },
                confirmButton = {
                    Button(onClick = { onAddTicket(title, desc); showDialog = false; title = ""; desc = "" }) { Text("Submit") }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun ComplaintChatScreen(ticketId: String, ticket: Map<String, String>?, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    val mockMessages = remember { mutableStateListOf(
        mapOf("sender" to "Admin", "text" to "How can we help?"),
        mapOf("sender" to "You", "text" to "I sent my payment slip via email.")
    )}

    AppScaffold(
        title = ticket?.get("title") ?: "Ticket Support",
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
    ) {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(mockMessages) { msg ->
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = if(msg["sender"] == "You") Alignment.End else Alignment.Start) {
                        Surface(
                            color = if(msg["sender"] == "You") Color(0xFFBBDEFB) else Color(0xFFE0E0E0),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(msg["text"]!!, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
            // Send Box
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f), placeholder = { Text("Reply...") })
                IconButton(onClick = { mockMessages.add(mapOf("sender" to "You", "text" to message)); message = "" }) {
                    Icon(Icons.Default.Send, null)
                }
            }
        }
    }
}
