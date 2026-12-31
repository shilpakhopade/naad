package com.example.ui.student

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.HomeworkEntity
import com.example.ui.NaadAppState
import com.example.ui.RiyaazTimerState
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.MicRecorderControls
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
    onLogSession: (String, Int, Int, String, String?) -> Unit,
    onStartMic: () -> Unit,
    onStopMicAndSave: (String, String, String, (AudioRecordingEntity) -> Unit) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = NaadTheme.colors
    val lang = state.prefs.language
    val isMr = lang == com.example.model.NaadLanguage.MR
    val student = if (isGuest) null else state.currentStudent
    val studentId = student?.id ?: "stu_shilpa"
    val studentGroup = student?.groupName ?: ""
    val todayDay = 5 // Friday
    var selectedDay by remember { mutableIntStateOf(todayDay) }
    var attachedRecording by remember { mutableStateOf<AudioRecordingEntity?>(null) }
    var micPermissionDenied by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionDenied = false
            onStartMic()
        } else {
            micPermissionDenied = true
        }
    }

    val studentLogs = if (isGuest) emptyList() else state.riyaazLogs.filter { it.studentId == studentId }
    val activeRoutine = if (isGuest) {
        resolveEffectiveRoutine(state.routines, "", "", selectedDay, levelOrder = 1)
    } else {
        resolveEffectiveRoutine(state.routines, studentId, studentGroup, selectedDay, levelOrder = student?.approvedLevelOrder ?: 1)
    }
    var expandedLogIds by remember { mutableStateOf(setOf<String>()) }

    val planScopeLabel = when {
        isGuest -> if (isMr) "लॉक · पूर्वदृश्य" else "Locked Preview"
        activeRoutine?.scope == "STUDENT" -> if (isMr) "वैयक्तिक योजना" else "Personal plan"
        activeRoutine?.scope == "LEVEL" -> if (isMr) "स्तर योजना" else "Level plan"
        else -> if (isMr) "नियमित योजना" else "Default plan"
    }
    val mins = timerState.elapsedSeconds / 60
    val secs = timerState.elapsedSeconds % 60
    val targetMins = activeRoutine?.targetMinutes ?: 20
    val guideAudioPath = activeRoutine?.guideAudioPath?.takeIf { it.isNotBlank() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isGuest) {
            item {
                GuestDisclaimerBanner(
                    language = lang,
                    onSignUpClick = { onPromptSignIn(strings.navRiyaaz) }
                )
            }
        }

        // 1. Scope badge aligned top-right, "Today's plan" label centered above card
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.card,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = planScopeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = ext.ink,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(
                    text = if (isMr) "आजची योजना" else "Today's plan",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.onCanvasMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }

        // 2. Today's Plan Card (clean white card with optional Guru guide audio)
        item {
            ManuscriptCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = activeRoutine?.title ?: "Swara & Alankar Practice",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ext.ink
                        )
                        Text(
                            text = if (isMr) {
                                "${activeRoutine?.focusSummary ?: "Vocal warm-up and Raag vistar"} · $targetMins मिनिटे लक्ष्य"
                            } else {
                                "${activeRoutine?.focusSummary ?: "Vocal warm-up and Raag vistar"} · $targetMins min target"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk
                        )
                        activeRoutine?.teacherNote?.takeIf { it.isNotBlank() }?.let { tNote ->
                            Text(
                                text = if (isMr) "गुरु टीप: $tNote" else "Guru: $tNote",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    // Optional Guru's pre-recorded guide audio
                    if (guideAudioPath != null && activeRoutine != null) {
                        val streamId = "riyaaz_guide_${activeRoutine.id}"
                        val isPlayingGuide = playbackState.isPlaying && playbackState.activeStreamId == streamId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = if (isPlayingGuide) ext.saffronToday else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMr) "गुरुजींचे मार्गदर्शन ऑडिओ" else "Follow Guru's Audio",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    activeRoutine.guideAudioTitle?.takeIf { it.isNotBlank() }?.let { guideTitle ->
                                        Text(
                                            text = guideTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            if (isGuest) {
                                                onPromptSignIn(strings.navRiyaaz)
                                            } else if (isPlayingGuide) {
                                                onStopAudio()
                                            } else {
                                                onPlayAudio(streamId, guideAudioPath)
                                            }
                                        }
                                        .testTag("riyaaz_guide_audio_toggle"),
                                    shape = RoundedCornerShape(50),
                                    color = if (isPlayingGuide) ext.ink else MaterialTheme.colorScheme.primary
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingGuide) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlayingGuide) "Stop Guru's audio" else "Play Guru's audio",
                                            tint = if (isPlayingGuide) ext.canvas else MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (isPlayingGuide) {
                                                if (isMr) "थांबवा" else "Stop"
                                            } else {
                                                if (isMr) "ऐका" else "Play"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPlayingGuide) ext.canvas else MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Hero Timer directly on canvas
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 62.sp,
                        lineHeight = 68.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = ext.onCanvas,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isMr) "या सत्रात नोंदवलेला वेळ" else "logged this session",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.onCanvasMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 4. Primary Gold Pill Button + Secondary Outlined Pill Button
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isGuest) Modifier.alpha(0.55f) else Modifier),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = {
                        if (isGuest) {
                            onPromptSignIn(strings.navRiyaaz)
                        } else if (timerState.isRunning) {
                            onPauseTimer()
                        } else {
                            onStartTimer()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.accent,
                        contentColor = ext.canvasChipSelectedLabel
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("riyaaz_timer_toggle_button")
                ) {
                    if (isGuest) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (isGuest) {
                            if (isMr) "रियाझसाठी साइन अप करा" else "Sign up to start Riyaaz"
                        } else if (timerState.isRunning) {
                            strings.riyaazTimerPause
                        } else {
                            strings.riyaazTimerStart
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (isGuest) {
                            onPromptSignIn(strings.navRiyaaz)
                        } else if (recordingState.isRecording) {
                            onStopMicAndSave(
                                "${activeRoutine?.title ?: "Riyaaz"} Take",
                                "RIYAAZ",
                                activeRoutine?.title ?: "Riyaaz"
                            ) { saved ->
                                onLogSession(
                                    activeRoutine?.title ?: "Daily Riyaaz",
                                    targetMins,
                                    selectedDay,
                                    "",
                                    saved.id
                                )
                                attachedRecording = null
                            }
                        } else {
                            onLogSession(
                                activeRoutine?.title ?: "Daily Riyaaz",
                                targetMins,
                                selectedDay,
                                "",
                                attachedRecording?.id
                            )
                            attachedRecording = null
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, ext.onCanvas.copy(alpha = 0.85f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = ext.onCanvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("save_riyaaz_log_button")
                ) {
                    if (isGuest) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (isMr) "थांबवा व नोंद करा" else "Stop & log",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5. Optional Record This Session Card
        item {
            val isRecording = !isGuest && recordingState.isRecording
            val recSecs = recordingState.elapsedMs / 1000
            ManuscriptCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isGuest) Modifier.alpha(0.55f) else Modifier)
                        .clickable {
                            if (isGuest) {
                                onPromptSignIn(strings.navRiyaaz)
                            } else if (isRecording) {
                                onStopMicAndSave(
                                    "${activeRoutine?.title ?: "Riyaaz"} Take",
                                    "RIYAAZ",
                                    activeRoutine?.title ?: "Riyaaz"
                                ) { saved ->
                                    attachedRecording = saved
                                }
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    micPermissionDenied = false
                                    onStartMic()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                        .testTag("riyaaz_optional_record_card"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isGuest) {
                            if (isMr) "पाहुणे पूर्वदृश्य" else "GUEST PREVIEW"
                        } else {
                            if (isMr) "ऐच्छिक" else "OPTIONAL"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp),
                        fontWeight = FontWeight.Medium,
                        color = ext.secondaryInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isGuest -> Icons.Filled.Lock
                                isRecording -> Icons.Filled.Stop
                                else -> Icons.Filled.Mic
                            },
                            contentDescription = if (isGuest) "Locked in guest preview" else if (isRecording) "Stop recording" else "Record this session",
                            tint = if (isRecording) MaterialTheme.colorScheme.primary else ext.ink,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (isGuest) {
                                if (isMr) "रेकॉर्ड करण्यासाठी साइन अप करा" else "Sign up to record sessions"
                            } else if (isRecording) {
                                if (isMr) String.format("रेकॉर्डिंग %02d:%02d · थांबवा", recSecs / 60, recSecs % 60)
                                else String.format("Recording %02d:%02d · Tap to stop", recSecs / 60, recSecs % 60)
                            } else {
                                if (isMr) "हे सत्र रेकॉर्ड करा" else "Record this session"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (isRecording) MaterialTheme.colorScheme.primary else ext.ink,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (micPermissionDenied) {
                        Text(
                            text = if (isMr) "रेकॉर्डिंगसाठी मायक्रोफोन परवानगी आवश्यक आहे."
                            else "Microphone permission is needed to record this session.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    attachedRecording?.let { rec ->
                        val isPlayingRec = playbackState.isPlaying && playbackState.activeStreamId == "riyaaz_rec_${rec.id}"
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.tint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isPlayingRec) onStopAudio()
                                        else onPlayAudio("riyaaz_rec_${rec.id}", rec.filePath)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingRec) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlayingRec) {
                                            if (isMr) "प्लेबॅक थांबवा" else "Stop playback"
                                        } else {
                                            if (isMr) "रेकॉर्डिंग ऐका" else "Play recording"
                                        },
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = rec.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (isPlayingRec) onStopAudio()
                                        attachedRecording = null
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = if (isMr) "रेकॉर्डिंग काढा" else "Remove recording",
                                        tint = ext.secondaryInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Grouped Collapsible Recent Logs
        if (studentLogs.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isMr) "अलीकडील नोंदी" else "Recent Logs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.onCanvas
                        )
                        StatusBadge(
                            label = "${studentLogs.size}",
                            containerColor = ext.tint,
                            contentColor = ext.secondaryInk
                        )
                    }

                    ManuscriptCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            studentLogs.forEachIndexed { idx, log ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = ext.hairline,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                val isExpanded = log.id in expandedLogIds
                                val hasDetails = log.notes.isNotBlank() || log.teacherFeedback.isNotBlank()
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .then(
                                                if (hasDetails) {
                                                    Modifier.clickable {
                                                        expandedLogIds = if (isExpanded) {
                                                            expandedLogIds - log.id
                                                        } else {
                                                            expandedLogIds + log.id
                                                        }
                                                    }
                                                } else Modifier
                                            )
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = log.routineTitle,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isExpanded) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isExpanded) MaterialTheme.colorScheme.primary else ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusBadge(
                                            label = "${log.loggedSeconds / 60}m",
                                            containerColor = ext.sageContainer,
                                            contentColor = ext.sageLogged
                                        )
                                        if (hasDetails) {
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                                tint = if (isExpanded) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = isExpanded && hasDetails,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        val accentColor = MaterialTheme.colorScheme.primary
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            HorizontalDivider(color = ext.hairline)
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(ext.tint.copy(alpha = 0.7f))
                                                    .drawBehind {
                                                        drawRect(
                                                            color = accentColor,
                                                            size = Size(width = 3.dp.toPx(), height = size.height)
                                                        )
                                                    }
                                                    .padding(start = 19.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (log.notes.isNotBlank()) {
                                                    Text(
                                                        text = log.notes,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ext.ink
                                                    )
                                                }
                                                if (log.teacherFeedback.isNotBlank()) {
                                                    Text(
                                                        text = if (isMr) "गुरु अभिप्राय: ${log.teacherFeedback}" else "Guru: ${log.teacherFeedback}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.primary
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
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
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
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val lang = state.prefs.language
    val isMr = lang == com.example.model.NaadLanguage.MR
    val studentId = state.currentStudent?.id ?: "stu_shilpa"
    val allHw = remember(state.homework, studentId, isGuest) {
        if (isGuest) emptyList()
        else state.homework
            .filter { it.studentId == studentId }
            .sortedWith(
                compareBy<HomeworkEntity> { hw ->
                    when (hw.status) {
                        "ASSIGNED" -> 0
                        "SUBMITTED" -> 1
                        else -> 2
                    }
                }.thenBy { it.dueDateIso }
            )
    }
    var expandedHwIds by remember { mutableStateOf(setOf<String>()) }

    val assignedCount = allHw.count { it.status == "ASSIGNED" }
    val submittedCount = allHw.count { it.status == "SUBMITTED" }
    val reviewedCount = allHw.count { it.status == "REVIEWED" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isGuest) {
            item {
                GuestDisclaimerBanner(
                    language = lang,
                    onSignUpClick = { onPromptSignIn(strings.navHomework) }
                )
            }
            item {
                ManuscriptCard(useParchmentTint = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(0.75f)
                            .clickable { onPromptSignIn(strings.navHomework) }
                            .padding(20.dp)
                            .testTag("homework_guest_locked_card"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ext.tint,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = if (isMr) "कुलूपबंद" else "Locked",
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isMr) "गृहपाठ आणि गुरु अभिप्राय" else "Homework & Guru Feedback",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.ink
                                )
                                Text(
                                    text = if (isMr) "पाहुणे पूर्वदृश्य" else "Guest Preview",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.secondaryInk
                                )
                            }
                        }
                        Text(
                            text = if (isMr) {
                                "गृहपाठ पाहण्यासाठी, रेकॉर्डिंग सादर करण्यासाठी आणि गुरु अभिप्रायासाठी Google ने साइन अप करा."
                            } else {
                                "Sign up free with Google to view assignments, submit recordings, and receive Guru feedback."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk
                        )
                        Button(
                            onClick = { onPromptSignIn(strings.navHomework) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("homework_guest_unlock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (isMr) "अनलॉक करण्यासाठी साइन अप करा" else "Sign up to unlock")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        } else {
            item {
                val summaryText = if (isMr) {
                    "${allHw.size} गृहपाठ · $assignedCount नेमलेला · $submittedCount सादर · $reviewedCount तपासलेला"
                } else {
                    "${allHw.size} assignments · $assignedCount assigned · $submittedCount submitted · $reviewedCount reviewed"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            if (allHw.isEmpty()) {
                item {
                    ManuscriptCard(useParchmentTint = true) {
                        Text(
                            text = if (isMr) "सध्या कोणताही गृहपाठ उपलब्ध नाही." else "No homework assigned yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                item(key = "homework_grouped_card") {
                    ManuscriptCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            allHw.forEachIndexed { idx, hw ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = ext.hairline,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                val isExpanded = hw.id in expandedHwIds
                                CollapsibleHomeworkRow(
                                    hw = hw,
                                    isMr = isMr,
                                    strings = strings,
                                    expanded = isExpanded,
                                    recordingState = recordingState,
                                    playbackState = playbackState,
                                    onToggle = {
                                        expandedHwIds = if (isExpanded) {
                                            expandedHwIds - hw.id
                                        } else {
                                            expandedHwIds + hw.id
                                        }
                                    },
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
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CollapsibleHomeworkRow(
    hw: HomeworkEntity,
    isMr: Boolean,
    strings: NaadStrings,
    expanded: Boolean,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    onToggle: () -> Unit,
    onStartMic: () -> Unit,
    onStopMicAndAttach: (String, String) -> Unit,
    onAttachDraftFile: (String, String) -> Unit,
    onSubmitHomeworkFinal: (String) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit
) {
    val ext = NaadTheme.colors
    val isReviewed = hw.status == "REVIEWED"
    val isSubmitted = hw.status == "SUBMITTED"
    var noteText by remember(hw.id, hw.studentNote) { mutableStateOf(hw.studentNote) }

    val badgeLabel = when (hw.status) {
        "ASSIGNED" -> strings.statusAssigned
        "SUBMITTED" -> strings.statusSubmitted
        else -> strings.statusReviewed
    }
    val badgeBg = when (hw.status) {
        "ASSIGNED" -> ext.saffronContainer
        "SUBMITTED" -> ext.slateContainer
        else -> ext.sageContainer
    }
    val badgeFg = when (hw.status) {
        "ASSIGNED" -> ext.saffronToday
        "SUBMITTED" -> ext.slateInfo
        else -> ext.sageLogged
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Collapsed summary row: Title, Due date, status tag, chevron
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("hw_row_${hw.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = hw.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (expanded) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (expanded) MaterialTheme.colorScheme.primary else ext.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isMr) "अंतिम दिनांक: ${hw.dueDateIso}" else "Due: ${hw.dueDateIso}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StatusBadge(
                label = badgeLabel,
                containerColor = badgeBg,
                contentColor = badgeFg
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) {
                    if (isMr) "लपवा" else "Collapse"
                } else {
                    if (isMr) "विस्तार करा" else "Expand"
                },
                tint = if (expanded) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val accentColor = MaterialTheme.colorScheme.primary
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ext.hairline)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.tint.copy(alpha = 0.7f))
                        .drawBehind {
                            drawRect(
                                color = accentColor,
                                size = Size(width = 3.dp.toPx(), height = size.height)
                            )
                        }
                        .padding(start = 19.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isMr) "सूचना" else "Instructions",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = hw.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.ink
                        )
                    }

                    HorizontalDivider(color = ext.hairline)

                    if (!isReviewed) {
                        // Editable for both ASSIGNED and SUBMITTED until Guru ji reviews
                        Text(
                            text = if (isSubmitted) {
                                if (isMr) "गुरुजींनी तपासण्यापूर्वी तुम्ही नोंद आणि ध्वनिमुद्रण बदलू शकता."
                                else "You can update your recording or note until Guru ji reviews this homework."
                            } else {
                                if (isMr) "ध्वनिमुद्रण किंवा टीप जोडून गुरुजींच्या तपासणीसाठी सादर करा."
                                else "Attach a recording or note and submit for Guru ji's review. You can keep updating until reviewed."
                            },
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

                        val activeAttachmentTitle = hw.draftRecordingTitle ?: hw.submittedRecordingTitle
                        val activeAttachmentPath = hw.draftRecordingPath ?: hw.submittedRecordingPath
                        if (!activeAttachmentTitle.isNullOrBlank()) {
                            val streamId = "hw_attach_${hw.id}"
                            val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
                            val isDraft = !hw.draftRecordingTitle.isNullOrBlank()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.card,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!activeAttachmentPath.isNullOrBlank()) {
                                        IconButton(
                                            onClick = {
                                                if (isPlaying) onStopAudio()
                                                else onPlayAudio(streamId, activeAttachmentPath)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                contentDescription = if (isPlaying) "Stop playback" else "Preview recording",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isDraft) {
                                            if (isMr) "तयार मसुदा (बदलण्यायोग्य): $activeAttachmentTitle"
                                            else "Ready (replaceable): $activeAttachmentTitle"
                                        } else {
                                            if (isMr) "सध्याचे ध्वनिमुद्रण: $activeAttachmentTitle"
                                            else "Current attachment: $activeAttachmentTitle"
                                        },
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
                            label = { Text(if (isMr) "गुरुजींसाठी टीप" else "Note for Guru ji") },
                            minLines = 2
                        )

                        Button(
                            onClick = { onSubmitHomeworkFinal(noteText) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("final_submit_hw_${hw.id}")
                        ) {
                            Text(
                                if (isSubmitted) {
                                    if (isMr) "सबमिशन अद्यतनित करा" else "Update Submission"
                                } else {
                                    strings.submitHomeworkFinal
                                }
                            )
                        }
                    } else {
                        // Reviewed — strictly read-only
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = ext.sageLogged,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isMr) "तपासलेला गृहपाठ · संपादन बंद" else "Reviewed · Read-only record",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.sageLogged
                            )
                        }

                        hw.submittedRecordingTitle?.let { subTitle ->
                            Text(
                                text = if (isMr) "सादर ध्वनिमुद्रण: $subTitle" else "Submitted attachment: $subTitle",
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
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isPlaying) {
                                        if (isMr) "थांबवा" else "Stop Playback"
                                    } else {
                                        if (isMr) "सादर ध्वनिमुद्रण ऐका" else "Listen to Submission"
                                    }
                                )
                            }
                        }

                        if (hw.studentNote.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isMr) "तुमची टीप" else "Your note",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryInk
                                )
                                Text(
                                    text = hw.studentNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.ink
                                )
                            }
                        }

                        if (hw.teacherFeedback.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.card,
                                border = BorderStroke(1.dp, ext.sageLogged.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.teacherFeedbackLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.sageLogged
                                    )
                                    Text(
                                        text = hw.teacherFeedback,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.ink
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

@Composable
fun StudentProgressScreen(
    state: NaadAppState,
    strings: NaadStrings,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == com.example.model.NaadLanguage.MR
    val student = state.currentStudent
    val studentId = student?.id ?: "stu_shilpa"
    val rawLevelOrder = if (state.isFullAccessAdmin) 7 else (student?.approvedLevelOrder ?: 3)
    val targetLevelOrder = minOf(rawLevelOrder, com.example.ui.STUDENT_MAX_ACTIVE_LEVEL_ORDER)
    val approvedLevel = state.studentActiveLevels.firstOrNull { it.levelOrder == targetLevelOrder }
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
