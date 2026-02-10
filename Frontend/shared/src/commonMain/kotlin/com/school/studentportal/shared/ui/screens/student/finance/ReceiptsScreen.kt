package com.school.studentportal.shared.ui.screens.student.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.ui.components.AppScaffold

@Composable
fun ReceiptsScreen(onBack: () -> Unit = {}) {
    val receipts = listOf(
        mapOf("method" to "M-Pesa", "date" to "2026-01-25 14:30", "ref" to "RKJ92L03P", "amount" to 5000.0),
        mapOf("method" to "Bank Card", "date" to "2026-01-15 09:15", "ref" to "BKK0021XA", "amount" to 15000.0),
        mapOf("method" to "PayPal", "date" to "2026-01-05 18:45", "ref" to "PP-992120", "amount" to 10000.0)
    )
    AppScaffold(
        title = "Receipt History",
        showTopBar = false,
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
    ) {
        if (receipts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No transactions found", color = Color.Gray)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(receipts) { receipt ->
                    ReceiptItem(receipt)
                }
            }
        }
    }
}

@Composable
fun ReceiptItem(receipt: Map<String, Any>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE3F2FD), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Receipt, contentDescription = null, tint = Color(0xFF1D3762))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(receipt["method"] as String, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(receipt["date"] as String, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("Ref: ${receipt["ref"]}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            
            Text(
                "KES ${String.format("%.0f", (receipt["amount"] as Number).toDouble())}",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }
    }
}
