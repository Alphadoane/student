package com.example.android.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.data.model.User
import com.example.android.ui.components.AppScaffold
import com.example.android.ui.components.DashboardCard
import com.example.android.ui.components.MenuActionItem

@Composable
fun AdminDashboardScreen(user: User, onNavigate: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = androidx.compose.runtime.remember { com.example.android.data.repository.AdminRepository(context) }
    var stats by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<com.example.android.data.model.AdminStats?>(null) }
    
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val result = repository.getSystemStats()
        if (result.isSuccess) {
            stats = result.getOrNull()
        }
    }

    AppScaffold(title = "Admin Console") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD32F2F)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.AdminPanelSettings, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("System Administrator", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Logged in as ${user.firstName}", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }

            // Academic Administration
            DashboardCard(title = "Academic Administration", icon = Icons.Default.School, color = Color(0xFF00695C)) {
                MenuActionItem(icon = Icons.Default.DateRange, label = "Manage Semesters") {
                    onNavigate("admin_semesters")
                }
                MenuActionItem(icon = Icons.Default.Book, label = "Manage Programmes") {
                    onNavigate("admin_programs")
                }
            }

            // Communication Hub
            DashboardCard(title = "Communication Hub", icon = Icons.Default.Campaign, color = Color(0xFFE91E63)) {
                MenuActionItem(icon = Icons.Default.Send, label = "Send Broadcast Alert") {
                    onNavigate("admin_broadcast")
                }
            }

            // Admission Console
            DashboardCard(title = "Admission Console", icon = Icons.Default.PersonAdd, color = Color(0xFF673AB7)) {
                MenuActionItem(icon = Icons.Default.ListAlt, label = "Review Applications") {
                    onNavigate("admin_admissions")
                }
            }

            // User Management
            DashboardCard(title = "User Management", icon = Icons.Default.ManageAccounts, color = Color(0xFFC62828)) {
                MenuActionItem(icon = Icons.Default.PersonAdd, label = "Create User") {
                    onNavigate("admin_create_user")
                }
                MenuActionItem(icon = Icons.Default.Edit, label = "Manage Roles") {
                     onNavigate("admin_manage_roles")
                }
                MenuActionItem(icon = Icons.Default.Block, label = "Suspend Account")
            }

            // Virtual Campus Management
            DashboardCard(title = "Virtual Campus Mgr", icon = Icons.Default.VideoSettings, color = Color(0xFF1565C0)) {
                MenuActionItem(icon = Icons.Default.Add, label = "Schedule Zoom Class") {
                    onNavigate("admin_create_zoom")
                }
                MenuActionItem(icon = Icons.Default.List, label = "View Active Rooms") {
                     onNavigate("vc_zoom_rooms")
                }
            }

            // Support & Oversight
            DashboardCard(title = "Support Oversight", icon = Icons.Default.SupportAgent, color = Color(0xFFEF6C00)) {
                MenuActionItem(icon = Icons.Default.ReportProblem, label = "View Complaints") {
                     onNavigate("complaints") // Admin view of complaints
                }
                MenuActionItem(icon = Icons.Default.History, label = "System Audit Logs") {
                    onNavigate("admin_audit")
                }
            }

            // Election Control
            DashboardCard(title = "Election Control", icon = Icons.Default.HowToVote, color = Color(0xFFE65100)) {
                MenuActionItem(icon = Icons.Default.Add, label = "Create Election") {
                     onNavigate("admin_create_election")
                }
                MenuActionItem(icon = Icons.Default.BarChart, label = "View Live Results") {
                     onNavigate("voting")
                }
            }
            
            // System Stats (Real)
            DashboardCard(title = "System Overview", icon = Icons.Default.Dns, color = Color(0xFF455A64)) {
                if (stats != null) {
                    Text("Total Users: ${stats!!.totalUsers}")
                    Text(" - Students: ${stats!!.students}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                    Text(" - Staff: ${stats!!.staff}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Active Elections: ${stats!!.activeElections}")
                    Text("Pending Tickets: ${stats!!.pendingTickets}")
                    Text("Pending Admissions: ${stats!!.pendingAdmissions}")
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Database Status: ${stats!!.dbStatus}", color = Color.Green)
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                }
            }
        }
    }
}
