package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.Role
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
import com.example.auth.allowedRolesForEmail
import com.example.auth.signOutGoogle
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.NaadSeedData
import com.example.data.local.NaadUserPreferences
import com.example.data.local.StudentProfileEntity
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.NotationSystem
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
    onSelectNotation: (NotationSystem) -> Unit,
    modifier: Modifier = Modifier,
    showMusicPreferences: Boolean = true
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

        // 2. Default Sa Pitch Dropdown Card (hidden for Parents)
        if (showMusicPreferences) {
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
                                                contentDescription = if (isMr) "निवडले" else "Selected",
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

        // 3. Notation System Radio Button Card (directly after Default Sa)
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isMr) "स्वरलिपी पद्धत" else "Notation",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink
                            )
                            Text(
                                text = if (isMr) "सर्व संगीत व ताल माहितीसाठी लिपी निवडा" else "Applied to all swaras, bandishes, and taals",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NotationSystem.entries.forEach { system ->
                            val selected = system == prefs.notationSystem
                            val desc = when (system) {
                                NotationSystem.BHATKHANDE -> if (isMr) {
                                    "डीफॉल्ट · कोमल आडवी रेघ · सम ×, खाली ०"
                                } else {
                                    "Default · Underline komal · Sam ×, Khaali 0"
                                }
                                NotationSystem.PALUSKAR -> if (isMr) {
                                    "ABGMV · कोमल हलंत · सम १, खाली +"
                                } else {
                                    "ABGMV · Halant komal · Sam 1, Khaali +"
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ext.tint else ext.card,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .selectable(
                                        selected = selected,
                                        role = Role.RadioButton,
                                        onClick = { onSelectNotation(system) }
                                    )
                                    .testTag("settings_notation_${system.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = null,
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = MaterialTheme.colorScheme.primary,
                                            unselectedColor = ext.secondaryInk
                                        )
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = system.label(prefs.language),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = ext.ink
                                        )
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        // 4. Appearance Theme Card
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
                                        contentDescription = if (isMr) "निवडलेली थीम" else "Selected theme",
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

private enum class RecordingSection(val key: String) {
    COMPOSITION("composition"),
    PRACTICE_PLANS("practice_plans"),
    HOMEWORK("homework")
}

private fun RecordingSection.matches(recording: AudioRecordingEntity): Boolean = when (this) {
    RecordingSection.COMPOSITION ->
        recording.category.equals("COMPOSITION", ignoreCase = true) ||
            recording.compositionType.isNotBlank()
    RecordingSection.PRACTICE_PLANS ->
        recording.category.equals("RIYAAZ", ignoreCase = true) ||
            recording.category.equals("RIYAAZ_GUIDE", ignoreCase = true)
    RecordingSection.HOMEWORK ->
        recording.category.equals("HOMEWORK", ignoreCase = true)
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
    modifier: Modifier = Modifier,
    availableRaags: List<String> = emptyList(),
    onUploadAudio: ((title: String, raag: String, compositionType: String, visibility: String, uriString: String) -> Unit)? = null,
    onCreatePracticePlan: (() -> Unit)? = null,
    onCreateHomework: (() -> Unit)? = null,
    studentRecordingsOnly: Boolean = false
) {
    val ext = NaadTheme.colors
    val isMr = prefs.language == NaadLanguage.MR
    var pendingDelete by remember { mutableStateOf<AudioRecordingEntity?>(null) }
    var showUploadDialog by remember { mutableStateOf(false) }

    val compositionRecs = remember(recordings) {
        recordings.filter { RecordingSection.COMPOSITION.matches(it) }
    }
    val practicePlanRecs = remember(recordings) {
        recordings.filter { RecordingSection.PRACTICE_PLANS.matches(it) }
    }
    val homeworkRecs = remember(recordings) {
        recordings.filter { RecordingSection.HOMEWORK.matches(it) }
    }
    val groupedStudentRecordings = remember(recordings, isMr, studentRecordingsOnly) {
        if (studentRecordingsOnly) {
            groupRecordingsByDay(recordings.sortedByDescending { it.createdAtMs }, isMr)
        } else {
            emptyList()
        }
    }

    var expandedSections by remember {
        mutableStateOf(
            setOf(RecordingSection.COMPOSITION, RecordingSection.PRACTICE_PLANS, RecordingSection.HOMEWORK)
        )
    }

    if (showUploadDialog && onUploadAudio != null && !studentRecordingsOnly) {
        UploadAudioDialog(
            availableRaags = availableRaags,
            isMr = isMr,
            onDismiss = { showUploadDialog = false },
            onUpload = { title, raag, compType, visibility, uri ->
                onUploadAudio(title, raag, compType, visibility, uri)
                expandedSections = expandedSections + RecordingSection.COMPOSITION
                showUploadDialog = false
            }
        )
    }

    pendingDelete?.let { recToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = ext.card,
            titleContentColor = ext.ink,
            textContentColor = ext.secondaryInk,
            title = {
                Text(if (isMr) "रेकॉर्डिंग हटवायचे?" else "Delete recording?")
            },
            text = {
                Text(
                    if (isMr) {
                        "\"${recToDelete.title}\" कायमचे काढून टाकले जाईल."
                    } else {
                        "\"${recToDelete.title}\" will be permanently removed from your device."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteRecording(recToDelete)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_recording_button")
                ) {
                    Text(
                        text = if (isMr) "हटवा" else "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(if (isMr) "रद्द करा" else "Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.myRecordingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.onCanvas
                )
                Text(
                    text = if (isMr) {
                        "${recordings.size} रेकॉर्डिंग्ज"
                    } else {
                        val noun = if (recordings.size == 1) "recording" else "recordings"
                        "${recordings.size} $noun"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.onCanvasMuted
                )
            }
        }

        if (studentRecordingsOnly) {
            if (recordings.isEmpty()) {
                item(key = "student_recordings_empty") {
                    ManuscriptCard(
                        modifier = Modifier.testTag("student_recordings_empty_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LibraryMusic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (isMr) "अजून रेकॉर्डिंग्ज नाहीत" else "No recordings yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink
                            )
                            Text(
                                text = if (isMr) {
                                    "तुम्ही रियाझ आणि गृहपाठात केलेली सर्व रेकॉर्डिंग्ज येथे दिसतील."
                                } else {
                                    "Recordings you make during Riyaaz practice or Homework will appear here."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }
                }
            } else {
                groupedStudentRecordings.forEach { (dayLabel, dayItems) ->
                    item(key = "student_day_$dayLabel") {
                        Text(
                            text = dayLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.onCanvasMuted,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(dayItems, key = { it.id }) { rec ->
                        val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "rec_${rec.id}"
                        RecordingItemCard(
                            recording = rec,
                            isPlaying = isPlaying,
                            isMr = isMr,
                            onPlayOrStop = { if (isPlaying) onStopAudio() else onPlayRecording(rec) },
                            onRequestDelete = { pendingDelete = rec }
                        )
                    }
                }
            }
        } else {
            // Collapsible Section 1: Compositions
            item(key = "section_composition") {
                CollapsibleRecordingSectionCard(
                    title = if (isMr) "रचना" else "Compositions",
                    icon = Icons.Filled.LibraryMusic,
                    items = compositionRecs,
                    expanded = expandedSections.contains(RecordingSection.COMPOSITION),
                    emptyText = if (isMr) {
                        "राग, रचना प्रकार आणि दृश्यतेसह ऑडिओ अपलोड करण्यासाठी + दाबा."
                    } else {
                        "Tap + to upload audio with Raag, composition type, and Public or Restricted visibility."
                    },
                    playbackState = playbackState,
                    isMr = isMr,
                    sectionTag = "composition",
                    onToggleExpanded = {
                        expandedSections = if (expandedSections.contains(RecordingSection.COMPOSITION)) {
                            expandedSections - RecordingSection.COMPOSITION
                        } else {
                            expandedSections + RecordingSection.COMPOSITION
                        }
                    },
                    onAddClick = if (onUploadAudio != null) { { showUploadDialog = true } } else null,
                    addContentDescription = if (isMr) "रचना अपलोड करा" else "Upload composition audio",
                    onPlayRecording = onPlayRecording,
                    onStopAudio = onStopAudio,
                    onRequestDelete = { pendingDelete = it }
                )
            }

            // Collapsible Section 2: Practice Plans (renamed from Riyaaz)
            item(key = "section_practice_plans") {
                CollapsibleRecordingSectionCard(
                    title = if (isMr) "सराव योजना" else "Practice Plans",
                    icon = Icons.Filled.EditCalendar,
                    items = practicePlanRecs,
                    expanded = expandedSections.contains(RecordingSection.PRACTICE_PLANS),
                    emptyText = if (isMr) {
                        "सराव योजना किंवा मार्गदर्शक ऑडिओ तयार करण्यासाठी + दाबा."
                    } else {
                        "Tap + to create a practice plan or record a guided practice take."
                    },
                    playbackState = playbackState,
                    isMr = isMr,
                    sectionTag = "practice_plans",
                    onToggleExpanded = {
                        expandedSections = if (expandedSections.contains(RecordingSection.PRACTICE_PLANS)) {
                            expandedSections - RecordingSection.PRACTICE_PLANS
                        } else {
                            expandedSections + RecordingSection.PRACTICE_PLANS
                        }
                    },
                    onAddClick = onCreatePracticePlan,
                    addContentDescription = if (isMr) "सराव योजना तयार करा" else "Create practice plan",
                    onPlayRecording = onPlayRecording,
                    onStopAudio = onStopAudio,
                    onRequestDelete = { pendingDelete = it }
                )
            }

            // Collapsible Section 3: Homework
            item(key = "section_homework") {
                CollapsibleRecordingSectionCard(
                    title = if (isMr) "गृहपाठ" else "Homework",
                    icon = Icons.Filled.Assignment,
                    items = homeworkRecs,
                    expanded = expandedSections.contains(RecordingSection.HOMEWORK),
                    emptyText = if (isMr) {
                        "गृहपाठ ऑडिओ देण्यासाठी किंवा जोडण्यासाठी + दाबा."
                    } else {
                        "Tap + to open Homework and add or assign a recording."
                    },
                    playbackState = playbackState,
                    isMr = isMr,
                    sectionTag = "homework",
                    onToggleExpanded = {
                        expandedSections = if (expandedSections.contains(RecordingSection.HOMEWORK)) {
                            expandedSections - RecordingSection.HOMEWORK
                        } else {
                            expandedSections + RecordingSection.HOMEWORK
                        }
                    },
                    onAddClick = onCreateHomework,
                    addContentDescription = if (isMr) "गृहपाठ जोडा" else "Add homework",
                    onPlayRecording = onPlayRecording,
                    onStopAudio = onStopAudio,
                    onRequestDelete = { pendingDelete = it }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun CollapsibleRecordingSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    items: List<AudioRecordingEntity>,
    expanded: Boolean,
    emptyText: String,
    playbackState: PlaybackState,
    isMr: Boolean,
    sectionTag: String,
    onToggleExpanded: () -> Unit,
    onAddClick: (() -> Unit)?,
    addContentDescription: String,
    onPlayRecording: (AudioRecordingEntity) -> Unit,
    onStopAudio: () -> Unit,
    onRequestDelete: (AudioRecordingEntity) -> Unit
) {
    val ext = NaadTheme.colors
    ManuscriptCard(
        modifier = Modifier.testTag("recordings_section_$sectionTag")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Distinct Collapsible Header Band with '+' Create Action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.tint)
                    .clickable(onClick = onToggleExpanded)
                    .heightIn(min = 62.dp)
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                    .testTag("recordings_section_header_$sectionTag"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(
                    label = "${items.size}",
                    containerColor = ext.card,
                    contentColor = ext.ink
                )
                if (onAddClick != null) {
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier.testTag("recordings_add_$sectionTag")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = addContentDescription,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = ext.ink,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                    if (items.isEmpty()) {
                        Text(
                            text = emptyText,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items.forEach { rec ->
                                val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "rec_${rec.id}"
                                RecordingItemCard(
                                    recording = rec,
                                    isPlaying = isPlaying,
                                    isMr = isMr,
                                    onPlayOrStop = { if (isPlaying) onStopAudio() else onPlayRecording(rec) },
                                    onRequestDelete = { onRequestDelete(rec) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordingItemCard(
    recording: AudioRecordingEntity,
    isPlaying: Boolean,
    isMr: Boolean,
    onPlayOrStop: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val ext = NaadTheme.colors
    val categoryBadge = localizedRecordingCategory(recording.category, isMr)
    val isHomework = recording.category.equals("HOMEWORK", ignoreCase = true)
    val durationText = remember(recording.durationMs) { formatDurationMs(recording.durationMs) }
    val timeText = remember(recording.createdAtMs, isMr) { formatTimeOnly(recording.createdAtMs, isMr) }

    ManuscriptCard(
        useParchmentTint = isPlaying
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onPlayOrStop,
                modifier = Modifier.testTag("recording_play_${recording.id}")
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isPlaying) MaterialTheme.colorScheme.primary else ext.tint,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Stop recording" else "Play recording",
                            tint = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = recording.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val primaryBadge = if (recording.compositionType.isNotBlank()) {
                        localizedCompositionType(recording.compositionType, isMr)
                    } else {
                        categoryBadge
                    }
                    StatusBadge(
                        label = primaryBadge,
                        containerColor = if (isHomework) ext.saffronContainer else ext.sageContainer,
                        contentColor = if (isHomework) ext.saffronToday else ext.sageLogged
                    )
                    if (recording.visibility == "PUBLIC" || recording.visibility == "RESTRICTED") {
                        val isPublic = recording.visibility == "PUBLIC"
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPublic) ext.slateContainer else ext.saffronContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPublic) Icons.Filled.Public else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (isPublic) ext.slateInfo else ext.saffronToday,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isPublic) {
                                        if (isMr) "सार्वजनिक" else "Public"
                                    } else {
                                        if (isMr) "मर्यादित" else "Restricted"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isPublic) ext.slateInfo else ext.saffronToday
                                )
                            }
                        }
                    }
                    val cleanRaag = recording.raagTag.trim()
                    if (cleanRaag.isNotEmpty() && !cleanRaag.equals(recording.title, ignoreCase = true)) {
                        Text(
                            text = cleanRaag,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }

                val metaParts = buildList {
                    if (durationText != null) add(durationText)
                    add(timeText)
                    if (isPlaying) add(if (isMr) "चालू आहे" else "Playing")
                }
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPlaying) MaterialTheme.colorScheme.primary else ext.secondaryInk
                )
            }

            IconButton(
                onClick = onRequestDelete,
                modifier = Modifier.testTag("recording_delete_${recording.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = if (isMr) "रेकॉर्डिंग हटवा" else "Delete recording",
                    tint = ext.secondaryInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun localizedRecordingCategory(category: String, isMr: Boolean): String = when {
    category.equals("COMPOSITION", ignoreCase = true) ->
        if (isMr) "रचना" else "Composition"
    category.equals("HOMEWORK", ignoreCase = true) ->
        if (isMr) "गृहपाठ" else "Homework"
    category.equals("RIYAAZ_GUIDE", ignoreCase = true) ->
        if (isMr) "सराव मार्गदर्शक" else "Practice Guide"
    category.equals("RIYAAZ", ignoreCase = true) ->
        if (isMr) "रियाझ" else "Riyaaz"
    else -> category.lowercase().replaceFirstChar { it.uppercase() }
}

private fun formatDurationMs(durationMs: Long): String? {
    if (durationMs <= 0L) return null
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(java.util.Locale.US, "%d:%02d", minutes, seconds)
}

private fun formatTimeOnly(timestampMs: Long, isMr: Boolean): String {
    val locale = if (isMr) java.util.Locale("mr", "IN") else java.util.Locale.getDefault()
    return java.text.SimpleDateFormat("h:mm a", locale).format(java.util.Date(timestampMs))
}

private fun groupRecordingsByDay(
    recordings: List<AudioRecordingEntity>,
    isMr: Boolean
): List<Pair<String, List<AudioRecordingEntity>>> {
    val todayCal = java.util.Calendar.getInstance()
    val yesterdayCal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
    val locale = if (isMr) java.util.Locale("mr", "IN") else java.util.Locale.getDefault()
    val dateFormatter = java.text.SimpleDateFormat("d MMM yyyy", locale)

    val grouped = linkedMapOf<String, MutableList<AudioRecordingEntity>>()
    val itemCal = java.util.Calendar.getInstance()
    recordings.forEach { rec ->
        itemCal.timeInMillis = rec.createdAtMs
        val sameYear = itemCal.get(java.util.Calendar.YEAR) == todayCal.get(java.util.Calendar.YEAR)
        val label = when {
            sameYear && itemCal.get(java.util.Calendar.DAY_OF_YEAR) == todayCal.get(java.util.Calendar.DAY_OF_YEAR) ->
                if (isMr) "आज" else "Today"
            itemCal.get(java.util.Calendar.YEAR) == yesterdayCal.get(java.util.Calendar.YEAR) &&
                itemCal.get(java.util.Calendar.DAY_OF_YEAR) == yesterdayCal.get(java.util.Calendar.DAY_OF_YEAR) ->
                if (isMr) "काल" else "Yesterday"
            else -> dateFormatter.format(java.util.Date(rec.createdAtMs))
        }
        grouped.getOrPut(label) { mutableListOf() }.add(rec)
    }
    return grouped.entries.map { it.key to it.value }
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
    onJoinTeacherInvite: (StudentInviteData) -> Unit = {},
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

    val accountEmail = authSession.email.ifBlank { firebaseUser?.email.orEmpty() }
    val availableRoles = remember(accountEmail, authSession.isVerifiedAdmin) {
        allowedRolesForEmail(accountEmail, authSession.isVerifiedAdmin)
    }
    val canSwitchRoles = availableRoles.size > 1
    var roleDropdownExpanded by remember { mutableStateOf(false) }
    var levelDropdownExpanded by remember { mutableStateOf(false) }
    var showJoinGuruQrDialog by remember { mutableStateOf(false) }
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
                        if (activeLevel != null && prefs.activeRole != UserRole.TEACHER) {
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

        // 2. Role & ABGMV Level Dropdowns
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Role Dropdown (scoped to the roles assigned to this account)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = canSwitchRoles) { roleDropdownExpanded = true }
                                    .testTag("profile_role_dropdown"),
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
                                        text = shortRoleLabel(prefs.activeRole, isMr),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = ext.ink
                                    )
                                    if (canSwitchRoles) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowDropDown,
                                            contentDescription = if (isMr) "भूमिका निवडा" else "Select Role",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = roleDropdownExpanded,
                                onDismissRequest = { roleDropdownExpanded = false },
                                modifier = Modifier
                                    .background(ext.card)
                                    .widthIn(min = 240.dp)
                            ) {
                                availableRoles.forEach { role ->
                                    val selected = role == prefs.activeRole
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = shortRoleLabel(role, isMr),
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            roleDropdownExpanded = false
                                            onSelectRole(role)
                                        },
                                        modifier = Modifier.testTag("profile_role_${role.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    // ABGMV Level Dropdown (not needed for Teacher profile)
                    if (prefs.activeRole != UserRole.TEACHER) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val activeLevelLabel = activeLevel?.localizedName(prefs.language)?.substringBefore(" (")
                                ?: if (isMr) "स्तर निवडा" else "Select Level"
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { levelDropdownExpanded = true }
                                    .testTag("profile_level_dropdown"),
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
                                        text = activeLevelLabel,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = if (isMr) "ABGMV स्तर निवडा" else "Select ABGMV Level",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = levelDropdownExpanded,
                                onDismissRequest = { levelDropdownExpanded = false },
                                modifier = Modifier
                                    .background(ext.card)
                                    .widthIn(min = 260.dp)
                            ) {
                                levelList.forEach { lvl ->
                                    val selected = lvl.levelOrder == selectedLevelOrder
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = lvl.localizedName(prefs.language).substringBefore(" ("),
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            levelDropdownExpanded = false
                                            onSelectLevel(lvl.levelOrder)
                                        },
                                        modifier = Modifier.testTag("profile_level_${lvl.levelOrder}")
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = if (prefs.activeRole == UserRole.TEACHER) {
                            if (isMr) {
                                "तुम्ही तुमची भूमिका येथे केव्हाही बदलू शकता."
                            } else {
                                "You can update your role here anytime after sign-in."
                            }
                        } else if (isMr) {
                            "तुम्ही तुमची भूमिका व स्तर येथे केव्हाही बदलू शकता."
                        } else {
                            "You can update your role and level here anytime after sign-in."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
            }
        }

        if (prefs.activeRole == UserRole.STUDENT) {
            item {
                ManuscriptCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isMr) "माझे गुरु" else "My Guru",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.ink
                                )
                                Text(
                                    text = student?.teacherEmail?.ifBlank { null }
                                        ?: if (isMr) "अजून जोडलेले नाही" else "Not linked yet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showJoinGuruQrDialog = true },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_join_guru_qr_btn")
                            ) {
                                Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isMr) "QR ने जोडा" else "Join via QR")
                            }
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
                                Text(
                                    if (isMr) "Firestore सोबत सिंक होत आहे..." else "Syncing with Firestore...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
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

    if (showJoinGuruQrDialog) {
        JoinTeacherQrDialog(
            isMr = isMr,
            onDismiss = { showJoinGuruQrDialog = false },
            onJoinInvite = { invite -> onJoinTeacherInvite(invite) }
        )
    }
}

private fun shortRoleLabel(role: UserRole, isMr: Boolean): String = when (role) {
    UserRole.STUDENT -> if (isMr) "विद्यार्थी" else "Student"
    UserRole.TEACHER -> if (isMr) "शिक्षक" else "Teacher"
    UserRole.PARENT -> if (isMr) "पालक" else "Parent"
    UserRole.ADMIN -> if (isMr) "प्रशासक" else "Admin"
}
