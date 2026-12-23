package com.example.ui.teacher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.data.local.HomeworkEntity
import com.example.data.local.StudentProfileEntity
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class HomeworkStatusFilter(val statusKey: String?) {
    ALL(null),
    PENDING("ASSIGNED"),
    SUBMITTED("SUBMITTED"),
    REVIEWED("REVIEWED");

    fun label(isMr: Boolean): String = when (this) {
        ALL -> if (isMr) "सर्व" else "All"
        PENDING -> if (isMr) "प्रलंबित" else "Pending"
        SUBMITTED -> if (isMr) "सादर" else "Submitted"
        REVIEWED -> if (isMr) "तपासलेले" else "Reviewed"
    }
}

private data class StudentHomeworkGroup(
    val studentId: String,
    val student: StudentProfileEntity?,
    val items: List<HomeworkEntity>
)

@Composable
fun TeacherDashboardScreen(
    state: NaadAppState,
    strings: NaadStrings,
    onOpenHomeworkReview: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenRiyaazMgmt: () -> Unit,
    onOpenAssessments: () -> Unit = {},
    playbackState: PlaybackState = PlaybackState(),
    onPlayAudio: (String, String) -> Unit = { _, _ -> },
    onStopAudio: () -> Unit = {},
    onMarkReviewed: (HomeworkEntity, String) -> Unit = { _, _ -> },
    onCreateHomework: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR

    var statusFilter by remember { mutableStateOf(HomeworkStatusFilter.ALL) }
    var selectedStudentFilterId by remember { mutableStateOf<String?>(null) }
    var studentDropdownExpanded by remember { mutableStateOf(false) }

    // Auto-expand students who have Submitted homework once data loads
    var didAutoExpand by remember { mutableStateOf(false) }
    var expandedStudentIds by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(state.homework) {
        if (!didAutoExpand && state.homework.isNotEmpty()) {
            expandedStudentIds = state.homework
                .filter { it.status == "SUBMITTED" }
                .map { it.studentId }
                .toSet()
            didAutoExpand = true
        }
    }
    var expandedHomeworkIds by remember { mutableStateOf(setOf<String>()) }

    var reviewingHomework by remember { mutableStateOf<HomeworkEntity?>(null) }
    var fabMenuExpanded by remember { mutableStateOf(false) }
    var showAssignHomeworkDialog by remember { mutableStateOf(false) }

    val pendingCount = remember(state.homework) { state.homework.count { it.status == "ASSIGNED" } }
    val submittedCount = remember(state.homework) { state.homework.count { it.status == "SUBMITTED" } }
    val reviewedCount = remember(state.homework) { state.homework.count { it.status == "REVIEWED" } }

    val filteredHomework = remember(state.homework, statusFilter, selectedStudentFilterId) {
        state.homework.filter { hw ->
            val matchesStatus = statusFilter.statusKey == null || hw.status == statusFilter.statusKey
            val matchesStudent = selectedStudentFilterId == null || hw.studentId == selectedStudentFilterId
            matchesStatus && matchesStudent
        }.sortedWith(
            compareBy<HomeworkEntity> {
                when (it.status) {
                    "SUBMITTED" -> 0
                    "ASSIGNED" -> 1
                    else -> 2
                }
            }.thenBy { it.dueDateIso }
        )
    }

    val groupedByStudent = remember(filteredHomework, state.students) {
        val grouped = filteredHomework.groupBy { it.studentId }
        val orderedIds = state.students.map { it.id }.filter { grouped.containsKey(it) } +
            grouped.keys.filter { id -> state.students.none { it.id == id } }
        orderedIds.map { studentId ->
            StudentHomeworkGroup(
                studentId = studentId,
                student = state.students.firstOrNull { it.id == studentId },
                items = grouped[studentId].orEmpty()
            )
        }.sortedByDescending { grp -> grp.items.count { it.status == "SUBMITTED" } }
    }

    val selectedStudentLabel = remember(selectedStudentFilterId, state.students, isMr) {
        if (selectedStudentFilterId == null) {
            if (isMr) "सर्व विद्यार्थी" else "All Students"
        } else {
            state.students.firstOrNull { it.id == selectedStudentFilterId }?.name
                ?: (if (isMr) "विद्यार्थी" else "Student")
        }
    }

    val toggleStatusFilter: (HomeworkStatusFilter) -> Unit = { target ->
        statusFilter = if (statusFilter == target) HomeworkStatusFilter.ALL else target
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact 1-Row KPI Strip (Students | Pending | Submitted | Reviewed)
            item {
                CompactKpiStrip(
                    studentsCount = state.students.size,
                    pendingCount = pendingCount,
                    submittedCount = submittedCount,
                    reviewedCount = reviewedCount,
                    activeFilter = statusFilter,
                    isMr = isMr,
                    onClickStudents = onOpenStudents,
                    onClickPending = { toggleStatusFilter(HomeworkStatusFilter.PENDING) },
                    onClickSubmitted = { toggleStatusFilter(HomeworkStatusFilter.SUBMITTED) },
                    onClickReviewed = { toggleStatusFilter(HomeworkStatusFilter.REVIEWED) }
                )
            }

            // Single Clean Filter Row (Status Tabs without duplicate counts + Student Dropdown)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeworkStatusFilter.entries.forEach { filter ->
                            val selected = statusFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { statusFilter = filter },
                                colors = naadCanvasFilterChipColors(),
                                border = naadCanvasFilterChipBorder(selected),
                                label = { Text(text = filter.label(isMr), maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("teacher_filter_${filter.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isMr) "विद्यार्थ्यांनुसार गृहपाठ" else "Student-wise Homework",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.onCanvas
                        )

                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.card,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { studentDropdownExpanded = true }
                                    .testTag("teacher_student_filter_dropdown")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FilterList,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = selectedStudentLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 148.dp)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = if (isMr) "विद्यार्थी निवडा" else "Filter by student",
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = studentDropdownExpanded,
                                onDismissRequest = { studentDropdownExpanded = false },
                                modifier = Modifier
                                    .background(ext.card)
                                    .widthIn(min = 210.dp)
                            ) {
                                val allSelected = selectedStudentFilterId == null
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isMr) "सर्व विद्यार्थी" else "All Students",
                                            fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (allSelected) MaterialTheme.colorScheme.primary else ext.ink
                                        )
                                    },
                                    trailingIcon = if (allSelected) {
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
                                        selectedStudentFilterId = null
                                        studentDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("teacher_student_filter_all")
                                )
                                state.students.forEach { stu ->
                                    val selected = selectedStudentFilterId == stu.id
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stu.name,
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
                                            selectedStudentFilterId = stu.id
                                            // Expand the chosen student automatically for quick inspection
                                            expandedStudentIds = expandedStudentIds + stu.id
                                            studentDropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("teacher_student_filter_${stu.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible Student Accordion Homework List
            if (groupedByStudent.isEmpty()) {
                item {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Assignment,
                                contentDescription = null,
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (isMr) {
                                    "या फिल्टरमध्ये गृहपाठ उपलब्ध नाही."
                                } else {
                                    "No homework matches this filter."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk,
                                textAlign = TextAlign.Center
                            )
                            if (statusFilter != HomeworkStatusFilter.ALL || selectedStudentFilterId != null) {
                                OutlinedButton(
                                    onClick = {
                                        statusFilter = HomeworkStatusFilter.ALL
                                        selectedStudentFilterId = null
                                    },
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (isMr) "सर्व दाखवा" else "Show All")
                                }
                            }
                        }
                    }
                }
            } else {
                items(groupedByStudent, key = { it.studentId }) { group ->
                    val isGroupExpanded = expandedStudentIds.contains(group.studentId) ||
                        statusFilter != HomeworkStatusFilter.ALL ||
                        selectedStudentFilterId != null
                    StudentHomeworkAccordionCard(
                        group = group,
                        isMr = isMr,
                        groupExpanded = isGroupExpanded,
                        onToggleGroup = {
                            expandedStudentIds = if (expandedStudentIds.contains(group.studentId)) {
                                expandedStudentIds - group.studentId
                            } else {
                                expandedStudentIds + group.studentId
                            }
                        },
                        expandedHomeworkIds = expandedHomeworkIds,
                        playbackState = playbackState,
                        onToggleHomework = { hwId ->
                            expandedHomeworkIds = if (expandedHomeworkIds.contains(hwId)) {
                                expandedHomeworkIds - hwId
                            } else {
                                expandedHomeworkIds + hwId
                            }
                        },
                        onPlayAudio = onPlayAudio,
                        onStopAudio = onStopAudio,
                        onOpenReview = { hw -> reviewingHomework = hw }
                    )
                }
            }
        }

        // Dim scrim when FAB speed-dial is open
        AnimatedVisibility(
            visible = fabMenuExpanded,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { fabMenuExpanded = false }
            )
        }

        // Single '+' Speed-Dial FAB for Assign Homework & Create Practice Plan
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(
                visible = fabMenuExpanded,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpeedDialOptionPill(
                        label = if (isMr) "सराव योजना तयार करा" else "Create Practice Plan",
                        icon = Icons.Filled.EditCalendar,
                        onClick = {
                            fabMenuExpanded = false
                            onOpenRiyaazMgmt()
                        },
                        testTag = "teacher_fab_create_practice_plan"
                    )
                    SpeedDialOptionPill(
                        label = if (isMr) "गृहपाठ द्या" else "Assign Homework",
                        icon = Icons.Filled.Assignment,
                        onClick = {
                            fabMenuExpanded = false
                            showAssignHomeworkDialog = true
                        },
                        testTag = "teacher_fab_assign_homework"
                    )
                }
            }

            val iconRotation by animateFloatAsState(
                targetValue = if (fabMenuExpanded) 45f else 0f,
                label = "fab_rotation"
            )
            FloatingActionButton(
                onClick = { fabMenuExpanded = !fabMenuExpanded },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("teacher_assign_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = if (fabMenuExpanded) {
                        if (isMr) "मेनू बंद करा" else "Close assign menu"
                    } else {
                        if (isMr) "गृहपाठ किंवा सराव योजना द्या" else "Assign homework or practice plan"
                    },
                    modifier = Modifier.rotate(iconRotation)
                )
            }
        }
    }

    if (showAssignHomeworkDialog) {
        AssignHomeworkDialog(
            students = state.students,
            isMr = isMr,
            onDismiss = { showAssignHomeworkDialog = false },
            onAssign = { targetStudentIds, title, instructions, dueDate ->
                targetStudentIds.forEach { stuId ->
                    onCreateHomework(stuId, title, instructions, dueDate, "GROUP")
                }
                showAssignHomeworkDialog = false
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
            onSubmitReview = { feedback ->
                onMarkReviewed(hw, feedback)
                reviewingHomework = null
            }
        )
    }
}

@Composable
private fun CompactKpiStrip(
    studentsCount: Int,
    pendingCount: Int,
    submittedCount: Int,
    reviewedCount: Int,
    activeFilter: HomeworkStatusFilter,
    isMr: Boolean,
    onClickStudents: () -> Unit,
    onClickPending: () -> Unit,
    onClickSubmitted: () -> Unit,
    onClickReviewed: () -> Unit
) {
    val ext = NaadTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.card,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KpiStripCell(
                value = studentsCount,
                label = if (isMr) "विद्यार्थी" else "Students",
                accentColor = MaterialTheme.colorScheme.primary,
                isActive = false,
                onClick = onClickStudents,
                testTag = "teacher_stat_students",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                modifier = Modifier.height(34.dp),
                color = ext.hairline
            )
            KpiStripCell(
                value = pendingCount,
                label = if (isMr) "प्रलंबित" else "Pending",
                accentColor = ext.saffronToday,
                isActive = activeFilter == HomeworkStatusFilter.PENDING,
                onClick = onClickPending,
                testTag = "teacher_stat_pending",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                modifier = Modifier.height(34.dp),
                color = ext.hairline
            )
            KpiStripCell(
                value = submittedCount,
                label = if (isMr) "सादर" else "Submitted",
                accentColor = ext.slateInfo,
                isActive = activeFilter == HomeworkStatusFilter.SUBMITTED,
                onClick = onClickSubmitted,
                testTag = "teacher_stat_submitted",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                modifier = Modifier.height(34.dp),
                color = ext.hairline
            )
            KpiStripCell(
                value = reviewedCount,
                label = if (isMr) "तपासलेले" else "Reviewed",
                accentColor = ext.sageLogged,
                isActive = activeFilter == HomeworkStatusFilter.REVIEWED,
                onClick = onClickReviewed,
                testTag = "teacher_stat_reviewed",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KpiStripCell(
    value: Int,
    label: String,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    Column(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clickable(onClick = onClick)
            .background(if (isActive) accentColor.copy(alpha = 0.08f) else Color.Transparent)
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) ext.ink else ext.secondaryInk,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SpeedDialOptionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = NaadTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.card,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = ext.ink,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudentHomeworkAccordionCard(
    group: StudentHomeworkGroup,
    isMr: Boolean,
    groupExpanded: Boolean,
    onToggleGroup: () -> Unit,
    expandedHomeworkIds: Set<String>,
    playbackState: PlaybackState,
    onToggleHomework: (String) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onOpenReview: (HomeworkEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val displayName = group.student?.name ?: group.studentId
    val initials = group.student?.avatarInitials?.ifBlank { null }
        ?: displayName.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "S" }

    val pendingCnt = group.items.count { it.status == "ASSIGNED" }
    val submittedCnt = group.items.count { it.status == "SUBMITTED" }
    val reviewedCnt = group.items.count { it.status == "REVIEWED" }

    ManuscriptCard(
        modifier = Modifier.testTag("teacher_student_group_${group.studentId}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Distinct Collapsible Student Header Band
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.tint)
                    .clickable(onClick = onToggleGroup)
                    .heightIn(min = 66.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("teacher_student_header_${group.studentId}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Compact colored mini count chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pendingCnt > 0) {
                            MiniStatusCount(
                                count = pendingCnt,
                                label = if (isMr) "प्रलंबित" else "Pending",
                                containerColor = ext.saffronContainer,
                                contentColor = ext.saffronToday
                            )
                        }
                        if (submittedCnt > 0) {
                            MiniStatusCount(
                                count = submittedCnt,
                                label = if (isMr) "सादर" else "Submitted",
                                containerColor = ext.slateContainer,
                                contentColor = ext.slateInfo
                            )
                        }
                        if (reviewedCnt > 0) {
                            MiniStatusCount(
                                count = reviewedCnt,
                                label = if (isMr) "तपासलेले" else "Reviewed",
                                containerColor = ext.sageContainer,
                                contentColor = ext.sageLogged
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (groupExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (groupExpanded) "Collapse student" else "Expand student",
                    tint = ext.ink,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Student's Homework Items
            AnimatedVisibility(
                visible = groupExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    )
                    group.items.forEachIndexed { idx, hw ->
                        if (idx > 0) {
                            HorizontalDivider(color = ext.hairline)
                        }
                        ExpandableHomeworkRow(
                            homework = hw,
                            isMr = isMr,
                            expanded = expandedHomeworkIds.contains(hw.id),
                            playbackState = playbackState,
                            onToggle = { onToggleHomework(hw.id) },
                            onPlayAudio = onPlayAudio,
                            onStopAudio = onStopAudio,
                            onOpenReview = { onOpenReview(hw) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatusCount(
    count: Int,
    label: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = "$count $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ExpandableHomeworkRow(
    homework: HomeworkEntity,
    isMr: Boolean,
    expanded: Boolean,
    playbackState: PlaybackState,
    onToggle: () -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onOpenReview: () -> Unit
) {
    val ext = NaadTheme.colors
    val statusLabel = when (homework.status) {
        "SUBMITTED" -> if (isMr) "सादर" else "Submitted"
        "REVIEWED" -> if (isMr) "तपासलेले" else "Reviewed"
        else -> if (isMr) "प्रलंबित" else "Pending"
    }
    val statusContainer = when (homework.status) {
        "SUBMITTED" -> ext.slateContainer
        "REVIEWED" -> ext.sageContainer
        else -> ext.saffronContainer
    }
    val statusContent = when (homework.status) {
        "SUBMITTED" -> ext.slateInfo
        "REVIEWED" -> ext.sageLogged
        else -> ext.saffronToday
    }
    val canReview = homework.status == "SUBMITTED" || homework.status == "REVIEWED"

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("teacher_hw_row_${homework.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = homework.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = ext.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isMr) "अंतिम दिनांक: ${homework.dueDateIso}" else "Due ${homework.dueDateIso}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
            }
            StatusBadge(
                label = statusLabel,
                containerColor = statusContainer,
                contentColor = statusContent
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = ext.secondaryInk,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = ext.tint,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                    .testTag("teacher_hw_expanded_${homework.id}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (homework.instructions.isNotBlank()) {
                        Text(
                            text = homework.instructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.ink
                        )
                    }

                    if (homework.studentNote.isNotBlank()) {
                        Text(
                            text = if (isMr) {
                                "विद्यार्थ्याची नोंद: ${homework.studentNote}"
                            } else {
                                "Student note: ${homework.studentNote}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }

                    val recPath = homework.submittedRecordingPath?.takeIf { it.isNotBlank() }
                    val recTitle = homework.submittedRecordingTitle?.takeIf { it.isNotBlank() }
                    if (recPath != null) {
                        val streamId = "t_dash_hw_${homework.id}"
                        val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
                        OutlinedButton(
                            onClick = { if (isPlaying) onStopAudio() else onPlayAudio(streamId, recPath) },
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("teacher_hw_play_${homework.id}")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) {
                                    if (isMr) "ऑडिओ थांबवा" else "Stop Audio"
                                } else {
                                    recTitle ?: (if (isMr) "रेकॉर्डिंग ऐका" else "Play Recording")
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else if (recTitle != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = recTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (homework.teacherFeedback.isNotBlank()) {
                        Surface(
                            color = ext.card,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isMr) "शिक्षकांचा अभिप्राय" else "Teacher Feedback",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.sageLogged
                                )
                                Text(
                                    text = homework.teacherFeedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.ink
                                )
                            }
                        }
                    }

                    if (canReview) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (homework.status == "SUBMITTED") {
                                Button(
                                    onClick = onOpenReview,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("teacher_hw_review_btn_${homework.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RateReview,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isMr) "तपासा" else "Review")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onOpenReview,
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("teacher_hw_review_btn_${homework.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RateReview,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isMr) "पुन्हा तपासा" else "Edit Review")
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
private fun AssignHomeworkDialog(
    students: List<StudentProfileEntity>,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onAssign: (List<String>, String, String, String) -> Unit
) {
    val ext = NaadTheme.colors
    val defaultDue = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 7)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    var selectedTargetId by remember { mutableStateOf<String?>(students.firstOrNull()?.id) }
    var targetDropdownExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(defaultDue) }

    val selectedLabel = remember(selectedTargetId, students, isMr) {
        if (selectedTargetId == null) {
            if (isMr) "सर्व विद्यार्थी (${students.size})" else "All Students (${students.size})"
        } else {
            students.firstOrNull { it.id == selectedTargetId }?.name
                ?: (if (isMr) "विद्यार्थी निवडा" else "Select Student")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = if (isMr) "नवीन गृहपाठ द्या" else "Assign Homework",
                style = MaterialTheme.typography.titleLarge,
                color = ext.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.tint,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { targetDropdownExpanded = true }
                            .testTag("assign_hw_student_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = if (isMr) "विद्यार्थी निवडा" else "Select student",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = targetDropdownExpanded,
                        onDismissRequest = { targetDropdownExpanded = false },
                        modifier = Modifier
                            .background(ext.card)
                            .widthIn(min = 240.dp)
                    ) {
                        if (students.size > 1) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isMr) "सर्व विद्यार्थी (${students.size})" else "All Students (${students.size})",
                                        fontWeight = if (selectedTargetId == null) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selectedTargetId == null) MaterialTheme.colorScheme.primary else ext.ink
                                    )
                                },
                                onClick = {
                                    selectedTargetId = null
                                    targetDropdownExpanded = false
                                }
                            )
                        }
                        students.forEach { stu ->
                            val selected = selectedTargetId == stu.id
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stu.name,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                    )
                                },
                                onClick = {
                                    selectedTargetId = stu.id
                                    targetDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isMr) "गृहपाठाचे शीर्षक *" else "Title *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assign_hw_title_input")
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text(if (isMr) "सूचना" else "Instructions") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assign_hw_instructions_input")
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(if (isMr) "अंतिम दिनांक (YYYY-MM-DD)" else "Due Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assign_hw_due_date_input")
                )
            }
        },
        confirmButton = {
            val targetIds = if (selectedTargetId == null) {
                students.map { it.id }
            } else {
                listOfNotNull(selectedTargetId)
            }
            Button(
                onClick = {
                    onAssign(
                        targetIds,
                        title.trim(),
                        instructions.trim().ifBlank {
                            if (isMr) "सराव करून ऑडिओ रेकॉर्डिंग सादर करा." else "Record and submit audio."
                        },
                        dueDate.trim().ifBlank { defaultDue }
                    )
                },
                enabled = title.trim().isNotEmpty() && targetIds.isNotEmpty(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("assign_hw_submit_button")
            ) {
                Text(if (isMr) "गृहपाठ द्या" else "Assign")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        }
    )
}

@Composable
private fun HomeworkReviewDialog(
    homework: HomeworkEntity,
    studentName: String,
    isMr: Boolean,
    playbackState: PlaybackState,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitReview: (String) -> Unit
) {
    val ext = NaadTheme.colors
    var feedbackDraft by remember(homework.id) { mutableStateOf(homework.teacherFeedback) }
    val recPath = homework.submittedRecordingPath?.takeIf { it.isNotBlank() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isMr) "गृहपाठ तपासणी" else "Review Homework",
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.ink
                )
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = homework.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink
                )
                if (homework.studentNote.isNotBlank()) {
                    Text(
                        text = if (isMr) "विद्यार्थ्याची नोंद: ${homework.studentNote}" else "Student note: ${homework.studentNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
                if (recPath != null) {
                    val streamId = "t_dlg_hw_${homework.id}"
                    val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
                    OutlinedButton(
                        onClick = { if (isPlaying) onStopAudio() else onPlayAudio(streamId, recPath) },
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPlaying) {
                                if (isMr) "थांबवा" else "Stop Audio"
                            } else {
                                homework.submittedRecordingTitle ?: (if (isMr) "ऑडिओ ऐका" else "Play Submission")
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedTextField(
                    value = feedbackDraft,
                    onValueChange = { feedbackDraft = it },
                    label = { Text(if (isMr) "शिक्षकांचा अभिप्राय" else "Teacher Feedback") },
                    placeholder = {
                        Text(
                            if (isMr) "उदा. स्वरांची स्थिरता उत्तम आहे..."
                            else "e.g. Steady swara intonation. Keep practicing..."
                        )
                    },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_review_feedback_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalFeedback = feedbackDraft.trim().ifBlank {
                        if (isMr) "उत्तम सराव! स्वरांची स्थिरता अशीच टिकवा."
                        else "Well practiced! Keep refining swara steadiness."
                    }
                    onSubmitReview(finalFeedback)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("teacher_review_submit_button")
            ) {
                Text(if (isMr) "अभिप्राय जतन करा" else "Save Review")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        }
    )
}
