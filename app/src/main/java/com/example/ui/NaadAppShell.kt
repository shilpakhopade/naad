package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.StudyPillar
import com.example.model.UserRole
import com.example.ui.admin.AdminWorkspaceScreen
import com.example.ui.components.LanguagePillToggle
import com.example.ui.components.ProfileWorkspaceSheet
import com.example.ui.components.StatusBadge
import com.example.ui.localization.localizedName
import com.example.ui.localization.stringsFor
import com.example.ui.parent.ParentReadOnlyWorkspaceScreen
import com.example.ui.student.StudentDashboardScreen
import com.example.ui.student.StudentHomeworkScreen
import com.example.ui.student.StudentQuizzesScreen
import com.example.ui.student.StudentRiyaazScreen
import com.example.ui.student.StudentStudyHubScreen
import com.example.ui.teacher.TeacherAssessmentsAndQuizScreen
import com.example.ui.teacher.TeacherDashboardScreen
import com.example.ui.teacher.TeacherHomeworkMgmtScreen
import com.example.ui.teacher.TeacherRiyaazMgmtScreen
import com.example.ui.teacher.TeacherStudentsScreen
import com.example.ui.theme.NaadTheme

private enum class StudentTab {
    HOME,
    STUDY,
    RIYAAZ,
    HOMEWORK,
    PROGRESS
}

private enum class TeacherTab {
    DASHBOARD,
    STUDENTS,
    RIYAAZ,
    HOMEWORK,
    ASSESSMENTS
}

private data class NavDestination<T>(
    val tab: T,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NaadAppShell(viewModel: NaadViewModel) {
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val quizGenState by viewModel.quizGenState.collectAsStateWithLifecycle()
    val teacherQuizDraftState by viewModel.teacherQuizDraftState.collectAsStateWithLifecycle()
    val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val sharedCloudStatus by viewModel.sharedCloudStatus.collectAsStateWithLifecycle()
    val riyaazTimer by viewModel.riyaazTimer.collectAsStateWithLifecycle()
    val teacherDrafts by viewModel.teacherDrafts.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val ext = NaadTheme.colors
    val prefs = appState.prefs
    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val snackbarHostState = remember { SnackbarHostState() }

    var activeStudentTab by rememberSaveable { mutableStateOf(StudentTab.HOME) }
    var activeTeacherTab by rememberSaveable { mutableStateOf(TeacherTab.DASHBOARD) }
    var selectedPillar by rememberSaveable { mutableStateOf(StudyPillar.RAAG) }
    var studyHubShowingGrid by rememberSaveable { mutableStateOf(true) }
    var selectedRaagItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var showProfileSheet by remember { mutableStateOf(false) }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val studentDestinations = remember(strings) {
        listOf(
            NavDestination(StudentTab.HOME, strings.navHome, Icons.Filled.Home, "nav_student_home"),
            NavDestination(StudentTab.RIYAAZ, strings.navRiyaaz, Icons.Filled.Timer, "nav_student_riyaaz"),
            NavDestination(StudentTab.HOMEWORK, strings.navHomework, Icons.Filled.Assignment, "nav_student_homework"),
            NavDestination(StudentTab.PROGRESS, strings.navProgress, Icons.Filled.Quiz, "nav_student_quizzes")
        )
    }

    val teacherDestinations = remember(strings) {
        listOf(
            NavDestination(TeacherTab.DASHBOARD, "Dashboard", Icons.Filled.Dashboard, "nav_teacher_dashboard"),
            NavDestination(TeacherTab.STUDENTS, "Students", Icons.Filled.Groups, "nav_teacher_students"),
            NavDestination(TeacherTab.RIYAAZ, "Riyaaz", Icons.Filled.Schedule, "nav_teacher_riyaaz"),
            NavDestination(TeacherTab.HOMEWORK, "Homework", Icons.Filled.Assignment, "nav_teacher_homework"),
            NavDestination(TeacherTab.ASSESSMENTS, "Marks/Quiz", Icons.Filled.Assessment, "nav_teacher_assessments")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ext.canvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = ext.topBarContainer,
                            titleContentColor = ext.topBarContent
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ext.canvas,
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = ext.canvasChipSelectedBorder
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.naad_logo_royal_1797628833443),
                                        contentDescription = strings.appTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                                if (prefs.activeRole == UserRole.STUDENT) {
                                    Text(
                                        text = appState.currentStudent?.name?.ifBlank { strings.appTitle }
                                            ?: strings.appTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ext.topBarContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = strings.appTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ext.topBarContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    StatusBadge(
                                        label = prefs.activeRole.localizedName(prefs.language),
                                        containerColor = when {
                                            ext.isDarkCardTheme -> MaterialTheme.colorScheme.primaryContainer
                                            ext.isDarkCanvas -> ext.card.copy(alpha = 0.2f)
                                            else -> ext.tint
                                        },
                                        contentColor = when {
                                            ext.isDarkCardTheme -> MaterialTheme.colorScheme.onPrimaryContainer
                                            ext.isDarkCanvas -> ext.topBarContent
                                            else -> ext.ink
                                        }
                                    )
                                }
                            }
                        },
                        actions = {
                            LanguagePillToggle(
                                language = prefs.language,
                                onSelectLanguage = { viewModel.setLanguage(it) }
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { showProfileSheet = true },
                                modifier = Modifier.testTag("profile_menu_button")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ext.card,
                                    border = BorderStroke(
                                        1.dp,
                                        if (ext.isDarkCardTheme) ext.hairline else ext.cardBorder
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.AccountCircle,
                                            contentDescription = "Open workspace switcher and settings",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                    HorizontalDivider(color = ext.topBarDivider)
                }
            },
            bottomBar = {
                if (!useRail && (prefs.activeRole == UserRole.STUDENT || prefs.activeRole == UserRole.TEACHER)) {
                    Column {
                        HorizontalDivider(color = ext.hairline)
                        val navItemColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ext.navBarSelectedContent,
                            selectedTextColor = ext.navBarSelectedContent,
                            indicatorColor = ext.navBarIndicator,
                            unselectedIconColor = ext.navBarUnselectedContent,
                            unselectedTextColor = ext.navBarUnselectedContent
                        )
                        NavigationBar(
                            containerColor = ext.navBarContainer,
                            contentColor = ext.navBarSelectedContent,
                            tonalElevation = 0.dp
                        ) {
                            when (prefs.activeRole) {
                                UserRole.STUDENT -> {
                                    studentDestinations.forEach { dest ->
                                        NavigationBarItem(
                                            selected = activeStudentTab == dest.tab,
                                            onClick = {
                                                if (dest.tab == StudentTab.STUDY && activeStudentTab == StudentTab.STUDY) {
                                                    studyHubShowingGrid = true
                                                }
                                                activeStudentTab = dest.tab
                                            },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            colors = navItemColors,
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                                UserRole.TEACHER -> {
                                    teacherDestinations.forEach { dest ->
                                        NavigationBarItem(
                                            selected = activeTeacherTab == dest.tab,
                                            onClick = { activeTeacherTab = dest.tab },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            colors = navItemColors,
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && (prefs.activeRole == UserRole.STUDENT || prefs.activeRole == UserRole.TEACHER)) {
                    val railItemColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = ext.navBarSelectedContent,
                        selectedTextColor = ext.navBarSelectedContent,
                        indicatorColor = ext.navBarIndicator,
                        unselectedIconColor = ext.navBarUnselectedContent,
                        unselectedTextColor = ext.navBarUnselectedContent
                    )
                    NavigationRail(
                        containerColor = ext.navBarContainer,
                        contentColor = ext.navBarSelectedContent,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        when (prefs.activeRole) {
                            UserRole.STUDENT -> {
                                studentDestinations.forEach { dest ->
                                    NavigationRailItem(
                                        selected = activeStudentTab == dest.tab,
                                        onClick = {
                                            if (dest.tab == StudentTab.STUDY && activeStudentTab == StudentTab.STUDY) {
                                                studyHubShowingGrid = true
                                            }
                                            activeStudentTab = dest.tab
                                        },
                                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                                        label = { Text(dest.label, maxLines = 1) },
                                        colors = railItemColors,
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                            UserRole.TEACHER -> {
                                teacherDestinations.forEach { dest ->
                                    NavigationRailItem(
                                        selected = activeTeacherTab == dest.tab,
                                        onClick = { activeTeacherTab = dest.tab },
                                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                                        label = { Text(dest.label, maxLines = 1) },
                                        colors = railItemColors,
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                            else -> Unit
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (prefs.activeRole) {
                        UserRole.STUDENT -> {
                            BackHandler(enabled = activeStudentTab != StudentTab.HOME) {
                                when {
                                    activeStudentTab == StudentTab.STUDY &&
                                        selectedPillar == StudyPillar.RAAG &&
                                        selectedRaagItemId != null -> {
                                        viewModel.stopAudio()
                                        selectedRaagItemId = null
                                    }
                                    else -> {
                                        viewModel.stopAudio()
                                        activeStudentTab = StudentTab.HOME
                                    }
                                }
                            }
                            when (activeStudentTab) {
                                StudentTab.HOME -> {
                                    StudentDashboardScreen(
                                        state = appState,
                                        strings = strings,
                                        onOpenPillar = { pillar, item ->
                                            selectedPillar = pillar
                                            selectedRaagItemId = item?.id
                                            studyHubShowingGrid = false
                                            activeStudentTab = StudentTab.STUDY
                                        },
                                        onOpenRiyaaz = { activeStudentTab = StudentTab.RIYAAZ },
                                        onOpenHomework = { activeStudentTab = StudentTab.HOMEWORK },
                                        onOpenAssessment = { activeStudentTab = StudentTab.PROGRESS }
                                    )
                                }
                                StudentTab.STUDY -> {
                                    StudentStudyHubScreen(
                                        state = appState,
                                        strings = strings,
                                        selectedPillar = selectedPillar,
                                        showingTopicGrid = studyHubShowingGrid,
                                        selectedRaagItemId = selectedRaagItemId,
                                        playbackState = playbackState,
                                        quizGenState = quizGenState,
                                        onSelectPillar = {
                                            selectedPillar = it
                                            studyHubShowingGrid = false
                                        },
                                        onBackToTopicGrid = { studyHubShowingGrid = true },
                                        onBackToHome = {
                                            viewModel.stopAudio()
                                            activeStudentTab = StudentTab.HOME
                                        },
                                        onSelectRaagItem = { selectedRaagItemId = it },
                                        onPlaySwaraTokens = { streamId, tokens, isPiano ->
                                            viewModel.playSwaraSequence(streamId, tokens, isPiano)
                                        },
                                        onPlaySingleSwara = { token, streamId ->
                                            viewModel.playSingleSwara(token, streamId)
                                        },
                                        onPlayTaalGrid = { streamId, matras, tempoMs ->
                                            viewModel.playTaalGrid(streamId, matras, tempoMs)
                                        },
                                        onPlaySingleBol = { accent, streamId ->
                                            viewModel.playSingleBol(accent, streamId)
                                        },
                                        onToggleTanpura = { viewModel.toggleTanpura() },
                                        onStopAudio = { viewModel.stopAudio() },
                                        onSelectTonic = { viewModel.setSaTonic(it) },
                                        onSaveNote = { itemId, note -> viewModel.saveStudentNote(itemId, note) },
                                        onGenerateQuiz = { cat, diff, cnt -> viewModel.generateStudentQuiz(cat, diff, cnt) },
                                        onSubmitQuiz = { cat, diff, qs, ans -> viewModel.submitStudentQuiz(cat, diff, qs, ans) },
                                        onResetQuiz = { viewModel.resetStudentQuiz() }
                                    )
                                }
                                StudentTab.RIYAAZ -> {
                                    StudentRiyaazScreen(
                                        state = appState,
                                        strings = strings,
                                        timerState = riyaazTimer,
                                        recordingState = recordingState,
                                        playbackState = playbackState,
                                        onStartTimer = { viewModel.startRiyaazTimer() },
                                        onPauseTimer = { viewModel.pauseRiyaazTimer() },
                                        onLogSession = { routineTitle, targetMins, day, notes, recId ->
                                            viewModel.logRiyaazSession(routineTitle, targetMins, day, notes, recId)
                                        },
                                        onStartMic = { viewModel.startMicRecording() },
                                        onStopMicAndSave = { title, cat, raag, onSaved ->
                                            viewModel.stopAndSaveMicRecording(title, cat, raag, onSaved)
                                        },
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() }
                                    )
                                }
                                StudentTab.HOMEWORK -> {
                                    StudentHomeworkScreen(
                                        state = appState,
                                        strings = strings,
                                        recordingState = recordingState,
                                        playbackState = playbackState,
                                        onStartMic = { viewModel.startMicRecording() },
                                        onStopMicAndAttach = { hw, _, title, raagTag ->
                                            viewModel.stopAndSaveMicRecording(
                                                title = title,
                                                category = "HOMEWORK",
                                                raagTag = raagTag
                                            ) { saved ->
                                                viewModel.attachDraftToHomework(hw, saved.filePath, saved.title)
                                            }
                                        },
                                        onAttachDraftFile = { hw, uri, title ->
                                            viewModel.saveImportedAudioRecord(
                                                title = title,
                                                category = "HOMEWORK",
                                                raagTag = hw.title,
                                                uriString = uri
                                            ) { saved ->
                                                viewModel.attachDraftToHomework(hw, saved.filePath, saved.title)
                                            }
                                        },
                                        onSubmitHomeworkFinal = { hw, note ->
                                            viewModel.submitHomeworkFinal(hw, note)
                                        },
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() }
                                    )
                                }
                                StudentTab.PROGRESS -> {
                                    StudentQuizzesScreen(
                                        state = appState,
                                        onQuizCompleted = { quiz, score, answersJson ->
                                            viewModel.savePreloadedQuizAttempt(
                                                quizId = quiz.id,
                                                score = score,
                                                questionCount = quiz.questions.size,
                                                answersJson = answersJson
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        UserRole.TEACHER -> {
                            BackHandler(enabled = activeTeacherTab != TeacherTab.DASHBOARD) {
                                activeTeacherTab = TeacherTab.DASHBOARD
                            }
                            when (activeTeacherTab) {
                                TeacherTab.DASHBOARD -> {
                                    TeacherDashboardScreen(
                                        state = appState,
                                        strings = strings,
                                        onOpenHomeworkReview = { activeTeacherTab = TeacherTab.HOMEWORK },
                                        onOpenStudents = { activeTeacherTab = TeacherTab.STUDENTS },
                                        onOpenRiyaazMgmt = { activeTeacherTab = TeacherTab.RIYAAZ },
                                        onVerifyCurriculumItem = { item ->
                                            viewModel.verifyCurriculumItem(item)
                                        }
                                    )
                                }
                                TeacherTab.STUDENTS -> {
                                    TeacherStudentsScreen(
                                        state = appState,
                                        onResolveLevelRequest = { stu, approve ->
                                            viewModel.resolveLevelRequest(stu, approve)
                                        },
                                        onUpdateTeacherNote = { stu, note ->
                                            viewModel.updateStudentTeacherNote(stu, note)
                                        }
                                    )
                                }
                                TeacherTab.RIYAAZ -> {
                                    TeacherRiyaazMgmtScreen(
                                        state = appState,
                                        strings = strings,
                                        teacherDrafts = teacherDrafts,
                                        recordingState = recordingState,
                                        playbackState = playbackState,
                                        onStartMic = { viewModel.startMicRecording() },
                                        onStopMicAndSave = { title, cat, raag, onSaved ->
                                            viewModel.stopAndSaveMicRecording(title, cat, raag, onSaved)
                                        },
                                        onAttachAudioUri = { title, cat, raag, uri, onSaved ->
                                            viewModel.saveImportedAudioRecord(title, cat, raag, uri, onSaved)
                                        },
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        onSavePlan = { scope, targetId, day, title, focus, mins, temp, isDraft, note, guidePath, guideTitle ->
                                            viewModel.saveTeacherRiyaazPlan(
                                                scope = scope,
                                                targetId = targetId,
                                                dayOfWeek = day,
                                                title = title,
                                                focusSummary = focus,
                                                targetMinutes = mins,
                                                isTemporaryOverride = temp,
                                                isDraft = isDraft,
                                                teacherNote = note,
                                                guideAudioPath = guidePath,
                                                guideAudioTitle = guideTitle
                                            )
                                        },
                                        onRestoreDefault = { scope, targetId, day ->
                                            viewModel.restoreDefaultRiyaazFor(scope, targetId, day)
                                        },
                                        onSaveLogFeedback = { log, fb ->
                                            viewModel.saveRiyaazFeedback(log, fb)
                                        }
                                    )
                                }
                                TeacherTab.HOMEWORK -> {
                                    TeacherHomeworkMgmtScreen(
                                        state = appState,
                                        playbackState = playbackState,
                                        onCreateHomework = { stuId, title, instr, due, tier ->
                                            viewModel.createTeacherHomework(stuId, title, instr, due, tier)
                                        },
                                        onMarkReviewed = { hw, fb ->
                                            viewModel.markHomeworkReviewed(hw, fb)
                                        },
                                        onPublishMaterial = { title, pillar, lvl, body, tier, citation ->
                                            viewModel.publishTeacherSupplementaryMaterial(title, pillar, lvl, body, tier, citation)
                                        },
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() }
                                    )
                                }
                                TeacherTab.ASSESSMENTS -> {
                                    TeacherAssessmentsAndQuizScreen(
                                        state = appState,
                                        teacherQuizDraftState = teacherQuizDraftState,
                                        onRecordAssessment = { stuId, title, score, maxScore, lvl, remarks ->
                                            viewModel.recordTeacherAssessment(stuId, title, score, maxScore, lvl, remarks)
                                        },
                                        onGenerateTeacherQuiz = { cat, diff, cnt, lvl ->
                                            viewModel.generateTeacherQuiz(cat, diff, cnt, lvl)
                                        },
                                        onApproveAndAssignQuiz = { stuId, cat, diff, qs ->
                                            viewModel.approveAndAssignTeacherQuiz(stuId, cat, diff, qs)
                                        }
                                    )
                                }
                            }
                        }

                        UserRole.PARENT -> {
                            BackHandler(enabled = true) {
                                viewModel.switchWorkspace(UserRole.STUDENT)
                            }
                            ParentReadOnlyWorkspaceScreen(
                                state = appState,
                                strings = strings,
                                onSelectChild = { viewModel.selectParentChild(it) }
                            )
                        }

                        UserRole.ADMIN -> {
                            BackHandler(enabled = true) {
                                viewModel.switchWorkspace(UserRole.STUDENT)
                            }
                            AdminWorkspaceScreen(
                                state = appState,
                                strings = strings,
                                sharedCloudStatus = sharedCloudStatus,
                                onSaveCurriculumItem = { viewModel.saveAdminCurriculumItem(it) },
                                onSetItemStatus = { item, status ->
                                    viewModel.setCurriculumItemStatus(item, status)
                                },
                                onVerifyItem = { item ->
                                    viewModel.verifyCurriculumItem(item)
                                },
                                onSaveServerConfig = { announcement, featuredRaagId, examTerm, defaultTonic ->
                                    viewModel.saveServerAppConfig(
                                        announcement = announcement,
                                        featuredRaagId = featuredRaagId,
                                        activeExamTerm = examTerm,
                                        defaultSaTonic = defaultTonic
                                    )
                                },
                                onReviewPublicSubmission = { sub, approve, note ->
                                    viewModel.reviewPublicSubmission(sub, approve, note)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        ProfileWorkspaceSheet(
            prefs = prefs,
            strings = strings,
            recordings = appState.recordings,
            playbackState = playbackState,
            cloudSyncState = cloudSyncState,
            onDismiss = { showProfileSheet = false },
            onSwitchWorkspace = { role -> viewModel.switchWorkspace(role) },
            onSelectTheme = { viewModel.setThemePalette(it) },
            onSelectLanguage = { viewModel.setLanguage(it) },
            onPlayRecording = { rec -> viewModel.playAudioFile("rec_${rec.id}", rec.filePath) },
            onStopAudio = { viewModel.stopAudio() },
            onDeleteRecording = { viewModel.deleteRecording(it) },
            onBackUpNow = { viewModel.backUpToCloud() },
            onRestoreNow = { viewModel.restoreFromCloud() }
        )
    }
}
