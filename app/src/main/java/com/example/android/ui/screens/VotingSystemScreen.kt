package com.example.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.android.data.model.Election
import com.example.android.data.model.Candidate
import com.example.android.data.model.VoteRequest
import com.example.android.data.repository.VotingRepository
import com.example.android.ui.components.AppScaffold
import com.example.android.ui.components.DashboardCard
import kotlinx.coroutines.launch

@Composable
fun VotingSystemScreen() {
    val context = LocalContext.current
    val repository = remember { VotingRepository(context) }
    val scope = rememberCoroutineScope()
    
    var elections by remember { mutableStateOf<List<Election>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val result = repository.getElections()
            if (result.isSuccessful && result.body() != null) {
                 elections = result.body()!!.items
            } else {
                error = "Failed to load elections"
            }
        } catch (e: Exception) {
            error = e.message
        }
        isLoading = false
    }

    AppScaffold(title = "Voting System") {
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1D3762))
            }
        } else if (error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(error!!, color = Color.Red)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(elections) { election ->
                    ElectionCard(election = election, repository = repository)
                }
            }
        }
    }
}

@Composable
fun ElectionCard(election: Election, repository: VotingRepository) {
    var expanded by remember { mutableStateOf(false) }
    var selectedCandidate by remember { mutableStateOf<Int?>(null) }
    var isVoting by remember { mutableStateOf(false) }
    var hasVoted by remember { mutableStateOf(election.has_voted) }
    var showResults by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<Candidate>>(emptyList()) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(election.title, style = MaterialTheme.typography.titleMedium)
            Text("Opens: ${election.start_date.take(10)}", style = MaterialTheme.typography.bodySmall)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (showResults) {
                 // Results View
                 Column {
                     Text("Live Results", style = MaterialTheme.typography.labelLarge)
                     results.forEach { cand ->
                         Row(
                             modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                             horizontalArrangement = Arrangement.SpaceBetween
                         ) {
                             Text(cand.name)
                             Text("${cand.vote_count} votes")
                         }
                         LinearProgressIndicator(
                             progress = if (results.sumOf { it.vote_count } > 0) cand.vote_count.toFloat() / results.sumOf { it.vote_count } else 0f,
                             modifier = Modifier.fillMaxWidth()
                         )
                     }
                     TextButton(onClick = { showResults = false }) { Text("Close Results") }
                 }
            } else {
                 // Voting View
                 if (expanded) {
                    if (hasVoted || !election.is_active) {
                        Text(if (hasVoted) "You have voted." else "Voting Closed", color = Color.Gray)
                        if (!showResults) {
                            Button(onClick = {
                                scope.launch {
                                    val res = repository.getElectionResults(election.id)
                                    if (res.isSuccessful) {
                                        results = res.body()!!.results
                                        showResults = true
                                    }
                                }
                            }) { Text("View Results") }
                        }
                    } else {
                        election.candidates.forEach { candidate ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedCandidate == candidate.id,
                                    onClick = { selectedCandidate = candidate.id }
                                )
                                Text(candidate.name)
                            }
                        }
                        
                        Button(
                            onClick = {
                                if (selectedCandidate != null) {
                                    isVoting = true
                                    scope.launch {
                                        try {
                                            val res = repository.castVote(election.id, VoteRequest(selectedCandidate!!))
                                            if (res.isSuccessful) {
                                                hasVoted = true
                                            }
                                        } catch(e: Exception) {
                                            // Handle error
                                        }
                                        isVoting = false
                                    }
                                }
                            },
                            enabled = selectedCandidate != null && !isVoting,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isVoting) "Casting Vote..." else "Vote")
                        }
                    }
                }
                
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Hide Details" else "Show Details")
                }
            }
        }
    }
}
