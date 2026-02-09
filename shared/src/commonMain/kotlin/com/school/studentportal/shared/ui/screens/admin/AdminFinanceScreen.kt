package com.school.studentportal.shared.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.ui.components.DashboardCard
// import com.school.studentportal.shared.ui.components.InfoRow // Check if exists, else define
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AdminFinanceScreen(
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    // Mock Data
    var transactions by remember { mutableStateOf(listOf(
        mapOf("id" to "TXN001", "userId" to "STU001", "amount" to 50000.0, "status" to "Pending", "method" to "M-Pesa", "ref" to "QWE123ASD"),
        mapOf("id" to "TXN002", "userId" to "STU002", "amount" to 25000.0, "status" to "Verified", "method" to "Bank", "ref" to "BNK987ZYX"),
        mapOf("id" to "TXN003", "userId" to "STU003", "amount" to 10000.0, "status" to "Pending", "method" to "Cash", "ref" to "CSH456IOP")
    )) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(800)
        loading = false
    }

    Box(Modifier.fillMaxSize().padding(16.dp)) {
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Text("Finance Oversight", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (transactions.isEmpty()) {
                        item { Text("No recent transactions found.") }
                    }

                    items(transactions) { txn ->
                        val status = txn["status"] as? String ?: "Pending"
                        val isVerified = status == "Verified"
                        
                        DashboardCard(
                            title = "TXN: ${(txn["amount"] as? Number)?.toDouble() ?: 0.0}",
                            icon = Icons.Default.AttachMoney,
                            color = if (isVerified) Color(0xFF2E7D32) else Color(0xFFF57C00)
                        ) {
                            FinanceInfoRow("User ID", txn["userId"] as? String ?: "Unknown")
                            FinanceInfoRow("Method", txn["method"] as? String ?: "-")
                            FinanceInfoRow("Ref Code", txn["ref"] as? String ?: "-")
                            
                            // Action
                            if (!isVerified) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            delay(500)
                                            transactions = transactions.map { 
                                                if (it["id"] == txn["id"]) it + ("status" to "Verified") else it 
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Verify Payment")
                                }
                            } else {
                                Text("Status: Verified", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top=8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FinanceInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
