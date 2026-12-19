package com.elifsi.evrry.consumer.ui.chat

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elifsi.evrry.consumer.model.ActiveCallSession
import com.elifsi.evrry.consumer.model.CallState
import com.elifsi.evrry.consumer.ui.theme.EvrryDarkCharcoal
import com.elifsi.evrry.consumer.ui.theme.EvrryPrimaryBlue
import com.elifsi.evrry.consumer.viewmodel.CallViewModel

/**
 * Enhanced WhatsApp/FaceTime Grade Fullscreen Audio Voice Call Screen
 * Powered by LiveKit Cloud WebRTC Media Engine
 * Elifsi Technologies Private Limited
 */
@Composable
fun VoiceCallScreen(
    session: ActiveCallSession,
    callViewModel: CallViewModel,
    onCallEnded: () -> Unit
) {
    val context = LocalContext.current

    // Pulsing animation for avatar and connection waves
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale1"
    )
    val pulseScale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale2"
    )

    // Automatically navigate back when call transitions to ENDED
    LaunchedEffect(session.state) {
        if (session.state == CallState.ENDED) {
            onCallEnded()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0F1D), // Deep Midnight
                        Color(0xFF0F172A), // Dark Slate
                        Color(0xFF0B132B)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP HEADER: LIVEKIT BADGES & CALL STATUS
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LiveKit Cloud & E2EE Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Security pill
                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "End-to-End Encrypted",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // LiveKit WebRTC Indicator
                    Surface(
                        color = if (session.isLiveKitConnected) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF59E0B).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (session.isLiveKitConnected) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (session.isLiveKitConnected) Color(0xFF10B981) else Color(0xFFF59E0B))
                            )
                            Text(
                                text = if (session.isLiveKitConnected) "LiveKit HD" else "Connecting...",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (session.isLiveKitConnected) Color(0xFF34D399) else Color(0xFFFBBF24)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CALLEE NAME
                Text(
                    text = session.calleeName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // CALL STATUS / DURATION
                Text(
                    text = when (session.state) {
                        CallState.CONNECTING -> "Connecting to LiveKit room..."
                        CallState.RINGING -> "Ringing (${session.roomName})..."
                        CallState.CONNECTED -> callViewModel.formatDuration(session.durationSeconds)
                        CallState.ENDED -> "Call Ended"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (session.state == CallState.CONNECTED) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.65f)
                )

                // Participants in room
                if (session.state == CallState.CONNECTED) {
                    Text(
                        text = if (session.participantCount > 1) "In Call • ${session.participantCount} Participants" else "Waiting for counterpart...",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            // CENTER: PULSING CALL AVATAR & RIPPLES
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                // Secondary Outer Ripple
                if (session.state == CallState.CONNECTED || session.state == CallState.RINGING) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .scale(pulseScale2)
                            .clip(CircleShape)
                            .background(EvrryPrimaryBlue.copy(alpha = 0.08f))
                    )
                    // Primary Outer Pulse Ring
                    Box(
                        modifier = Modifier
                            .size(175.dp)
                            .scale(pulseScale1)
                            .clip(CircleShape)
                            .background(EvrryPrimaryBlue.copy(alpha = 0.18f))
                    )
                }

                // Inner Avatar Surface
                Surface(
                    modifier = Modifier.size(130.dp),
                    shape = CircleShape,
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(3.dp, Brush.linearGradient(listOf(Color(0xFF38BDF8), EvrryPrimaryBlue)))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = session.calleeName.take(2).uppercase(),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            // BOTTOM CONTROLS DOCK (Glassmorphic)
            Surface(
                color = Color(0xFF1E293B).copy(alpha = 0.85f),
                shape = RoundedCornerShape(32.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // MUTE TOGGLE
                    IconButton(
                        onClick = { callViewModel.toggleMute() },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (session.isMuted) Color(0xFFEF4444).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = if (session.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "Mute",
                            tint = if (session.isMuted) Color(0xFFF87171) else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // SPEAKERPHONE TOGGLE
                    IconButton(
                        onClick = { callViewModel.toggleSpeaker() },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (session.isSpeakerOn) Color(0xFF38BDF8).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = if (session.isSpeakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Speaker",
                            tint = if (session.isSpeakerOn) Color(0xFF38BDF8) else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // CELLULAR GSM SIM FALLBACK
                    IconButton(
                        onClick = { callViewModel.dialCellularFallback(context) },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = "Direct GSM SIM Dial",
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // END CALL BUTTON
                    IconButton(
                        onClick = { callViewModel.endCall() },
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}
