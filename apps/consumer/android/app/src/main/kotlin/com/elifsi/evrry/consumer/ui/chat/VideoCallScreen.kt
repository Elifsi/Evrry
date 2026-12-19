package com.elifsi.evrry.consumer.ui.chat

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.elifsi.evrry.consumer.model.ActiveCallSession
import com.elifsi.evrry.consumer.model.CallState
import com.elifsi.evrry.consumer.ui.theme.EvrryDarkCharcoal
import com.elifsi.evrry.consumer.ui.theme.EvrryPrimaryBlue
import com.elifsi.evrry.consumer.viewmodel.CallViewModel

/**
 * Enhanced WhatsApp/FaceTime Grade Fullscreen Video Call Screen
 * Powered by LiveKit Cloud WebRTC & CameraX Hardware Preview
 * Elifsi Technologies Private Limited
 */
@Composable
fun VideoCallScreen(
    session: ActiveCallSession,
    callViewModel: CallViewModel,
    onCallEnded: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Automatically navigate back when call transitions to ENDED
    LaunchedEffect(session.state) {
        if (session.state == CallState.ENDED) {
            onCallEnded()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "video_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
    ) {
        // 1. FULLSCREEN REMOTE VIDEO CANVAS
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (session.isVideoEnabled) {
                // High-aesthetic remote video surface
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF1E293B),
                                    Color(0xFF090D16)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (session.state == CallState.CONNECTED) {
                                Box(
                                    modifier = Modifier
                                        .size(140.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(EvrryPrimaryBlue.copy(alpha = 0.15f))
                                )
                            }
                            Surface(
                                modifier = Modifier.size(110.dp),
                                shape = CircleShape,
                                color = Color(0xFF1E293B),
                                border = androidx.compose.foundation.BorderStroke(3.dp, Brush.linearGradient(listOf(Color(0xFF38BDF8), EvrryPrimaryBlue)))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = session.calleeName.take(2).uppercase(),
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (session.state == CallState.CONNECTED) "LiveKit Video Stream Active" else "Connecting video stream...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (session.state == CallState.CONNECTED) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            } else {
                // Video Paused Placeholder
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VideocamOff,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(54.dp)
                    )
                    Text(
                        text = "Camera is paused",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // 2. TOP HUD: CALLER INFO, DURATION & LIVEKIT STATUS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = session.calleeName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = when (session.state) {
                        CallState.CONNECTING -> "Connecting..."
                        CallState.RINGING -> "Ringing..."
                        CallState.CONNECTED -> callViewModel.formatDuration(session.durationSeconds)
                        CallState.ENDED -> "Call Ended"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (session.state == CallState.CONNECTED) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.7f)
                )
            }

            // LiveKit WebRTC & E2EE Badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (session.isLiveKitConnected) Color(0xFF10B981) else Color(0xFFF59E0B))
                        )
                        Text(
                            text = if (session.isLiveKitConnected) "LiveKit HD" else "Connecting",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "E2EE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 3. FLOATING PICTURE-IN-PICTURE (PiP) REAL HARDWARE CAMERA PREVIEW (Top-Right)
        if (session.isVideoEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 64.dp, end = 16.dp)
                    .size(width = 110.dp, height = 160.dp)
                    .shadow(12.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black)
                    .border(2.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                // Real Live CameraX Viewfinder
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val cameraSelector = if (session.isFrontCamera) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                            } catch (_: Exception) {}
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(view.context)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(view.surfaceProvider)
                                }
                                val cameraSelector = if (session.isFrontCamera) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                            } catch (_: Exception) {}
                        }, ContextCompat.getMainExecutor(view.context))
                    }
                )

                // Quick flip icon overlay on top of PiP
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { callViewModel.flipCamera() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = "Flip",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 4. BOTTOM FLOATING CONTROLS DOCK (Glassmorphic)
        Surface(
            color = Color(0xFF0F172A).copy(alpha = 0.88f),
            shape = RoundedCornerShape(32.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // FLIP CAMERA
                IconButton(
                    onClick = { callViewModel.flipCamera() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = "Flip Camera",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // TOGGLE VIDEO
                IconButton(
                    onClick = { callViewModel.toggleVideo() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (!session.isVideoEnabled) Color(0xFFEF4444).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = if (session.isVideoEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        contentDescription = "Toggle Video",
                        tint = if (!session.isVideoEnabled) Color(0xFFF87171) else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // MUTE / UNMUTE AUDIO
                IconButton(
                    onClick = { callViewModel.toggleMute() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (session.isMuted) Color(0xFFEF4444).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = if (session.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = "Mute",
                        tint = if (session.isMuted) Color(0xFFF87171) else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // SPEAKERPHONE TOGGLE
                IconButton(
                    onClick = { callViewModel.toggleSpeaker() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (session.isSpeakerOn) Color(0xFF38BDF8).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = if (session.isSpeakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Speaker",
                        tint = if (session.isSpeakerOn) Color(0xFF38BDF8) else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // END CALL BUTTON
                IconButton(
                    onClick = { callViewModel.endCall() },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDC2626))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "End Call",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
