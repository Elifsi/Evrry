package com.elifsi.evrry.consumer.service

import android.content.Context
import android.media.AudioManager
import android.util.Base64
import android.util.Log
import com.elifsi.evrry.consumer.BuildConfig
import io.livekit.android.LiveKit
import io.livekit.android.events.RoomEvent
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * LiveKit Real-Time WebRTC Calling Service
 * Connects two phones for low-latency P2P audio & video calling.
 * Elifsi Technologies Private Limited
 */
object LiveKitCredentials {
    val WS_URL: String get() = BuildConfig.LIVEKIT_WS_URL
    val API_KEY: String get() = BuildConfig.LIVEKIT_API_KEY
    val API_SECRET: String get() = BuildConfig.LIVEKIT_API_SECRET

    fun generateRoomToken(
        roomName: String,
        participantIdentity: String,
        participantName: String = participantIdentity
    ): String {
        require(API_KEY.isNotBlank() && API_SECRET.isNotBlank()) {
            "LiveKit credentials are not configured in local.properties"
        }
        val now = System.currentTimeMillis() / 1000
        val exp = now + 7200 // 2 hours

        val header = """{"alg":"HS256","typ":"JWT"}"""
        val payload = """{"sub":"$participantIdentity","name":"$participantName","iss":"$API_KEY","nbf":${now - 5},"exp":$exp,"video":{"room":"$roomName","roomJoin":true,"canPublish":true,"canSubscribe":true}}"""

        val b64Header = base64Url(header.toByteArray(Charsets.UTF_8))
        val b64Payload = base64Url(payload.toByteArray(Charsets.UTF_8))
        val signingInput = "$b64Header.$b64Payload"

        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(API_SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val sig = mac.doFinal(signingInput.toByteArray(Charsets.UTF_8))
        val b64Sig = base64Url(sig)

        return "$signingInput.$b64Sig"
    }

    private fun base64Url(bytes: ByteArray): String {
        return Base64.encodeToString(
            bytes,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
    }
}

enum class LiveKitCallStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    FAILED
}

class LiveKitCallManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentRoom: Room? = null

    private val _status = MutableStateFlow(LiveKitCallStatus.DISCONNECTED)
    val status: StateFlow<LiveKitCallStatus> = _status.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(false)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private val _isVideoEnabled = MutableStateFlow(false)
    val isVideoEnabled: StateFlow<Boolean> = _isVideoEnabled.asStateFlow()

    private val _participantCount = MutableStateFlow(1)
    val participantCount: StateFlow<Int> = _participantCount.asStateFlow()

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    suspend fun joinCall(
        roomName: String,
        identity: String,
        isVideo: Boolean = false
    ): Boolean {
        try {
            _status.value = LiveKitCallStatus.CONNECTING
            _isVideoEnabled.value = isVideo

            require(LiveKitCredentials.WS_URL.isNotBlank()) {
                "LiveKit WS_URL is not configured in local.properties"
            }

            // 1. Create LiveKit Room
            val room = LiveKit.create(appContext = context.applicationContext)
            currentRoom = room

            // 2. Generate signed token
            val token = LiveKitCredentials.generateRoomToken(
                roomName = roomName,
                participantIdentity = identity,
                participantName = identity
            )

            // 3. Collect room events
            scope.launch {
                room.events.events.collect { event ->
                    when (event) {
                        is RoomEvent.Connected -> {
                            _status.value = LiveKitCallStatus.CONNECTED
                            updateParticipants()
                        }
                        is RoomEvent.Disconnected -> {
                            _status.value = LiveKitCallStatus.DISCONNECTED
                        }
                        is RoomEvent.Reconnecting -> {
                            _status.value = LiveKitCallStatus.RECONNECTING
                        }
                        is RoomEvent.Reconnected -> {
                            _status.value = LiveKitCallStatus.CONNECTED
                        }
                        is RoomEvent.ParticipantConnected -> {
                            updateParticipants()
                        }
                        is RoomEvent.ParticipantDisconnected -> {
                            updateParticipants()
                        }
                        else -> {}
                    }
                }
            }

            // 4. Connect to server
            room.connect(
                url = LiveKitCredentials.WS_URL,
                token = token
            )

            // 5. Enable hardware microphone
            room.localParticipant.setMicrophoneEnabled(true)
            _isMuted.value = false

            // 6. Enable camera if video call
            if (isVideo) {
                room.localParticipant.setCameraEnabled(true)
                setSpeakerphone(true)
            } else {
                setSpeakerphone(false)
            }

            _status.value = LiveKitCallStatus.CONNECTED
            return true
        } catch (e: Exception) {
            Log.e("LiveKitCallManager", "Error joining LiveKit call", e)
            _status.value = LiveKitCallStatus.FAILED
            return false
        }
    }

    private fun updateParticipants() {
        val room = currentRoom ?: return
        // 1 (local) + remote participants count
        _participantCount.value = 1 + room.remoteParticipants.size
    }

    fun setMute(muted: Boolean) {
        scope.launch {
            try {
                currentRoom?.localParticipant?.setMicrophoneEnabled(!muted)
                _isMuted.value = muted
            } catch (e: Exception) {
                Log.e("LiveKitCallManager", "Failed to set mute", e)
            }
        }
    }

    fun toggleMute() {
        setMute(!_isMuted.value)
    }

    fun setVideoEnabled(enabled: Boolean) {
        scope.launch {
            try {
                currentRoom?.localParticipant?.setCameraEnabled(enabled)
                _isVideoEnabled.value = enabled
            } catch (e: Exception) {
                Log.e("LiveKitCallManager", "Failed to toggle video", e)
            }
        }
    }

    fun toggleVideo() {
        setVideoEnabled(!_isVideoEnabled.value)
    }

    fun flipCamera() {
        scope.launch {
            try {
                val videoTrack = currentRoom?.localParticipant?.getTrackPublication(io.livekit.android.room.track.Track.Source.CAMERA)
                    ?.track as? io.livekit.android.room.track.LocalVideoTrack
                videoTrack?.switchCamera()
            } catch (e: Exception) {
                Log.e("LiveKitCallManager", "Failed to flip camera", e)
            }
        }
    }

    fun setSpeakerphone(on: Boolean) {
        try {
            audioManager?.isSpeakerphoneOn = on
            audioManager?.mode = if (on) AudioManager.MODE_IN_COMMUNICATION else AudioManager.MODE_NORMAL
            _isSpeakerOn.value = on
        } catch (e: Exception) {
            Log.e("LiveKitCallManager", "Failed to set speakerphone", e)
        }
    }

    fun toggleSpeaker() {
        setSpeakerphone(!_isSpeakerOn.value)
    }

    fun leaveCall() {
        try {
            scope.launch {
                currentRoom?.disconnect()
                currentRoom?.release()
                currentRoom = null
                _status.value = LiveKitCallStatus.DISCONNECTED
                _participantCount.value = 1
                try {
                    audioManager?.mode = AudioManager.MODE_NORMAL
                    audioManager?.isSpeakerphoneOn = false
                } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            Log.e("LiveKitCallManager", "Error leaving call", e)
        }
    }

    fun getRoom(): Room? = currentRoom
}
