package com.example.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.HomeworkEntity
import com.example.model.SaTonic
import com.example.ui.NaadAppState
import com.example.ui.RiyaazTimerState
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.MicRecorderControls
import com.example.ui.components.SaTonicSelectorChip
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedName
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

@Composable
fun StudentRiyaazScreen(
    state: NaadAppState,
    strings: NaadStrings,
    timerState: RiyaazTimerState,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onAdjustSeconds: (Int) -> Unit,
    onLogSession: (String, Int, Int, String, String?) -> Unit,
    onStartMic: () -> Unit,
    onStopMicAndSave: (String, String, String, (AudioRecordingEntity) -> Unit) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onToggleTanpura: () -> Unit = {},
    onSelectTonic: (SaTonic) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val lang = state.prefs.language
    val isMr = lang == com.example.model.NaadLanguage.MR
    val student = state.currentStudent
    val studentId = student?.id ?: "stu_ananya"
    val studentGroup = student?.groupName ?: ""
    val todayDay = 5 // Friday
    var selectedDay by remember { mutableIntStateOf(todayDay) }
    var notes by remember { mutableStateOf("") }
    var attachedRecording by remember { mutableStateOf<AudioRecordingEntity?>(null) }

    val studentLogs = state.riyaazLogs.filter { it.studentId == studentId }
    val loggedDays = studentLogs.map { it.dayOfWeek }.toSet()
    val dayNames = if (isMr) {
        listOf("सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि", "रवि")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
    val activeRoutine = resolveEffectiveRoutine(state.routines, studentId, studentGroup, selectedDay)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 800.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Warm Tinted Weekly Rhythm Ribbon
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isMr) "साप्ताहिक रियाझ लय" else "Weekly Rhythm",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.ink
                        )
                        Text(
                            text = if (isMr) "हिरवा: नोंदलेला · केशरी: आज" else "Green: Logged · Amber: Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryInk
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        dayNames.forEachIndexed { idx, label ->
                            val dayNum = idx + 1
                            val isToday = dayNum == todayDay
                            val isLogged = dayNum in loggedDays
                            val isSelected = dayNum == selectedDay

                            val circleBg = when {
                                isToday -> ext.saffronToday
                                isLogged -> ext.sageLogged
                                else -> ext.card
                            }
                            val textColor = if (isToday || isLogged) MaterialTheme.colorScheme.onPrimary else ext.ink

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedDay = dayNum }
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.secondaryInk
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(circleBg)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) ext.ink else ext.hairline,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLogged && !isToday) {
                                        Icon(Icons.Filled.Check, contentDescription = "Logged", tint = textColor, modifier = Modifier.size(16.dp))
                                    } else {
                                        Text("$dayNum", style = MaterialTheme.typography.labelMedium, color = textColor)
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = strings.riyaazNonJudgmentalHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
            }
        }

        // Continuous Tanpura Drone control for daily solo Riyaaz
        item {
            val tanpuraActive = playbackState.isTanpuraPlaying
            ManuscriptCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (tanpuraActive) ext.saffronContainer else ext.tint,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = if (tanpuraActive) ext.saffronToday else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isMr) "तानपुरा" else "Tanpura Drone",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                        Text(
                            text = if (isMr) {
                                if (tanpuraActive) "प–सा–सा–सा चालू" else "रियाझासाठी सतत स्वर"
                            } else {
                                if (tanpuraActive) "Pa–Sa–Sa–Sa active" else "Continuous drone to your Sa"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tanpuraActive) ext.saffronToday else ext.secondaryInk
                        )
                    }
                    SaTonicSelectorChip(
                        selectedTonic = state.prefs.saTonic,
                        label = strings.saTonicLabel,
                        language = lang,
                        onSelectTonic = onSelectTonic
                    )
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleTanpura)
                            .testTag("riyaaz_tanpura_toggle"),
                        shape = RoundedCornerShape(50),
                        color = if (tanpuraActive) ext.ink else MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (tanpuraActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (tanpuraActive) {
                                    if (isMr) "तानपुरा थांबवा" else "Stop Tanpura"
                                } else {
                                    if (isMr) "तानपुरा सुरू करा" else "Start Tanpura"
                                },
                                tint = if (tanpuraActive) ext.canvas else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (tanpuraActive) {
                                    if (isMr) "थांबवा" else "Stop"
                                } else {
                                    if (isMr) "सुरू" else "Play"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (tanpuraActive) ext.canvas else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Daily Routine + Session Timer + Mic
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeRoutine?.title ?: "Swara & Alankar Practice",
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.ink
                            )
                            Text(
                                text = activeRoutine?.focusSummary ?: "Gentle vocal warm-up and Raag vistar",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                        StatusBadge(
                            label = when (activeRoutine?.scope) {
                                "STUDENT" -> "Personal"
                                "GROUP" -> "Group"
                                else -> "Default"
                            },
                            containerColor = ext.sageContainer,
                            contentColor = ext.sageLogged
                        )
                    }

                    activeRoutine?.teacherNote?.takeIf { it.isNotBlank() }?.let { tNote ->
                        Text(
                            text = "Guru Note: $tNote",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider(color = ext.hairline)

                    // Timer Display
                    val mins = timerState.elapsedSeconds / 60
                    val secs = timerState.elapsedSeconds % 60
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                style = MaterialTheme.typography.displaySmall,
                                color = ext.ink
                            )
                            Text(
                                text = "Target: ${activeRoutine?.targetMinutes ?: 30} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                        Button(
                            onClick = { if (timerState.isRunning) onPauseTimer() else onStartTimer() },
                            modifier = Modifier.testTag("riyaaz_timer_toggle_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerState.isRunning) ext.ink else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (timerState.isRunning) strings.riyaazTimerPause else strings.riyaazTimerStart)
                        }
                    }

                    // Manual Duration Adjustment
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(-300 to "-5m", 60 to "+1m", 300 to "+5m").forEach { (delta, label) ->
                            OutlinedButton(
                                onClick = { onAdjustSeconds(delta) },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, ext.hairline)
                            ) {
                                Text(label)
                            }
                        }
                    }

                    // Mic recording
                    MicRecorderControls(
                        recordingState = recordingState,
                        strings = strings,
                        onStartRecording = onStartMic,
                        onStopRecording = {
                            onStopMicAndSave(
                                "${activeRoutine?.title ?: "Riyaaz"} Take",
                                "RIYAAZ",
                                activeRoutine?.title ?: "Riyaaz"
                            ) { saved ->
                                attachedRecording = saved
                            }
                        }
                    )

                    attachedRecording?.let { rec ->
                        val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "riyaaz_rec_${rec.id}"
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.tint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isPlaying) onStopAudio()
                                        else onPlayAudio("riyaaz_rec_${rec.id}", rec.filePath)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = "Play attached recording",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Attached: ${rec.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.ink,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (isMr) "सराव मनोगत / नोंदी" else "Practice reflection notes") },
                        minLines = 2
                    )

                    Button(
                        onClick = {
                            onLogSession(
                                activeRoutine?.title ?: "Daily Riyaaz",
                                activeRoutine?.targetMinutes ?: 30,
                                selectedDay,
                                notes,
                                attachedRecording?.id
                            )
                            notes = ""
                            attachedRecording = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_riyaaz_log_button")
                    ) {
                        Text(strings.riyaazLogSession)
                    }
                }
            }
        }

        // Logged Sessions
        item {
            Text(
                text = if (isMr) "अलीकडील रियाझ नोंदी" else "Recent Riyaaz Logs",
                style = MaterialTheme.typography.titleSmall,
                color = ext.onCanvas
            )
        }
        items(studentLogs, key = { it.id }) { log ->
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.routineTitle, style = MaterialTheme.typography.titleSmall, color = ext.ink, modifier = Modifier.weight(1f))
                        StatusBadge(
                            label = "${log.loggedSeconds / 60}m / ${log.targetMinutes}m",
                            containerColor = ext.sageContainer,
                            contentColor = ext.sageLogged
                        )
                    }
                    if (log.notes.isNotBlank()) {
                        Text(log.notes, style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    }
                    if (log.teacherFeedback.isNotBlank()) {
                        Text(
                            text = "Guru Feedback: ${log.teacherFeedback}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentHomeworkScreen(
    state: NaadAppState,
    strings: NaadStrings,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    onStartMic: () -> Unit,
    onStopMicAndAttach: (HomeworkEntity, String, String, String) -> Unit,
    onAttachDraftFile: (HomeworkEntity, String, String) -> Unit,
    onSubmitHomeworkFinal: (HomeworkEntity, String) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == com.example.model.NaadLanguage.MR
    val studentId = state.currentStudent?.id ?: "stu_ananya"
    val allHw = state.homework.filter { it.studentId == studentId }
    var statusFilter by remember { mutableStateOf("ASSIGNED") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ASSIGNED" to strings.statusAssigned,
                    "SUBMITTED" to strings.statusSubmitted,
                    "REVIEWED" to strings.statusReviewed
                ).forEach { (status, label) ->
                    val count = allHw.count { it.status == status }
                    val isSelected = statusFilter == status
                    FilterChip(
                        selected = isSelected,
                        onClick = { statusFilter = status },
                        label = { Text("$label ($count)") },
                        colors = naadCanvasFilterChipColors(),
                        border = naadCanvasFilterChipBorder(isSelected),
                        modifier = Modifier.testTag("hw_filter_${status.lowercase()}")
                    )
                }
            }
        }

        val filtered = allHw.filter { it.status == statusFilter }
        if (filtered.isEmpty()) {
            item {
                ManuscriptCard(useParchmentTint = true) {
                    Text(
                        text = if (isMr) "या विभागात सध्या कोणताही गृहपाठ नाही." else "No homework items in ${statusFilter.lowercase()} status.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryInk,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { hw ->
                HomeworkDetailCard(
                    hw = hw,
                    strings = strings,
                    recordingState = recordingState,
                    playbackState = playbackState,
                    onStartMic = onStartMic,
                    onStopMicAndAttach = { path, title ->
                        onStopMicAndAttach(hw, path, title, hw.title)
                    },
                    onAttachDraftFile = { uri, title -> onAttachDraftFile(hw, uri, title) },
                    onSubmitHomeworkFinal = { note -> onSubmitHomeworkFinal(hw, note) },
                    onPlayAudio = onPlayAudio,
                    onStopAudio = onStopAudio
                )
            }
        }
    }
}

@Composable
private fun HomeworkDetailCard(
    hw: HomeworkEntity,
    strings: NaadStrings,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    onStartMic: () -> Unit,
    onStopMicAndAttach: (String, String) -> Unit,
    onAttachDraftFile: (String, String) -> Unit,
    onSubmitHomeworkFinal: (String) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit
) {
    val ext = NaadTheme.colors
    var noteText by remember(hw.id) { mutableStateOf(hw.studentNote) }

    ManuscriptCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(hw.title, style = MaterialTheme.typography.titleMedium, color = ext.ink, modifier = Modifier.weight(1f))
                StatusBadge(
                    label = when (hw.status) {
                        "ASSIGNED" -> strings.statusAssigned
                        "SUBMITTED" -> strings.statusSubmitted
                        else -> strings.statusReviewed
                    },
                    containerColor = when (hw.status) {
                        "ASSIGNED" -> ext.saffronContainer
                        "SUBMITTED" -> ext.slateContainer
                        else -> ext.sageContainer
                    },
                    contentColor = when (hw.status) {
                        "ASSIGNED" -> ext.saffronToday
                        "SUBMITTED" -> ext.slateInfo
                        else -> ext.sageLogged
                    }
                )
            }

            Text("Due: ${hw.dueDateIso}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryInk)
            Text(hw.instructions, style = MaterialTheme.typography.bodyMedium, color = ext.ink)

            if (hw.status == "ASSIGNED") {
                HorizontalDivider(color = ext.hairline)
                Text(
                    text = strings.finalSubmitWarning,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )

                MicRecorderControls(
                    recordingState = recordingState,
                    strings = strings,
                    onStartRecording = onStartMic,
                    onStopRecording = { onStopMicAndAttach("", "${hw.title.take(20)}_Draft") },
                    onAttachAudioUri = onAttachDraftFile
                )

                hw.draftRecordingTitle?.let { draftTitle ->
                    val draftPath = hw.draftRecordingPath
                    val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "hw_draft_${hw.id}"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.tint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!draftPath.isNullOrBlank()) {
                                IconButton(
                                    onClick = {
                                        if (isPlaying) onStopAudio()
                                        else onPlayAudio("hw_draft_${hw.id}", draftPath)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = "Preview draft",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = "Draft ready (replaceable): $draftTitle",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.ink,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Note for Guru ji") },
                    minLines = 2
                )

                Button(
                    onClick = { onSubmitHomeworkFinal(noteText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("final_submit_hw_${hw.id}")
                ) {
                    Text(strings.submitHomeworkFinal)
                }
            } else {
                // AC-4: Strictly locked post-submission
                HorizontalDivider(color = ext.hairline)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = ext.secondaryInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Submitted attachment: ${hw.submittedRecordingTitle ?: "Vocal_Submission.m4a"} (locked)",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
                hw.submittedRecordingPath?.let { subPath ->
                    val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "hw_sub_${hw.id}"
                    OutlinedButton(
                        onClick = {
                            if (isPlaying) onStopAudio() else onPlayAudio("hw_sub_${hw.id}", subPath)
                        },
                        border = BorderStroke(1.dp, ext.hairline)
                    ) {
                        Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPlaying) "Stop Playback" else "Listen to Submission")
                    }
                }
                if (hw.studentNote.isNotBlank()) {
                    Text("Your note: ${hw.studentNote}", style = MaterialTheme.typography.bodySmall, color = ext.ink)
                }
                if (hw.status == "REVIEWED") {
                    ManuscriptCard(useParchmentTint = true) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(strings.teacherFeedbackLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(hw.teacherFeedback, style = MaterialTheme.typography.bodyMedium, color = ext.ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentProgressScreen(
    state: NaadAppState,
    strings: NaadStrings,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == com.example.model.NaadLanguage.MR
    val student = state.currentStudent
    val studentId = student?.id ?: "stu_ananya"
    val approvedLevel = state.levels.firstOrNull { it.levelOrder == (student?.approvedLevelOrder ?: 3) }
    val assessments = state.assessments.filter { it.studentId == studentId }
    val logs = state.riyaazLogs.filter { it.studentId == studentId }
    val totalMinutes = logs.sumOf { it.loggedSeconds } / 60
    val syllabusCount = state.studentApprovedCurriculum.size
    var originFilter by remember { mutableStateOf("ALL") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isMr) "ABGMV सज्जता आणि प्रगती" else "ABGMV Readiness & Progress",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ext.ink
                    )
                    Text(
                        text = if (isMr) {
                            "${approvedLevel?.localizedName(state.prefs.language) ?: "प्रवेशिका पूर्ण"} · $syllabusCount अभ्यास घटक उपलब्ध"
                        } else {
                            "${approvedLevel?.localizedName(state.prefs.language) ?: "Praveshika Poorna"} · $syllabusCount study modules unlocked"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryInk
                    )
                    LinearProgressIndicator(
                        progress = { 0.72f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = ext.sageLogged,
                        trackColor = ext.card
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isMr) "${logs.size} रियाझ सत्रे नोंदवली" else "${logs.size} Riyaaz sessions logged",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.ink
                        )
                        Text(
                            text = if (isMr) "एकूण $totalMinutes मिनिटे सराव" else "$totalMinutes min total practice",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.sageLogged
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "TEACHER_ASSESSMENT", "OFFICIAL_ABGMV_RECORD", "PRACTICE_QUIZ").forEach { origin ->
                    val isSelected = originFilter == origin
                    FilterChip(
                        selected = isSelected,
                        onClick = { originFilter = origin },
                        colors = naadCanvasFilterChipColors(),
                        border = naadCanvasFilterChipBorder(isSelected),
                        label = {
                            Text(
                                when (origin) {
                                    "TEACHER_ASSESSMENT" -> "Teacher Assessment"
                                    "OFFICIAL_ABGMV_RECORD" -> "Official ABGMV Record"
                                    "PRACTICE_QUIZ" -> "Practice Quiz"
                                    else -> "All Records"
                                }
                            )
                        }
                    )
                }
            }
        }

        val visibleAssessments = if (originFilter == "ALL") assessments else assessments.filter { it.origin == originFilter }
        items(visibleAssessments, key = { it.id }) { asmt ->
            ManuscriptCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            label = when (asmt.origin) {
                                "TEACHER_ASSESSMENT" -> "Teacher Assessment"
                                "OFFICIAL_ABGMV_RECORD" -> "Official ABGMV Record"
                                else -> "Practice Quiz"
                            },
                            containerColor = when (asmt.origin) {
                                "OFFICIAL_ABGMV_RECORD" -> MaterialTheme.colorScheme.primaryContainer
                                "TEACHER_ASSESSMENT" -> ext.sageContainer
                                else -> ext.slateContainer
                            },
                            contentColor = when (asmt.origin) {
                                "OFFICIAL_ABGMV_RECORD" -> MaterialTheme.colorScheme.onPrimaryContainer
                                "TEACHER_ASSESSMENT" -> ext.sageLogged
                                else -> ext.slateInfo
                            }
                        )
                        Text(
                            text = "${asmt.score} / ${asmt.maxScore}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.ink
                        )
                    }
                    Text(asmt.title, style = MaterialTheme.typography.titleSmall, color = ext.ink)
                    Text("${asmt.dateIso} · ${asmt.remarks}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                }
            }
        }
    }
}
