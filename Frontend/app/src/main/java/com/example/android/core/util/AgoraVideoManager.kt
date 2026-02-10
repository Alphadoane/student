package com.example.android.com.example.android.core.util

import android.content.Context
import android.view.SurfaceView
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.video.VideoCanvas
import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Manages Agora RTC Engine for real-time video.
 * Acts as a wrapper to isolate the heavy SDK logic.
 */
object AgoraVideoManager {
    
    // REPLACE WITH YOUR REAL AGORA APP ID
    private const val APP_ID = "993dc359746745f797dbf56740ff3b0f" 
    
    private var rtcEngine: RtcEngine? = null
    
    // Flow to notify UI of remote user events
    private val _remoteUserJoined = MutableStateFlow<Int?>(null)
    val remoteUserJoined = _remoteUserJoined.asStateFlow()

    private val eventHandler = object : IRtcEngineEventHandler() {
        override fun onUserJoined(uid: Int, elapsed: Int) {
            super.onUserJoined(uid, elapsed)
            // Notify UI
            _remoteUserJoined.value = uid
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            super.onUserOffline(uid, reason)
            // Notify UI to remove view
        }
    }

    fun initialize(context: Context): Boolean {
        if (APP_ID == "YOUR_AGORA_APP_ID" || APP_ID.isEmpty()) return false
        
        try {
            val config = io.agora.rtc2.RtcEngineConfig()
            config.mContext = context.applicationContext
            config.mAppId = APP_ID
            config.mEventHandler = eventHandler
            rtcEngine = RtcEngine.create(config)
            rtcEngine?.enableVideo()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    fun joinChannel(channelName: String, uid: Int) {
        // Fetch Token Logic
        // In a real app, use Retrofit. Here, we use a simple background thread network call for the demo.
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                var token: String? = null
                
                // Only fetch if we (presumably) have a Certificate. 
                // Checks if we should mock it or really fetch it.
                // Assuming localhost for emulator loopback
                val urlString = "http://10.0.2.2:3000/rtc-token?channelName=$channelName&role=publisher&uid=$uid"
                val url = java.net.URL(urlString)
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                
                if (connection.responseCode == 200) {
                     val stream = connection.inputStream
                     val response = stream.bufferedReader().use { it.readText() }
                     // Parse JSON safely using regex (avoid adding Gson/Moshi dep just for this one file)
                     // {"token":"...", ...}
                     val match = "\"token\":\"([^\"]+)\"".toRegex().find(response)
                     token = match?.groupValues?.get(1)
                }
                
                // Join with fetched token (or null if failed/app-id-only)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    rtcEngine?.joinChannel(token, channelName, "Optional Info", uid)
                }
            } catch (e: Exception) {
                // Fallback: Try joining without token (App ID Only mode)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                     rtcEngine?.joinChannel(null, channelName, "Fallback", uid)
                }
            }
        }
    }

    fun leaveChannel() {
        rtcEngine?.leaveChannel()
    }

    fun setupLocalVideo(view: SurfaceView) {
        val canvas = VideoCanvas(view, VideoCanvas.RENDER_MODE_HIDDEN, 0)
        rtcEngine?.setupLocalVideo(canvas)
        rtcEngine?.startPreview()
    }

    fun setupRemoteVideo(view: SurfaceView, uid: Int) {
        val canvas = VideoCanvas(view, VideoCanvas.RENDER_MODE_HIDDEN, uid)
        rtcEngine?.setupRemoteVideo(canvas)
    }
    
    fun createVideoView(context: Context): SurfaceView {
        val view = SurfaceView(context)
        view.setZOrderMediaOverlay(true)
        return view
    }
    
    fun destroy() {
        RtcEngine.destroy()
        rtcEngine = null
    }
}
