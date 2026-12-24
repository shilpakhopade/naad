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
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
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
import com.example.model.NaadLanguage
import com.example.model.StudyPillar
import com.example.model.UserRole
import com.example.ui.admin.AdminWorkspaceScreen
import com.example.ui.components.GuestUnlockDialog
import com.example.ui.components.LanguagePillToggle
import com.example.ui.components.MyRecordingsScreen
import com.example.ui.components.NaadProfileScreen
import com.example.ui.components.NaadSettingsScreen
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
    PROGRESS,
    RECORDINGS,
    SETTINGS,
    PROFILE
}

private enum class UtilityTab {
    HOME,
    RECORDINGS,
    SETTINGS,
    PROFILE
}

private enum class TeacherTab {
    DASHBOARD,
    STUDENTS,
    RIYAAZ,
    HOMEWORK,
    ASSESSMENTS,
    RECORDINGS,
    SETTINGS,
    PROFILE
}

private data class NavDestination<T>(
    val tab: T,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NaadAppShell(
    viewModel: NaadViewModel,
    authSession: AuthSessionState
) {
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
    val isGuest = authSession is AuthSessionState.Guest
    val effectiveRole = if (isGuest) UserRole.STUDENT else prefs.activeRole
    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val snackbarHostState = remember { SnackbarHostState() }

    var activeStudentTab by rememberSaveable { mutableStateOf(StudentTab.HOME) }
    var activeUtilityTab by rememberSaveable { mutableStateOf(UtilityTab.HOME) }
    var activeTeacherTab by rememberSaveable { mutableStateOf(TeacherTab.DASHBOARD) }
    var selectedPillar by rememberSaveable { mutableStateOf(StudyPillar.RAAG) }
    var studyHubShowingGrid by rememberSaveable { mutableStateOf(true) }
    var selectedRaagItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showGuestSignInDialog by remember { mutableStateOf(false) }
    var guestLockFeatureTitle by remember { mutableStateOf<String?>(null) }

    val promptGuestSignIn: (String?) -> Unit = { featureTitle ->
        guestLockFeatureTitle = featureTitle
        showGuestSignInDialog = true
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val studentDestinations = remember(strings, isGuest) {
        if (isGuest) {
            listOf(
                NavDestination(StudentTab.HOME, strings.navHome, Icons.Filled.Home, "nav_student_home")
            )
        } else {
            listOf(
                NavDestination(StudentTab.HOME, strings.navHome, Icons.Filled.Home, "nav_student_home"),
                NavDestination(StudentTab.RECORDINGS, strings.navRecordings, Icons.Filled.LibraryMusic, "nav_student_recordings"),
                NavDestination(StudentTab.SETTINGS, strings.navSettings, Icons.Filled.Settings, "nav_student_settings"),
                NavDestination(StudentTab.PROFILE, strings.navProfile, Icons.Filled.Person, "nav_student_profile")
            )
        }
    }

    val utilityDestinations = remember(strings) {
        listOf(
            NavDestination(UtilityTab.HOME, strings.navHome, Icons.Filled.Home, "nav_utility_home"),
            NavDestination(UtilityTab.RECORDINGS, strings.navRecordings, Icons.Filled.LibraryMusic, "nav_utility_recordings"),
            NavDestination(UtilityTab.SETTINGS, strings.navSettings, Icons.Filled.Settings, "nav_utility_settings"),
            NavDestination(UtilityTab.PROFILE, strings.navProfile, Icons.Filled.Person, "nav_utility_profile")
        )
    }

    val parentDestinations = remember(strings) {
        listOf(
            NavDestination(UtilityTab.HOME, strings.navHome, Icons.Filled.Home, "nav_parent_home"),
            NavDestination(UtilityTab.SETTINGS, strings.navSettings, Icons.Filled.Settings, "nav_parent_settings"),
            NavDestination(UtilityTab.PROFILE, strings.navProfile, Icons.Filled.Person, "nav_parent_profile")
        )
    }

    val teacherDestinations = remember(strings) {
        listOf(
            NavDestination(TeacherTab.DASHBOARD, strings.navHome, Icons.Filled.Home, "nav_teacher_home"),
            NavDestination(TeacherTab.RECORDINGS, strings.navRecordings, Icons.Filled.LibraryMusic, "nav_teacher_recordings"),
            NavDestination(TeacherTab.SETTINGS, strings.navSettings, Icons.Filled.Settings, "nav_teacher_settings"),
            NavDestination(TeacherTab.PROFILE, strings.navProfile, Icons.Filled.Person, "nav_teacher_profile")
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
                                if (isGuest) {
                                    Text(
                                        text = strings.appTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ext.topBarContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    StatusBadge(
                                        label = if (prefs.language == NaadLanguage.MR) "पाहुणे" else "Guest",
                                        containerColor = when {
                                            ext.isDarkCardTheme -> MaterialTheme.colorScheme.primaryContainer
                                            ext.isDarkCanvas -> ext.card.copy(alpha = 0.2f)
                                            else -> ext.saffronContainer
                                        },
                                        contentColor = when {
                                            ext.isDarkCardTheme -> MaterialTheme.colorScheme.onPrimaryContainer
                                            ext.isDarkCanvas -> ext.topBarContent
                                            else -> ext.saffronToday
                                        }
                                    )
                                } else if (effectiveRole == UserRole.STUDENT) {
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
                                        label = effectiveRole.localizedName(prefs.language),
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
                                onClick = {
                                    if (isGuest) {
                                        showProfileSheet = true
                                    } else {
                                        viewModel.stopAudio()
                                        when (effectiveRole) {
                                            UserRole.STUDENT -> activeStudentTab = StudentTab.PROFILE
                                            UserRole.TEACHER -> activeTeacherTab = TeacherTab.PROFILE
                                            UserRole.PARENT, UserRole.ADMIN -> activeUtilityTab = UtilityTab.PROFILE
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("profile_menu_button")
                            ) {
                                val isOnProfileTab = !isGuest && when (effectiveRole) {
                                    UserRole.STUDENT -> activeStudentTab == StudentTab.PROFILE
                                    UserRole.TEACHER -> activeTeacherTab == TeacherTab.PROFILE
                                    UserRole.PARENT, UserRole.ADMIN -> activeUtilityTab == UtilityTab.PROFILE
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (isOnProfileTab) MaterialTheme.colorScheme.primaryContainer else ext.card,
                                    border = BorderStroke(
                                        width = if (isOnProfileTab) 1.5.dp else 1.dp,
                                        color = when {
                                            isOnProfileTab -> MaterialTheme.colorScheme.primary
                                            ext.isDarkCardTheme -> ext.hairline
                                            else -> ext.cardBorder
                                        }
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.AccountCircle,
                                            contentDescription = "Open profile",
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
                if (!useRail) {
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
                            when (effectiveRole) {
                                UserRole.STUDENT -> {
                                    studentDestinations.forEach { dest ->
                                        val isHomeSelected = dest.tab == StudentTab.HOME &&
                                            activeStudentTab != StudentTab.RECORDINGS &&
                                            activeStudentTab != StudentTab.SETTINGS &&
                                            activeStudentTab != StudentTab.PROFILE
                                        NavigationBarItem(
                                            selected = isHomeSelected || activeStudentTab == dest.tab,
                                            onClick = {
                                                if (dest.tab == StudentTab.HOME) {
                                                    viewModel.stopAudio()
                                                    studyHubShowingGrid = true
                                                    selectedRaagItemId = null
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
                                        val isHomeSelected = dest.tab == TeacherTab.DASHBOARD &&
                                            activeTeacherTab != TeacherTab.RECORDINGS &&
                                            activeTeacherTab != TeacherTab.SETTINGS &&
                                            activeTeacherTab != TeacherTab.PROFILE
                                        NavigationBarItem(
                                            selected = isHomeSelected || activeTeacherTab == dest.tab,
                                            onClick = { activeTeacherTab = dest.tab },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            colors = navItemColors,
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                                UserRole.PARENT -> {
                                    parentDestinations.forEach { dest ->
                                        val selected = if (dest.tab == UtilityTab.HOME && activeUtilityTab == UtilityTab.RECORDINGS) {
                                            true
                                        } else {
                                            activeUtilityTab == dest.tab
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { activeUtilityTab = dest.tab },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            colors = navItemColors,
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                                UserRole.ADMIN -> {
                                    utilityDestinations.forEach { dest ->
                                        NavigationBarItem(
                                            selected = activeUtilityTab == dest.tab,
                                            onClick = { activeUtilityTab = dest.tab },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            colors = navItemColors,
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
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
                if (useRail) {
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
                        when (effectiveRole) {
                            UserRole.STUDENT -> {
                                studentDestinations.forEach { dest ->
                                    val isHomeSelected = dest.tab == StudentTab.HOME &&
                                        activeStudentTab != StudentTab.RECORDINGS &&
                                        activeStudentTab != StudentTab.SETTINGS &&
                                        activeStudentTab != StudentTab.PROFILE
                                    NavigationRailItem(
                                        selected = isHomeSelected || activeStudentTab == dest.tab,
                                        onClick = {
                                            if (dest.tab == StudentTab.HOME) {
                                                viewModel.stopAudio()
                                                studyHubShowingGrid = true
                                                selectedRaagItemId = null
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
                                    val isHomeSelected = dest.tab == TeacherTab.DASHBOARD &&
                                        activeTeacherTab != TeacherTab.RECORDINGS &&
                                        activeTeacherTab != TeacherTab.SETTINGS &&
                                        activeTeacherTab != TeacherTab.PROFILE
                                    NavigationRailItem(
                                        selected = isHomeSelected || activeTeacherTab == dest.tab,
                                        onClick = { activeTeacherTab = dest.tab },
                                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                                        label = { Text(dest.label, maxLines = 1) },
                                        colors = railItemColors,
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                            UserRole.PARENT -> {
                                parentDestinations.forEach { dest ->
                                    val selected = if (dest.tab == UtilityTab.HOME && activeUtilityTab == UtilityTab.RECORDINGS) {
                                        true
                                    } else {
                                        activeUtilityTab == dest.tab
                                    }
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeUtilityTab = dest.tab },
                                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                                        label = { Text(dest.label, maxLines = 1) },
                                        colors = railItemColors,
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                            UserRole.ADMIN -> {
                                utilityDestinations.forEach { dest ->
                                    NavigationRailItem(
                                        selected = activeUtilityTab == dest.tab,
                                        onClick = { activeUtilityTab = dest.tab },
                                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                                        label = { Text(dest.label, maxLines = 1) },
                                        colors = railItemColors,
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (effectiveRole) {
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
                                        onOpenAssessment = { activeStudentTab = StudentTab.PROGRESS },
                                        isGuest = isGuest,
                                        onPromptSignIn = promptGuestSignIn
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
                                        onSaveNote = { itemId, note ->
                                            if (!isGuest) viewModel.saveStudentNote(itemId, note)
                                        },
                                        onGenerateQuiz = { cat, diff, cnt -> viewModel.generateStudentQuiz(cat, diff, cnt) },
                                        onSubmitQuiz = { cat, diff, qs, ans ->
                                            if (!isGuest) viewModel.submitStudentQuiz(cat, diff, qs, ans)
                                        },
                                        onResetQuiz = { viewModel.resetStudentQuiz() },
                                        onSelectNotation = { viewModel.setNotationSystem(it) },
                                        isGuest = isGuest,
                                        showNotation = !isGuest &&
                                            prefs.registeredRole in setOf(UserRole.TEACHER, UserRole.ADMIN),
                                        onPromptSignIn = promptGuestSignIn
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
                                            if (!isGuest) {
                                                viewModel.logRiyaazSession(routineTitle, targetMins, day, notes, recId)
                                            }
                                        },
                                        onStartMic = { viewModel.startMicRecording() },
                                        onStopMicAndSave = { title, cat, raag, onSaved ->
                                            viewModel.stopAndSaveMicRecording(title, cat, raag, onSaved)
                                        },
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        isGuest = isGuest,
                                        onPromptSignIn = promptGuestSignIn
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
                                            if (!isGuest) viewModel.submitHomeworkFinal(hw, note)
                                        },
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        isGuest = isGuest,
                                        onPromptSignIn = promptGuestSignIn
                                    )
                                }
                                StudentTab.PROGRESS -> {
                                    StudentQuizzesScreen(
                                        state = appState,
                                        onQuizCompleted = { quiz, score, answersJson ->
                                            if (!isGuest) {
                                                viewModel.savePreloadedQuizAttempt(
                                                    quizId = quiz.id,
                                                    score = score,
                                                    questionCount = quiz.questions.size,
                                                    answersJson = answersJson
                                                )
                                            }
                                        },
                                        isGuest = isGuest,
                                        onPromptSignIn = promptGuestSignIn
                                    )
                                }
                                StudentTab.RECORDINGS -> {
                                    val raagOptions = remember(appState.studentApprovedCurriculum) {
                                        appState.studentApprovedCurriculum
                                            .filter { it.pillar == "RAAG" }
                                            .map { it.raagOrTopic }
                                            .distinct()
                                            .sorted()
                                    }
                                    MyRecordingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        recordings = appState.visibleRecordingsFor(UserRole.STUDENT, isGuest),
                                        playbackState = playbackState,
                                        onPlayRecording = { rec -> viewModel.playAudioFile("rec_${rec.id}", rec.filePath) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        onDeleteRecording = { viewModel.deleteRecording(it) },
                                        availableRaags = raagOptions,
                                        onUploadAudio = if (isGuest) null else { title, raag, compType, visibility, uri ->
                                            viewModel.saveUploadedLibraryAudio(title, raag, compType, visibility, uri)
                                        },
                                        onCreatePracticePlan = if (isGuest) null else {
                                            { activeStudentTab = StudentTab.RIYAAZ }
                                        },
                                        onCreateHomework = if (isGuest) null else {
                                            { activeStudentTab = StudentTab.HOMEWORK }
                                        }
                                    )
                                }
                                StudentTab.SETTINGS -> {
                                    NaadSettingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        onSelectTheme = { viewModel.setThemePalette(it) },
                                        onSelectLanguage = { viewModel.setLanguage(it) },
                                        onSelectTonic = { viewModel.setSaTonic(it) },
                                        onSelectNotation = { viewModel.setNotationSystem(it) }
                                    )
                                }
                                StudentTab.PROFILE -> {
                                    if (authSession is AuthSessionState.Ready) {
                                        NaadProfileScreen(
                                            prefs = prefs,
                                            strings = strings,
                                            authSession = authSession,
                                            student = appState.currentStudent,
                                            levels = appState.levels,
                                            cloudSyncState = cloudSyncState,
                                            onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                            onSelectLevel = { viewModel.updateApprovedLevel(it) },
                                            onSelectRole = { role -> viewModel.switchWorkspace(role) },
                                            onBackUpNow = { viewModel.backUpToCloud() },
                                            onRestoreNow = { viewModel.restoreFromCloud() },
                                            onBeforeSignOut = { viewModel.prepareForSignOut() }
                                        )
                                    }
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
                                        onOpenAssessments = { activeTeacherTab = TeacherTab.ASSESSMENTS },
                                        playbackState = playbackState,
                                        onPlayAudio = { streamId, path -> viewModel.playAudioFile(streamId, path) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        onMarkReviewed = { hw, fb -> viewModel.markHomeworkReviewed(hw, fb) },
                                        onCreateHomework = { stuId, title, instr, due, tier ->
                                            viewModel.createTeacherHomework(stuId, title, instr, due, tier)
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
                                TeacherTab.RECORDINGS -> {
                                    val raagOptions = remember(appState.allCurriculum) {
                                        appState.allCurriculum
                                            .filter { it.pillar == "RAAG" }
                                            .map { it.raagOrTopic }
                                            .distinct()
                                            .sorted()
                                    }
                                    MyRecordingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        recordings = appState.visibleRecordingsFor(UserRole.TEACHER, false),
                                        playbackState = playbackState,
                                        onPlayRecording = { rec -> viewModel.playAudioFile("rec_${rec.id}", rec.filePath) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        onDeleteRecording = { viewModel.deleteRecording(it) },
                                        availableRaags = raagOptions,
                                        onUploadAudio = { title, raag, compType, visibility, uri ->
                                            viewModel.saveUploadedLibraryAudio(title, raag, compType, visibility, uri)
                                        },
                                        onCreatePracticePlan = { activeTeacherTab = TeacherTab.RIYAAZ },
                                        onCreateHomework = { activeTeacherTab = TeacherTab.HOMEWORK }
                                    )
                                }
                                TeacherTab.SETTINGS -> {
                                    NaadSettingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        onSelectTheme = { viewModel.setThemePalette(it) },
                                        onSelectLanguage = { viewModel.setLanguage(it) },
                                        onSelectTonic = { viewModel.setSaTonic(it) },
                                        onSelectNotation = { viewModel.setNotationSystem(it) }
                                    )
                                }
                                TeacherTab.PROFILE -> {
                                    if (authSession is AuthSessionState.Ready) {
                                        NaadProfileScreen(
                                            prefs = prefs,
                                            strings = strings,
                                            authSession = authSession,
                                            student = appState.currentStudent,
                                            levels = appState.levels,
                                            cloudSyncState = cloudSyncState,
                                            onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                            onSelectLevel = { viewModel.updateApprovedLevel(it) },
                                            onSelectRole = { role -> viewModel.switchWorkspace(role) },
                                            onBackUpNow = { viewModel.backUpToCloud() },
                                            onRestoreNow = { viewModel.restoreFromCloud() },
                                            onBeforeSignOut = { viewModel.prepareForSignOut() }
                                        )
                                    }
                                }
                            }
                        }

                        UserRole.PARENT -> {
                            BackHandler(enabled = activeUtilityTab != UtilityTab.HOME || prefs.registeredRole != UserRole.PARENT) {
                                if (activeUtilityTab != UtilityTab.HOME) {
                                    activeUtilityTab = UtilityTab.HOME
                                } else {
                                    viewModel.switchWorkspace(prefs.registeredRole)
                                }
                            }
                            when (activeUtilityTab) {
                                UtilityTab.HOME, UtilityTab.RECORDINGS -> {
                                    ParentReadOnlyWorkspaceScreen(
                                        state = appState,
                                        strings = strings,
                                        onSelectChild = { viewModel.selectParentChild(it) }
                                    )
                                }
                                UtilityTab.SETTINGS -> {
                                    NaadSettingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        onSelectTheme = { viewModel.setThemePalette(it) },
                                        onSelectLanguage = { viewModel.setLanguage(it) },
                                        onSelectTonic = { viewModel.setSaTonic(it) },
                                        onSelectNotation = { viewModel.setNotationSystem(it) },
                                        showMusicPreferences = false
                                    )
                                }
                                UtilityTab.PROFILE -> {
                                    if (authSession is AuthSessionState.Ready) {
                                        NaadProfileScreen(
                                            prefs = prefs,
                                            strings = strings,
                                            authSession = authSession,
                                            student = appState.currentStudent,
                                            levels = appState.levels,
                                            cloudSyncState = cloudSyncState,
                                            onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                            onSelectLevel = { viewModel.updateApprovedLevel(it) },
                                            onSelectRole = { role -> viewModel.switchWorkspace(role) },
                                            onBackUpNow = { viewModel.backUpToCloud() },
                                            onRestoreNow = { viewModel.restoreFromCloud() },
                                            onBeforeSignOut = { viewModel.prepareForSignOut() }
                                        )
                                    }
                                }
                            }
                        }

                        UserRole.ADMIN -> {
                            BackHandler(enabled = true) {
                                if (activeUtilityTab != UtilityTab.HOME) {
                                    activeUtilityTab = UtilityTab.HOME
                                } else {
                                    viewModel.switchWorkspace(UserRole.STUDENT)
                                }
                            }
                            when (activeUtilityTab) {
                                UtilityTab.HOME -> {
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
                                UtilityTab.RECORDINGS -> {
                                    val raagOptions = remember(appState.allCurriculum) {
                                        appState.allCurriculum
                                            .filter { it.pillar == "RAAG" }
                                            .map { it.raagOrTopic }
                                            .distinct()
                                            .sorted()
                                    }
                                    MyRecordingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        recordings = appState.visibleRecordingsFor(UserRole.ADMIN, false),
                                        playbackState = playbackState,
                                        onPlayRecording = { rec -> viewModel.playAudioFile("rec_${rec.id}", rec.filePath) },
                                        onStopAudio = { viewModel.stopAudio() },
                                        onDeleteRecording = { viewModel.deleteRecording(it) },
                                        availableRaags = raagOptions,
                                        onUploadAudio = { title, raag, compType, visibility, uri ->
                                            viewModel.saveUploadedLibraryAudio(title, raag, compType, visibility, uri)
                                        }
                                    )
                                }
                                UtilityTab.SETTINGS -> {
                                    NaadSettingsScreen(
                                        prefs = prefs,
                                        strings = strings,
                                        onSelectTheme = { viewModel.setThemePalette(it) },
                                        onSelectLanguage = { viewModel.setLanguage(it) },
                                        onSelectTonic = { viewModel.setSaTonic(it) },
                                        onSelectNotation = { viewModel.setNotationSystem(it) }
                                    )
                                }
                                UtilityTab.PROFILE -> {
                                    if (authSession is AuthSessionState.Ready) {
                                        NaadProfileScreen(
                                            prefs = prefs,
                                            strings = strings,
                                            authSession = authSession,
                                            student = appState.currentStudent,
                                            levels = appState.levels,
                                            cloudSyncState = cloudSyncState,
                                            onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                            onSelectLevel = { viewModel.updateApprovedLevel(it) },
                                            onSelectRole = { role -> viewModel.switchWorkspace(role) },
                                            onBackUpNow = { viewModel.backUpToCloud() },
                                            onRestoreNow = { viewModel.restoreFromCloud() },
                                            onBeforeSignOut = { viewModel.prepareForSignOut() }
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

    if (showProfileSheet) {
        ProfileWorkspaceSheet(
            prefs = prefs,
            authSession = authSession,
            onDismiss = { showProfileSheet = false },
            onExitGuestToSignIn = { viewModel.exitGuestModeToSignIn() }
        )
    }

    if (showGuestSignInDialog && isGuest) {
        GuestUnlockDialog(
            language = prefs.language,
            lockedFeatureTitle = guestLockFeatureTitle,
            onDismiss = { showGuestSignInDialog = false },
            onSignedIn = { showGuestSignInDialog = false }
        )
    }
}
