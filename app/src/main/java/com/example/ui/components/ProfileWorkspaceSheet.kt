package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.audio.PlaybackState
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutGoogle
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.NaadUserPreferences
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.UserRole
import com.example.ui.CloudSyncState
import com.example.ui.localization.NaadStrings
import com.example.ui.localization.localizedName
import com.example.ui.theme.NaadTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileWorkspaceSheet(
    prefs: NaadUserPreferences,
    strings: NaadStrings,
    recordings: List<AudioRecordingEntity>,
    playbackState: PlaybackState,
    cloudSyncState: CloudSyncState,
    onDismiss: () -> Unit,
    onSwitchWorkspace: (UserRole) -> Unit,
    onSelectTheme: (NaadThemePalette) -> Unit,
    onSelectLanguage: (NaadLanguage) -> Unit,
    onPlayRecording: (AudioRecordingEntity) -> Unit,
    onStopAudio: () -> Unit,
    onDeleteRecording: (AudioRecordingEntity) -> Unit,
    onBackUpNow: () -> Unit,
    onRestoreNow: () -> Unit
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var recordingFilter by remember { mutableStateOf("ALL") }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.sheetBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = firebaseUser?.displayName ?: "Naad Gurukul Account",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.ink
                        )
                        Text(
                            text = firebaseUser?.email ?: "Offline-first · Multi-role workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }

            // 1. Multi-Role Workspace Switcher (AC-1)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.switchWorkspaceTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.ink
                )
                UserRole.entries.forEach { role ->
                    val selected = role == prefs.activeRole
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSwitchWorkspace(role)
                                onDismiss()
                            }
                            .testTag("switch_role_${role.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.card,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = role.localizedName(prefs.language),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = ext.ink
                                )
                                Text(
                                    text = when (role) {
                                        UserRole.STUDENT -> "5 Pillars · Riyaaz · Homework · Quizzes"
                                        UserRole.TEACHER -> "Students · Riyaaz Plans · Reviews · Marks"
                                        UserRole.PARENT -> "Read-Only Child Progress · Practice Quizzes"
                                        UserRole.ADMIN -> "7 ABGMV Levels · 5-Pillar Editor · Review"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Active workspace",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.hairline)

            // 2. Language Toggle (English / Marathi only — single script)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.languageSettingsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.ink
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NaadLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = lang == prefs.language,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.nativeLabel) },
                            modifier = Modifier.testTag("lang_chip_${lang.code.lowercase()}")
                        )
                    }
                }
            }

            HorizontalDivider(color = ext.hairline)

            // 3. Visual Theme Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.themeSettingsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.ink
                    )
                }
                NaadThemePalette.entries.forEach { palette ->
                    val label = when (prefs.language) {
                        NaadLanguage.EN -> palette.labelEn
                        NaadLanguage.MR -> palette.labelMr
                    }
                    val selected = palette == prefs.themePalette
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTheme(palette) }
                            .testTag("theme_${palette.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) ext.tint else ext.card,
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.hairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = ext.ink)
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected theme",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.hairline)

            // 4. My Recordings Library
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LibraryMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${strings.myRecordingsTitle} (${recordings.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.ink
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "RIYAAZ", "HOMEWORK", "LESSON").forEach { cat ->
                        FilterChip(
                            selected = recordingFilter == cat,
                            onClick = { recordingFilter = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                val filteredRecs = if (recordingFilter == "ALL") recordings else recordings.filter { it.category == recordingFilter }
                if (filteredRecs.isEmpty()) {
                    Text(
                        text = "No saved recordings yet. Use Record Mic in Riyaaz or Homework to capture your vocal practice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                } else {
                    filteredRecs.take(6).forEach { rec ->
                        val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "rec_${rec.id}"
                        ManuscriptCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { if (isPlaying) onStopAudio() else onPlayRecording(rec) }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "Stop recording" else "Play recording",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${rec.category} · ${rec.raagTag}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryInk
                                    )
                                }
                                IconButton(onClick = { onDeleteRecording(rec) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete recording",
                                        tint = ext.secondaryInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.hairline)

            // 5. Optional Google Sign-In Cloud Backup
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.cloudBackupTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.ink
                        )
                    }

                    if (firebaseUser == null) {
                        Text(
                            text = "Naad works completely offline. Optionally sign in with Google to back up your Riyaaz logs, quizzes, homework, and preferences.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                        Button(
                            onClick = {
                                isSigningIn = true
                                authError = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        firebaseUser = Firebase.auth.currentUser
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        authError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            },
                            enabled = !isSigningIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(strings.signInWithGoogle)
                            }
                        }
                    } else {
                        Text(
                            text = "Signed in as ${firebaseUser?.email ?: firebaseUser?.displayName ?: "Google Account"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.ink
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onBackUpNow,
                                enabled = cloudSyncState !is CloudSyncState.Working,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cloud_backup_now_button")
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.backUpNow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onRestoreNow,
                                enabled = cloudSyncState !is CloudSyncState.Working,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cloud_restore_button")
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.restoreBackup, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                signOutGoogle(credentialManager, scope) {
                                    firebaseUser = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.signOutLabel)
                        }
                    }

                    authError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (cloudSyncState) {
                        is CloudSyncState.Working -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Syncing with Firestore...", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                            }
                        }
                        is CloudSyncState.Message -> {
                            Text(
                                text = cloudSyncState.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (cloudSyncState.isError) MaterialTheme.colorScheme.primary else ext.sageLogged
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}
