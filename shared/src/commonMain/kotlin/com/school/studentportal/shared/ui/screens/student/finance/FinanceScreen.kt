package com.school.studentportal.shared.ui.screens.student.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.data.model.MpesaPaymentRequest
import com.school.studentportal.shared.data.network.SharedApiService
import com.school.studentportal.shared.ui.components.AppScaffold
import kotlinx.coroutines.launch

@Composable
fun FinanceScreen(
    onNavigate: (String) -> Unit = {},
    apiService: SharedApiService? = null
) {
    var phoneNumber by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var paymentState by remember { mutableStateOf<PaymentState>(PaymentState.Idle) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    AppScaffold(
        title = "Finance",
        showTopBar = false,
        // Accessed via drawer usually, so no back arrow needed here
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "Fee Payment",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Phone Number Input
            Text(
                "M-Pesa Phone Number",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 12) {
                        phoneNumber = input
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                prefix = { Text("+") },
                placeholder = { Text("254712345678") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Phone, null) },
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Amount Input
            Text(
                "Amount (KES)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = amountInput,
                onValueChange = { if (it.all { char -> char.isDigit() }) amountInput = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                prefix = { Text("KES ") },
                placeholder = { Text("1000") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Pay Button
            Button(
                onClick = {
                    val amount = amountInput.toDoubleOrNull() ?: 0.0
                    val phone = phoneNumber.trim()

                    if (phone.length < 10) {
                        scope.launch { snackbarHostState.showSnackbar("Enter a valid phone number") }
                        return@Button
                    }
                    if (amount <= 0.0) {
                        scope.launch { snackbarHostState.showSnackbar("Enter a valid amount") }
                        return@Button
                    }

                    scope.launch {
                        isLoading = true
                        paymentState = PaymentState.Idle

                        val formattedPhone = if (phone.startsWith("0")) {
                            "254${phone.drop(1)}"
                        } else if (!phone.startsWith("254")) {
                            "254$phone"
                        } else {
                            phone
                        }

                        if (apiService != null) {
                            val result = apiService.initiateMpesaPayment(
                                MpesaPaymentRequest(
                                    phone_number = formattedPhone,
                                    amount = amount
                                )
                            )
                            result.onSuccess { response ->
                                paymentState = PaymentState.StkSent(response.message)
                            }.onFailure { e ->
                                paymentState = PaymentState.Error(e.message ?: "Payment request failed")
                            }
                        } else {
                            // Offline fallback
                            kotlinx.coroutines.delay(1000)
                            paymentState = PaymentState.StkSent("STK Push simulated. Check your phone.")
                        }
                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Sending Request...", color = Color.White)
                } else {
                    Icon(Icons.Default.Payment, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Pay with M-Pesa",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // STK Push Sent Dialog
        if (paymentState is PaymentState.StkSent) {
            AlertDialog(
                onDismissRequest = { paymentState = PaymentState.Idle },
                icon = {
                    Icon(
                        Icons.Default.CheckCircle,
                        null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(48.dp)
                    )
                },
                title = { Text("Request Sent") },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            (paymentState as PaymentState.StkSent).message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Please enter your M-Pesa PIN on your phone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            paymentState = PaymentState.Idle
                            phoneNumber = ""
                            amountInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) { Text("OK") }
                }
            )
        }

        // Error Dialog
        if (paymentState is PaymentState.Error) {
            AlertDialog(
                onDismissRequest = { paymentState = PaymentState.Idle },
                icon = {
                    Icon(
                        Icons.Default.Error,
                        null,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(48.dp)
                    )
                },
                title = { Text("Submission Failed") },
                text = {
                    Text(
                        (paymentState as PaymentState.Error).message,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(onClick = { paymentState = PaymentState.Idle }) { Text("Retry") }
                }
            )
        }
    }
}

private sealed class PaymentState {
    data object Idle : PaymentState()
    data class StkSent(val message: String) : PaymentState()
    data class Error(val message: String) : PaymentState()
}
