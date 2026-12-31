package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.RiyaazLogEntity
import com.example.data.local.RoleDraftEntity
import com.example.data.local.StudentProfileEntity
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.InviteStudentQrDialog
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.MicRecorderControls
import com.example.ui.components.StatusBadge
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

@Composable
fun TeacherStudentsScreen(
    state: NaadAppState,
    teacherEmail: String = "naadaguru@gmail.com",
    teacherName: String = "Naad Guru",
    onResolveLevelRequest: (StudentProfileEntity, Boolean) -> Unit,
    onSaveStudentDriveFolder: (StudentProfileEntity, String, String) -> Unit = { _, _, _ -> },
    onShowBanner: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    var showInviteQrDialog by remember { mutableStateOf(false) }
    var editingDriveStudent by remember { mutableStateOf<StudentProfileEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isMr) "माझे विद्यार्थी (${state.students.size})" else "My Students (${state.students.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink
                            )
                        }
                    }

                    Button(
                        onClick = { showInviteQrDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("students_invite_qr_btn")
                    ) {
                        Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isMr) "विद्यार्थ्याला QR कोड पाठवा" else "Send Invite QR Code")
                    }
                }
            }
        }

        if (state.students.isEmpty()) {
            item {
                ManuscriptCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = if (isMr) "अजून विद्यार्थी नाहीत" else "No students yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.ink
                        )
                        Text(
                            text = if (isMr) {
                                "विद्यार्थी जोडण्यासाठी वरील QR कोड पाठवा."
                            } else {
                                "Tap 'Send Invite QR Code' above to invite your students."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }
                }
            }
        } else {
            items(state.students, key = { it.id }) { stu ->
                ManuscriptCard(
                    modifier = Modifier.testTag("teacher_student_card_${stu.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stu.avatarInitials.ifBlank { stu.name.take(2).uppercase() },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stu.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (stu.email.isNotBlank()) {
                                    Text(
                                        text = stu.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            val hasDrive = stu.driveFolderId.isNotBlank()
                            IconButton(
                                onClick = { editingDriveStudent = stu },
                                modifier = Modifier.testTag("student_drive_folder_btn_${stu.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FolderShared,
                                    contentDescription = if (hasDrive) {
                                        if (isMr) "Google Drive फोल्डर बदला" else "Edit Google Drive folder"
                                    } else {
                                        if (isMr) "Google Drive फोल्डर जोडा" else "Link Google Drive folder"
                                    },
                                    tint = if (hasDrive) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            StatusBadge(
                                label = if (isMr) "स्तर ${stu.approvedLevelOrder}" else "Level ${stu.approvedLevelOrder}",
                                containerColor = ext.sageContainer,
                                contentColor = ext.sageLogged
                            )
                        }

                        if (stu.levelRequestStatus == "PENDING") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    label = if (isMr) "स्तर ${stu.requestedLevelOrder} विनंती" else "Level ${stu.requestedLevelOrder} Req",
                                    containerColor = ext.saffronContainer,
                                    contentColor = ext.saffronToday
                                )
                                Spacer(Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = { onResolveLevelRequest(stu, false) },
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isMr) "नाकारा" else "Decline")
                                }
                                Button(
                                    onClick = { onResolveLevelRequest(stu, true) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isMr) "मंजूर" else "Approve")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInviteQrDialog) {
        InviteStudentQrDialog(
            teacherEmail = teacherEmail,
            teacherName = teacherName,
            isMr = isMr,
            onDismiss = { showInviteQrDialog = false },
            onSharedResult = onShowBanner
        )
    }

    editingDriveStudent?.let { stu ->
        StudentDriveFolderDialog(
            student = stu,
            teacherEmail = teacherEmail,
            isMr = isMr,
            onDismiss = { editingDriveStudent = null },
            onSave = { folderId, folderName ->
                onSaveStudentDriveFolder(stu, folderId, folderName)
                editingDriveStudent = null
            }
        )
    }
}

@Composable
fun TeacherRiyaazMgmtScreen(
    state: NaadAppState,
    strings: NaadStrings,
    teacherDrafts: List<RoleDraftEntity>,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    initialEditorExpanded: Boolean = false,
    onStartMic: () -> Unit,
    onStopMicAndSave: (String, String, String, (AudioRecordingEntity) -> Unit) -> Unit,
    onAttachAudioUri: (String, String, String, String, (AudioRecordingEntity) -> Unit) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onSavePlan: (String, String, Int, String, String, Int, Boolean, Boolean, String, String?, String?) -> Unit,
    onRestoreDefault: (String, String, Int) -> Unit,
    onSaveLogFeedback: (RiyaazLogEntity, String) -> Unit,
    onShowBanner: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    var scope by remember { mutableStateOf("LEVEL") }
    var selectedLevel by remember { mutableIntStateOf(1) }
    var selectedStudent by remember { mutableStateOf(state.students.firstOrNull()?.id ?: "stu_shilpa") }
    var dayOfWeek by remember { mutableIntStateOf(1) }

    val targetId = when (scope) {
        "LEVEL" -> "level_$selectedLevel"
        "STUDENT" -> selectedStudent
        else -> "default"
    }
    val existingRoutine = state.routines.firstOrNull {
        it.scope == scope && it.targetId == targetId && it.dayOfWeek == dayOfWeek
    }
    val latestDraft = teacherDrafts.firstOrNull()
    var title by remember(scope, targetId, dayOfWeek, existingRoutine?.id, latestDraft?.roleKey) {
        mutableStateOf(
            existingRoutine?.title
                ?: latestDraft?.draftTitle
                ?: "L$selectedLevel · Daily Swara & Bandish Riyaaz"
        )
    }
    var focusSummary by remember(scope, targetId, dayOfWeek, existingRoutine?.id, latestDraft?.roleKey) {
        mutableStateOf(
            existingRoutine?.focusSummary
                ?: latestDraft?.draftBody
                ?: "15m Kharaj/Alankar, 15m Raag Bandish"
        )
    }
    var targetMins by remember(scope, targetId, dayOfWeek, existingRoutine?.id) {
        mutableStateOf((existingRoutine?.targetMinutes ?: 30).toString())
    }
    var tempOverride by remember(scope, targetId, dayOfWeek, existingRoutine?.id) {
        mutableStateOf(existingRoutine?.isTemporaryOverride ?: (scope == "STUDENT"))
    }
    var teacherNote by remember(scope, targetId, dayOfWeek, existingRoutine?.id) {
        mutableStateOf(existingRoutine?.teacherNote ?: "Keep breath steady and aligned to Tanpura.")
    }

    var guideAudioPath by remember(scope, targetId, dayOfWeek, existingRoutine?.guideAudioPath) {
        mutableStateOf(existingRoutine?.guideAudioPath)
    }
    var guideAudioTitle by remember(scope, targetId, dayOfWeek, existingRoutine?.guideAudioTitle) {
        mutableStateOf(existingRoutine?.guideAudioTitle)
    }

    var editorExpanded by remember(initialEditorExpanded) { mutableStateOf(initialEditorExpanded) }
    var sharePlanTitle by remember { mutableStateOf<String?>(null) }
    var sharePlanSubtitle by remember { mutableStateOf("") }
    var sharePlanMediaPath by remember { mutableStateOf<String?>(null) }
    var sharePlanMediaMime by remember { mutableStateOf("audio/*") }
    var sharePlanMediaLabel by remember { mutableStateOf("") }
    var sharePlanMessageBuilder by remember { mutableStateOf<((String?) -> String)?>(null) }

    val weeklyPreview = remember(state.routines, scope, targetId) {
        (1..7).map { day ->
            day to state.routines.firstOrNull { it.scope == scope && it.targetId == targetId && it.dayOfWeek == day }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isMr) "सराव योजना" else "Practice Plans",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = if (isMr) {
                            "सर्व ७ स्तरांसाठी योजना तयार आहेत."
                        } else {
                            "Weekly Riyaaz plans for Levels 1–7 and students."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("LEVEL", "STUDENT", "DEFAULT").forEach { s ->
                            val scopeLabel = if (isMr) {
                                when (s) {
                                    "LEVEL" -> "स्तर १–७"
                                    "STUDENT" -> "विद्यार्थी"
                                    else -> "मूळ"
                                }
                            } else {
                                when (s) {
                                    "LEVEL" -> "Levels 1–7"
                                    "STUDENT" -> "Student"
                                    else -> "Default"
                                }
                            }
                            FilterChip(
                                selected = scope == s,
                                onClick = { scope = s },
                                label = { Text(scopeLabel) },
                                modifier = Modifier.testTag("riyaaz_scope_${s.lowercase()}")
                            )
                        }
                    }

                    when (scope) {
                        "LEVEL" -> {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                (1..7).forEach { lvl ->
                                    FilterChip(
                                        selected = selectedLevel == lvl,
                                        onClick = { selectedLevel = lvl },
                                        label = { Text(if (isMr) "स्तर $lvl" else "Level $lvl") },
                                        modifier = Modifier.testTag("riyaaz_pick_level_$lvl")
                                    )
                                }
                            }
                        }
                        "STUDENT" -> {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.students.forEach { stu ->
                                    FilterChip(
                                        selected = selectedStudent == stu.id,
                                        onClick = { selectedStudent = stu.id },
                                        label = { Text(stu.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ExpandableSectionCard(
                title = if (isMr) "सराव योजना संपादित / तयार करा" else "Create / Edit Practice Plan",
                summary = if (isMr) {
                    "निवडलेल्या पातळी किंवा विद्यार्थ्यासाठी दिवसनिहाय रियाझ संपादित करा"
                } else {
                    "Tap to customize day $dayOfWeek ($scope)"
                },
                expanded = editorExpanded,
                onToggle = { editorExpanded = !editorExpanded },
                leadingIcon = Icons.Filled.EditCalendar
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isMr) "प्राधान्यक्रम: विद्यार्थी > स्तर > मूळ" else "Priority: Student > Level > Default",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.ink
                    )

                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val dayLabels = if (isMr) {
                            listOf("सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि", "रवि")
                        } else {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        }
                        dayLabels.forEachIndexed { idx, d ->
                            FilterChip(selected = dayOfWeek == idx + 1, onClick = { dayOfWeek = idx + 1 }, label = { Text(d) })
                        }
                    }

                    OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "सरावाचे शीर्षक" else "Routine Title") })
                    OutlinedTextField(value = focusSummary, onValueChange = { focusSummary = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "लक्ष्य उपक्रम" else "Focus Activities") })
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = targetMins,
                            onValueChange = { targetMins = it.filter { ch -> ch.isDigit() } },
                            modifier = Modifier.width(120.dp),
                            label = { Text(if (isMr) "मिनिटे" else "Minutes") },
                            singleLine = true
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = tempOverride, onCheckedChange = { tempOverride = it })
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (tempOverride) {
                                    if (isMr) "तात्पुरता बदल" else "Temp Override"
                                } else {
                                    if (isMr) "नियमित" else "Ongoing"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.ink
                            )
                        }
                    }
                    OutlinedTextField(value = teacherNote, onValueChange = { teacherNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "मार्गदर्शन नोंद" else "Guidance Note") })

                    HorizontalDivider(color = ext.hairline)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isMr) "संदर्भ ऑडिओ (ऐच्छिक)" else "Reference Audio (Optional)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = ext.ink
                        )
                        MicRecorderControls(
                            recordingState = recordingState,
                            strings = strings,
                            onStartRecording = onStartMic,
                            onStopRecording = {
                                onStopMicAndSave(
                                    "${title.take(24).ifBlank { "Riyaaz" }} Guide",
                                    "RIYAAZ_GUIDE",
                                    title.ifBlank { "Riyaaz" }
                                ) { saved ->
                                    guideAudioPath = saved.filePath
                                    guideAudioTitle = saved.title
                                }
                            },
                            onAttachAudioUri = { uri, pickedTitle ->
                                onAttachAudioUri(
                                    pickedTitle,
                                    "RIYAAZ_GUIDE",
                                    title.ifBlank { "Riyaaz" },
                                    uri
                                ) { saved ->
                                    guideAudioPath = saved.filePath
                                    guideAudioTitle = saved.title
                                }
                            }
                        )
                        guideAudioPath?.takeIf { it.isNotBlank() }?.let { path ->
                            val streamId = "t_riyaaz_guide_${scope}_${targetId}_$dayOfWeek"
                            val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.card,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isPlaying) onStopAudio() else onPlayAudio(streamId, path)
                                        },
                                        modifier = Modifier.testTag("preview_teacher_riyaaz_guide")
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlaying) {
                                                if (isMr) "मार्गदर्शन ऑडिओ थांबवा" else "Stop guide audio"
                                            } else {
                                                if (isMr) "मार्गदर्शन ऑडिओ ऐका" else "Play guide audio"
                                            },
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = guideAudioTitle ?: if (isMr) "मार्गदर्शन ऑडिओ" else "Guide Audio",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (isPlaying) onStopAudio()
                                            guideAudioPath = null
                                            guideAudioTitle = null
                                        },
                                        modifier = Modifier.testTag("remove_teacher_riyaaz_guide")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = if (isMr) "मार्गदर्शन ऑडिओ काढा" else "Remove guide audio",
                                            tint = ext.secondaryInk
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onSavePlan(scope, targetId, dayOfWeek, title, focusSummary, targetMins.toIntOrNull() ?: 30, tempOverride, true, teacherNote, guideAudioPath, guideAudioTitle)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_teacher_riyaaz_draft"),
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Text(if (isMr) "मसुदा जतन करा" else "Save Hidden Draft")
                        }
                        Button(
                            onClick = {
                                onSavePlan(scope, targetId, dayOfWeek, title, focusSummary, targetMins.toIntOrNull() ?: 30, tempOverride, false, teacherNote, guideAudioPath, guideAudioTitle)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("publish_teacher_riyaaz")
                        ) {
                            Text(if (isMr) "प्रकाशित करा" else "Publish")
                        }
                    }
                    if (scope != "DEFAULT") {
                        OutlinedButton(
                            onClick = { onRestoreDefault(scope, targetId, dayOfWeek) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Text(if (isMr) "दिवस $dayOfWeek साठी मूळ वेळापत्रक पुनर्संचयित करा" else "Restore Default Template for Day $dayOfWeek")
                        }
                    }
                }
            }
        }

        // Preloaded 7-Day Schedule Browser for selected Scope / Level
        item {
            val scopeDisplayLabel = when (scope) {
                "LEVEL" -> if (isMr) "स्तर $selectedLevel" else "Level $selectedLevel"
                "STUDENT" -> state.students.firstOrNull { it.id == selectedStudent }?.name ?: (if (isMr) "विद्यार्थी" else "Student")
                else -> if (isMr) "मूळ योजना" else "Default Plan"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (scope == "LEVEL") {
                        if (isMr) "स्तर $selectedLevel साप्ताहिक वेळापत्रक (सोम–रवि)" else "Level $selectedLevel Weekly Plan (Mon–Sun)"
                    } else {
                        if (isMr) "साप्ताहिक वेळापत्रक ($scopeDisplayLabel)" else "Weekly Schedule ($scopeDisplayLabel)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.onCanvas,
                    modifier = Modifier.weight(1f)
                )
                WhatsAppShareIconButton(
                    contentDescription = if (isMr) "संपूर्ण योजना WhatsApp वर पाठवा" else "Share weekly plan on WhatsApp",
                    onClick = {
                        sharePlanTitle = if (isMr) "$scopeDisplayLabel साप्ताहिक योजना" else "$scopeDisplayLabel Weekly Plan"
                        sharePlanSubtitle = if (isMr) "सोम–रवि सराव" else "Mon–Sun Practice"
                        sharePlanMediaPath = null
                        sharePlanMediaMime = "text/plain"
                        sharePlanMediaLabel = ""
                        sharePlanMessageBuilder = { studentName ->
                            buildWhatsAppWeeklyPlanMessage(
                                scopeLabel = scopeDisplayLabel,
                                weeklyPlan = weeklyPreview,
                                studentName = studentName,
                                isMr = isMr
                            )
                        }
                    },
                    modifier = Modifier.testTag("riyaaz_share_weekly_whatsapp_btn")
                )
            }
        }
        items(weeklyPreview, key = { "wk_${scope}_${targetId}_${it.first}" }) { (dayNum, routine) ->
            val dayName = if (isMr) {
                listOf("सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार", "रविवार")[dayNum - 1]
            } else {
                listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")[dayNum - 1]
            }
            val scopeDisplayLabel = when (scope) {
                "LEVEL" -> if (isMr) "स्तर $selectedLevel" else "Level $selectedLevel"
                "STUDENT" -> state.students.firstOrNull { it.id == selectedStudent }?.name ?: (if (isMr) "विद्यार्थी" else "Student")
                else -> if (isMr) "मूळ योजना" else "Default Plan"
            }
            ManuscriptCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            dayOfWeek = dayNum
                            editorExpanded = true
                        }
                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (routine != null) "$dayName · ${routine.title}" else "$dayName · " + (if (isMr) "मूळ वेळापत्रक लागू" else "Inherits default plan"),
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.ink
                        )
                        if (routine != null) {
                            Text(
                                text = routine.focusSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    StatusBadge(
                        label = "${routine?.targetMinutes ?: 30}m",
                        containerColor = if (routine != null) ext.sageContainer else ext.tint,
                        contentColor = if (routine != null) ext.sageLogged else ext.secondaryInk
                    )
                    if (routine != null) {
                        WhatsAppShareIconButton(
                            contentDescription = if (isMr) "WhatsApp वर पाठवा" else "Share on WhatsApp",
                            onClick = {
                                val audioPath = routine.guideAudioPath?.takeIf { it.isNotBlank() }
                                sharePlanTitle = routine.title
                                sharePlanSubtitle = "$scopeDisplayLabel · $dayName"
                                sharePlanMediaPath = audioPath
                                sharePlanMediaMime = audioPath?.let { inferShareMimeType(it, "audio/*") } ?: "text/plain"
                                sharePlanMediaLabel = if (isMr) "मार्गदर्शन ऑडिओ जोडा" else "Attach Guide Audio"
                                sharePlanMessageBuilder = { studentName ->
                                    buildWhatsAppPracticePlanMessage(
                                        scopeLabel = scopeDisplayLabel,
                                        dayName = dayName,
                                        routine = routine,
                                        studentName = studentName,
                                        isMr = isMr
                                    )
                                }
                            },
                            modifier = Modifier.testTag("riyaaz_share_day_${dayNum}_whatsapp_btn")
                        )
                    }
                }
            }
        }

        item {
            Text(
                if (isMr) "रियाझ निरीक्षण (सराव वेळ व लक्ष्य)" else "Riyaaz Monitoring (Logged Duration vs. Target)",
                style = MaterialTheme.typography.titleSmall,
                color = ext.onCanvas
            )
        }
        items(state.riyaazLogs, key = { it.id }) { log ->
            val stuName = state.students.firstOrNull { it.id == log.studentId }?.name ?: log.studentId
            var fbDraft by remember(log.id) { mutableStateOf(log.teacherFeedback) }
            ManuscriptCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$stuName · ${log.routineTitle}", style = MaterialTheme.typography.titleSmall, color = ext.ink, modifier = Modifier.weight(1f))
                        StatusBadge(
                            if (isMr) "${log.loggedSeconds / 60} मि. / ${log.targetMinutes} मि." else "${log.loggedSeconds / 60}m / ${log.targetMinutes}m",
                            ext.sageContainer,
                            ext.sageLogged
                        )
                    }
                    if (log.notes.isNotBlank()) {
                        Text(
                            if (isMr) "विद्यार्थी नोंद: ${log.notes}" else "Student note: ${log.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = fbDraft,
                            onValueChange = { fbDraft = it },
                            modifier = Modifier.weight(1f),
                            label = { Text(if (isMr) "शिक्षकांचा अभिप्राय" else "Teacher feedback") },
                            singleLine = true
                        )
                        Button(onClick = { onSaveLogFeedback(log, fbDraft) }) {
                            Text(if (isMr) "पाठवा" else "Send")
                        }
                    }
                }
            }
        }
    }

    val activeShareTitle = sharePlanTitle
    val activeShareBuilder = sharePlanMessageBuilder
    if (activeShareTitle != null && activeShareBuilder != null) {
        WhatsAppContentShareDialog(
            contentTitle = activeShareTitle,
            subtitle = sharePlanSubtitle,
            students = state.students,
            mediaPath = sharePlanMediaPath,
            mediaMimeType = sharePlanMediaMime,
            mediaLabel = sharePlanMediaLabel,
            isMr = isMr,
            buildInitialMessage = activeShareBuilder,
            onDismiss = {
                sharePlanTitle = null
                sharePlanMessageBuilder = null
            },
            onSharedResult = onShowBanner
        )
    }
}

@Composable
fun TeacherHomeworkMgmtScreen(
    state: NaadAppState,
    playbackState: PlaybackState,
    teacherEmail: String = "naadaguru@gmail.com",
    onCreateHomework: (String, String, String, String, String) -> Unit,
    onMarkSubmittedExternally: (HomeworkEntity, String, String) -> Unit = { _, _, _ -> },
    onAttachDriveSubmission: (HomeworkEntity, String?, String, String) -> Unit = { _, _, _, _ -> },
    onSaveStudentDriveFolder: (StudentProfileEntity, String, String) -> Unit = { _, _, _ -> },
    onMarkReviewed: (HomeworkEntity, String) -> Unit,
    onPublishMaterial: (String, String, Int, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onOpenContentStudio: (ContentStudioMode) -> Unit = {},
    onShowBanner: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    var showAssignDialog by remember { mutableStateOf(false) }
    var showDriveSyncDialog by remember { mutableStateOf(false) }
    var driveSyncStudentId by remember { mutableStateOf<String?>(null) }
    var reviewingHomework by remember { mutableStateOf<HomeworkEntity?>(null) }
    var sharingHomework by remember { mutableStateOf<HomeworkEntity?>(null) }
    var markingSubmittedHomework by remember { mutableStateOf<HomeworkEntity?>(null) }

    val availableRaags = remember(state.allCurriculum) {
        state.allCurriculum.filter { it.pillar == "RAAG" && it.subType == "RAAG_COMPLETE" && it.contentStatus == "ACTIVE" }
    }
    val submittedQueue = remember(state.homework) { state.homework.filter { it.status == "SUBMITTED" } }
    val pendingList = remember(state.homework) { state.homework.filter { it.status == "ASSIGNED" } }
    val reviewedList = remember(state.homework) { state.homework.filter { it.status == "REVIEWED" } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Quick Create Bar
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isMr) "गृहपाठ केंद्र" else "Homework Center",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink
                            )
                            Text(
                                text = if (isMr) {
                                    "${submittedQueue.size} सादर · ${pendingList.size} प्रलंबित · ${reviewedList.size} तपासलेले"
                                } else {
                                    "${submittedQueue.size} to review · ${pendingList.size} pending · ${reviewedList.size} reviewed"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAssignDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hw_center_assign_btn")
                        ) {
                            Icon(Icons.Filled.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isMr) "गृहपाठ द्या" else "Assign Homework")
                        }
                        OutlinedButton(
                            onClick = {
                                driveSyncStudentId = null
                                showDriveSyncDialog = true
                            },
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hw_center_drive_sync_btn")
                        ) {
                            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isMr) "Drive सिंक" else "Sync Drive")
                        }
                    }
                }
            }
        }

        // Review Queue (Submitted)
        item {
            Text(
                text = if (isMr) "तपासणी रांग (${submittedQueue.size})" else "Review Queue (${submittedQueue.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ext.onCanvas
            )
        }
        if (submittedQueue.isEmpty()) {
            item {
                ManuscriptCard {
                    Text(
                        text = if (isMr) "सर्व सादर गृहपाठ तपासले गेले आहेत." else "All submitted homework has been reviewed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryInk,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(submittedQueue, key = { "sub_${it.id}" }) { hw ->
                val stuName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
                var feedbackInput by remember(hw.id) { mutableStateOf("") }
                ManuscriptCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$stuName — ${hw.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = ext.ink)
                                Text(
                                    if (isMr) "अंतिम दिनांक: ${hw.dueDateIso}" else "Due ${hw.dueDateIso}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                            }
                            StatusBadge(
                                label = if (isMr) "सादर" else "Submitted",
                                containerColor = ext.slateContainer,
                                contentColor = ext.slateInfo
                            )
                        }
                        if (hw.studentNote.isNotBlank()) {
                            Text(
                                if (isMr) "विद्यार्थी नोंद: ${hw.studentNote}" else "Student note: ${hw.studentNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                        hw.submittedRecordingPath?.let { path ->
                            val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "t_hw_${hw.id}"
                            OutlinedButton(
                                onClick = { if (isPlaying) onStopAudio() else onPlayAudio("t_hw_${hw.id}", path) },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isPlaying) {
                                        if (isMr) "ऑडिओ थांबवा" else "Stop Audio"
                                    } else {
                                        if (isMr) "${hw.submittedRecordingTitle ?: "सादरीकरण"} ऐका" else "Play ${hw.submittedRecordingTitle ?: "Submission"}"
                                    }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = feedbackInput,
                            onValueChange = { feedbackInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isMr) "शिक्षक तपासणी अभिप्राय" else "Teacher review feedback") },
                            minLines = 2
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            OutlinedButton(
                                onClick = { sharingHomework = hw },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hw_mgmt_whatsapp_${hw.id}")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WhatsApp")
                            }
                            Button(
                                onClick = {
                                    onMarkReviewed(
                                        hw,
                                        feedbackInput.ifBlank {
                                            if (isMr) "उत्तम सराव! स्वरांची स्थिरता आणखी वाढवा." else "Well practiced! Keep refining swara steadiness."
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mark_reviewed_${hw.id}")
                            ) {
                                Text(if (isMr) "तपासले म्हणून चिन्हांकित करा" else "Mark Reviewed")
                            }
                        }
                    }
                }
            }
        }

        // Assigned & Reviewed Homework with WhatsApp Share
        if (pendingList.isNotEmpty() || reviewedList.isNotEmpty()) {
            item {
                Text(
                    text = if (isMr) "नेमलेला व तपासलेला गृहपाठ" else "Assigned & Reviewed Homework",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.onCanvas
                )
            }
            items(pendingList + reviewedList, key = { "all_${it.id}" }) { hw ->
                val stuName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
                val isReviewed = hw.status == "REVIEWED"
                ManuscriptCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("$stuName — ${hw.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = ext.ink)
                                Text(
                                    if (isMr) "अंतिम दिनांक: ${hw.dueDateIso}" else "Due ${hw.dueDateIso}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                            }
                            StatusBadge(
                                label = if (isReviewed) (if (isMr) "तपासलेले" else "Reviewed") else (if (isMr) "प्रलंबित" else "Pending"),
                                containerColor = if (isReviewed) ext.sageContainer else ext.saffronContainer,
                                contentColor = if (isReviewed) ext.sageLogged else ext.saffronToday
                            )
                        }
                        if (hw.instructions.isNotBlank()) {
                            Text(hw.instructions, style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                        }
                        if (hw.teacherFeedback.isNotBlank()) {
                            Text(
                                if (isMr) "अभिप्राय: ${hw.teacherFeedback}" else "Feedback: ${hw.teacherFeedback}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.sageLogged
                            )
                        }
                        val stuProfile = state.students.firstOrNull { it.id == hw.studentId }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isReviewed && stuProfile != null && stuProfile.driveFolderId.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        driveSyncStudentId = stuProfile.id
                                        showDriveSyncDialog = true
                                    },
                                    modifier = Modifier.testTag("hw_mgmt_drive_sync_${hw.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudSync,
                                        contentDescription = if (isMr) "Drive मधून तपासा" else "Sync from Drive",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { sharingHomework = hw },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hw_mgmt_whatsapp_${hw.id}")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WhatsApp")
                            }
                            if (!isReviewed) {
                                Button(
                                    onClick = { markingSubmittedHomework = hw },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hw_mgmt_mark_submitted_${hw.id}")
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isMr) "सादर नोंदवा" else "Mark Submitted")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { reviewingHomework = hw },
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isMr) "अभिप्राय बदला" else "Edit Review")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAssignDialog) {
        AssignHomeworkDialog(
            students = state.students,
            availableRaags = availableRaags,
            isMr = isMr,
            onDismiss = { showAssignDialog = false },
            onAssign = { targetIds, title, instructions, dueDate ->
                targetIds.forEach { stuId ->
                    onCreateHomework(stuId, title, instructions, dueDate, "GROUP")
                }
                showAssignDialog = false
            },
            onAssignAndShareWhatsApp = { stuId, title, instructions, dueDate ->
                onCreateHomework(stuId, title, instructions, dueDate, "GROUP")
                showAssignDialog = false
                sharingHomework = HomeworkEntity(
                    id = "hw_share_${System.currentTimeMillis()}",
                    studentId = stuId,
                    title = title,
                    instructions = instructions,
                    dueDateIso = dueDate,
                    status = "ASSIGNED",
                    draftRecordingPath = null,
                    draftRecordingTitle = null,
                    submittedRecordingPath = null,
                    submittedRecordingTitle = null,
                    studentNote = "",
                    teacherFeedback = "",
                    sharingTier = "GROUP",
                    createdAtMs = System.currentTimeMillis()
                )
            }
        )
    }

    reviewingHomework?.let { hw ->
        val studentName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
        HomeworkReviewDialog(
            homework = hw,
            studentName = studentName,
            isMr = isMr,
            playbackState = playbackState,
            onPlayAudio = onPlayAudio,
            onStopAudio = onStopAudio,
            onDismiss = { reviewingHomework = null },
            onSubmitReview = { fb ->
                onMarkReviewed(hw, fb)
                reviewingHomework = null
            }
        )
    }

    sharingHomework?.let { hw ->
        val student = state.students.firstOrNull { it.id == hw.studentId }
        WhatsAppHomeworkShareDialog(
            homework = hw,
            student = student,
            availableRaags = availableRaags,
            isMr = isMr,
            onDismiss = { sharingHomework = null },
            onSharedResult = onShowBanner
        )
    }

    markingSubmittedHomework?.let { hw ->
        val studentName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
        MarkSubmittedExternalDialog(
            homework = hw,
            studentName = studentName,
            isMr = isMr,
            onDismiss = { markingSubmittedHomework = null },
            onConfirm = { channel, note ->
                onMarkSubmittedExternally(hw, channel, note)
                markingSubmittedHomework = null
            }
        )
    }

    if (showDriveSyncDialog) {
        TeacherDriveSyncDialog(
            students = state.students,
            homework = state.homework,
            playbackState = playbackState,
            teacherEmail = teacherEmail,
            isMr = isMr,
            initialFilterStudentId = driveSyncStudentId,
            onPlayAudio = onPlayAudio,
            onStopAudio = onStopAudio,
            onSaveStudentFolder = onSaveStudentDriveFolder,
            onAttachDriveSubmission = { hw, path, title, note ->
                onAttachDriveSubmission(hw, path, title, note)
                showDriveSyncDialog = false
            },
            onShowBanner = onShowBanner,
            onDismiss = { showDriveSyncDialog = false }
        )
    }
}
