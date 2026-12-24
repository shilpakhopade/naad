package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.RiyaazLogEntity
import com.example.data.local.RoleDraftEntity
import com.example.data.local.StudentProfileEntity
import com.example.ui.NaadAppState
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.MicRecorderControls
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedTitle
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

@Composable
fun TeacherDashboardScreen(
    state: NaadAppState,
    strings: NaadStrings,
    onOpenHomeworkReview: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenRiyaazMgmt: () -> Unit,
    onVerifyCurriculumItem: (CurriculumItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val awaitingReview = state.homework.filter { it.status == "SUBMITTED" }
    val flaggedLogs = state.riyaazLogs.filter { it.flaggedForAttention }
    val levelRequests = state.students.filter { it.levelRequestStatus == "PENDING" }
    val pendingCompositions = state.allCurriculum.filter {
        it.pillar == "RAAG" && it.sharingTier == "TO_BE_VERIFIED" && it.contentStatus == "ACTIVE"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.teacherDashboardTitle, style = MaterialTheme.typography.headlineMedium, color = ext.ink)
                    Text(
                        text = "Assigned Roster Only · Isolated Teacher Workspace",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ManuscriptCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${state.students.size}", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                        Text("Assigned Students", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    }
                }
                ManuscriptCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${awaitingReview.size}", style = MaterialTheme.typography.displaySmall, color = ext.saffronToday)
                        Text("Homework Queue", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    }
                }
                ManuscriptCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${flaggedLogs.size + levelRequests.size}", style = MaterialTheme.typography.displaySmall, color = ext.sageLogged)
                        Text("Needs Attention", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    }
                }
            }
        }

        item {
            ManuscriptCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onOpenHomeworkReview, modifier = Modifier.weight(1f)) {
                            Text("Review Queue (${awaitingReview.size})")
                        }
                        OutlinedButton(onClick = onOpenStudents, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, ext.hairline)) {
                            Text("My Students")
                        }
                    }
                    OutlinedButton(onClick = onOpenRiyaazMgmt, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, ext.hairline)) {
                        Text("Manage Weekly Riyaaz Schedules")
                    }
                }
            }
        }

        if (pendingCompositions.isNotEmpty()) {
            item { Text("Raag Compositions To Be Verified", style = MaterialTheme.typography.titleSmall, color = ext.onCanvas) }
            items(pendingCompositions, key = { it.id }) { item ->
                ManuscriptCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.localizedTitle(state.prefs.language), style = MaterialTheme.typography.titleSmall, color = ext.ink)
                            Text("Raag · ${item.levelOrder}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                        }
                        OutlinedButton(
                            onClick = { onVerifyCurriculumItem(item) },
                            modifier = Modifier.testTag("teacher_verify_${item.id}"),
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Verified")
                        }
                    }
                }
            }
        }

        if (awaitingReview.isNotEmpty()) {
            item { Text("Submitted Homework Awaiting Review", style = MaterialTheme.typography.titleSmall, color = ext.onCanvas) }
            items(awaitingReview, key = { it.id }) { hw ->
                val stuName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
                ManuscriptCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenHomeworkReview() }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hw.title, style = MaterialTheme.typography.titleSmall, color = ext.ink)
                            Text("Student: $stuName · Due ${hw.dueDateIso}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                        }
                        StatusBadge("Submitted", ext.slateContainer, ext.slateInfo)
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherStudentsScreen(
    state: NaadAppState,
    onResolveLevelRequest: (StudentProfileEntity, Boolean) -> Unit,
    onUpdateTeacherNote: (StudentProfileEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("ALL") }
    var selectedStudentId by remember { mutableStateOf(state.students.firstOrNull()?.id) }
    var drillTab by remember { mutableIntStateOf(0) }

    val groups = listOf("ALL") + state.students.map { it.groupName }.distinct()
    val filtered = state.students.filter {
        (selectedGroup == "ALL" || it.groupName == selectedGroup) &&
            (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true))
    }
    val activeStudent = state.students.firstOrNull { it.id == selectedStudentId } ?: filtered.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ManuscriptCard {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    label = { Text("Search assigned students") },
                    singleLine = true
                )
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groups.forEach { grp ->
                    val isSelected = selectedGroup == grp
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedGroup = grp },
                        colors = naadCanvasFilterChipColors(),
                        border = naadCanvasFilterChipBorder(isSelected),
                        label = { Text(grp) }
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { stu ->
            val selected = stu.id == activeStudent?.id
            ManuscriptCard(useParchmentTint = selected) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedStudentId = stu.id }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.name, style = MaterialTheme.typography.titleMedium, color = ext.ink)
                            Text("${stu.groupName} · Level ${stu.approvedLevelOrder}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                        }
                        if (stu.levelRequestStatus == "PENDING") {
                            StatusBadge("Level ${stu.requestedLevelOrder} Req", ext.saffronContainer, ext.saffronToday)
                        }
                    }
                    if (stu.levelRequestStatus == "PENDING") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onResolveLevelRequest(stu, true) }) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve Level ${stu.requestedLevelOrder}")
                            }
                            OutlinedButton(onClick = { onResolveLevelRequest(stu, false) }, border = BorderStroke(1.dp, ext.hairline)) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Decline")
                            }
                        }
                    }
                }
            }
        }

        if (activeStudent != null) {
            item {
                HorizontalDivider(color = ext.topBarDivider)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Overview", "Riyaaz", "Homework", "Assessments").forEachIndexed { idx, title ->
                        val isSelected = drillTab == idx
                        FilterChip(
                            selected = isSelected,
                            onClick = { drillTab = idx },
                            colors = naadCanvasFilterChipColors(),
                            border = naadCanvasFilterChipBorder(isSelected),
                            label = { Text(title, maxLines = 1) }
                        )
                    }
                }
            }

            item {
                when (drillTab) {
                    0 -> {
                        var noteDraft by remember(activeStudent.id) { mutableStateOf(activeStudent.teacherNote) }
                        ManuscriptCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("${activeStudent.name} — Overview", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                                Text("Parent: ${activeStudent.parentName}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { noteDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Private Teacher Guidance Note") },
                                    minLines = 2
                                )
                                Button(onClick = { onUpdateTeacherNote(activeStudent, noteDraft) }) {
                                    Text("Save Teacher Note")
                                }
                            }
                        }
                    }
                    1 -> {
                        val logs = state.riyaazLogs.filter { it.studentId == activeStudent.id }
                        ManuscriptCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Logged Practice (${logs.size} sessions)", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                                logs.forEach { l ->
                                    Text("• ${l.dateIso}: ${l.routineTitle} — ${l.loggedSeconds / 60}m logged", style = MaterialTheme.typography.bodySmall, color = ext.ink)
                                }
                            }
                        }
                    }
                    2 -> {
                        val hws = state.homework.filter { it.studentId == activeStudent.id }
                        ManuscriptCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Homework (${hws.size})", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                                hws.forEach { h ->
                                    Text("• ${h.title} [${h.status}]", style = MaterialTheme.typography.bodySmall, color = ext.ink)
                                }
                            }
                        }
                    }
                    else -> {
                        val asmts = state.assessments.filter { it.studentId == activeStudent.id }
                        ManuscriptCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Assessments (${asmts.size})", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                                asmts.forEach { a ->
                                    Text("• ${a.title}: ${a.score}/${a.maxScore} (${a.origin})", style = MaterialTheme.typography.bodySmall, color = ext.ink)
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
fun TeacherRiyaazMgmtScreen(
    state: NaadAppState,
    strings: NaadStrings,
    teacherDrafts: List<RoleDraftEntity>,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    onStartMic: () -> Unit,
    onStopMicAndSave: (String, String, String, (AudioRecordingEntity) -> Unit) -> Unit,
    onAttachAudioUri: (String, String, String, String, (AudioRecordingEntity) -> Unit) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onSavePlan: (String, String, Int, String, String, Int, Boolean, Boolean, String, String?, String?) -> Unit,
    onRestoreDefault: (String, String, Int) -> Unit,
    onSaveLogFeedback: (RiyaazLogEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    var scope by remember { mutableStateOf("STUDENT") }
    var selectedStudent by remember { mutableStateOf(state.students.firstOrNull()?.id ?: "stu_ananya") }
    var dayOfWeek by remember { mutableIntStateOf(5) }
    val latestDraft = teacherDrafts.firstOrNull()
    var title by remember(latestDraft?.roleKey) { mutableStateOf(latestDraft?.draftTitle ?: "Bhairav Komal Swara Focus") }
    var focusSummary by remember(latestDraft?.roleKey) { mutableStateOf(latestDraft?.draftBody ?: "15m Re/Dha Andolan, 15m Ektal Bandish") }
    var targetMins by remember { mutableStateOf("30") }
    var tempOverride by remember { mutableStateOf(true) }
    var teacherNote by remember { mutableStateOf("Keep breath unhurried.") }

    val targetId = when (scope) {
        "STUDENT" -> selectedStudent
        "GROUP" -> state.students.firstOrNull { it.id == selectedStudent }?.groupName ?: "Praveshika Evening Batch"
        else -> "default"
    }
    val existingRoutine = state.routines.firstOrNull {
        it.scope == scope && it.targetId == targetId && it.dayOfWeek == dayOfWeek
    }
    var guideAudioPath by remember(scope, targetId, dayOfWeek, existingRoutine?.guideAudioPath) {
        mutableStateOf(existingRoutine?.guideAudioPath)
    }
    var guideAudioTitle by remember(scope, targetId, dayOfWeek, existingRoutine?.guideAudioTitle) {
        mutableStateOf(existingRoutine?.guideAudioTitle)
    }

    var editorExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExpandableSectionCard(
                title = "Customize Riyaaz Plan",
                summary = "Tap to edit Student / Group / Default schedule",
                expanded = editorExpanded,
                onToggle = { editorExpanded = !editorExpanded },
                leadingIcon = Icons.Filled.EditCalendar
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Priority: Student > Group > Default", style = MaterialTheme.typography.titleSmall, color = ext.ink)
                    Text("Hidden drafts persist only in Teacher workspace until published.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("STUDENT", "GROUP", "DEFAULT").forEach { s ->
                            FilterChip(selected = scope == s, onClick = { scope = s }, label = { Text(s) })
                        }
                    }

                    if (scope != "DEFAULT") {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.students.forEach { stu ->
                                FilterChip(
                                    selected = selectedStudent == stu.id,
                                    onClick = { selectedStudent = stu.id },
                                    label = { Text(if (scope == "STUDENT") stu.name else stu.groupName) }
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEachIndexed { idx, d ->
                            FilterChip(selected = dayOfWeek == idx + 1, onClick = { dayOfWeek = idx + 1 }, label = { Text(d) })
                        }
                    }

                    OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Routine Title") })
                    OutlinedTextField(value = focusSummary, onValueChange = { focusSummary = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Focus Activities") })
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = targetMins,
                            onValueChange = { targetMins = it.filter { ch -> ch.isDigit() } },
                            modifier = Modifier.width(120.dp),
                            label = { Text("Minutes") },
                            singleLine = true
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = tempOverride, onCheckedChange = { tempOverride = it })
                            Spacer(Modifier.width(6.dp))
                            Text(if (tempOverride) "Temp Override" else "Ongoing", style = MaterialTheme.typography.bodySmall, color = ext.ink)
                        }
                    }
                    OutlinedTextField(value = teacherNote, onValueChange = { teacherNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Guidance Note") })

                    HorizontalDivider(color = ext.hairline)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Reference Audio (Optional)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = ext.ink
                        )
                        Text(
                            text = "Record a short demo or attach an audio file for the student to follow.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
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
                                            contentDescription = if (isPlaying) "Stop guide audio" else "Play guide audio",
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
                                        text = guideAudioTitle ?: "Guide Audio",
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
                                            contentDescription = "Remove guide audio",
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
                            Text("Save Hidden Draft")
                        }
                        Button(
                            onClick = {
                                onSavePlan(scope, targetId, dayOfWeek, title, focusSummary, targetMins.toIntOrNull() ?: 30, tempOverride, false, teacherNote, guideAudioPath, guideAudioTitle)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("publish_teacher_riyaaz")
                        ) {
                            Text("Publish")
                        }
                    }
                    if (scope != "DEFAULT") {
                        OutlinedButton(
                            onClick = { onRestoreDefault(scope, targetId, dayOfWeek) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Text("Restore Default Template for Day $dayOfWeek")
                        }
                    }
                }
            }
        }

        item {
            Text("Riyaaz Monitoring (Logged Duration vs. Target)", style = MaterialTheme.typography.titleSmall, color = ext.onCanvas)
        }
        items(state.riyaazLogs, key = { it.id }) { log ->
            val stuName = state.students.firstOrNull { it.id == log.studentId }?.name ?: log.studentId
            var fbDraft by remember(log.id) { mutableStateOf(log.teacherFeedback) }
            ManuscriptCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$stuName · ${log.routineTitle}", style = MaterialTheme.typography.titleSmall, color = ext.ink, modifier = Modifier.weight(1f))
                        StatusBadge("${log.loggedSeconds / 60}m / ${log.targetMinutes}m", ext.sageContainer, ext.sageLogged)
                    }
                    if (log.notes.isNotBlank()) {
                        Text("Student note: ${log.notes}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = fbDraft,
                            onValueChange = { fbDraft = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Encouraging Guru feedback") },
                            singleLine = true
                        )
                        Button(onClick = { onSaveLogFeedback(log, fbDraft) }) {
                            Text("Send")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherHomeworkMgmtScreen(
    state: NaadAppState,
    playbackState: PlaybackState,
    onCreateHomework: (String, String, String, String, String) -> Unit,
    onMarkReviewed: (HomeworkEntity, String) -> Unit,
    onPublishMaterial: (String, String, Int, String, String, String) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    var selectedStudent by remember { mutableStateOf(state.students.firstOrNull()?.id ?: "stu_ananya") }
    var hwTitle by remember { mutableStateOf("") }
    var hwInstructions by remember { mutableStateOf("") }
    var sharingTier by remember { mutableStateOf("GROUP") }
    var matTitle by remember { mutableStateOf("") }
    var matBody by remember { mutableStateOf("") }
    var matPillar by remember { mutableStateOf("THEORY") }

    var assignExpanded by remember { mutableStateOf(false) }
    var shareExpanded by remember { mutableStateOf(false) }

    val submittedQueue = state.homework.filter { it.status == "SUBMITTED" }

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
                    Text("Review Queue (${submittedQueue.size} Submitted)", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                    if (submittedQueue.isEmpty()) {
                        Text("All submitted homework has been reviewed.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    } else {
                        submittedQueue.forEach { hw ->
                            val stuName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
                            var feedbackInput by remember(hw.id) { mutableStateOf("") }
                            ManuscriptCard {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("$stuName — ${hw.title}", style = MaterialTheme.typography.titleSmall, color = ext.ink)
                                    if (hw.studentNote.isNotBlank()) {
                                        Text("Student note: ${hw.studentNote}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                                    }
                                    hw.submittedRecordingPath?.let { path ->
                                        val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "t_hw_${hw.id}"
                                        OutlinedButton(
                                            onClick = { if (isPlaying) onStopAudio() else onPlayAudio("t_hw_${hw.id}", path) },
                                            border = BorderStroke(1.dp, ext.hairline)
                                        ) {
                                            Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (isPlaying) "Stop Audio" else "Play ${hw.submittedRecordingTitle ?: "Submission"}")
                                        }
                                    }
                                    OutlinedTextField(
                                        value = feedbackInput,
                                        onValueChange = { feedbackInput = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Teacher review feedback") },
                                        minLines = 2
                                    )
                                    Button(
                                        onClick = {
                                            onMarkReviewed(
                                                hw,
                                                feedbackInput.ifBlank { "Well practiced! Keep refining swara steadiness." }
                                            )
                                        },
                                        modifier = Modifier.testTag("mark_reviewed_${hw.id}")
                                    ) {
                                        Text("Mark Reviewed")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ExpandableSectionCard(
                title = "Assign New Homework",
                summary = "Create audio practice assignment for a student",
                expanded = assignExpanded,
                onToggle = { assignExpanded = !assignExpanded },
                leadingIcon = Icons.Filled.AddCircleOutline
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.students.forEach { stu ->
                            FilterChip(selected = selectedStudent == stu.id, onClick = { selectedStudent = stu.id }, label = { Text(stu.name) })
                        }
                    }
                    OutlinedTextField(value = hwTitle, onValueChange = { hwTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Homework Title") })
                    OutlinedTextField(value = hwInstructions, onValueChange = { hwInstructions = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Instructions") }, minLines = 2)
                    Button(
                        onClick = {
                            if (hwTitle.isNotBlank()) {
                                onCreateHomework(selectedStudent, hwTitle, hwInstructions.ifBlank { "Record and submit audio." }, "2026-12-26", "GROUP")
                                hwTitle = ""
                                hwInstructions = ""
                                assignExpanded = false
                            }
                        },
                        enabled = hwTitle.isNotBlank()
                    ) {
                        Text("Publish Homework (Status: Assigned)")
                    }
                }
            }
        }

        item {
            ExpandableSectionCard(
                title = "Share Supplementary Material",
                summary = "Private notes, group resources, or Public Library",
                expanded = shareExpanded,
                onToggle = { shareExpanded = !shareExpanded },
                leadingIcon = Icons.Filled.LibraryAdd
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Only Tier 3 (Public Naad Library) enters the Curriculum Admin review queue.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ONLY_ME" to "Only Me", "GROUP" to "My Students/Groups", "PUBLIC_PENDING" to "Public Naad Library").forEach { (tier, label) ->
                            FilterChip(selected = sharingTier == tier, onClick = { sharingTier = tier }, label = { Text(label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("RAAG", "THEORY", "TAALS", "CHARTS").forEach { p ->
                            FilterChip(selected = matPillar == p, onClick = { matPillar = p }, label = { Text(p) })
                        }
                    }
                    OutlinedTextField(value = matTitle, onValueChange = { matTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Material Title") })
                    OutlinedTextField(value = matBody, onValueChange = { matBody = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notes / Notation / Explanation") }, minLines = 2)
                    Button(
                        onClick = {
                            if (matTitle.isNotBlank() && matBody.isNotBlank()) {
                                onPublishMaterial(matTitle, matPillar, 3, matBody, sharingTier, "ABGMV-L3-R01")
                                matTitle = ""
                                matBody = ""
                                shareExpanded = false
                            }
                        },
                        enabled = matTitle.isNotBlank() && matBody.isNotBlank()
                    ) {
                        Text(if (sharingTier == "PUBLIC_PENDING") "Submit for Admin Review" else "Save Material")
                    }
                }
            }
        }
    }
}
