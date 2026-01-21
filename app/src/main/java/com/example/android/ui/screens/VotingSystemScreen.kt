package com.example.android.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android.data.repository.VotingRepository
import com.example.android.ui.components.AppScaffold
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

data class UiCandidate(val id: String, val name: String, val votes: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VotingSystemScreen(
    repository: VotingRepository = remember { VotingRepository() }
) {
    var userId by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
         try {
             val me = repository.getUserProfile("me")
             userId = me?.id
         } catch(e: Exception) {}
    }
    val scope = rememberCoroutineScope()
    
    // Admin controls via local state for demo
    var electionTitle by remember { mutableStateOf("") }
    var candidateName by remember { mutableStateOf("") }
    
    var selectedElectionId by remember { mutableStateOf<String?>(null) }
    var userHasVoted by remember { mutableStateOf(false) }
    var snackbarHostState = remember { SnackbarHostState() }

    // Real-time Elections
    val electionsList by repository.getElections().collectAsState(initial = emptyList())

    // Real-time Candidates with direct Vote Counts
    val candidatesFlow = remember(selectedElectionId)  {
        selectedElectionId?.let { repository.getCandidates(it) } ?: flowOf(emptyList())
    }
    val candidatesData by candidatesFlow.collectAsState(initial = emptyList())
    
    val candidates = remember(candidatesData) {
        candidatesData.map {
            UiCandidate(
                id = it["id"] as? String ?: "",
                name = it["name"] as? String ?: "",
                votes = (it["vote_count"] as? Number)?.toInt() ?: 0
            )
        }
    }
    
    // Check if user voted when election/user changes
    LaunchedEffect(selectedElectionId, userId) {
        val currentUserId = userId
        if (selectedElectionId != null && currentUserId != null) {
            userHasVoted = repository.hasUserVoted(selectedElectionId!!, currentUserId)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Elections & Voting") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1D3762),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            if (selectedElectionId == null) {
                // ELECTION LIST VIEW
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Admin Create Election (Demo)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("New Election (Admin)", style = MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                                Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = electionTitle, 
                                        onValueChange = { electionTitle = it },
                                        placeholder = { Text("Title") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (electionTitle.isNotBlank()) {
                                                scope.launch {
                                                    repository.createElection(electionTitle)
                                                    electionTitle = ""
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Create", tint = Color(0xFF1D3762))
                                    }
                                }
                            }
                        }
                    }

                    items(electionsList) { election ->
                        val id = election["id"] as? String ?: ""
                        val title = election["title"] as? String ?: "Unknown"
                        val status = election["status"] as? String ?: "OPEN"
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedElectionId = id },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.HowToVote, contentDescription = null, tint = Color(0xFF1D3762), modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(status, color = if (status == "OPEN") Color(0xFF4CAF50) else Color.Red, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            } else {
                // ELECTION DETAIL VIEW
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = Color.White, shadowElevation = 4.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val election = electionsList.find { it["id"] == selectedElectionId }
                            Text(
                                election?.get("title") as? String ?: "Election",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { selectedElectionId = null }) {
                                Text("Back")
                            }
                        }
                    }

                    // Candidates List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            // User Voted Status
                             if (userHasVoted) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("You have voted in this election.", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        
                        // Add Candidate (Admin)
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = candidateName,
                                        onValueChange = { candidateName = it },
                                        placeholder = { Text("Add Candidate (Admin)") },
                                        modifier = Modifier.weight(1f).padding(end=8.dp)
                                    )
                                    Button(onClick = {
                                        if (candidateName.isNotBlank()) {
                                            scope.launch {
                                                repository.addCandidate(selectedElectionId!!, candidateName)
                                                candidateName = ""
                                            }
                                        }
                                    }) { Text("Add") }
                                }
                            }
                        }

                        val totalVotes = candidates.sumOf { it.votes }.coerceAtLeast(1)
                        // Sort candidates by votes
                        val sortedCandidates = candidates.sortedByDescending { it.votes }

                        items(sortedCandidates) { candidate ->
                            val progress by animateFloatAsState(targetValue = candidate.votes.toFloat() / totalVotes, label = "progress")
                            
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(Color(0xFFE0E0E0), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray)
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(candidate.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        
                                        if (!userHasVoted) {
                                            Button(
                                                onClick = {
                                                    val currentUserId = userId
                                                    if (currentUserId == null) {
                                                        scope.launch { snackbarHostState.showSnackbar("Please login to vote") }
                                                    } else {
                                                        scope.launch {
                                                            repository.castVote(selectedElectionId!!, candidate.id, currentUserId)
                                                                .onSuccess { 
                                                                    userHasVoted = true // Optimistic update
                                                                    snackbarHostState.showSnackbar("Vote cast successfully!")
                                                                }
                                                                .onFailure { e -> 
                                                                    snackbarHostState.showSnackbar("Error: ${e.message}") 
                                                                }
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D3762)),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text("Vote")
                                            }
                                        } else {
                                            Text("${candidate.votes} Votes", fontWeight = FontWeight.Bold, color = Color(0xFF1D3762))
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = Color(0xFF1D3762),
                                        trackColor = Color(0xFFE0E0E0),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
