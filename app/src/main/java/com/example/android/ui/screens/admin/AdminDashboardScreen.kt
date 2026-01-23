package com.example.android.ui.screens.admin

import androidx.compose.foundation.layout.*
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
        ) {
            // Header: System Status & Welcome
            AdminHeaderSection(user, stats)

            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Services
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Admission Service
                item {
                    ServiceCard(
                        title = "Admissions",
                        icon = Icons.Default.PersonAdd,
                        color = Color(0xFF673AB7),
                        description = "Review & process new applicants",
                        onClick = { onNavigate("admin_admissions") }
                    )
                }

                // Academic Service
                item {
                    ServiceCard(
                        title = "Academics",
                        icon = Icons.Default.School,
                        color = Color(0xFF00695C),
                        description = "Manage programs & semesters",
                        onClick = { onNavigate("admin_programs") } // Entry point, can navigate further
                    )
                }

                // Finance Service
                item {
                    ServiceCard(
                        title = "Finance",
                        icon = Icons.Default.AttachMoney,
                        color = Color(0xFF2E7D32),
                        description = "Verify payments & audits",
                        onClick = { onNavigate("admin_finance") }
                    )
                }

                // User Management Service
                item {
                    ServiceCard(
                        title = "Users & Roles",
                        icon = Icons.Default.ManageAccounts,
                        color = Color(0xFFC62828),
                        description = "Create users, manage access",
                        onClick = { onNavigate("admin_create_user") }
                    )
                }

                // Communication Service
                item {
                    ServiceCard(
                        title = "Broadcasts",
                        icon = Icons.Default.Campaign,
                        color = Color(0xFFE91E63),
                        description = "Send system-wide alerts",
                        onClick = { onNavigate("admin_broadcast") }
                    )
                }

                // Virtual Campus Service
                item {
                    ServiceCard(
                        title = "Virtual Campus",
                        icon = Icons.Default.VideoSettings,
                        color = Color(0xFF1565C0),
                        description = "Zoom rooms & scheduling",
                        onClick = { onNavigate("admin_create_zoom") }
                    )
                }

                // Election Service
                item {
                    ServiceCard(
                        title = "Elections",
                        icon = Icons.Default.HowToVote,
                        color = Color(0xFFE65100),
                        description = "Manage voting events",
                        onClick = { onNavigate("admin_create_election") }
                    )
                }

                // Support & Audit Service
                item {
                    ServiceCard(
                        title = "Audit & Support",
                        icon = Icons.Default.Assignment,
                        color = Color(0xFF455A64),
                        description = "System logs & complaints",
                        onClick = { onNavigate("admin_audit") }
                    )
                }
            }
        }
    }
}

@Composable
fun AdminHeaderSection(user: User, stats: com.example.android.data.model.AdminStats?) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(Icons.Default.AdminPanelSettings, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("System Administrator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Logged in as ${user.firstName}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            
            if (stats != null) {
                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                     StatusChip(label = "Users", value = stats.totalUsers.toString())
                     StatusChip(label = "Pending", value = stats.pendingAdmissions.toString())
                     StatusChip(label = "DB", value = stats.dbStatus, isGood = stats.dbStatus == "Connected")
                }
            }
        }
    }
}

@Composable
fun StatusChip(label: String, value: String, isGood: Boolean = true) {
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (isGood) MaterialTheme.colorScheme.onPrimaryContainer else Color.Red)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
    }
}

@Composable
fun ServiceCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, description: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth().height(160.dp), // Fixed height for grid
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                description, 
                style = MaterialTheme.typography.bodySmall, 
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
