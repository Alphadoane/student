package com.example.android.feature.virtualcampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

@Composable
fun MeetingScreen(
    meetingId: String,
    onLeave: () -> Unit,
    repository: com.example.android.feature.virtualcampus.VirtualCampusRepository = remember { com.example.android.feature.virtualcampus.VirtualCampusRepository() }
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val cameraPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { }
    val micPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
        if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }

    // User State
    var userId by remember { mutableStateOf<String>("guest") }
    
    LaunchedEffect(Unit) {
         val me = repository.getUserProfile("me")
         userId = me?.id ?: "guest"
    }
    val userName = "You" 
    val myAgoraUid = remember(userId) { userId.hashCode() }
    
    // Real-time Participants
    val participantsRaw by repository.observeParticipants(meetingId).collectAsState(initial = emptyList())
    val participants = remember(participantsRaw, userId) {
        val list = participantsRaw.map { 
            Participant(
                id = it["id"] as String,
                name = it["name"] as String,
                isVideoOn = it["video"] as Boolean,
                color = androidx.compose.ui.graphics.Color((it["color"] as Number).toLong()),
                isMe = it["isMe"] as? Boolean == true,
                agoraUid = (it["agoraUid"] as? Number)?.toInt() // Future proofing
            )
        }.toMutableList()
        
        // Ensure "Me" is in the list for the grid
        if (list.none { it.id == userId }) {
            list.add(Participant(userId, userName, true, Color.Gray, isMe = true, agoraUid = myAgoraUid))
        }
        list
    }
    
    // ...

    // Lifecycle: Join Meeting & Simulate Connection
    var connectionState by remember { mutableStateOf(ConnectionState.CONNECTING) }
    var showControls by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1500)
        connectionState = ConnectionState.WAITING_FOR_HOST
        delay(1000)
        connectionState = ConnectionState.CONNECTED
        delay(3000)
        showControls = false
        
        // JOIN THE REAL-TIME CHANNEL
        val isAgoraEnabled = com.example.android.core.util.AgoraVideoManager.initialize(context)
        
        if (isAgoraEnabled) {
            com.example.android.core.util.AgoraVideoManager.joinChannel(meetingId, myAgoraUid)
        }
        
        // ...
    }
    
    // ...
}

// ...

@Composable
fun ParticipantTile(p: Participant, isMyVideoOn: Boolean) {
    val showVideo = if (p.isMe) isMyVideoOn else p.isVideoOn
    // ...
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (showVideo) {
             if (p.isMe) {
                 // LOCAL VIDEO
                 AndroidView(
                     factory = { ctx ->
                         val view = com.example.android.core.util.AgoraVideoManager.createVideoView(ctx)
                         com.example.android.core.util.AgoraVideoManager.setupLocalVideo(view)
                         view
                     },
                     modifier = Modifier.fillMaxSize()
                 )
             } else if (p.agoraUid != null) {
                 // REMOTE VIDEO
                 AndroidView(
                     factory = { ctx ->
                         val view = com.example.android.core.util.AgoraVideoManager.createVideoView(ctx)
                         com.example.android.core.util.AgoraVideoManager.setupRemoteVideo(view, p.agoraUid)
                         view
                     },
                     modifier = Modifier.fillMaxSize()
                 )
             } else {
                 // Colored placeholder
                 Box(modifier = Modifier.fillMaxSize().background(p.color)) {
                     Icon(Icons.Default.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.fillMaxSize().padding(20.dp))
                 }
             }
        } 
        // ...
    }
}

// ...

data class Participant(
    val id: String, 
    val name: String, 
    val isVideoOn: Boolean, 
    val color: Color, 
    val isMe: Boolean = false,
    val agoraUid: Int? = null
)

// Enum for Connection State
enum class ConnectionState {
    CONNECTING, WAITING_FOR_HOST, CONNECTED, DISCONNECTED
}

