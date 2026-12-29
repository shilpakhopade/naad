package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.NaadAudioEngine
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.audio.SwaraToken
import com.example.audio.TaalMatra
import com.example.auth.isVerifiedNaadAdmin
import com.example.data.NaadRepository
import com.example.data.ai.GroundedQuizQuestion
import com.example.data.ai.NaadQuizAiService
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.AssessmentEntity
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.NaadDatabase
import com.example.data.local.NaadPreferencesStore
import com.example.BuildConfig
import com.example.data.local.NaadUserPreferences
import com.example.data.local.PublicSubmissionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RiyaazLogEntity
import com.example.data.local.RiyaazRoutineEntity
import com.example.data.local.RoleDraftEntity
import com.example.data.local.ServerAppConfig
import com.example.data.local.StudentProfileEntity
import com.example.data.remote.NaadAppConfigRepository
import com.example.data.remote.NaadRelationshipRepository
import com.example.data.remote.NaadCloudBackupRepository
import com.example.data.remote.NaadSharedCurriculumRepository
import com.example.data.remote.UserCloudProfile
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.NotationSystem
import com.example.model.QuizCategory
import com.example.model.QuizDifficulty
import com.example.model.SaTonic
import com.example.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface QuizGenState {
    data object Idle : QuizGenState
    data object Loading : QuizGenState
    data class Ready(val questions: List<GroundedQuizQuestion>) : QuizGenState
    data class Error(val message: String) : QuizGenState
}

sealed interface CloudSyncState {
    data object Idle : CloudSyncState
    data object Working : CloudSyncState
    data class Message(val text: String, val isError: Boolean = false) : CloudSyncState
}

sealed interface AuthSessionState {
    data object Checking : AuthSessionState
    data object SignedOut : AuthSessionState
    data object Guest : AuthSessionState
    data class NeedsOnboarding(
        val uid: String,
        val suggestedName: String,
        val email: String,
        val isVerifiedAdmin: Boolean,
        val isSubmitting: Boolean = false,
        val errorMessage: String? = null
    ) : AuthSessionState
    data class Ready(
        val uid: String,
        val profile: UserCloudProfile,
        val email: String,
        val isVerifiedAdmin: Boolean
    ) : AuthSessionState
    data class Error(
        val uid: String,
        val message: String
    ) : AuthSessionState
}

data class SharedCloudStatus(
    val signedInEmail: String? = null,
    val isLiveConnected: Boolean = false,
    val syncedCount: Int = 0,
    val errorMessage: String? = null
)

data class RiyaazTimerState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0
)

data class NaadAppState(
    val prefs: NaadUserPreferences = NaadUserPreferences(),
    val levels: List<AbgmvLevelEntity> = emptyList(),
    val allCurriculum: List<CurriculumItemEntity> = emptyList(),
    val students: List<StudentProfileEntity> = emptyList(),
    val routines: List<RiyaazRoutineEntity> = emptyList(),
    val riyaazLogs: List<RiyaazLogEntity> = emptyList(),
    val homework: List<HomeworkEntity> = emptyList(),
    val assessments: List<AssessmentEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val recordings: List<AudioRecordingEntity> = emptyList(),
    val publicSubmissions: List<PublicSubmissionEntity> = emptyList(),
    val isFullAccessAdmin: Boolean = false
) {
    val currentStudent: StudentProfileEntity?
        get() = students.firstOrNull { it.id == prefs.activeStudentId } ?: students.firstOrNull()

    val currentParentChild: StudentProfileEntity?
        get() = students.firstOrNull { it.id == prefs.activeParentChildId } ?: students.firstOrNull()

    val studentActiveLevels: List<AbgmvLevelEntity>
        get() = levels.filter { it.levelOrder <= STUDENT_MAX_ACTIVE_LEVEL_ORDER }

    val studentApprovedCurriculum: List<CurriculumItemEntity>
        get() {
            val studentMaxLvl = currentStudent?.approvedLevelOrder ?: if (isFullAccessAdmin) 7 else 1
            val maxLvl = minOf(studentMaxLvl, STUDENT_MAX_ACTIVE_LEVEL_ORDER)
            return allCurriculum.filter {
                it.levelOrder <= maxLvl &&
                    it.contentStatus == "ACTIVE" &&
                    if (it.pillar == "RAAG") {
                        it.sharingTier == "OFFICIAL" ||
                            it.sharingTier == "GROUP" ||
                            it.sharingTier == "PUBLIC_APPROVED" ||
                            (it.subType == "RAAG_COMPLETE" && allCurriculum.any { composition ->
                                composition.subType == "BANDISH" &&
                                    composition.contentStatus == "ACTIVE" &&
                                    composition.sharingTier == "PUBLIC_APPROVED" &&
                                    composition.sourceId.startsWith("${it.id}:")
                            })
                    } else {
                        it.sharingTier == "OFFICIAL" || it.sharingTier == "GROUP" || it.sharingTier == "PUBLIC_APPROVED"
                    }
            }
        }

    val guestPreviewCatalog: List<CurriculumItemEntity>
        get() = allCurriculum.filter {
            it.levelOrder <= STUDENT_MAX_ACTIVE_LEVEL_ORDER &&
                it.contentStatus == "ACTIVE" &&
                (it.sharingTier == "OFFICIAL" || it.sharingTier == "GROUP" || it.sharingTier == "PUBLIC_APPROVED")
        }

    fun visibleRecordingsFor(role: UserRole, isGuest: Boolean): List<AudioRecordingEntity> {
        val activeStudentId = if (role == UserRole.PARENT) currentParentChild?.id else currentStudent?.id
        return recordings.filter { rec ->
            when {
                role == UserRole.TEACHER || role == UserRole.ADMIN -> true
                isGuest -> false
                role == UserRole.STUDENT ->
                    rec.ownerRole.equals("STUDENT", ignoreCase = true) &&
                        !rec.category.equals("COMPOSITION", ignoreCase = true) &&
                        rec.compositionType.isBlank() &&
                        (activeStudentId == null || rec.studentId == activeStudentId)
                else -> rec.studentId == activeStudentId || activeStudentId == null
            }
        }
    }
}

const val STUDENT_MAX_ACTIVE_LEVEL_ORDER = 7 // Visharad Poorna
private val disableAuthForTesting = BuildConfig.DISABLE_AUTH_FOR_TESTING

class NaadViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NaadDatabase.getInstance(application)
    private val prefsStore = NaadPreferencesStore(application)
    private val quizAiService = NaadQuizAiService()
    private val cloudBackupRepo = NaadCloudBackupRepository(application)
    private val sharedCurriculumRepo = NaadSharedCurriculumRepository(application)
    private val appConfigRepo = NaadAppConfigRepository(application)
    private val relationshipRepo = NaadRelationshipRepository(application)
    private val repository = NaadRepository(
        db.naadDao(),
        prefsStore,
        quizAiService,
        cloudBackupRepo,
        sharedCurriculumRepo,
        appConfigRepo,
        relationshipRepo
    )
    val audioEngine = NaadAudioEngine(application)

    val playbackState: StateFlow<PlaybackState> = audioEngine.playbackState
    val recordingState: StateFlow<RecordingState> = audioEngine.recordingState

    private val _quizGenState = MutableStateFlow<QuizGenState>(QuizGenState.Idle)
    val quizGenState: StateFlow<QuizGenState> = _quizGenState.asStateFlow()

    private val _teacherQuizDraftState = MutableStateFlow<QuizGenState>(QuizGenState.Idle)
    val teacherQuizDraftState: StateFlow<QuizGenState> = _teacherQuizDraftState.asStateFlow()

    private val _cloudSyncState = MutableStateFlow<CloudSyncState>(CloudSyncState.Idle)
    val cloudSyncState: StateFlow<CloudSyncState> = _cloudSyncState.asStateFlow()

    private val _sharedCloudStatus = MutableStateFlow(SharedCloudStatus())
    val sharedCloudStatus: StateFlow<SharedCloudStatus> = _sharedCloudStatus.asStateFlow()

    private val _authSessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Checking)
    val authSessionState: StateFlow<AuthSessionState> = _authSessionState.asStateFlow()

    private val _isGuestSession = MutableStateFlow(false)
    private val _isFullAccessAdmin = MutableStateFlow(false)

    private var seedJob: Job? = null
    private var profileBootstrapJob: Job? = null
    private var sharedSyncJob: Job? = null
    private var appConfigSyncJob: Job? = null
    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        if (user != null && user.uid.isNotBlank()) {
            _isGuestSession.value = false
            _isFullAccessAdmin.value = user.isVerifiedNaadAdmin()
            bootstrapAuthenticatedUser(user)
        } else {
            _isFullAccessAdmin.value = false
            profileBootstrapJob?.cancel()
            profileBootstrapJob = null
            stopSharedCurriculumSync()
            _authSessionState.value = if (_isGuestSession.value) {
                AuthSessionState.Guest
            } else {
                AuthSessionState.SignedOut
            }
        }
    }

    private val _riyaazTimer = MutableStateFlow(RiyaazTimerState())
    val riyaazTimer: StateFlow<RiyaazTimerState> = _riyaazTimer.asStateFlow()
    private var timerJob: Job? = null

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val appState: StateFlow<NaadAppState> = combine(
        repository.preferences,
        repository.levels,
        repository.allCurriculum,
        repository.students,
        repository.routines
    ) { prefs, levels, curriculum, students, routines ->
        NaadAppState(
            prefs = prefs,
            levels = levels,
            allCurriculum = curriculum,
            students = students,
            routines = routines
        )
    }.combine(
        combine(
            repository.riyaazLogs,
            repository.homework,
            repository.assessments,
            repository.quizAttempts,
            repository.recordings
        ) { logs, hw, asmt, quizzes, recs ->
            listOf(logs, hw, asmt, quizzes, recs)
        }
    ) { base, lists ->
        @Suppress("UNCHECKED_CAST")
        base.copy(
            riyaazLogs = lists[0] as List<RiyaazLogEntity>,
            homework = lists[1] as List<HomeworkEntity>,
            assessments = lists[2] as List<AssessmentEntity>,
            quizAttempts = lists[3] as List<QuizAttemptEntity>,
            recordings = lists[4] as List<AudioRecordingEntity>
        )
    }.combine(
        combine(repository.publicSubmissions, _isFullAccessAdmin) { pubs, fullAdmin ->
            pubs to fullAdmin
        }
    ) { state, (pubs, fullAdmin) ->
        state.copy(publicSubmissions = pubs, isFullAccessAdmin = fullAdmin)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = NaadAppState()
    )

    val teacherDrafts: StateFlow<List<RoleDraftEntity>> = repository.draftsForRole(UserRole.TEACHER)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        seedJob = viewModelScope.launch {
            repository.ensureSeeded()
            if (disableAuthForTesting) {
                val savedPrefs = repository.preferences.first()
                val savedName = savedPrefs.displayName.ifBlank { null }
                if (savedName != null) {
                    val currentReady = _authSessionState.value as? AuthSessionState.Ready
                    if (currentReady != null) {
                        _authSessionState.value = currentReady.copy(
                            profile = currentReady.profile.copy(displayName = savedName)
                        )
                    }
                }
            }
        }
        if (disableAuthForTesting) {
            _isGuestSession.value = false
            _isFullAccessAdmin.value = true
            _authSessionState.value = AuthSessionState.Ready(
                uid = "dev_emulator_test",
                profile = UserCloudProfile(
                    userId = "dev_emulator_test",
                    displayName = "Ananya",
                    activeRole = UserRole.STUDENT,
                    theme = NaadThemePalette.ROYAL_PURPLE_GOLD,
                    language = NaadLanguage.EN,
                    showRoman = false,
                    saTonic = SaTonic.G_SHARP,
                    approvedLevelOrder = 7
                ),
                email = "naadaguru@gmail.com",
                isVerifiedAdmin = true
            )
        } else {
            Firebase.auth.addAuthStateListener(authStateListener)
        }
    }

    private fun bootstrapAuthenticatedUser(user: FirebaseUser, forceReload: Boolean = false) {
        val currentState = _authSessionState.value
        if (!forceReload) {
            if (currentState is AuthSessionState.Ready && currentState.uid == user.uid) return
            if (currentState is AuthSessionState.NeedsOnboarding && currentState.uid == user.uid) return
        }
        profileBootstrapJob?.cancel()
        _authSessionState.value = AuthSessionState.Checking
        profileBootstrapJob = viewModelScope.launch {
            seedJob?.join()
            val res = repository.fetchCloudUserProfile(user.uid)
            res.fold(
                onSuccess = { profile ->
                    if (profile == null) {
                        _authSessionState.value = AuthSessionState.NeedsOnboarding(
                            uid = user.uid,
                            suggestedName = user.displayName.orEmpty(),
                            email = user.email.orEmpty(),
                            isVerifiedAdmin = user.isVerifiedNaadAdmin()
                        )
                    } else {
                        val isAdminUser = user.isVerifiedNaadAdmin()
                        _isFullAccessAdmin.value = isAdminUser
                        repository.applyCloudProfileToLocal(profile, forceFullAccess = isAdminUser)
                        _authSessionState.value = AuthSessionState.Ready(
                            uid = user.uid,
                            profile = profile,
                            email = user.email.orEmpty(),
                            isVerifiedAdmin = isAdminUser
                        )
                        startSharedCurriculumSync(user.email ?: profile.displayName)
                    }
                },
                onFailure = { err ->
                    _authSessionState.value = AuthSessionState.Error(
                        uid = user.uid,
                        message = err.localizedMessage ?: "Unable to load your Naad account profile."
                    )
                }
            )
        }
    }

    fun retryAuthProfileLoad() {
        val user = Firebase.auth.currentUser
        if (user != null) {
            bootstrapAuthenticatedUser(user, forceReload = true)
        } else {
            _authSessionState.value = AuthSessionState.SignedOut
        }
    }

    fun completeSignUpOnboarding(
        displayName: String,
        role: UserRole,
        approvedLevelOrder: Int,
        language: NaadLanguage
    ) {
        val current = _authSessionState.value as? AuthSessionState.NeedsOnboarding ?: return
        val safeRole = if (role == UserRole.ADMIN && !current.isVerifiedAdmin) {
            UserRole.STUDENT
        } else {
            role
        }
        val cleanLevel = if (current.isVerifiedAdmin) 7 else approvedLevelOrder.coerceIn(1, 7)
        _authSessionState.value = current.copy(isSubmitting = true, errorMessage = null)
        viewModelScope.launch {
            seedJob?.join()
            repository.setLanguage(language)
            val basePrefs = appState.value.prefs.copy(language = language, activeRole = safeRole)
            val res = repository.createOrUpdateCloudUserProfile(
                displayName = displayName,
                role = safeRole,
                approvedLevelOrder = cleanLevel,
                prefs = basePrefs
            )
            res.fold(
                onSuccess = { profile ->
                    val isAdminUser = Firebase.auth.currentUser.isVerifiedNaadAdmin()
                    _isFullAccessAdmin.value = isAdminUser
                    repository.applyCloudProfileToLocal(profile, forceFullAccess = isAdminUser)
                    val email = Firebase.auth.currentUser?.email ?: current.email
                    _authSessionState.value = AuthSessionState.Ready(
                        uid = profile.userId,
                        profile = profile,
                        email = email,
                        isVerifiedAdmin = isAdminUser
                    )
                    startSharedCurriculumSync(email.ifBlank { profile.displayName })
                },
                onFailure = { err ->
                    _authSessionState.value = current.copy(
                        isSubmitting = false,
                        errorMessage = err.localizedMessage ?: "Could not save your profile. Please try again."
                    )
                }
            )
        }
    }

    fun enterGuestMode() {
        profileBootstrapJob?.cancel()
        profileBootstrapJob = null
        stopSharedCurriculumSync()
        _isFullAccessAdmin.value = false
        _isGuestSession.value = true
        _authSessionState.value = AuthSessionState.Guest
        viewModelScope.launch {
            seedJob?.join()
            repository.setActiveRole(UserRole.STUDENT)
        }
    }

    fun exitGuestModeToSignIn() {
        audioEngine.stopAll()
        if (_riyaazTimer.value.isRunning) {
            pauseRiyaazTimer()
        }
        _isGuestSession.value = false
        _authSessionState.value = AuthSessionState.SignedOut
    }

    fun prepareForSignOut() {
        audioEngine.stopAll()
        if (_riyaazTimer.value.isRunning) {
            pauseRiyaazTimer()
        }
        if (disableAuthForTesting) {
            _statusBanner.value = "Authentication is temporarily disabled for emulator testing."
            return
        }
        _isGuestSession.value = false
        profileBootstrapJob?.cancel()
        profileBootstrapJob = null
        stopSharedCurriculumSync()
    }

    private fun startSharedCurriculumSync(accountLabel: String) {
        if (sharedSyncJob?.isActive == true && _sharedCloudStatus.value.signedInEmail == accountLabel) {
            return
        }
        sharedSyncJob?.cancel()
        _sharedCloudStatus.value = SharedCloudStatus(
            signedInEmail = accountLabel,
            isLiveConnected = false,
            syncedCount = _sharedCloudStatus.value.syncedCount,
            errorMessage = null
        )
        sharedSyncJob = viewModelScope.launch {
            repository.observeSharedCurriculum()
                .catch { throwable ->
                    if (throwable is CancellationException) {
                        val cause = throwable.cause
                        if (cause is FirebaseFirestoreException) {
                            _sharedCloudStatus.value = _sharedCloudStatus.value.copy(
                                isLiveConnected = false,
                                errorMessage = cause.localizedMessage ?: "Live cloud sync paused."
                            )
                            return@catch
                        }
                        throw throwable
                    }
                    _sharedCloudStatus.value = _sharedCloudStatus.value.copy(
                        isLiveConnected = false,
                        errorMessage = throwable.localizedMessage ?: "Live cloud sync paused."
                    )
                }
                .collect { cloudItems ->
                    repository.mergeSharedCurriculumItems(cloudItems)
                    _sharedCloudStatus.value = SharedCloudStatus(
                        signedInEmail = accountLabel,
                        isLiveConnected = true,
                        syncedCount = cloudItems.size,
                        errorMessage = null
                    )
                }
        }
        appConfigSyncJob?.cancel()
        appConfigSyncJob = viewModelScope.launch {
            repository.observeServerAppConfig()
                .catch { throwable ->
                    if (throwable is CancellationException) {
                        if (throwable.cause is FirebaseFirestoreException) return@catch
                        throw throwable
                    }
                }
                .collect { config ->
                    if (config != null) {
                        repository.cacheServerAppConfig(config)
                    }
                }
        }
    }

    private fun stopSharedCurriculumSync() {
        sharedSyncJob?.cancel()
        sharedSyncJob = null
        appConfigSyncJob?.cancel()
        appConfigSyncJob = null
        _sharedCloudStatus.value = SharedCloudStatus()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    // AC-1: Multi-Role Isolation — pause active audio cleanly, preserve drafts per role
    fun switchWorkspace(newRole: UserRole) {
        val isAdminAllowed = disableAuthForTesting || Firebase.auth.currentUser.isVerifiedNaadAdmin()
        if (newRole == UserRole.ADMIN && !isAdminAllowed) {
            _statusBanner.value = "Admin role requires authorized admin access."
            return
        }
        audioEngine.stopAll()
        if (_riyaazTimer.value.isRunning) {
            pauseRiyaazTimer()
        }
        viewModelScope.launch {
            repository.setActiveRole(newRole)
            val ready = _authSessionState.value as? AuthSessionState.Ready
            if (ready != null) {
                val level = appState.value.currentStudent?.approvedLevelOrder ?: ready.profile.approvedLevelOrder
                val updatedPrefs = appState.value.prefs.copy(activeRole = newRole)
                _authSessionState.value = ready.copy(profile = ready.profile.copy(activeRole = newRole))
                if (Firebase.auth.currentUser != null) {
                    repository.createOrUpdateCloudUserProfile(
                        displayName = ready.profile.displayName,
                        role = newRole,
                        approvedLevelOrder = level,
                        prefs = updatedPrefs
                    )
                }
            }
        }
    }

    fun updateDisplayName(newDisplayName: String) {
        val cleanName = newDisplayName.trim().take(80)
        if (cleanName.isBlank()) return
        val ready = _authSessionState.value as? AuthSessionState.Ready ?: return
        viewModelScope.launch {
            repository.updateLocalDisplayName(cleanName, ready.uid)
            val level = appState.value.currentStudent?.approvedLevelOrder ?: ready.profile.approvedLevelOrder
            if (Firebase.auth.currentUser != null) {
                val res = repository.createOrUpdateCloudUserProfile(
                    displayName = cleanName,
                    role = appState.value.prefs.activeRole,
                    approvedLevelOrder = level,
                    prefs = appState.value.prefs
                )
                res.fold(
                    onSuccess = { updated ->
                        _authSessionState.value = ready.copy(profile = updated)
                        _statusBanner.value = if (appState.value.prefs.language == NaadLanguage.MR) {
                            "प्रदर्शित नाव जतन केले."
                        } else {
                            "Display name updated."
                        }
                    },
                    onFailure = { err ->
                        _authSessionState.value = ready.copy(
                            profile = ready.profile.copy(displayName = cleanName)
                        )
                        _statusBanner.value = err.localizedMessage ?: "Saved locally; cloud sync paused."
                    }
                )
            } else {
                _authSessionState.value = ready.copy(
                    profile = ready.profile.copy(displayName = cleanName)
                )
                _statusBanner.value = if (appState.value.prefs.language == NaadLanguage.MR) {
                    "प्रदर्शित नाव जतन केले."
                } else {
                    "Display name updated."
                }
            }
        }
    }

    fun updateApprovedLevel(levelOrder: Int) {
        val cleanLevel = levelOrder.coerceIn(1, 7)
        val ready = _authSessionState.value as? AuthSessionState.Ready
        viewModelScope.launch {
            repository.updateLocalApprovedLevel(cleanLevel, ready?.uid)
            if (ready != null) {
                if (Firebase.auth.currentUser != null) {
                    val res = repository.createOrUpdateCloudUserProfile(
                        displayName = ready.profile.displayName,
                        role = appState.value.prefs.activeRole,
                        approvedLevelOrder = cleanLevel,
                        prefs = appState.value.prefs
                    )
                    res.fold(
                        onSuccess = { updated ->
                            _authSessionState.value = ready.copy(profile = updated)
                        },
                        onFailure = {
                            _authSessionState.value = ready.copy(
                                profile = ready.profile.copy(approvedLevelOrder = cleanLevel)
                            )
                        }
                    )
                } else {
                    _authSessionState.value = ready.copy(
                        profile = ready.profile.copy(approvedLevelOrder = cleanLevel)
                    )
                }
            }
            val levelName = appState.value.levels.firstOrNull { it.levelOrder == cleanLevel }
                ?.let { if (appState.value.prefs.language == NaadLanguage.MR) it.nameMr else it.nameEn }
                ?.substringBefore(" (")
                ?: cleanLevel.toString()
            _statusBanner.value = if (appState.value.prefs.language == NaadLanguage.MR) {
                "स्तर बदलला: $levelName"
            } else {
                "Level set to $levelName"
            }
        }
    }

    fun setThemePalette(palette: NaadThemePalette) {
        viewModelScope.launch { repository.setThemePalette(palette) }
    }

    fun setLanguage(language: NaadLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setShowRoman(show: Boolean) {
        viewModelScope.launch { repository.setShowRoman(show) }
    }

    fun setSaTonic(tonic: SaTonic) {
        viewModelScope.launch { repository.setSaTonic(tonic) }
        if (audioEngine.playbackState.value.isTanpuraPlaying) {
            audioEngine.startTanpura(tonic)
        }
    }

    fun setNotationSystem(system: NotationSystem) {
        viewModelScope.launch { repository.setNotationSystem(system) }
    }

    fun setSelectedLevelFilter(levelOrder: Int?) {
        viewModelScope.launch { repository.setSelectedLevelFilter(levelOrder) }
    }

    fun selectParentChild(studentId: String) {
        audioEngine.stopAll()
        viewModelScope.launch { repository.setActiveParentChildId(studentId) }
    }

    // Audio playback
    fun playSwaraSequence(streamId: String, tokens: List<SwaraToken>, isPianoRef: Boolean = true) {
        audioEngine.playSwaraSequence(streamId, tokens, appState.value.prefs.saTonic, isPianoRef)
    }

    fun playSingleSwara(token: SwaraToken, streamId: String) {
        audioEngine.playSingleSwara(token, appState.value.prefs.saTonic, streamId)
    }

    fun toggleTanpura() {
        audioEngine.toggleTanpura(appState.value.prefs.saTonic)
    }

    fun playTaalGrid(streamId: String, matras: List<TaalMatra>, tempoMsPerBeat: Int = 520) {
        audioEngine.playTaalCycle(streamId, matras, tempoMsPerBeat = tempoMsPerBeat, saTonic = appState.value.prefs.saTonic)
    }

    fun playSingleBol(accent: com.example.audio.TaalAccent, streamId: String = "single_bol") {
        audioEngine.playSingleTablaBol(accent, appState.value.prefs.saTonic, streamId)
    }

    fun playAudioFile(streamId: String, pathOrUri: String) {
        audioEngine.playAudioFileOrUri(streamId, pathOrUri) { err ->
            _statusBanner.value = err
        }
    }

    fun stopAudio() {
        audioEngine.stopPlaybackOnly()
    }

    fun startMicRecording() {
        audioEngine.startRecording()
    }

    fun stopAndSaveMicRecording(title: String, category: String, raagTag: String, onSaved: (AudioRecordingEntity) -> Unit = {}) {
        val result = audioEngine.stopRecording()
        if (result != null) {
            val (path, durationMs) = result
            val studentId = appState.value.currentStudent?.id ?: "stu_ananya"
            val rec = AudioRecordingEntity(
                id = "rec_${System.currentTimeMillis()}",
                studentId = studentId,
                title = title.ifBlank { "Vocal Take" },
                category = category,
                raagTag = raagTag,
                filePath = path,
                durationMs = durationMs,
                createdAtMs = System.currentTimeMillis()
            )
            viewModelScope.launch {
                repository.saveRecording(rec)
                onSaved(rec)
                _statusBanner.value = "Saved recording: ${rec.title}"
            }
        }
    }

    fun saveImportedAudioRecord(title: String, category: String, raagTag: String, uriString: String, onSaved: (AudioRecordingEntity) -> Unit = {}) {
        val state = appState.value
        val studentId = state.currentStudent?.id ?: "stu_ananya"
        val rec = AudioRecordingEntity(
            id = "rec_${System.currentTimeMillis()}",
            studentId = studentId,
            title = title.ifBlank { "Attached Audio" },
            category = category,
            raagTag = raagTag,
            filePath = uriString,
            durationMs = 0L,
            createdAtMs = System.currentTimeMillis(),
            visibility = "PRIVATE",
            ownerRole = state.prefs.activeRole.name,
            ownerId = (_authSessionState.value as? AuthSessionState.Ready)?.uid.orEmpty()
        )
        viewModelScope.launch {
            repository.saveRecording(rec)
            onSaved(rec)
        }
    }

    fun saveUploadedLibraryAudio(
        title: String,
        raagTag: String,
        compositionType: String,
        visibility: String,
        uriString: String,
        onSaved: (AudioRecordingEntity) -> Unit = {}
    ) {
        val state = appState.value
        val role = state.prefs.activeRole
        val uid = (_authSessionState.value as? AuthSessionState.Ready)?.uid.orEmpty()
        val safeVisibility = if (visibility == "RESTRICTED") "RESTRICTED" else "PUBLIC"
        val ownerKey = when (role) {
            UserRole.TEACHER, UserRole.ADMIN -> uid.ifBlank { "teacher_local" }
            else -> state.currentStudent?.id ?: uid
        }
        val rec = AudioRecordingEntity(
            id = "rec_lib_${System.currentTimeMillis()}",
            studentId = state.currentStudent?.id ?: "stu_ananya",
            title = title.trim().ifBlank { "Uploaded Audio" },
            category = "COMPOSITION",
            raagTag = raagTag.trim(),
            filePath = uriString,
            durationMs = 0L,
            createdAtMs = System.currentTimeMillis(),
            compositionType = compositionType.trim(),
            visibility = safeVisibility,
            ownerRole = role.name,
            ownerId = ownerKey
        )
        viewModelScope.launch {
            repository.saveRecording(rec)
            onSaved(rec)
            val isMr = state.prefs.language == NaadLanguage.MR
            _statusBanner.value = if (isMr) {
                "ऑडिओ अपलोड झाला: ${rec.title}"
            } else {
                "Uploaded audio: ${rec.title}"
            }
        }
    }

    fun deleteRecording(recording: AudioRecordingEntity) {
        if (playbackState.value.activeStreamId == "rec_${recording.id}") {
            audioEngine.stopPlaybackOnly()
        }
        viewModelScope.launch {
            repository.deleteRecording(recording)
            _statusBanner.value = "Recording deleted."
        }
    }

    // Student notes
    fun saveStudentNote(itemId: String, note: String) {
        viewModelScope.launch {
            repository.updateStudentNote(itemId, note)
            _statusBanner.value = "Personal note saved."
        }
    }

    // Riyaaz Timer & Logging
    fun startRiyaazTimer() {
        if (_riyaazTimer.value.isRunning) return
        _riyaazTimer.value = _riyaazTimer.value.copy(isRunning = true)
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _riyaazTimer.value = _riyaazTimer.value.copy(
                    elapsedSeconds = _riyaazTimer.value.elapsedSeconds + 1
                )
            }
        }
    }

    fun pauseRiyaazTimer() {
        timerJob?.cancel()
        timerJob = null
        _riyaazTimer.value = _riyaazTimer.value.copy(isRunning = false)
    }

    fun adjustRiyaazSeconds(deltaSeconds: Int) {
        val next = (_riyaazTimer.value.elapsedSeconds + deltaSeconds).coerceAtLeast(0)
        _riyaazTimer.value = _riyaazTimer.value.copy(elapsedSeconds = next)
    }

    fun logRiyaazSession(
        routineTitle: String,
        targetMinutes: Int,
        dayOfWeek: Int,
        notes: String,
        recordingId: String?
    ) {
        pauseRiyaazTimer()
        val seconds = _riyaazTimer.value.elapsedSeconds.coerceAtLeast(60)
        val studentId = appState.value.currentStudent?.id ?: "stu_ananya"
        val log = RiyaazLogEntity(
            id = "log_${System.currentTimeMillis()}",
            studentId = studentId,
            dateIso = "2026-12-18",
            dayOfWeek = dayOfWeek,
            routineTitle = routineTitle,
            loggedSeconds = seconds,
            targetMinutes = targetMinutes,
            recordingId = recordingId,
            notes = notes,
            flaggedForAttention = false,
            teacherFeedback = "",
            createdAtMs = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveRiyaazLog(log)
            _riyaazTimer.value = RiyaazTimerState()
            _statusBanner.value = "Riyaaz logged (${seconds / 60}m)."
        }
    }

    // Homework (Strictly Assigned -> Submitted -> Reviewed)
    fun attachDraftToHomework(hw: HomeworkEntity, path: String, title: String) {
        viewModelScope.launch {
            repository.attachHomeworkDraft(hw, path, title)
            _statusBanner.value = "Draft attached. You can swap it anytime before Final Submit."
        }
    }

    fun submitHomeworkFinal(hw: HomeworkEntity, studentNote: String) {
        viewModelScope.launch {
            val isUpdate = hw.status == "SUBMITTED"
            repository.submitHomeworkFinal(hw, studentNote)
            _statusBanner.value = if (isUpdate) {
                "Homework updated for Guru review."
            } else {
                "Homework submitted for Guru review."
            }
        }
    }

    // Quizzes (Firebase AI Logic, Grounded)
    fun generateStudentQuiz(category: QuizCategory, difficulty: QuizDifficulty, count: Int) {
        val state = appState.value
        val studentMaxLvl = state.currentStudent?.approvedLevelOrder ?: if (state.isFullAccessAdmin) 7 else 1
        val maxLvl = minOf(studentMaxLvl, STUDENT_MAX_ACTIVE_LEVEL_ORDER)
        val sources = state.studentApprovedCurriculum
        viewModelScope.launch {
            _quizGenState.value = QuizGenState.Loading
            try {
                val res = repository.generateGroundedQuiz(
                    category = category,
                    difficulty = difficulty,
                    questionCount = count,
                    approvedLevelOrder = maxLvl,
                    language = state.prefs.language,
                    authorizedSources = sources
                )
                _quizGenState.value = res.fold(
                    onSuccess = { QuizGenState.Ready(it) },
                    onFailure = { QuizGenState.Error(it.localizedMessage ?: "Failed to generate grounded quiz.") }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun resetStudentQuiz() {
        _quizGenState.value = QuizGenState.Idle
    }

    fun submitStudentQuiz(
        category: QuizCategory,
        difficulty: QuizDifficulty,
        questions: List<GroundedQuizQuestion>,
        selectedIndices: Map<Int, Int>
    ) {
        val score = questions.indices.count { idx -> selectedIndices[idx] == questions[idx].correctIndex }
        val studentId = appState.value.currentStudent?.id ?: "stu_ananya"
        viewModelScope.launch {
            repository.saveQuizAttempt(
                studentId = studentId,
                category = category,
                difficulty = difficulty,
                questions = questions,
                score = score,
                assignedByTeacher = false,
                isTeacherApproved = false
            )
            // Practice Quiz recorded with PRACTICE_QUIZ badge; formal marks unaffected (AC-5)
            repository.addAssessment(
                AssessmentEntity(
                    id = "pq_${System.currentTimeMillis()}",
                    studentId = studentId,
                    title = "${category.labelEn} (${difficulty.labelEn})",
                    origin = "PRACTICE_QUIZ",
                    score = score,
                    maxScore = questions.size,
                    levelOrder = appState.value.currentStudent?.approvedLevelOrder ?: if (appState.value.isFullAccessAdmin) 7 else 1,
                    remarks = "Self-practice quiz (formal marks unaffected).",
                    dateIso = "2026-12-18"
                )
            )
        }
    }

    fun savePreloadedQuizAttempt(
        quizId: String,
        score: Int,
        questionCount: Int,
        answersJson: String = ""
    ) {
        val studentId = appState.value.currentStudent?.id ?: "stu_ananya"
        viewModelScope.launch {
            repository.savePreloadedQuizAttempt(
                studentId = studentId,
                quizId = quizId,
                score = score,
                questionCount = questionCount,
                answersJson = answersJson
            )
            _statusBanner.value = "Quiz saved: $score / $questionCount"
        }
    }

    // Teacher Actions
    fun resolveLevelRequest(student: StudentProfileEntity, approve: Boolean) {
        viewModelScope.launch {
            repository.resolveLevelRequest(student, approve)
            _statusBanner.value = if (approve) "Approved level upgrade for ${student.name}." else "Declined level upgrade."
        }
    }

    fun updateStudentTeacherNote(student: StudentProfileEntity, note: String) {
        viewModelScope.launch {
            repository.updateStudentTeacherNote(student, note)
            _statusBanner.value = "Student note updated."
        }
    }

    fun saveTeacherRiyaazPlan(
        scope: String,
        targetId: String,
        dayOfWeek: Int,
        title: String,
        focusSummary: String,
        targetMinutes: Int,
        isTemporaryOverride: Boolean,
        isDraft: Boolean,
        teacherNote: String,
        guideAudioPath: String? = null,
        guideAudioTitle: String? = null
    ) {
        val id = "rt_${scope}_${targetId}_$dayOfWeek".replace(" ", "_")
        val routine = RiyaazRoutineEntity(
            id = id,
            scope = scope,
            targetId = targetId,
            dayOfWeek = dayOfWeek,
            title = title,
            focusSummary = focusSummary,
            targetMinutes = targetMinutes.coerceIn(5, 180),
            isTemporaryOverride = isTemporaryOverride,
            isDraft = isDraft,
            teacherNote = teacherNote,
            guideAudioPath = guideAudioPath?.takeIf { it.isNotBlank() },
            guideAudioTitle = guideAudioTitle?.takeIf { it.isNotBlank() }
        )
        viewModelScope.launch {
            repository.saveRiyaazRoutine(routine)
            if (isDraft) {
                repository.saveRoleDraft(
                    RoleDraftEntity(
                        roleKey = "TEACHER:riyaaz_$targetId",
                        roleName = UserRole.TEACHER.name,
                        draftTitle = title,
                        draftBody = focusSummary,
                        draftTargetId = targetId,
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
            }
            _statusBanner.value = if (isDraft) "Saved hidden Teacher Riyaaz draft." else "Published Riyaaz plan ($scope)."
        }
    }

    fun restoreDefaultRiyaazFor(scope: String, targetId: String, dayOfWeek: Int) {
        val id = "rt_${scope}_${targetId}_$dayOfWeek".replace(" ", "_")
        viewModelScope.launch {
            repository.deleteRiyaazRoutine(id)
            _statusBanner.value = "Restored default Riyaaz routine for day $dayOfWeek."
        }
    }

    fun saveRiyaazFeedback(log: RiyaazLogEntity, feedback: String) {
        viewModelScope.launch {
            repository.saveRiyaazFeedback(log, feedback)
            _statusBanner.value = "Riyaaz feedback sent."
        }
    }

    fun createTeacherHomework(studentId: String, title: String, instructions: String, dueDateIso: String, sharingTier: String) {
        val hw = HomeworkEntity(
            id = "hw_${System.currentTimeMillis()}",
            studentId = studentId,
            title = title,
            instructions = instructions,
            dueDateIso = dueDateIso.ifBlank { "2026-12-25" },
            status = "ASSIGNED",
            draftRecordingPath = null,
            draftRecordingTitle = null,
            submittedRecordingPath = null,
            submittedRecordingTitle = null,
            studentNote = "",
            teacherFeedback = "",
            sharingTier = sharingTier,
            createdAtMs = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.createHomework(hw)
            _statusBanner.value = "Homework assigned."
        }
    }

    fun markHomeworkReviewed(hw: HomeworkEntity, feedback: String) {
        viewModelScope.launch {
            repository.markHomeworkReviewed(hw, feedback)
            _statusBanner.value = "Homework marked Reviewed."
        }
    }

    fun recordTeacherAssessment(studentId: String, title: String, score: Int, maxScore: Int, levelOrder: Int, remarks: String) {
        val assessment = AssessmentEntity(
            id = "asmt_${System.currentTimeMillis()}",
            studentId = studentId,
            title = title,
            origin = "TEACHER_ASSESSMENT",
            score = score.coerceAtLeast(0),
            maxScore = maxScore.coerceAtLeast(1),
            levelOrder = levelOrder.coerceIn(1, 7),
            remarks = remarks,
            dateIso = "2026-12-18"
        )
        viewModelScope.launch {
            repository.addAssessment(assessment)
            _statusBanner.value = "Teacher assessment recorded."
        }
    }

    fun generateTeacherQuiz(category: QuizCategory, difficulty: QuizDifficulty, count: Int, levelOrder: Int) {
        val sources = appState.value.allCurriculum.filter { it.levelOrder <= levelOrder }
        viewModelScope.launch {
            _teacherQuizDraftState.value = QuizGenState.Loading
            try {
                val res = repository.generateGroundedQuiz(
                    category = category,
                    difficulty = difficulty,
                    questionCount = count,
                    approvedLevelOrder = levelOrder,
                    language = appState.value.prefs.language,
                    authorizedSources = sources
                )
                _teacherQuizDraftState.value = res.fold(
                    onSuccess = { QuizGenState.Ready(it) },
                    onFailure = { QuizGenState.Error(it.localizedMessage ?: "Failed to generate teacher quiz.") }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun approveAndAssignTeacherQuiz(studentId: String, category: QuizCategory, difficulty: QuizDifficulty, questions: List<GroundedQuizQuestion>) {
        viewModelScope.launch {
            repository.saveQuizAttempt(
                studentId = studentId,
                category = category,
                difficulty = difficulty,
                questions = questions,
                score = 0,
                assignedByTeacher = true,
                isTeacherApproved = true
            )
            _teacherQuizDraftState.value = QuizGenState.Idle
            _statusBanner.value = "Approved AI quiz assigned to student."
        }
    }

    fun publishTeacherSupplementaryMaterial(
        title: String,
        pillar: String,
        levelOrder: Int,
        body: String,
        sharingTier: String,
        sourceCitation: String
    ) {
        viewModelScope.launch {
            if (sharingTier == "PUBLIC_PENDING") {
                val authorName = (_authSessionState.value as? AuthSessionState.Ready)
                    ?.profile?.displayName?.ifBlank { null }
                    ?: appState.value.currentStudent?.name?.ifBlank { null }
                    ?: "Naad Teacher"
                // Only Tier 3 (Public Naad Library) enters Admin Review Queue
                repository.submitToPublicReview(
                    PublicSubmissionEntity(
                        id = "pub_${System.currentTimeMillis()}",
                        teacherName = authorName,
                        title = title,
                        pillar = pillar,
                        levelOrder = levelOrder,
                        contentSummary = body,
                        sourceCitation = sourceCitation.ifBlank { "ABGMV-TEACHER-CONTRIB" },
                        status = "PENDING",
                        reviewerNote = "",
                        createdAtMs = System.currentTimeMillis()
                    )
                )
                _statusBanner.value = "Submitted to Public Naad Library Admin Review Queue."
            } else {
                // Tier 1 (Only me) & Tier 2 (My students / groups) bypass admin review
                repository.upsertCurriculumItem(
                    CurriculumItemEntity(
                        id = "custom_${System.currentTimeMillis()}",
                        levelOrder = levelOrder,
                        pillar = pillar,
                        subType = "CONCEPT",
                        raagOrTopic = title,
                        thaatOrGroup = if (sharingTier == "ONLY_ME") "Private Teacher Note" else "Assigned Group Material",
                        sourceId = "TEACHER-${System.currentTimeMillis()}",
                        sourceCitation = sourceCitation.ifBlank { "Teacher Supplementary Note" },
                        titleEn = title,
                        titleHi = title,
                        titleMr = title,
                        bodyEn = body,
                        bodyHi = body,
                        bodyMr = body,
                        sharingTier = sharingTier,
                        createdByRole = "TEACHER"
                    )
                )
                _statusBanner.value = if (sharingTier == "ONLY_ME") "Saved private note (bypasses admin review)." else "Published to your students (bypasses admin review)."
            }
        }
    }

    // Curriculum Admin Actions
    fun saveAdminCurriculumItem(item: CurriculumItemEntity) {
        viewModelScope.launch {
            val nowMs = System.currentTimeMillis()
            val isSignedIn = Firebase.auth.currentUser != null
            val versioned = item.copy(
                contentSource = if (isSignedIn) "CLOUD" else "LOCAL_ADMIN",
                contentVersion = item.contentVersion.coerceAtLeast(1),
                updatedAtMs = nowMs
            )
            repository.upsertCurriculumItem(versioned)
            if (isSignedIn) {
                val res = repository.publishSharedCurriculumItem(versioned)
                _statusBanner.value = res.fold(
                    onSuccess = { "Published v${versioned.contentVersion} live to shared library." },
                    onFailure = { err ->
                        repository.upsertCurriculumItem(versioned.copy(contentSource = "LOCAL_ADMIN"))
                        "Saved locally. Cloud publish failed: ${err.localizedMessage ?: "Unknown error"}"
                    }
                )
            } else {
                _statusBanner.value = "Saved on this device. Sign in with Google to sync live across phones."
            }
        }
    }

    fun setCurriculumItemStatus(item: CurriculumItemEntity, newStatus: String) {
        val safeStatus = newStatus.takeIf { it in setOf("ACTIVE", "HIDDEN", "DELETED") } ?: return
        val updated = item.copy(
            contentStatus = safeStatus,
            contentVersion = item.contentVersion + 1,
            updatedAtMs = System.currentTimeMillis()
        )
        saveAdminCurriculumItem(updated)
    }

    fun verifyCurriculumItem(item: CurriculumItemEntity) {
        val updated = item.copy(
            sharingTier = "PUBLIC_APPROVED",
            contentStatus = "ACTIVE",
            contentVersion = item.contentVersion + 1,
            updatedAtMs = System.currentTimeMillis()
        )
        saveAdminCurriculumItem(updated)
    }

    fun saveServerAppConfig(
        announcement: String,
        featuredRaagId: String,
        activeExamTerm: String,
        defaultSaTonic: String
    ) {
        viewModelScope.launch {
            val current = appState.value.prefs.serverConfig
            val next = current.copy(
                curriculumVersion = current.curriculumVersion + 1,
                announcement = announcement.trim(),
                featuredRaagId = featuredRaagId.trim(),
                activeExamTerm = activeExamTerm.trim(),
                defaultSaTonic = defaultSaTonic,
                lastSyncedMs = System.currentTimeMillis()
            )
            repository.cacheServerAppConfig(next)
            if (Firebase.auth.currentUser != null) {
                val res = repository.saveServerAppConfig(next)
                _statusBanner.value = res.fold(
                    onSuccess = { "Server variables published (v${it.curriculumVersion})." },
                    onFailure = { err ->
                        "Cached locally. Cloud update failed: ${err.localizedMessage ?: "Admin account required."}"
                    }
                )
            } else {
                _statusBanner.value = "Server variables saved locally. Sign in as admin to publish live."
            }
        }
    }

    fun reviewPublicSubmission(submission: PublicSubmissionEntity, approve: Boolean, reviewerNote: String) {
        viewModelScope.launch {
            repository.reviewPublicSubmission(submission, approve, reviewerNote)
            if (approve) {
                repository.upsertCurriculumItem(
                    CurriculumItemEntity(
                        id = "pub_curr_${submission.id}",
                        levelOrder = submission.levelOrder,
                        pillar = submission.pillar,
                        subType = "CONCEPT",
                        raagOrTopic = submission.title,
                        thaatOrGroup = "Public Naad Library",
                        sourceId = submission.sourceCitation,
                        sourceCitation = "${submission.sourceCitation} · Contributed by ${submission.teacherName}",
                        titleEn = submission.title,
                        titleHi = submission.title,
                        titleMr = submission.title,
                        bodyEn = submission.contentSummary,
                        bodyHi = submission.contentSummary,
                        bodyMr = submission.contentSummary,
                        sharingTier = "PUBLIC_APPROVED",
                        createdByRole = "TEACHER"
                    )
                )
            }
            _statusBanner.value = if (approve) "Approved and published to Public Naad Library." else "Returned submission for changes."
        }
    }

    // Cloud Backup (Signed-In Google Account Only)
    fun backUpToCloud() {
        if (_authSessionState.value is AuthSessionState.Guest || Firebase.auth.currentUser == null) return
        val s = appState.value
        val studentId = s.currentStudent?.id ?: "stu_ananya"
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncState.Working
            val res = repository.backupToCloud(
                prefs = s.prefs,
                approvedLevelOrder = s.currentStudent?.approvedLevelOrder ?: if (s.isFullAccessAdmin) 7 else 1,
                riyaazLogs = s.riyaazLogs.filter { it.studentId == studentId },
                homeworkList = s.homework.filter { it.studentId == studentId },
                quizAttempts = s.quizAttempts.filter { it.studentId == studentId }
            )
            _cloudSyncState.value = res.fold(
                onSuccess = { count -> CloudSyncState.Message("Backed up $count records safely to your Google account.") },
                onFailure = { e -> CloudSyncState.Message(e.localizedMessage ?: "Cloud backup failed.", isError = true) }
            )
        }
    }

    fun restoreFromCloud() {
        if (_authSessionState.value is AuthSessionState.Guest || Firebase.auth.currentUser == null) return
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncState.Working
            val res = repository.restoreFromCloud()
            _cloudSyncState.value = res.fold(
                onSuccess = { data ->
                    CloudSyncState.Message("Restored preferences (${data.syncedRecordCount} records found in cloud).")
                },
                onFailure = { e -> CloudSyncState.Message(e.localizedMessage ?: "Cloud restore failed.", isError = true) }
            )
        }
    }

    fun clearCloudSyncMessage() {
        _cloudSyncState.value = CloudSyncState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        Firebase.auth.removeAuthStateListener(authStateListener)
        profileBootstrapJob?.cancel()
        sharedSyncJob?.cancel()
        appConfigSyncJob?.cancel()
        timerJob?.cancel()
        audioEngine.stopAll()
    }
}
