package com.example.android.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.android.data.repository.ProfileRepository
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    val context: Context = LocalContext.current
    val repository = remember(context) { ProfileRepository(context) }
    val scope = rememberCoroutineScope()
    val profile by repository.observeProfile().collectAsState(initial = null)
    val isLoading = remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading.value = true
        errorMessage.value = null
        val result = repository.refreshProfile()
        errorMessage.value = result.exceptionOrNull()?.message
        isLoading.value = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(text = "Profile")

        if (isLoading.value && profile == null) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
        }

        errorMessage.value?.let { msg ->
            Text(text = msg, modifier = Modifier.padding(top = 8.dp))
        }

        profile?.let { p ->
            Text(text = "Admission No: ${p.admissionNo}", modifier = Modifier.padding(top = 16.dp))
            Text(text = "Full Name: ${p.fullName}")
            Text(text = "Email: ${p.email}")
        }

        Button(
            onClick = {
                scope.launch {
                    isLoading.value = true
                    errorMessage.value = null
                    val result = repository.refreshProfile()
                    errorMessage.value = result.exceptionOrNull()?.message
                    isLoading.value = false
                }
            },
            modifier = Modifier.padding(top = 16.dp),
            enabled = !isLoading.value
        ) {
            Text(if (isLoading.value) "Refreshing..." else "Refresh Profile")
        }

        Button(onClick = onLogout, modifier = Modifier.padding(top = 16.dp)) { 
            Text("Logout") 
        }
    }
}
