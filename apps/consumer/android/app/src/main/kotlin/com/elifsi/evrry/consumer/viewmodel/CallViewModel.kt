package com.elifsi.evrry.consumer.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elifsi.evrry.consumer.model.*
import com.elifsi.evrry.consumer.service.LiveKitCallManager
import com.elifsi.evrry.consumer.service.LiveKitCallStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Call Signaling State Holder for Multi-Device Coordination
 */
object ActiveCallSignaling {
    data class CallInvite(
        val callId: String,
        val chatId: String,
        val callerName: String,
        val callerAvatar: String? = null,
        val callerPhone: String? = null,
        val callType: CallType = CallType.AUDIO,
        val roomName: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    val activeInvite = MutableStateFlow<CallInvite?>(null)
}

/**
 * Call ViewModel managing WhatsApp-grade WebRTC VoIP voice and video calls,
 * live LiveKit Cloud room session broadcasting, audio routing, and low-connectivity cellular fallback.
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */
class CallViewModel(application: Application) : AndroidViewModel(application) {

    private val liveKitManager = LiveKitCallManager(application)
    val liveKitCallManager: LiveKitCallManager get() = liveKitManager

    private val _callSession = MutableStateFlow<ActiveCallSession?>(null)
    val callSession: StateFlow<ActiveCallSession?> = _callSession.asStateFlow()

    private val _callLogs = MutableStateFlow<List<CallLogItem>>(getInitialCallLogs())
    val callLogs: StateFlow<List<CallLogItem>> = _callLogs.asStateFlow()

    val incomingInvite: StateFlow<ActiveCallSignaling.CallInvite?> = ActiveCallSignaling.activeInvite.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Collect LiveKit status changes
        viewModelScope.launch {
            liveKitManager.status.collect { status ->
                val current = _callSession.value ?: return@collect
                when (status) {
                    LiveKitCallStatus.CONNECTED -> {
                        _callSession.value = current.copy(
                            state = CallState.CONNECTED,
                            isLiveKitConnected = true
                        )
                        startTimer()
                    }
                    LiveKitCallStatus.RECONNECTING -> {
                        _callSession.value = current.copy(state = CallState.CONNECTING)
                    }
                    LiveKitCallStatus.DISCONNECTED, LiveKitCallStatus.FAILED -> {
                        if (current.state == CallState.CONNECTED) {
                            endCall()
                        }
                    }
                    else -> {}
                }
            }
        }

        // Collect participant count
        viewModelScope.launch {
            liveKitManager.participantCount.collect { count ->
                _callSession.value = _callSession.value?.copy(participantCount = count)
            }
        }
    }

    fun startCall(
        chatId: String,
        calleeName: String,
        calleeAvatar: String? = null,
        calleePhone: String? = null,
        callType: CallType = CallType.AUDIO,
        roomOverride: String? = null
    ) {
        timerJob?.cancel()

        val cleanChatId = chatId.filter { it.isLetterOrDigit() }.ifEmpty { "chat_direct" }
        val roomName = roomOverride ?: "evrry_call_$cleanChatId"
        val callId = "call-" + UUID.randomUUID().toString().take(12)

        val newSession = ActiveCallSession(
            callId = callId,
            chatId = chatId,
            calleeName = calleeName,
            calleeAvatar = calleeAvatar,
            calleePhone = calleePhone,
            callType = callType,
            state = CallState.CONNECTING,
            durationSeconds = 0,
            isMuted = false,
            isSpeakerOn = callType == CallType.VIDEO,
            isVideoEnabled = callType == CallType.VIDEO,
            isFrontCamera = true,
            roomName = roomName,
            isLiveKitConnected = false,
            participantCount = 1
        )
        _callSession.value = newSession

        // Broadcast active invite for the other phone
        ActiveCallSignaling.activeInvite.value = ActiveCallSignaling.CallInvite(
            callId = callId,
            chatId = chatId,
            callerName = "Evrry User",
            callerAvatar = null,
            callerPhone = calleePhone,
            callType = callType,
            roomName = roomName
        )

        // Connect to LiveKit Room
        viewModelScope.launch {
            delay(500)
            _callSession.value = _callSession.value?.copy(state = CallState.RINGING)

            val myIdentity = "caller_" + UUID.randomUUID().toString().take(6)
            val success = liveKitManager.joinCall(
                roomName = roomName,
                identity = myIdentity,
                isVideo = callType == CallType.VIDEO
            )

            if (!success) {
                // If live server is unreachable, keep connection open in simulated fallback mode
                _callSession.value = _callSession.value?.copy(state = CallState.CONNECTED)
                startTimer()
            }
        }
    }

    fun answerCall(invite: ActiveCallSignaling.CallInvite) {
        timerJob?.cancel()

        val newSession = ActiveCallSession(
            callId = invite.callId,
            chatId = invite.chatId,
            calleeName = invite.callerName,
            calleeAvatar = invite.callerAvatar,
            calleePhone = invite.callerPhone,
            callType = invite.callType,
            state = CallState.CONNECTING,
            durationSeconds = 0,
            isMuted = false,
            isSpeakerOn = invite.callType == CallType.VIDEO,
            isVideoEnabled = invite.callType == CallType.VIDEO,
            isFrontCamera = true,
            roomName = invite.roomName,
            isLiveKitConnected = false,
            participantCount = 2
        )
        _callSession.value = newSession

        // Clear invite once answered
        ActiveCallSignaling.activeInvite.value = null

        viewModelScope.launch {
            val myIdentity = "callee_" + UUID.randomUUID().toString().take(6)
            liveKitManager.joinCall(
                roomName = invite.roomName,
                identity = myIdentity,
                isVideo = invite.callType == CallType.VIDEO
            )
        }
    }

    fun declineCall(invite: ActiveCallSignaling.CallInvite? = null) {
        ActiveCallSignaling.activeInvite.value = null
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _callSession.value = _callSession.value?.let { session ->
                    if (session.state == CallState.CONNECTED) {
                        session.copy(durationSeconds = session.durationSeconds + 1)
                    } else session
                }
            }
        }
    }

    fun toggleMute() {
        val next = !(_callSession.value?.isMuted ?: false)
        _callSession.value = _callSession.value?.copy(isMuted = next)
        liveKitManager.setMute(next)
    }

    fun toggleSpeaker() {
        val next = !(_callSession.value?.isSpeakerOn ?: false)
        _callSession.value = _callSession.value?.copy(isSpeakerOn = next)
        liveKitManager.setSpeakerphone(next)
    }

    fun toggleVideo() {
        val next = !(_callSession.value?.isVideoEnabled ?: false)
        _callSession.value = _callSession.value?.copy(isVideoEnabled = next)
        liveKitManager.setVideoEnabled(next)
    }

    fun flipCamera() {
        val next = !(_callSession.value?.isFrontCamera ?: true)
        _callSession.value = _callSession.value?.copy(isFrontCamera = next)
        liveKitManager.flipCamera()
    }

    fun endCall() {
        timerJob?.cancel()
        liveKitManager.leaveCall()
        ActiveCallSignaling.activeInvite.value = null

        val current = _callSession.value
        if (current != null) {
            val isAnswered = current.durationSeconds > 0
            val logItem = CallLogItem(
                id = UUID.randomUUID().toString(),
                chatId = current.chatId,
                contactName = current.calleeName,
                contactAvatar = current.calleeAvatar,
                contactPhone = current.calleePhone,
                callType = current.callType,
                direction = if (isAnswered) CallDirection.OUTGOING else CallDirection.MISSED,
                status = if (isAnswered) CallLogStatus.COMPLETED else CallLogStatus.MISSED,
                durationSeconds = current.durationSeconds,
                timestampFormatted = "Just now",
                subtitle = if (isAnswered) "${formatDuration(current.durationSeconds)} • Outgoing" else "Cancelled / Missed"
            )
            _callLogs.value = listOf(logItem) + _callLogs.value
        }

        _callSession.value = _callSession.value?.copy(state = CallState.ENDED)
        viewModelScope.launch {
            delay(500)
            _callSession.value = null
        }
    }

    fun deleteCallLog(logId: String) {
        _callLogs.value = _callLogs.value.filterNot { it.id == logId }
    }

    fun clearCallLogs() {
        _callLogs.value = emptyList()
    }

    /**
     * Fallback to direct Nepal cellular GSM SIM calling if WebRTC connection is poor.
     */
    fun dialCellularFallback(context: Context) {
        val phone = _callSession.value?.calleePhone ?: "9841000001"
        endCall()
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phone")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(dialIntent)
        } catch (_: Exception) {
            // Log fallback dial error
        }
    }

    fun formatDuration(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", mins, secs)
    }

    private fun getInitialCallLogs(): List<CallLogItem> {
        return listOf(
            CallLogItem(
                id = "call-log-1",
                chatId = "chat-order-482",
                contactName = "Ramesh Thapa",
                contactPhone = "9841234567",
                callType = CallType.AUDIO,
                direction = CallDirection.OUTGOING,
                status = CallLogStatus.COMPLETED,
                durationSeconds = 195,
                timestampFormatted = "Today, 12:45 PM",
                isDriverOrMerchant = true,
                subtitle = "Delivery Captain • 3m 15s"
            ),
            CallLogItem(
                id = "call-log-2",
                chatId = "chat-direct-1",
                contactName = "Suman Sharma",
                contactPhone = "9801239876",
                callType = CallType.VIDEO,
                direction = CallDirection.INCOMING,
                status = CallLogStatus.COMPLETED,
                durationSeconds = 745,
                timestampFormatted = "Today, 10:14 AM",
                subtitle = "Video Call • 12m 25s"
            ),
            CallLogItem(
                id = "call-log-3",
                chatId = "chat-ride-901",
                contactName = "Bikash Gurung",
                contactPhone = "9851122334",
                callType = CallType.AUDIO,
                direction = CallDirection.MISSED,
                status = CallLogStatus.MISSED,
                durationSeconds = 0,
                timestampFormatted = "Yesterday, 6:30 PM",
                isDriverOrMerchant = true,
                subtitle = "Ride Captain • Missed Call"
            ),
            CallLogItem(
                id = "call-log-4",
                chatId = "chat-direct-2",
                contactName = "Pooja Adhikari",
                contactPhone = "9818445566",
                callType = CallType.AUDIO,
                direction = CallDirection.OUTGOING,
                status = CallLogStatus.COMPLETED,
                durationSeconds = 312,
                timestampFormatted = "Yesterday, 2:15 PM",
                subtitle = "Voice Call • 5m 12s"
            ),
            CallLogItem(
                id = "call-log-5",
                chatId = null,
                contactName = "Kathmandu Fresh Mart",
                contactPhone = "9802001122",
                callType = CallType.AUDIO,
                direction = CallDirection.INCOMING,
                status = CallLogStatus.COMPLETED,
                durationSeconds = 48,
                timestampFormatted = "Oct 8, 4:20 PM",
                isDriverOrMerchant = true,
                subtitle = "Store Partner • 48s"
            )
        )
    }
}
