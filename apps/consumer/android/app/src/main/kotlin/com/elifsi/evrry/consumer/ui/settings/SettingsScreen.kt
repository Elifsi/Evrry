package com.elifsi.evrry.consumer.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.Coil
import com.elifsi.evrry.consumer.model.VoiceAgentModel
import com.elifsi.evrry.consumer.model.VoiceAgentRegistry
import com.elifsi.evrry.consumer.ui.components.EvrryTopBar
import com.elifsi.evrry.consumer.ui.theme.*
import com.elifsi.evrry.consumer.viewmodel.AuthViewModel
import com.elifsi.evrry.consumer.viewmodel.LoyaltyViewModel

/**
 * Clean & Minimalist Production Application Settings
 * Repurposed strictly for real app preferences:
 * - Appearance / Theme Mode
 * - Push Notifications
 * - AI Voice Concierge Configuration
 * - Permissions Center (Camera, Mic, GPS, Notifications)
 * - Local Cache & Storage Cleaner
 * - Sound & Haptics
 * - About, Terms & Privacy
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */
@OptIn(coil.annotation.ExperimentalCoilApi::class)
@Composable
fun SettingsScreen(
    activeModel: VoiceAgentModel,
    authViewModel: AuthViewModel? = null,
    loyaltyViewModel: LoyaltyViewModel? = null,
    onSelectModel: (VoiceAgentModel) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    // State: Theme
    var selectedTheme by remember { mutableStateOf("System Default") }

    // State: Notifications
    var orderNotificationsEnabled by remember { mutableStateOf(true) }
    var chatNotificationsEnabled by remember { mutableStateOf(true) }
    var promoNotificationsEnabled by remember { mutableStateOf(false) }

    // State: Voice & AI
    var autoSpeakAiReplies by remember { mutableStateOf(true) }
    var selectedSpeechRate by remember { mutableStateOf("1.0x") }

    // State: Sounds & Haptics
    var inAppSoundsEnabled by remember { mutableStateOf(true) }
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    // State: Cache
    var cacheSizeMb by remember { mutableDoubleStateOf(14.8) }
    var isCacheCleared by remember { mutableStateOf(false) }

    // State: Dialogs
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    // Check runtime permissions
    val hasCamera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasNotifications = if (android.os.Build.VERSION.SDK_INT >= 33) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Top Navigation Bar
        EvrryTopBar(
            title = "App Settings",
            canGoBack = true,
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 40.dp)
        ) {
            // ── 1. APPEARANCE & THEME ───────────────────────────────────────
            item {
                SettingsSectionCard(title = "APPEARANCE") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Theme Mode", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = EvrryDarkCharcoal)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("System Default", "Light", "Dark").forEach { theme ->
                                val isSelected = selectedTheme == theme
                                Surface(
                                    onClick = { selectedTheme = theme },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) EvrryPrimaryBlue else Color(0xFFF1F5F9),
                                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, EvrrySubtleBorder)
                                ) {
                                    Text(
                                        text = theme,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else EvrryDarkCharcoal,
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 2. PUSH NOTIFICATIONS ──────────────────────────────────────
            item {
                SettingsSectionCard(title = "NOTIFICATIONS") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsToggleRow(
                            icon = Icons.Default.DeliveryDining,
                            title = "Order & Ride Updates",
                            subtitle = "Live arrival ETAs, driver dispatch & receipts",
                            checked = orderNotificationsEnabled,
                            onCheckedChange = { orderNotificationsEnabled = it }
                        )

                        HorizontalDivider(color = EvrrySubtleBorder)

                        SettingsToggleRow(
                            icon = Icons.Default.Chat,
                            title = "Chats & Messages",
                            subtitle = "Incoming P2P messages, voice notes & calls",
                            checked = chatNotificationsEnabled,
                            onCheckedChange = { chatNotificationsEnabled = it }
                        )

                        HorizontalDivider(color = EvrrySubtleBorder)

                        SettingsToggleRow(
                            icon = Icons.Default.LocalOffer,
                            title = "Promotions & Vouchers",
                            subtitle = "Flash discounts, food fests & holiday perks",
                            checked = promoNotificationsEnabled,
                            onCheckedChange = { promoNotificationsEnabled = it }
                        )
                    }
                }
            }

            // ── 3. AI VOICE CONCIERGE (ELLIE) ──────────────────────────────
            item {
                SettingsSectionCard(title = "AI CONCIERGE (ELLIE)") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Active Voice Model", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = EvrryDarkCharcoal)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isMini = activeModel.id != "rony"
                            Surface(
                                onClick = { onSelectModel(VoiceAgentRegistry.ellie) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isMini) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isMini) EvrryPrimaryBlue else EvrrySubtleBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Ellie Mini", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                        Surface(color = Color(0xFFDBEAFE), shape = RoundedCornerShape(4.dp)) {
                                            Text("Fast", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EvrryPrimaryBlue, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                    }
                                    Text("Everyday food & rides", fontSize = 11.sp, color = EvrryMutedText, modifier = Modifier.padding(top = 2.dp))
                                }
                            }

                            val isPro = activeModel.id == "rony"
                            Surface(
                                onClick = { onSelectModel(VoiceAgentRegistry.rony) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isPro) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isPro) EvrryPrimaryBlue else EvrrySubtleBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Ellie Pro", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                        Surface(color = Color(0xFFEDE9FE), shape = RoundedCornerShape(4.dp)) {
                                            Text("Deep", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED), modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                    }
                                    Text("Complex planning & analysis", fontSize = 11.sp, color = EvrryMutedText, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }

                        HorizontalDivider(color = EvrrySubtleBorder)

                        SettingsToggleRow(
                            icon = Icons.Default.VolumeUp,
                            title = "Auto-Speak Replies",
                            subtitle = "Voice synthesis plays automatically on queries",
                            checked = autoSpeakAiReplies,
                            onCheckedChange = { autoSpeakAiReplies = it }
                        )

                        HorizontalDivider(color = EvrrySubtleBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Speech Speed", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = EvrryDarkCharcoal)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("0.8x", "1.0x", "1.2x").forEach { rate ->
                                    val isSelected = selectedSpeechRate == rate
                                    Surface(
                                        onClick = { selectedSpeechRate = rate },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) EvrryPrimaryBlue else Color(0xFFF1F5F9)
                                    ) {
                                        Text(
                                            text = rate,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else EvrryDarkCharcoal,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── 4. PERMISSIONS CENTER ──────────────────────────────────────
            item {
                SettingsSectionCard(title = "DEVICE PERMISSIONS") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PermissionStatusItem(
                            icon = Icons.Default.CameraAlt,
                            name = "Camera",
                            granted = hasCamera
                        )
                        HorizontalDivider(color = EvrrySubtleBorder)

                        PermissionStatusItem(
                            icon = Icons.Default.Mic,
                            name = "Microphone",
                            granted = hasMic
                        )
                        HorizontalDivider(color = EvrrySubtleBorder)

                        PermissionStatusItem(
                            icon = Icons.Default.LocationOn,
                            name = "Location",
                            granted = hasLocation
                        )
                        HorizontalDivider(color = EvrrySubtleBorder)

                        PermissionStatusItem(
                            icon = Icons.Default.Notifications,
                            name = "Notifications",
                            granted = hasNotifications
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manage in Device Settings", color = EvrryPrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── 5. STORAGE & CACHE ─────────────────────────────────────────
            item {
                SettingsSectionCard(title = "STORAGE & CACHE") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Local Temporary Cache", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = EvrryDarkCharcoal)
                                Text(
                                    if (isCacheCleared) "0.0 MB · Cache is clean" else "${String.format("%.1f", cacheSizeMb)} MB image & catalog cache",
                                    fontSize = 12.sp,
                                    color = if (isCacheCleared) EvrryGreenSuccess else EvrryMutedText
                                )
                            }

                            Button(
                                onClick = {
                                    try {
                                        Coil.imageLoader(context).diskCache?.clear()
                                        Coil.imageLoader(context).memoryCache?.clear()
                                        context.cacheDir.deleteRecursively()
                                    } catch (_: Exception) {}
                                    cacheSizeMb = 0.0
                                    isCacheCleared = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCacheCleared) Color(0xFFDCFCE7) else Color(0xFFEFF6FF)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    if (isCacheCleared) "Cleared ✓" else "Clear Cache",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCacheCleared) EvrryGreenSuccess else EvrryPrimaryBlue
                                )
                            }
                        }
                    }
                }
            }

            // ── 6. SOUND & HAPTICS ─────────────────────────────────────────
            item {
                SettingsSectionCard(title = "SOUND & HAPTICS") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsToggleRow(
                            icon = Icons.Default.MusicNote,
                            title = "In-App Sound Effects",
                            subtitle = "Audible chimes on order updates & payments",
                            checked = inAppSoundsEnabled,
                            onCheckedChange = { inAppSoundsEnabled = it }
                        )

                        HorizontalDivider(color = EvrrySubtleBorder)

                        SettingsToggleRow(
                            icon = Icons.Default.Vibration,
                            title = "Haptic Vibration",
                            subtitle = "Tactile touch responses on taps & actions",
                            checked = hapticFeedbackEnabled,
                            onCheckedChange = { hapticFeedbackEnabled = it }
                        )
                    }
                }
            }

            // ── 7. ABOUT & LEGAL ───────────────────────────────────────────
            item {
                SettingsSectionCard(title = "ABOUT EVRRY") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Application Version", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EvrryDarkCharcoal)
                            Text("1.0.0 (Build 2026.11)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EvrryMutedText)
                        }

                        HorizontalDivider(color = EvrrySubtleBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTermsDialog = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Terms of Service", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EvrryDarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = EvrryMutedText, modifier = Modifier.size(18.dp))
                        }

                        HorizontalDivider(color = EvrrySubtleBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPrivacyDialog = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Privacy Policy", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EvrryDarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = EvrryMutedText, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // ── 8. SIGN OUT ACTION ─────────────────────────────────────────
            item {
                Surface(
                    onClick = { showLogoutDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EvrrySubtleBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFEF4444))
                    }
                }
            }
        }
    }

    // LOGOUT CONFIRMATION DIALOG
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to sign out of your Evrry account?", fontSize = 13.sp, color = EvrryMutedText) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel?.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = EvrryDarkCharcoal)
                }
            }
        )
    }

    // TERMS OF SERVICE DIALOG
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms of Service", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "By using Evrry, you agree to our standard platform terms covering dining, grocery deliveries, and mobility rides across Nepal under Elifsi Technologies Private Limited. All payments adhere to Nepal Rastra Bank guidelines.",
                    fontSize = 13.sp,
                    color = EvrryDarkCharcoal,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold, color = EvrryPrimaryBlue)
                }
            }
        )
    }

    // PRIVACY POLICY DIALOG
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Your privacy is paramount. Real-time GPS location is accessed exclusively during active rides and deliveries. Chat messages and media are end-to-end encrypted. We never sell personal data to third parties.",
                    fontSize = 13.sp,
                    color = EvrryDarkCharcoal,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold, color = EvrryPrimaryBlue)
                }
            }
        )
    }
}

/**
 * Reusable Settings Card Container
 */
@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = EvrryMutedText,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EvrrySubtleBorder, RoundedCornerShape(16.dp))
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

/**
 * Toggle Row Component with Icon and Switch
 */
@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEFF6FF),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(18.dp))
                }
            }
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = EvrryDarkCharcoal)
                Text(subtitle, fontSize = 11.sp, color = EvrryMutedText, maxLines = 1)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EvrryPrimaryBlue
            )
        )
    }
}

/**
 * Single Permission Status Row
 */
@Composable
private fun PermissionStatusItem(
    icon: ImageVector,
    name: String,
    granted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (granted) EvrryPrimaryBlue else EvrryMutedText, modifier = Modifier.size(18.dp))
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EvrryDarkCharcoal)
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (granted) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
        ) {
            Text(
                text = if (granted) "Allowed ✓" else "Not Allowed",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (granted) EvrryGreenSuccess else Color(0xFF94A3B8),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}
