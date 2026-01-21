package com.example.android.ui.screens.finance

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.android.data.repository.FinanceRepository
import com.example.android.ui.components.AppScaffold
import com.example.android.ui.components.LoadingView
import kotlinx.coroutines.launch

@Composable
fun FeePaymentScreen(
    repository: FinanceRepository = remember { FinanceRepository() }
) {
    var userId by remember { mutableStateOf<String?>(null) }
    var balance by remember { mutableStateOf(0.0) }
    var amountInput by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var lastTransactionRef by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Fetch initial balance
    LaunchedEffect(Unit) {
        val me = repository.getUserProfile("me")
        userId = me?.id
    }

    LaunchedEffect(userId) {
        val currentUserId = userId
        if (currentUserId != null) {
            val data = repository.getFeeBalance(currentUserId)
            balance = (data["balance"] as? Number)?.toDouble() ?: 0.0
        }
    }

    val paymentMethods = listOf(
        PaymentMethod("M-Pesa", Icons.Default.PhoneAndroid, Color(0xFF4CAF50)),
        PaymentMethod("Airtel Money", Icons.Default.PhoneAndroid, Color(0xFFE91E63)),
        PaymentMethod("Bank Card", Icons.Default.CreditCard, Color(0xFF1976D2)),
        PaymentMethod("PayPal", Icons.Default.AccountBalance, Color(0xFF003087)),
        PaymentMethod("Crypto", Icons.Default.AccountBalance, Color(0xFFF7931A)) // Bitcoin Orange
    )

    AppScaffold(title = "Make Payment") {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Balance Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1D3762)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Outstanding Balance", color = Color.White.copy(alpha = 0.7f))
                        Text(
                            "KES ${String.format("%,.2f", balance)}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Text("Enter Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { if (it.all { char -> char.isDigit() }) amountInput = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp),
                    prefix = { Text("KES ") },
                    singleLine = true
                )

                Text("Select Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    items(paymentMethods) { method ->
                        PaymentMethodItem(
                            method = method,
                            isSelected = selectedMethod == method,
                            onClick = { selectedMethod = method }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        val amount = amountInput.toDoubleOrNull() ?: 0.0
                        if (amount <= 0) {
                             scope.launch { snackbarHostState.showSnackbar("Enter a valid amount") }
                             return@Button
                        }
                        if (selectedMethod == null) {
                            scope.launch { snackbarHostState.showSnackbar("Select a payment method") }
                            return@Button
                        }
                        
                        // Process Payment
                        scope.launch {
                            isLoading = true
                            val result = repository.processPayment(userId ?: "", amount, selectedMethod!!.name)
                            isLoading = false
                            if (result.isSuccess) {
                                lastTransactionRef = result.getOrNull() ?: "TXN${System.currentTimeMillis()}"
                                showSuccessDialog = true
                                balance -= amount // Optimistic update
                                amountInput = ""
                            } else {
                                snackbarHostState.showSnackbar("Payment Failed: ${result.exceptionOrNull()?.message}")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D3762))
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Processing...")
                    } else {
                        Text("Pay KES ${if(amountInput.isEmpty()) "0.00" else String.format("%,.2f", amountInput.toDoubleOrNull() ?: 0.0)}")
                    }
                }
            }
            
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))

            if (showSuccessDialog) {
                PaymentSuccessDialog(
                    amount = lastTransactionRef.split(" ")[2], // Hacky parse for demo
                    ref = lastTransactionRef.split("Ref: ")[1],
                    onDismiss = { showSuccessDialog = false }
                )
            }
        }
    }
}

data class PaymentMethod(val name: String, val icon: ImageVector, val color: Color)

@Composable
fun PaymentMethodItem(method: PaymentMethod, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) Color(0xFF1D3762) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(method.icon, contentDescription = null, tint = method.color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(method.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
fun PaymentSuccessDialog(amount: String, ref: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(72.dp).background(Color(0xFFE8F5E9), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Payment Successful!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1D3762))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your payment has been processed.", color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Ref Code:", color = Color.Gray)
                    Text(ref, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Time:", color = Color.Gray)
                    Text("Just Now", fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D3762)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }
            }
        }
    }
}
