package com.example.ui.teacher

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HomeworkEntity
import com.example.model.NaadLanguage
import com.example.model.StudyPillar
import com.example.ui.NaadAppState
import com.example.ui.components.InviteStudentQrDialog
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedName
import com.example.ui.localization.NaadStrings
import com.example.ui.student.PrarambhikRaagQuizzes
import com.example.ui.student.PraveshikaPoornaQuizzes
import com.example.ui.student.PraveshikaPrathamRaagQuizzes
import com.example.ui.student.PreloadedQuizzesCatalog
import com.example.ui.student.TaalQuizGenerator
import com.example.ui.student.toPreloadedQuiz
import com.example.ui.theme.NaadTheme

private data class TeacherLibraryTile(
    val title: String,
    val countLabel: String,
    @param:DrawableRes val iconRes: Int,
    val testTag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    state: NaadAppState,
    strings: NaadStrings,
    teacherEmail: String = "naadaguru@gmail.com",
    teacherName: String = "Naad Guru",
    onOpenHomeworkReview: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenRiyaazMgmt: (openEditor: Boolean) -> Unit,
    onCreateHomework: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onOpenPillar: (StudyPillar) -> Unit = {},
    onOpenQuizzes: () -> Unit = {},
    onSelectLevelFilter: (Int?) -> Unit = {},
    onShowBanner: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR

    var showAssignHomeworkDialog by remember { mutableStateOf(false) }
    var sharingWhatsAppHomework by remember { mutableStateOf<HomeworkEntity?>(null) }
    var showInviteQrDialog by remember { mutableStateOf(false) }
    var showLevelSheet by remember { mutableStateOf(false) }

    val orderedLevels = remember(state.studentActiveLevels) {
        state.studentActiveLevels.sortedBy { it.levelOrder }
    }
    val selectedLevel = state.prefs.selectedLevelFilter
    val activeLevelLabel = selectedLevel?.let { lvlOrder ->
        orderedLevels.firstOrNull { it.levelOrder == lvlOrder }
            ?.localizedName(state.prefs.language)
            ?.substringBefore(" (")
            ?.trim()
            ?: if (isMr) "स्तर $lvlOrder" else "Level $lvlOrder"
    } ?: if (isMr) "सर्व स्तर" else "All Levels"

    val libraryCatalog = state.teacherLibraryCatalog
    val filteredCurriculum = remember(libraryCatalog, selectedLevel) {
        if (selectedLevel == null) libraryCatalog
        else libraryCatalog.filter { it.levelOrder <= selectedLevel }
    }
    val availableRaags = remember(state.allCurriculum) {
        state.allCurriculum.filter { it.pillar == "RAAG" && it.subType == "RAAG_COMPLETE" && it.contentStatus == "ACTIVE" }
    }

    val raagCount = remember(filteredCurriculum) { filteredCurriculum.count { it.pillar == "RAAG" } }
    val taalCount = remember(filteredCurriculum) { filteredCurriculum.count { it.pillar == "TAALS" } }
    val theoryCount = remember(filteredCurriculum) { filteredCurriculum.count { it.pillar == "THEORY" } }
    val quizCount = remember(libraryCatalog, orderedLevels, selectedLevel, isMr) {
        val taalItems = libraryCatalog.filter { it.pillar == "TAALS" }
        val taalQuizzes = TaalQuizGenerator.buildQuizzes(taals = taalItems, levels = orderedLevels, isMr = isMr)
        val teacherQuizzes = libraryCatalog.mapNotNull { it.toPreloadedQuiz() }
        val allQuizzes = teacherQuizzes +
            taalQuizzes +
            PrarambhikRaagQuizzes.buildQuizzes(isMr) +
            PraveshikaPrathamRaagQuizzes.buildQuizzes(isMr) +
            PraveshikaPoornaQuizzes.buildQuizzes(isMr) +
            PreloadedQuizzesCatalog.quizzes
        if (selectedLevel == null) allQuizzes.size else allQuizzes.count { it.levelOrder <= selectedLevel }
    }

    val assignedCount = remember(state.homework) { state.homework.count { it.status == "ASSIGNED" } }
    val submittedCount = remember(state.homework) { state.homework.count { it.status == "SUBMITTED" } }
    val reviewedCount = remember(state.homework) { state.homework.count { it.status == "REVIEWED" } }
    val pendingLevelRequests = remember(state.students) { state.students.count { it.levelRequestStatus == "PENDING" } }

    val libraryRows = listOf(
        listOf(
            TeacherLibraryTile(
                title = if (isMr) strings.pillarRaag else "Raags",
                countLabel = when {
                    isMr -> "$raagCount राग"
                    raagCount == 1 -> "1 Raag"
                    else -> "$raagCount Raags"
                },
                iconRes = R.drawable.img_home_raags,
                testTag = "teacher_library_raag",
                onClick = { onOpenPillar(StudyPillar.RAAG) }
            ),
            TeacherLibraryTile(
                title = strings.pillarTaals,
                countLabel = when {
                    isMr -> "$taalCount ताल"
                    taalCount == 1 -> "1 Taal"
                    else -> "$taalCount Taals"
                },
                iconRes = R.drawable.img_home_taals,
                testTag = "teacher_library_taals",
                onClick = { onOpenPillar(StudyPillar.TAALS) }
            )
        ),
        listOf(
            TeacherLibraryTile(
                title = strings.pillarTheory,
                countLabel = when {
                    isMr -> "$theoryCount धडे"
                    theoryCount == 1 -> "1 lesson"
                    else -> "$theoryCount lessons"
                },
                iconRes = R.drawable.img_home_theory,
                testTag = "teacher_library_theory",
                onClick = { onOpenPillar(StudyPillar.THEORY) }
            ),
            TeacherLibraryTile(
                title = if (isMr) "प्रश्नमंजुषा" else "Quizzes",
                countLabel = when {
                    isMr -> "$quizCount प्रश्नमंजुषा"
                    quizCount == 1 -> "1 quiz"
                    else -> "$quizCount quizzes"
                },
                iconRes = R.drawable.img_home_quizzes,
                testTag = "teacher_library_quizzes",
                onClick = onOpenQuizzes
            )
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Compact utility strip: Students & Invite QR
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.card,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenStudents)
                        .testTag("teacher_home_students_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isMr) {
                                "विद्यार्थी (${state.students.size})"
                            } else {
                                "Students (${state.students.size})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (pendingLevelRequests > 0) {
                            StatusBadge(
                                label = "$pendingLevelRequests",
                                containerColor = ext.saffronContainer,
                                contentColor = ext.saffronToday
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.card,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showInviteQrDialog = true }
                        .testTag("teacher_home_invite_qr_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = if (isMr) "विद्यार्थी QR आमंत्रण" else "Invite Student QR",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isMr) "QR आमंत्रण" else "Invite QR",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2. Compact Homework card (Assigned / Submitted + Create)
        item {
            ManuscriptCard(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenHomeworkReview)
                    .testTag("teacher_card_homework")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_homework),
                        contentDescription = if (isMr) "गृहपाठ" else "Homework",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isMr) "गृहपाठ" else "Homework",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ext.ink,
                            maxLines = 1
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                label = if (isMr) "$assignedCount नेमलेले" else "$assignedCount Assigned",
                                containerColor = ext.saffronContainer,
                                contentColor = ext.saffronToday
                            )
                            StatusBadge(
                                label = if (isMr) "$submittedCount सादर" else "$submittedCount Submitted",
                                containerColor = ext.slateContainer,
                                contentColor = ext.slateInfo
                            )
                            if (reviewedCount > 0) {
                                StatusBadge(
                                    label = if (isMr) "$reviewedCount तपासलेले" else "$reviewedCount Done",
                                    containerColor = ext.sageContainer,
                                    contentColor = ext.sageLogged
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { showAssignHomeworkDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("teacher_qa_create_homework")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isMr) "नवीन" else "Create", maxLines = 1)
                    }
                }
            }
        }

        // 3. Compact Practice Plans row (Levels 1–7 preloaded)
        item {
            ManuscriptCard(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenRiyaazMgmt(false) }
                    .testTag("teacher_card_practice_plans")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_riyaaz),
                        contentDescription = if (isMr) "सराव योजना" else "Practice Plans",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isMr) "सराव योजना" else "Practice Plans",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ext.ink,
                            maxLines = 1
                        )
                        Text(
                            text = if (isMr) "स्तर १–७ साप्ताहिक वेळापत्रक" else "Levels 1–7 weekly plans",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenRiyaazMgmt(true) },
                        border = BorderStroke(1.dp, ext.hairline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("teacher_qa_create_practice_plan")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isMr) "संपादन" else "Edit", maxLines = 1)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ext.secondaryInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 4. Content Library header + Level filter pill
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isMr) "साहित्य संग्रह" else "Content Library",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.onCanvas
                )
                if (orderedLevels.isNotEmpty()) {
                    val isFiltered = selectedLevel != null
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isMr) "स्तर" else "Level",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.onCanvasMuted
                        )
                        Surface(
                            onClick = { showLevelSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("teacher_home_level_picker_button"),
                            shape = RoundedCornerShape(50),
                            color = if (isFiltered) MaterialTheme.colorScheme.primaryContainer else ext.card,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isFiltered) MaterialTheme.colorScheme.primary else ext.cardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = null,
                                    tint = if (isFiltered) MaterialTheme.colorScheme.onPrimaryContainer else ext.secondaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = activeLevelLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isFiltered) MaterialTheme.colorScheme.onPrimaryContainer else ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = if (isMr) "स्तर निवडा" else "Choose level",
                                    tint = if (isFiltered) MaterialTheme.colorScheme.onPrimaryContainer else ext.secondaryInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. 2x2 Content Library illustrated tiles (Raags, Taals, Theory, Quizzes)
        libraryRows.forEach { pair ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { tile ->
                        TeacherLibraryTileCard(
                            tile = tile,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showLevelSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLevelSheet = false },
            sheetState = sheetState,
            containerColor = ext.card
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isMr) "स्तर" else "Level",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink
                )
                Text(
                    text = if (isMr) {
                        "राग, ताल, सिद्धांत आणि प्रश्नमंजुषांमध्ये सर्वत्र हा स्तर लागू राहील."
                    } else {
                        "Applies across Raags, Taals, Theory, and Quizzes."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                val options = listOf<Int?>(null) + orderedLevels.map { it.levelOrder }
                options.forEach { lvlOrder ->
                    val isSelected = selectedLevel == lvlOrder
                    val optionLabel = if (lvlOrder == null) {
                        if (isMr) "सर्व स्तर" else "All Levels"
                    } else {
                        orderedLevels.firstOrNull { it.levelOrder == lvlOrder }
                            ?.localizedName(state.prefs.language)
                            ?: if (isMr) "स्तर $lvlOrder" else "Level $lvlOrder"
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectLevelFilter(lvlOrder)
                                showLevelSheet = false
                            }
                            .testTag(if (lvlOrder == null) "teacher_level_option_all" else "teacher_level_option_$lvlOrder"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else ext.ink,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAssignHomeworkDialog) {
        AssignHomeworkDialog(
            students = state.students,
            availableRaags = availableRaags,
            isMr = isMr,
            onDismiss = { showAssignHomeworkDialog = false },
            onAssign = { targetStudentIds, title, instructions, dueDate ->
                targetStudentIds.forEach { stuId ->
                    onCreateHomework(stuId, title, instructions, dueDate, "GROUP")
                }
                showAssignHomeworkDialog = false
            },
            onAssignAndShareWhatsApp = { studentId, title, instructions, dueDate ->
                onCreateHomework(studentId, title, instructions, dueDate, "GROUP")
                showAssignHomeworkDialog = false
                sharingWhatsAppHomework = HomeworkEntity(
                    id = "hw_share_${System.currentTimeMillis()}",
                    studentId = studentId,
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

    sharingWhatsAppHomework?.let { hw ->
        val student = state.students.firstOrNull { it.id == hw.studentId }
        WhatsAppHomeworkShareDialog(
            homework = hw,
            student = student,
            availableRaags = availableRaags,
            isMr = isMr,
            onDismiss = { sharingWhatsAppHomework = null },
            onSharedResult = onShowBanner
        )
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
}

@Composable
private fun TeacherLibraryTileCard(
    tile: TeacherLibraryTile,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    Surface(
        modifier = modifier
            .heightIn(min = 148.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = tile.onClick)
            .testTag(tile.testTag),
        shape = RoundedCornerShape(22.dp),
        color = ext.card,
        shadowElevation = if (ext.isDarkCanvas) 4.dp else 1.5.dp,
        border = BorderStroke(1.dp, if (ext.isDarkCanvas) ext.cardBorder else ext.hairline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 148.dp)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                Image(
                    painter = painterResource(id = tile.iconRes),
                    contentDescription = tile.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.countLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.secondaryInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
