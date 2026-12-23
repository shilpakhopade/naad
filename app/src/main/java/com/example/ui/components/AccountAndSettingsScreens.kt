package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.auth.signOutGoogle
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.NaadSeedData
import com.example.data.local.NaadUserPreferences
import com.example.data.local.StudentProfileEntity
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.SaTonic
import com.example.model.UserRole
import com.example.ui.AuthSessionState
import com.example.ui.CloudSyncState
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@Composable
fun NaadSettingsScreen(
    prefs: NaadUserPreferences,
    strings: NaadStrings,
    onSelectTheme: (NaadThemePalette) -> Unit,
    onSelectLanguage: (NaadLanguage) -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = prefs.language == NaadLanguage.MR
    var tonicDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.navSettings,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ext.onCanvas
            )
        }

        // 1. Language Card
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.languageSettingsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NaadLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = lang == prefs.language,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.nativeLabel) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_lang_${lang.code.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // 2. Default Sa Pitch Dropdown Card
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isMr) "मूळ सा स्वर (श्रुती)" else "Default Sa",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink
                            )
                            Text(
                                text = if (isMr) "तानपुरा आणि स्वरांसाठी मूळ सा निवडा" else "Used for Tanpura and swara previews",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        val activeTonicLabel = if (isMr) prefs.saTonic.labelMr else prefs.saTonic.label
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { tonicDropdownExpanded = true }
                                .testTag("settings_tonic_dropdown"),
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeTonicLabel,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = ext.ink
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = if (isMr) "मूळ सा निवडा" else "Select Default Sa",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = tonicDropdownExpanded,
                            onDismissRequest = { tonicDropdownExpanded = false },
                            modifier = Modifier
                                .background(ext.card)
                                .widthIn(min = 240.dp)
                        ) {
                            SaTonic.entries.forEach { tonic ->
                                val selected = tonic == prefs.saTonic
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isMr) tonic.labelMr else tonic.label,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                        )
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        onSelectTonic(tonic)
                                        tonicDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("settings_tonic_${tonic.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Appearance Theme Card
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.themeSettingsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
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
                                .testTag("settings_theme_${palette.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ext.tint else ext.card,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = ext.ink
                                )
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
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyRecordingsScreen(
    prefs: NaadUserPreferences,
    strings: NaadStrings,
    recordings: List<AudioRecordingEntity>,
    playbackState: PlaybackState,
    onPlayRecording: (AudioRecordingEntity) -> Unit,
    onStopAudio: () -> Unit,
    onDeleteRecording: (AudioRecordingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = prefs.language == NaadLanguage.MR
    var recordingFilter by remember { mutableStateOf("ALL") }
    val filteredRecs = remember(recordings, recordingFilter) {
        if (recordingFilter == "ALL") recordings else recordings.filter { it.category == recordingFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.myRecordingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ext.onCanvas
            )
        }

        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.myRecordingsTitle} (${recordings.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALL", "RIYAAZ", "HOMEWORK", "LESSON").forEach { cat ->
                            FilterChip(
                                selected = recordingFilter == cat,
                                onClick = { recordingFilter = cat },
                                label = { Text(cat) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("recordings_filter_${cat.lowercase()}")
                            )
                        }
                    }

                    if (filteredRecs.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isMr) {
                                    "अद्याप कोणतेही रेकॉर्डिंग नाही. रियाझ किंवा गृहपाठात तुमचे गायन रेकॉर्ड करा."
                                } else {
                                    "No saved recordings yet. Record your practice in Riyaaz or Homework."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        filteredRecs.forEach { rec ->
                            val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "rec_${rec.id}"
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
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
                                            fontWeight = FontWeight.Medium,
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
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NaadProfileScreen(
    prefs: NaadUserPreferences,
    strings: NaadStrings,
    authSession: AuthSessionState.Ready,
    student: StudentProfileEntity?,
    levels: List<AbgmvLevelEntity>,
    cloudSyncState: CloudSyncState,
    onUpdateDisplayName: (String) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onBackUpNow: () -> Unit,
    onRestoreNow: () -> Unit,
    onBeforeSignOut: suspend () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = prefs.language == NaadLanguage.MR
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    val savedDisplayName = authSession.profile.displayName.ifBlank {
        student?.name?.ifBlank { firebaseUser?.displayName ?: "Naad Learner" } ?: "Naad Learner"
    }
    var displayNameDraft by remember(savedDisplayName) { mutableStateOf(savedDisplayName) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val availableRoles = remember(authSession.isVerifiedAdmin) {
        if (authSession.isVerifiedAdmin) {
            listOf(UserRole.STUDENT, UserRole.TEACHER, UserRole.PARENT, UserRole.ADMIN)
        } else {
            listOf(UserRole.STUDENT, UserRole.TEACHER, UserRole.PARENT)
        }
    }
    val levelList = remember(levels) { levels.ifEmpty { NaadSeedData.levels } }
    val selectedLevelOrder = student?.approvedLevelOrder ?: authSession.profile.approvedLevelOrder
    val activeLevel = remember(levelList, selectedLevelOrder) {
        levelList.firstOrNull { it.levelOrder == selectedLevelOrder }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.navProfile,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ext.onCanvas
            )
        }

        // 1. Account Identity & Display Name Card
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = savedDisplayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = authSession.email.ifBlank {
                                    firebaseUser?.email ?: shortRoleLabel(prefs.activeRole, isMr)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            label = shortRoleLabel(prefs.activeRole, isMr),
                            containerColor = ext.tint,
                            contentColor = ext.ink
                        )
                        if (activeLevel != null) {
                            StatusBadge(
                                label = activeLevel.localizedName(prefs.language).substringBefore(" ("),
                                containerColor = ext.sageContainer,
                                contentColor = ext.sageLogged
                            )
                        }
                    }

                    OutlinedTextField(
                        value = displayNameDraft,
                        onValueChange = { displayNameDraft = it.take(80) },
                        label = { Text(if (isMr) "प्रदर्शित नाव" else "Display Name") },
                        supportingText = {
                            Text(
                                if (isMr) "शिक्षक, विद्यार्थी आणि इतरांना दिसणारे नाव"
                                else "Visible to teachers, students, and shared reviews"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_display_name_input")
                    )

                    val cleanDraft = displayNameDraft.trim()
                    Button(
                        onClick = { onUpdateDisplayName(cleanDraft) },
                        enabled = cleanDraft.isNotEmpty() && cleanDraft != savedDisplayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_save_display_name_button")
                    ) {
                        Text(if (isMr) "नाव जतन करा" else "Save Display Name")
                    }
                }
            }
        }

        // 2. Role Selector (Student, Teacher, Parent, Admin)
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isMr) "भूमिका" else "Role",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableRoles.forEach { role ->
                            val selected = role == prefs.activeRole
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectRole(role) },
                                label = { Text(shortRoleLabel(role, isMr)) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_role_${role.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // 3. ABGMV Level Selection Card
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isMr) "ABGMV स्तर" else "ABGMV Level",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        levelList.forEach { lvl ->
                            val selected = lvl.levelOrder == selectedLevelOrder
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLevel(lvl.levelOrder) },
                                label = { Text(lvl.localizedName(prefs.language).substringBefore(" (")) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_level_${lvl.levelOrder}")
                            )
                        }
                    }
                }
            }
        }

        // 4. Google Cloud Backup & Sign Out
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onBackUpNow,
                            enabled = cloudSyncState !is CloudSyncState.Working,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("profile_backup_now_button")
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
                                .heightIn(min = 48.dp)
                                .testTag("profile_restore_button")
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.restoreBackup, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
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

                    OutlinedButton(
                        onClick = {
                            signOutGoogle(
                                credentialManager = credentialManager,
                                scope = scope,
                                onBeforeSignOut = onBeforeSignOut
                            ) {
                                firebaseUser = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.signOutLabel)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

private fun shortRoleLabel(role: UserRole, isMr: Boolean): String = when (role) {
    UserRole.STUDENT -> if (isMr) "विद्यार्थी" else "Student"
    UserRole.TEACHER -> if (isMr) "शिक्षक" else "Teacher"
    UserRole.PARENT -> if (isMr) "पालक" else "Parent"
    UserRole.ADMIN -> if (isMr) "प्रशासक" else "Admin"
}
