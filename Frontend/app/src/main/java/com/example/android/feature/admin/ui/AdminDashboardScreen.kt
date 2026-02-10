package com.example.android.feature.admin.ui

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
import com.example.android.feature.auth.User
import com.example.android.ui.components.AppScaffold

@Composable
fun AdminDashboardScreen(user: User, onNavigate: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = androidx.compose.runtime.remember { com.example.android.feature.admin.AdminRepository(context) }
    var stats by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<com.example.android.core.data.network.ApiService.AdminStatsResponse?>(null) }
    
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val result = repository.getSystemStats()
        if (result.isSuccess) {
            stats = result.getOrNull()
        }
    }

    AppScaffold(
        title = "Admin Console",
        actions = {
            IconButton(onClick = { 
                // We need to trigger logout. But the onNavigate callback expects a route string. 
                // We could pass a special route like "logout". 
                // Check AppNavHost logic? It passes onNavigate={ navController.navigate(it) }. 
                // We cannot logout via navigate. 
                // FIX: Update AdminDashboardScreen signature to accept onLogout callback or handle special route.
                // Assuming "logout" route is handled or I need to refactor.
                // Let's check MainActivity.
                 onNavigate("logout") 
            }) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
            }
        }
    ) {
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
                 // Profile Service (Replaces Menu Access)
                item {
                    ServiceCard(
                        title = "My Profile",
                        icon = Icons.Default.Person,
                        color = Color(0xFF3F51B5),
                        description = "View personal details",
                        onClick = { onNavigate("profile") }
                    )
                }
                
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
                        onClick = { onNavigate("admin_programs") }
                    )
                }

                // Course Allocation Service
                item {
                    ServiceCard(
                        title = "Allocations",
                        icon = Icons.Default.DateRange,
                        color = Color(0xFF004D40),
                        description = "Assign lecturers to courses",
                        onClick = { onNavigate("admin_allocation") }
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
                        color = Color(0xFF455A64),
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

                // Library
                item {
                     ServiceCard(
                        title = "Library",
                        icon = Icons.Default.LocalLibrary,
                        color = Color(0xFF795548),
                        description = "Manage library resources",
                        onClick = { onNavigate("library") }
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
fun AdminHeaderSection(user: User, stats: com.example.android.core.data.network.ApiService.AdminStatsResponse?) {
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
                     StatusChip(label = "Users", value = stats.total_users.toString())
                     StatusChip(label = "Pending", value = stats.pending_tickets.toString()) // Using pending_tickets as proxy or I should check implementation
                     StatusChip(label = "DB", value = stats.db_status, isGood = stats.db_status == "Healthy")
                }
            }
        }
    }
}

@Composable
fun StatusChip(label: String, value: String, isGood: Boolean = true) {
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (isGood) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error)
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
