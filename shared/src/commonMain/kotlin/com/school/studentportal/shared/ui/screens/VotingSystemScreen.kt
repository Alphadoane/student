package com.school.studentportal.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.studentportal.shared.ui.components.AppScaffold
import kotlinx.coroutines.launch

@Composable
fun VotingSystemScreen() {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Mock Data Models
    data class Candidate(val id: Int, val name: String, var votes: Int)
    data class Election(val id: Int, val title: String, val candidates: List<Candidate>, var hasVoted: Boolean = false)

    val mockElections = remember { mutableStateListOf(
        Election(1, "Student Union President 2026", listOf(
            Candidate(1, "John Smith", 120),
            Candidate(2, "Sarah Johnson", 145),
            Candidate(3, "Alice Brown", 95)
        )),
        Election(2, "Faculty Representative - Tech", listOf(
            Candidate(4, "Bob Miller", 45),
            Candidate(5, "Charlie Davis", 60)
        ))
    )}

    AppScaffold(
        title = "Voting System",
        showTopBar = false,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(mockElections) { election ->
                var expanded by remember { mutableStateOf(false) }
                var selectedCandidateId by remember { mutableStateOf<Int?>(null) }
                var isVoting by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(election.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        
                        if (expanded) {
                            Spacer(modifier = Modifier.height(16.dp))
                            if (election.hasVoted) {
                                Text("You have already cast your vote.", color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                // Results
                                election.candidates.forEach { cand ->
                                    val total = election.candidates.sumOf { it.votes }
                                    val progress = if(total > 0) cand.votes.toFloat() / total else 0f
                                    Column(Modifier.padding(vertical = 4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(cand.name)
                                            Text("${(progress * 100).toInt()}%")
                                        }
                                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp))
                                    }
                                }
                            } else {
                                election.candidates.forEach { candidate ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().clickable { selectedCandidateId = candidate.id }
                                    ) {
                                        RadioButton(selected = selectedCandidateId == candidate.id, onClick = { selectedCandidateId = candidate.id })
                                        Text(candidate.name)
                                    }
                                }
                                Button(
                                    onClick = {
                                        isVoting = true
                                        scope.launch {
                                            kotlinx.coroutines.delay(1000)
                                            election.hasVoted = true
                                            isVoting = false
                                            snackbarHostState.showSnackbar("Vote cast successfully!")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    enabled = !isVoting && selectedCandidateId != null
                                ) {
                                    if (isVoting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("Submit Vote")
                                    }
                                }
                            }
                        }
                        
                        TextButton(onClick = { expanded = !expanded }, modifier = Modifier.align(Alignment.End)) {
                            Text(if (expanded) "Hide Details" else "Show Details")
                        }
                    }
                }
            }
        }
    }
}
