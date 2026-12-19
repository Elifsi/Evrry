package com.elifsi.evrry.consumer.ui.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.elifsi.evrry.consumer.ui.theme.*
import com.elifsi.evrry.consumer.viewmodel.AuthViewModel

/**
 * Dedicated Privacy & Security Management Screen
 * Minimalist, uncluttered layout:
 * - Signal-Grade Double Ratchet E2EE verification status
 * - Clean "Change Password" navigation row opening a focused modal
 * - WhatsApp-Grade Google Drive Chat & Media Backup
 * - Discovery, Read Receipts & Last-Seen visibility
 * - Consolidated 30-Day Account Deletion with confirmation
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecurityScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit
) {
    val userProfile by authViewModel.userProfile.collectAsState()
    val chatBackupState by authViewModel.chatBackupState.collectAsState()

    var allowPhoneDiscovery by remember { mutableStateOf(userProfile.allowPhoneDiscovery) }
    var readReceiptsEnabled by remember { mutableStateOf(userProfile.readReceiptsEnabled) }
    var lastSeenOption by remember { mutableStateOf(userProfile.lastSeenPrivacy) }

    // Dialog & Sheet States
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showFrequencyMenu by remember { mutableStateOf(false) }

    // Change Password Form State
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrentPassword by remember { mutableStateOf(false) }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var passwordMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Privacy & Security", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = EvrryDarkCharcoal)
                        Text("Password, encryption & backup", fontSize = 11.sp, color = EvrryMutedText)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = EvrryDarkCharcoal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF9FBFF))
            )
        },
        containerColor = Color(0xFFF9FBFF)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 40.dp)
        ) {
            // ── 1. E2EE STATUS BANNER ──────────────────────────────────────
            item {
                Surface(
                    color = Color(0xFFECFDF5),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = CircleShape, color = Color(0xFF10B981), modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("End-to-End Encrypted", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF065F46))
                            Text("Messages, snaps, voice notes & calls are encrypted on device.", fontSize = 11.sp, color = Color(0xFF047857), lineHeight = 15.sp)
                        }
                    }
                }
            }

            // ── 2. ACCOUNT SECURITY & CHANGE PASSWORD ─────────────────────
            item {
                Text("ACCOUNT SECURITY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EvrryMutedText, letterSpacing = 0.8.sp)
            }

            item {
                Surface(
                    onClick = {
                        passwordMessage = null
                        showChangePasswordDialog = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EvrrySubtleBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFEFF6FF),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                            Column {
                                Text("Change Password", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                Text("Update your login password", fontSize = 11.sp, color = EvrryMutedText)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = EvrryMutedText, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // ── 3. CHAT BACKUP (GOOGLE DRIVE) ──────────────────────────────
            item {
                Text("CHAT & MEDIA BACKUP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EvrryMutedText, letterSpacing = 0.8.sp)
            }

            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().border(1.dp, EvrrySubtleBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFEFF6FF), modifier = Modifier.size(36.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Column {
                                    Text("Google Drive Backup", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                    Text("Last backup: ${chatBackupState.lastBackupTimestamp}", fontSize = 11.sp, color = EvrryMutedText)
                                }
                            }

                            Button(
                                onClick = { authViewModel.startChatBackup() },
                                enabled = !chatBackupState.isBackingUp,
                                colors = ButtonDefaults.buttonColors(containerColor = EvrryPrimaryBlue),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                if (chatBackupState.isBackingUp) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Back Up", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        if (chatBackupState.isBackingUp) {
                            LinearProgressIndicator(
                                progress = { chatBackupState.backupProgressPercent / 100f },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color = EvrryPrimaryBlue,
                                trackColor = Color(0xFFE2E8F0)
                            )
                        }

                        HorizontalDivider(color = EvrrySubtleBorder)

                        // Backup Frequency
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Backup Schedule", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                Text(chatBackupState.autoBackupFrequency, fontSize = 11.sp, color = EvrryPrimaryBlue, fontWeight = FontWeight.Bold)
                            }

                            Box {
                                TextButton(onClick = { showFrequencyMenu = true }) {
                                    Text("Change", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EvrryPrimaryBlue)
                                }
                                DropdownMenu(
                                    expanded = showFrequencyMenu,
                                    onDismissRequest = { showFrequencyMenu = false }
                                ) {
                                    listOf("Daily", "Weekly", "Monthly", "Off").forEach { freq ->
                                        DropdownMenuItem(
                                            text = { Text(freq) },
                                            onClick = {
                                                authViewModel.updateBackupFrequency(freq)
                                                showFrequencyMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = EvrrySubtleBorder)

                        // Include Videos Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Include Videos", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                Text("${chatBackupState.videosSizeMb} MB videos", fontSize = 11.sp, color = EvrryMutedText)
                            }
                            Switch(
                                checked = chatBackupState.includeVideos,
                                onCheckedChange = { authViewModel.updateIncludeVideos(it) }
                            )
                        }
                    }
                }
            }

            // ── 4. DISCOVERY & VISIBILITY ──────────────────────────────────
            item {
                Text("DISCOVERY & PRIVACY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EvrryMutedText, letterSpacing = 0.8.sp)
            }

            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().border(1.dp, EvrrySubtleBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Find by Mobile Number", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                Text("Allow contacts with your number to discover you", fontSize = 11.sp, color = EvrryMutedText)
                            }
                            Switch(
                                checked = allowPhoneDiscovery,
                                onCheckedChange = {
                                    allowPhoneDiscovery = it
                                    authViewModel.updatePrivacySettings(it, readReceiptsEnabled, lastSeenOption)
                                }
                            )
                        }

                        HorizontalDivider(color = EvrrySubtleBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Read Receipts", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = EvrryDarkCharcoal)
                                Text("Show blue ticks when messages are read", fontSize = 11.sp, color = EvrryMutedText)
                            }
                            Switch(
                                checked = readReceiptsEnabled,
                                onCheckedChange = {
                                    readReceiptsEnabled = it
                                    authViewModel.updatePrivacySettings(allowPhoneDiscovery, it, lastSeenOption)
                                }
                            )
                        }
                    }
                }
            }

            // ── 5. WHO CAN SEE LAST SEEN ───────────────────────────────────
            item {
                Text("LAST SEEN VISIBILITY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EvrryMutedText, letterSpacing = 0.8.sp)
            }

            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().border(1.dp, EvrrySubtleBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Everyone", "My Connections", "Nobody").forEach { option ->
                            val isSelected = lastSeenOption == option
                            Surface(
                                onClick = {
                                    lastSeenOption = option
                                    authViewModel.updatePrivacySettings(allowPhoneDiscovery, readReceiptsEnabled, option)
                                },
                                color = if (isSelected) Color(0xFFEFF6FF) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) EvrryPrimaryBlue else EvrryDarkCharcoal
                                    )
                                    if (isSelected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── 6. DANGER ZONE: ACCOUNT DELETION (CONSOLIDATED) ────────────
            item {
                Text("DANGER ZONE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626), letterSpacing = 0.8.sp)
            }

            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFFECACA), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp))
                            Text("Schedule Account Deletion (30 Days)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFDC2626))
                        }
                        Text(
                            text = "30-day grace period: All profile data and orders will be purged permanently after 30 days unless you log back in.",
                            fontSize = 11.sp,
                            color = EvrryMutedText,
                            lineHeight = 15.sp
                        )
                        Button(
                            onClick = { showDeleteAccountConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text("Delete Account", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // ── MODAL DIALOG: CHANGE PASSWORD ──────────────────────────────────────
    if (showChangePasswordDialog) {
        Dialog(onDismissRequest = { showChangePasswordDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(20.dp))
                            Text("Change Password", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EvrryDarkCharcoal)
                        }
                        IconButton(onClick = { showChangePasswordDialog = false }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = EvrryMutedText, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Current Password
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = { Text("Current Password", fontSize = 12.sp) },
                        singleLine = true,
                        visualTransformation = if (showCurrentPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showCurrentPassword = !showCurrentPassword }) {
                                Icon(
                                    imageVector = if (showCurrentPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = EvrryMutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Forgot Password Shortcut
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text(
                            text = "Forgot password?",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EvrryPrimaryBlue,
                            modifier = Modifier.clickable {
                                showChangePasswordDialog = false
                                showForgotPasswordDialog = true
                            }
                        )
                    }

                    // New Password
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password (min 6 chars)", fontSize = 12.sp) },
                        singleLine = true,
                        visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                Icon(
                                    imageVector = if (showNewPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = EvrryMutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm New Password", fontSize = 12.sp) },
                        singleLine = true,
                        visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                Icon(
                                    imageVector = if (showConfirmPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = EvrryMutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    passwordMessage?.let { (success, msg) ->
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (success) Color(0xFF16A34A) else Color(0xFFDC2626)
                        )
                    }

                    Button(
                        onClick = {
                            authViewModel.changePassword(
                                current = currentPassword,
                                new = newPassword,
                                confirm = confirmPassword
                            ) { success, msg ->
                                passwordMessage = success to msg
                                if (success) {
                                    currentPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EvrryPrimaryBlue),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Update Password", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    // ── FORGOT PASSWORD DIALOG ─────────────────────────────────────────────
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("Reset Password", fontWeight = FontWeight.Bold) },
            text = {
                Text("We will send a password reset verification link and OTP to your registered phone or email address.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.requestPasswordReset { _ -> }
                        showForgotPasswordDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EvrryPrimaryBlue)
                ) {
                    Text("Send Reset Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ── CONFIRM ACCOUNT DELETION DIALOG ────────────────────────────────────
    if (showDeleteAccountConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirm = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFDC2626))
                    Text("Delete Account?", fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to schedule your account for deletion? Your account will be locked immediately and permanently deleted after 30 days unless you sign back in.",
                    fontSize = 13.sp,
                    color = EvrryDarkCharcoal,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountConfirm = false
                        authViewModel.deleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Confirm Deletion", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirm = false }) {
                    Text("Cancel", color = EvrryDarkCharcoal)
                }
            }
        )
    }
}
