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
import com.example.data.local.HomeworkEntity
import com.example.data.local.RiyaazLogEntity
import com.example.data.local.RoleDraftEntity
import com.example.data.local.StudentProfileEntity
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.MicRecorderControls
import com.example.ui.components.StatusBadge
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

@Composable
fun TeacherStudentsScreen(
    state: NaadAppState,
    onResolveLevelRequest: (StudentProfileEntity, Boolean) -> Unit,
    onUpdateTeacherNote: (StudentProfileEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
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
                    label = { Text(if (isMr) "विद्यार्थी शोधा" else "Search assigned students") },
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
                        label = { Text(if (grp == "ALL" && isMr) "सर्व" else grp) }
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
                            Text(
                                if (isMr) "${stu.groupName} · स्तर ${stu.approvedLevelOrder}" else "${stu.groupName} · Level ${stu.approvedLevelOrder}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                        if (stu.levelRequestStatus == "PENDING") {
                            StatusBadge(
                                if (isMr) "स्तर ${stu.requestedLevelOrder} विनंती" else "Level ${stu.requestedLevelOrder} Req",
                                ext.saffronContainer,
                                ext.saffronToday
                            )
                        }
                    }
                    if (stu.levelRequestStatus == "PENDING") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onResolveLevelRequest(stu, true) }) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "स्तर ${stu.requestedLevelOrder} मंजूर करा" else "Approve Level ${stu.requestedLevelOrder}")
                            }
                            OutlinedButton(onClick = { onResolveLevelRequest(stu, false) }, border = BorderStroke(1.dp, ext.hairline)) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "नाकारा" else "Decline")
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
                    val tabTitles = if (isMr) {
                        listOf("आढावा", "रियाझ", "गृहपाठ", "मूल्यांकन")
                    } else {
                        listOf("Overview", "Riyaaz", "Homework", "Assessments")
                    }
                    tabTitles.forEachIndexed { idx, title ->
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
                                Text(
                                    if (isMr) "${activeStudent.name} — आढावा" else "${activeStudent.name} — Overview",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.ink
                                )
                                Text(
                                    if (isMr) "पालक: ${activeStudent.parentName}" else "Parent: ${activeStudent.parentName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { noteDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(if (isMr) "शिक्षकांची खाजगी मार्गदर्शन नोंद" else "Private Teacher Guidance Note") },
                                    minLines = 2
                                )
                                Button(onClick = { onUpdateTeacherNote(activeStudent, noteDraft) }) {
                                    Text(if (isMr) "नोंद जतन करा" else "Save Teacher Note")
                                }
                            }
                        }
                    }
                    1 -> {
                        val logs = state.riyaazLogs.filter { it.studentId == activeStudent.id }
                        ManuscriptCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    if (isMr) "नोंदवलेला सराव (${logs.size} सत्रे)" else "Logged Practice (${logs.size} sessions)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.ink
                                )
                                logs.forEach { l ->
                                    Text(
                                        if (isMr) "• ${l.dateIso}: ${l.routineTitle} — ${l.loggedSeconds / 60} मि. सराव" else "• ${l.dateIso}: ${l.routineTitle} — ${l.loggedSeconds / 60}m logged",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.ink
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        val hws = state.homework.filter { it.studentId == activeStudent.id }
                        ManuscriptCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    if (isMr) "गृहपाठ (${hws.size})" else "Homework (${hws.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.ink
                                )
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
                                Text(
                                    if (isMr) "मूल्यांकन (${asmts.size})" else "Assessments (${asmts.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.ink
                                )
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
    val isMr = state.prefs.language == NaadLanguage.MR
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
                title = if (isMr) "रियाझ वेळापत्रक सानुकूलित करा" else "Customize Riyaaz Plan",
                summary = if (isMr) "विद्यार्थी / गट / मूळ वेळापत्रक संपादित करण्यासाठी टॅप करा" else "Tap to edit Student / Group / Default schedule",
                expanded = editorExpanded,
                onToggle = { editorExpanded = !editorExpanded },
                leadingIcon = Icons.Filled.EditCalendar
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isMr) "प्राधान्यक्रम: विद्यार्थी > गट > मूळ" else "Priority: Student > Group > Default",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.ink
                    )
                    Text(
                        if (isMr) "प्रकाशित होईपर्यंत मसुदे फक्त शिक्षक कार्यक्षेत्रात राहतात." else "Hidden drafts persist only in Teacher workspace until published.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("STUDENT", "GROUP", "DEFAULT").forEach { s ->
                            val scopeLabel = if (isMr) {
                                when (s) {
                                    "STUDENT" -> "विद्यार्थी"
                                    "GROUP" -> "गट"
                                    else -> "मूळ"
                                }
                            } else s
                            FilterChip(selected = scope == s, onClick = { scope = s }, label = { Text(scopeLabel) })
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
                        Text(
                            text = if (isMr) "विद्यार्थ्यासाठी लहान नमुना रेकॉर्ड करा किंवा ऑडिओ फाइल जोडा." else "Record a short demo or attach an audio file for the student to follow.",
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
    val isMr = state.prefs.language == NaadLanguage.MR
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
                    Text(
                        if (isMr) "तपासणी रांग (${submittedQueue.size} सादर)" else "Review Queue (${submittedQueue.size} Submitted)",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.ink
                    )
                    if (submittedQueue.isEmpty()) {
                        Text(
                            if (isMr) "सर्व सादर गृहपाठ तपासले गेले आहेत." else "All submitted homework has been reviewed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    } else {
                        submittedQueue.forEach { hw ->
                            val stuName = state.students.firstOrNull { it.id == hw.studentId }?.name ?: hw.studentId
                            var feedbackInput by remember(hw.id) { mutableStateOf("") }
                            ManuscriptCard {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("$stuName — ${hw.title}", style = MaterialTheme.typography.titleSmall, color = ext.ink)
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
                                            border = BorderStroke(1.dp, ext.hairline)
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
                                    Button(
                                        onClick = {
                                            onMarkReviewed(
                                                hw,
                                                feedbackInput.ifBlank {
                                                    if (isMr) "उत्तम सराव! स्वरांची स्थिरता आणखी वाढवा." else "Well practiced! Keep refining swara steadiness."
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("mark_reviewed_${hw.id}")
                                    ) {
                                        Text(if (isMr) "तपासले म्हणून चिन्हांकित करा" else "Mark Reviewed")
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
                title = if (isMr) "नवीन गृहपाठ नेमा" else "Assign New Homework",
                summary = if (isMr) "विद्यार्थ्यासाठी ऑडिओ सराव गृहपाठ तयार करा" else "Create audio practice assignment for a student",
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
                    OutlinedTextField(value = hwTitle, onValueChange = { hwTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "गृहपाठाचे शीर्षक" else "Homework Title") })
                    OutlinedTextField(value = hwInstructions, onValueChange = { hwInstructions = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "सूचना" else "Instructions") }, minLines = 2)
                    Button(
                        onClick = {
                            if (hwTitle.isNotBlank()) {
                                onCreateHomework(selectedStudent, hwTitle, hwInstructions.ifBlank { if (isMr) "रेकॉर्ड करा व ऑडिओ सादर करा." else "Record and submit audio." }, "2026-12-26", "GROUP")
                                hwTitle = ""
                                hwInstructions = ""
                                assignExpanded = false
                            }
                        },
                        enabled = hwTitle.isNotBlank()
                    ) {
                        Text(if (isMr) "गृहपाठ प्रकाशित करा (नेमलेला)" else "Publish Homework (Status: Assigned)")
                    }
                }
            }
        }

        item {
            ExpandableSectionCard(
                title = if (isMr) "पूरक साहित्य सामायिक करा" else "Share Supplementary Material",
                summary = if (isMr) "खाजगी नोंदी, गट संसाधने किंवा सार्वजनिक ग्रंथालय" else "Private notes, group resources, or Public Library",
                expanded = shareExpanded,
                onToggle = { shareExpanded = !shareExpanded },
                leadingIcon = Icons.Filled.LibraryAdd
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isMr) "फक्त टियर ३ (सार्वजनिक नाद ग्रंथालय) अभ्यासक्रम व्यवस्थापकांच्या तपासणीसाठी जाते." else "Only Tier 3 (Public Naad Library) enters the Curriculum Admin review queue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val tierOptions = if (isMr) {
                            listOf("ONLY_ME" to "फक्त मी", "GROUP" to "माझे विद्यार्थी/गट", "PUBLIC_PENDING" to "सार्वजनिक नाद ग्रंथालय")
                        } else {
                            listOf("ONLY_ME" to "Only Me", "GROUP" to "My Students/Groups", "PUBLIC_PENDING" to "Public Naad Library")
                        }
                        tierOptions.forEach { (tier, label) ->
                            FilterChip(selected = sharingTier == tier, onClick = { sharingTier = tier }, label = { Text(label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("RAAG", "THEORY", "TAALS", "CHARTS").forEach { p ->
                            val pLabel = if (isMr) {
                                when (p) {
                                    "RAAG" -> "राग"
                                    "THEORY" -> "शास्त्र"
                                    "TAALS" -> "ताल"
                                    else -> "तक्ते"
                                }
                            } else p
                            FilterChip(selected = matPillar == p, onClick = { matPillar = p }, label = { Text(pLabel) })
                        }
                    }
                    OutlinedTextField(value = matTitle, onValueChange = { matTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "साहित्याचे शीर्षक" else "Material Title") })
                    OutlinedTextField(value = matBody, onValueChange = { matBody = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (isMr) "नोंदी / स्वरलिपी / स्पष्टीकरण" else "Notes / Notation / Explanation") }, minLines = 2)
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
                        Text(
                            if (sharingTier == "PUBLIC_PENDING") {
                                if (isMr) "तपासणीसाठी पाठवा" else "Submit for Admin Review"
                            } else {
                                if (isMr) "साहित्य जतन करा" else "Save Material"
                            }
                        )
                    }
                }
            }
        }
    }
}
