package com.example.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import kotlinx.coroutines.launch
import kotlinx.coroutines.GlobalScope

@Composable
fun LoginScreen(
    onLogin: (String, String, (String) -> Unit, () -> Unit) -> Unit,
    onSignUp: (String, String, String, String?, (String) -> Unit, () -> Unit) -> Unit
) {
    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var showTrackDialog by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var admissionNo by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background image
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.example.android.R.drawable.login_background),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(modifier = Modifier.fillMaxSize()) {}

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Surface(
                color = Color.Transparent, // Transparent background
                // shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 24.dp, bottomEnd = 24.dp) // Shape matters less if transparent, but keeping for layout consistency if needed
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Text("KCA University", ...) -> Removed as per request due to Logo containing name
                    Text(
                        text = "Advancing Knowledge, Driving Change",
                        color = Color(0xFF1D3762), // Dark Blue
                        fontSize = 22.sp, // Enlarged
                        fontWeight = FontWeight.SemiBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Surface(
                        color = Color.Transparent, // Transparent logo background
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.padding(top = 24.dp)
                    ) {
                        // Replace with real logo via painterResource when available
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.example.android.R.drawable.kca_logo),
                            contentDescription = "KCA University Logo",
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier
                                .size(180.dp)
                                .padding(16.dp)
                        )
                    }
                }
            }

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp,
                    topStart = 0.dp,
                    topEnd = 0.dp
                ),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(32.dp)) { // Increased padding for professional spaciousness
                    Text(
                        text = if (isSignUpMode) "Create Account" else "User Login",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B2447),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (isSignUpMode) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                errorMessage = ""
                            },
                            label = { Text("Full Name", color = Color.Black) },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1D3762),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color.Black,
                                unfocusedLabelColor = Color.Black,
                                cursorColor = Color.Black,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            enabled = !isLoading,
                        )
                        OutlinedTextField(
                            value = admissionNo,
                            onValueChange = {
                                admissionNo = it
                                errorMessage = ""
                            },
                            label = { Text("Admission Number (Optional)", color = Color.Black) },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1D3762),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color.Black,
                                unfocusedLabelColor = Color.Black,
                                cursorColor = Color.Black,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            enabled = !isLoading,
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = "" // Clear error when user types
                        },
                        label = { Text("Email", color = Color.Black) },
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1D3762),
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        enabled = !isLoading,
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = "" // Clear error when user types
                        },
                        label = { Text("Password", color = Color.Black) },
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1D3762),
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = Color.Gray
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        enabled = !isLoading,
                    )

                    // Error message
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFB00020),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Button(
                        onClick = {
                            if (isSignUpMode) {
                                if (email.isBlank() || password.isBlank() || fullName.isBlank()) {
                                    errorMessage = "Please fill all required fields"
                                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email)
                                        .matches()
                                ) {
                                    errorMessage = "Please enter a valid email address"
                                } else if (password.length < 6) {
                                    errorMessage = "Password must be at least 6 characters"
                                } else {
                                    isLoading = true
                                    errorMessage = ""
                                    onSignUp(
                                        email,
                                        password,
                                        fullName,
                                        admissionNo.takeIf { it.isNotBlank() },
                                        { error ->
                                            errorMessage = error
                                            isLoading = false
                                        },
                                        {
                                            isLoading = false
                                        })
                                }
                            } else {
                                if (email.isBlank() || password.isBlank()) {
                                    errorMessage = "Please enter both email and password"
                                } else {
                                    isLoading = true
                                    errorMessage = ""
                                    onLogin(email, password, { error ->
                                        errorMessage = error
                                        isLoading = false
                                    }, {
                                        isLoading = false
                                    })
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(if (isSignUpMode) "SIGN UP" else "SIGN IN")
                        }
                    }

                    TextButton(
                        onClick = {
                            isSignUpMode = !isSignUpMode
                            errorMessage = ""
                            email = ""
                            password = ""
                            fullName = ""
                            admissionNo = ""
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text(
                            if (isSignUpMode) "Already have an account? Sign In" else "Don't have an account? Sign Up",
                            color = Color(0xFF1D3762)
                        )
                    }

                    if (!isSignUpMode) {
                        TextButton(onClick = { /* Handle forgot password */ }) {
                            Text(
                                "Forgot Password?",
                                color = Color(0xFFB00020)
                            )
                        }

                        Box(modifier = Modifier.padding(top = 16.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onLogin(
                                            "APPLY",
                                            "",
                                            { },
                                            { })
                                    }, // Signals MainActivity to show Wizard
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("New Applicant? Apply Now")
                                }

                                OutlinedButton(
                                    onClick = { showTrackDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Track Application Status")
                                }
                            }
                        }
                    }


                }
            }
            if (showTrackDialog) {
                TrackApplicationDialog(onDismiss = { showTrackDialog = false })
            }
        }
    }

}

@Composable
fun TrackApplicationDialog(onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var result by remember {
        mutableStateOf<com.example.android.data.model.AdmissionApplication?>(
            null
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val repository = remember { com.example.android.data.repository.AdmissionRepository() }
    val scope = rememberCoroutineScope()

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Track Application") },
        text = {
            Column {
                if (result == null) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Enter National ID or App ID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error != null) Text(error!!, color = Color.Red)
                    if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                } else {
                    Text("Name: ${result!!.first_name} ${result!!.last_name}")
                    Text(
                        "Phase: ${result!!.current_phase}",
                        fontWeight = FontWeight.Bold,
                        color = Color.Blue
                    )
                    if (result!!.current_phase == "REJECTED" && !result!!.rejection_reason.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Rejection Reason:",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                        Text(result!!.rejection_reason!!, color = Color.Red)
                    }
                }
            }
        },
        confirmButton = {
            if (result == null) {
                Button(onClick = {
                    scope.launch {
                        isLoading = true
                        error = null
                        val res = repository.checkStatus(query)
                        if (res.isSuccess) {
                            result = res.getOrNull()
                        } else {
                            error = "Not Found"
                        }
                        isLoading = false
                    }
                }) { Text("Check") }
            } else {
                Button(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
