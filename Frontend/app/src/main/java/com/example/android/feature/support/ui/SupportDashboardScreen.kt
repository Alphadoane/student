package com.example.android.feature.support.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.feature.auth.User
import com.example.android.ui.components.AppScaffold
import com.example.android.ui.components.DashboardCard
import com.example.android.ui.components.InfoRow
import com.example.android.ui.components.MenuActionItem

@Composable
fun SupportDashboardScreen(user: User, onNavigate: (String) -> Unit) {
    AppScaffold(title = "Support Desk") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Agent Status
            DashboardCard(title = "Agent Status: Online", icon = Icons.Default.HeadsetMic, color = Color(0xFF2E7D32)) {
                Text("Assigned Tickets: 3", style = MaterialTheme.typography.bodyMedium)
                Text("Performance: 98%", style = MaterialTheme.typography.bodyMedium)
            }

            // Ticket Queue
            DashboardCard(title = "Ticket Management", icon = Icons.Default.ConfirmationNumber, color = Color(0xFFEF6C00)) {
                MenuActionItem(icon = Icons.Default.List, label = "View Ticket Queue") {
                    onNavigate("support_tickets")
                }
                MenuActionItem(icon = Icons.Default.Search, label = "User Diagnostics") {
                    onNavigate("support_user_lookup")
                }
            }

            DashboardCard(title = "System Health", icon = Icons.Default.Dns, color = Color(0xFF455A64)) {
                 InfoRow(label = "Firestore Status", value = "Operational")
                 InfoRow(label = "Auth Service", value = "Operational")
                 InfoRow(label = "Storage", value = "Operational")
                 InfoRow(label = "App Version", value = "1.2.0-prod")
            }
        }
    }
}
