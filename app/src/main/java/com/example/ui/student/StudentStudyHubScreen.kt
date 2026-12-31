package com.example.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.NotationParser
import com.example.audio.PlaybackState
import com.example.audio.SwaraToken
import com.example.audio.TaalAccent
import com.example.audio.TaalMatra
import com.example.data.ai.GroundedQuizQuestion
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.model.QuizCategory
import com.example.model.QuizDifficulty
import com.example.model.SaTonic
import com.example.model.StudyPillar
import com.example.ui.NaadAppState
import com.example.ui.QuizGenState
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SwaraNotationPlayerBody
import com.example.ui.components.SwaraNotationPlayerCard
import com.example.ui.components.TaalBolGridCard
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedTitle
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.localization.localizedName
import com.example.ui.theme.NaadScriptStyles
import com.example.ui.theme.NaadTheme

private enum class RaagAccordionSection {
    AROH,
    AVROH,
    PAKAD,
    PALTE,
    BANDISH,
    NOTES
}

private data class TopicTileInfo(
    val pillar: StudyPillar,
    val title: String,
    val subtitle: String,
    val countBadge: String,
    val icon: ImageVector
)

@Composable
fun StudentStudyHubScreen(
    state: NaadAppState,
    strings: NaadStrings,
    selectedPillar: StudyPillar,
    showingTopicGrid: Boolean,
    selectedRaagItemId: String?,
    playbackState: PlaybackState,
    quizGenState: QuizGenState,
    onSelectPillar: (StudyPillar) -> Unit,
    onBackToTopicGrid: () -> Unit,
    onBackToHome: () -> Unit,
    onSelectRaagItem: (String?) -> Unit,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onPlaySingleSwara: (SwaraToken, String) -> Unit,
    onPlayTaalGrid: (String, List<TaalMatra>, Int) -> Unit,
    onPlaySingleBol: (TaalAccent, String) -> Unit = { _, _ -> },
    onToggleTanpura: () -> Unit = {},
    onStopAudio: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onGenerateQuiz: (QuizCategory, QuizDifficulty, Int) -> Unit,
    onSubmitQuiz: (QuizCategory, QuizDifficulty, List<GroundedQuizQuestion>, Map<Int, Int>) -> Unit,
    onResetQuiz: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectNotation: (NotationSystem) -> Unit = {},
    isGuest: Boolean = false,
    showNotation: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {},
    onSelectLevelFilter: (Int?) -> Unit = {},
    useFullCatalog: Boolean = false
) {
    val ext = NaadTheme.colors
    val curriculum = when {
        isGuest -> state.guestPreviewCatalog
        useFullCatalog -> state.teacherLibraryCatalog
        else -> state.studentApprovedCurriculum
    }
    val lang = state.prefs.language

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 720.dp) 3 else 2

        AnimatedContent(
            targetState = showingTopicGrid to selectedPillar,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "study_hub_transition",
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
        ) { (isGrid, activePillar) ->
            if (isGrid) {
                StudyTopicGridView(
                    curriculum = curriculum,
                    language = lang,
                    strings = strings,
                    columns = columns,
                    onSelectPillar = onSelectPillar
                )
            } else if (activePillar == StudyPillar.RAAG) {
                val raags = curriculum.filter { it.pillar == "RAAG" }
                StudentRaagJourney(
                    raags = raags,
                    levels = state.studentActiveLevels,
                    selectedRaagId = selectedRaagItemId,
                    featuredRaagId = if (isGuest) "" else state.prefs.serverConfig.featuredRaagId,
                    language = lang,
                    saTonic = state.prefs.saTonic,
                    playbackState = playbackState,
                    strings = strings,
                    onBackToHome = onBackToHome,
                    onSelectRaag = onSelectRaagItem,
                    onPlaySwaraTokens = onPlaySwaraTokens,
                    onPlaySingleSwara = onPlaySingleSwara,
                    onToggleTanpura = onToggleTanpura,
                    onStopAudio = onStopAudio,
                    onSelectTonic = onSelectTonic,
                    onSaveNote = onSaveNote,
                    notationSystem = state.prefs.notationSystem,
                    onSelectNotation = onSelectNotation,
                    isGuest = isGuest,
                    showNotation = showNotation,
                    onPromptSignIn = onPromptSignIn,
                    selectedLevelFilter = if (isGuest) 1 else state.prefs.selectedLevelFilter,
                    onSelectLevelFilter = onSelectLevelFilter
                )
            } else if (activePillar == StudyPillar.TAALS) {
                val taalItems = curriculum.filter { it.pillar == "TAALS" }
                StudentTaalJourney(
                    taals = taalItems,
                    levels = state.studentActiveLevels,
                    language = lang,
                    strings = strings,
                    onBackToHome = onBackToHome,
                    notationSystem = state.prefs.notationSystem,
                    onSelectNotation = onSelectNotation,
                    isGuest = isGuest,
                    onPromptSignIn = onPromptSignIn,
                    selectedLevelFilter = if (isGuest) 1 else state.prefs.selectedLevelFilter,
                    onSelectLevelFilter = onSelectLevelFilter
                )
            } else if (activePillar == StudyPillar.THEORY) {
                val theoryItems = curriculum.filter { it.pillar == "THEORY" }
                StudentTheoryJourney(
                    items = theoryItems,
                    levels = state.studentActiveLevels,
                    language = lang,
                    strings = strings,
                    onBackToHome = onBackToHome,
                    notationSystem = state.prefs.notationSystem,
                    onSelectNotation = onSelectNotation,
                    isGuest = isGuest,
                    onPromptSignIn = onPromptSignIn,
                    selectedLevelFilter = if (isGuest) 1 else state.prefs.selectedLevelFilter,
                    onSelectLevelFilter = onSelectLevelFilter
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Clean Focused Subject Header
                    Surface(
                        color = ext.card,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onBackToHome,
                                        modifier = Modifier.testTag("study_back_to_topics")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = strings.navHome,
                                            tint = ext.ink
                                        )
                                    }
                                    Text(
                                        text = activePillar.localizedName(strings),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ext.ink
                                    )
                                }
                                StatusBadge(
                                    label = when (activePillar) {
                                        StudyPillar.RAAG -> "${curriculum.count { it.pillar == "RAAG" && it.subType != "BANDISH" }}"
                                        StudyPillar.THEORY -> "${curriculum.count { it.pillar == "THEORY" }}"
                                        StudyPillar.TAALS -> "${curriculum.count { it.pillar == "TAALS" }}"
                                        StudyPillar.CHARTS -> "${curriculum.count { it.pillar == "CHARTS" }}"
                                        StudyPillar.QUIZZES -> "AI"
                                    },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            HorizontalDivider(color = ext.hairline)
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (activePillar) {
                            StudyPillar.RAAG -> Unit

                            StudyPillar.THEORY -> Unit

                            StudyPillar.TAALS -> Unit

                            StudyPillar.CHARTS -> {
                                val chartItems = curriculum.filter { it.pillar == "CHARTS" }
                                ChartsPillarContent(
                                    items = chartItems,
                                    language = lang,
                                    isGuest = isGuest,
                                    onPromptSignIn = onPromptSignIn
                                )
                            }

                            StudyPillar.QUIZZES -> {
                                StudentQuizPillarContent(
                                    quizGenState = quizGenState,
                                    saTonic = state.prefs.saTonic,
                                    playbackState = playbackState,
                                    attempts = state.quizAttempts.filter {
                                        it.studentId == (state.currentStudent?.id ?: "stu_shilpa")
                                    },
                                    strings = strings,
                                    language = lang,
                                    onGenerateQuiz = onGenerateQuiz,
                                    onSubmitQuiz = onSubmitQuiz,
                                    onResetQuiz = onResetQuiz,
                                    onPlaySwaraTokens = onPlaySwaraTokens,
                                    onPlaySingleSwara = onPlaySingleSwara,
                                    onStopAudio = onStopAudio,
                                    onSelectTonic = onSelectTonic,
                                    notationSystem = state.prefs.notationSystem,
                                    onSelectNotation = onSelectNotation
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyTopicGridView(
    curriculum: List<CurriculumItemEntity>,
    language: NaadLanguage,
    strings: NaadStrings,
    columns: Int,
    onSelectPillar: (StudyPillar) -> Unit
) {
    val ext = NaadTheme.colors
    val raagCount = curriculum.count { it.pillar == "RAAG" && it.subType != "BANDISH" }
    val theoryCount = curriculum.count { it.pillar == "THEORY" }
    val taalCount = curriculum.count { it.pillar == "TAALS" }
    val chartCount = curriculum.count { it.pillar == "CHARTS" }

    val topics = remember(strings, language, raagCount, theoryCount, taalCount, chartCount) {
        listOf(
            TopicTileInfo(
                pillar = StudyPillar.RAAG,
                title = strings.pillarRaag,
                subtitle = if (language == NaadLanguage.MR) "आरोह, पकड आणि बंदिश" else "Aroh, pakad & bandish",
                countBadge = if (language == NaadLanguage.MR) "$raagCount राग" else "$raagCount raags",
                icon = Icons.Filled.MusicNote
            ),
            TopicTileInfo(
                pillar = StudyPillar.THEORY,
                title = strings.pillarTheory,
                subtitle = if (language == NaadLanguage.MR) "व्याख्या, इतिहास व तत्त्वे" else "Definitions & concepts",
                countBadge = if (language == NaadLanguage.MR) "$theoryCount धडे" else "$theoryCount lessons",
                icon = Icons.Filled.AutoStories
            ),
            TopicTileInfo(
                pillar = StudyPillar.TAALS,
                title = strings.pillarTaals,
                subtitle = if (language == NaadLanguage.MR) "मात्रा, सम, खाली व बोल" else "Interactive matra grids",
                countBadge = if (language == NaadLanguage.MR) "$taalCount ताल" else "$taalCount taals",
                icon = Icons.Filled.Timer
            ),
            TopicTileInfo(
                pillar = StudyPillar.CHARTS,
                title = strings.pillarCharts,
                subtitle = if (language == NaadLanguage.MR) "थाट, स्वर आणि वेळा तक्ते" else "Thaat & swara references",
                countBadge = if (language == NaadLanguage.MR) "$chartCount तक्ते" else "$chartCount charts",
                icon = Icons.Filled.School
            ),
            TopicTileInfo(
                pillar = StudyPillar.QUIZZES,
                title = strings.pillarQuizzes,
                subtitle = if (language == NaadLanguage.MR) "ABGMV सराव चाचण्या" else "ABGMV practice quizzes",
                countBadge = if (language == NaadLanguage.MR) "AI सराव" else "AI Practice",
                icon = Icons.Filled.Quiz
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = strings.studyTopicsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = ext.ink
                    )
                    Text(
                        text = strings.studyTopicsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryInk
                    )
                }
            }
        }

        val rows = topics.chunked(columns)
        items(rows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowItems.forEach { topic ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onSelectPillar(topic.pillar) }
                            .testTag("pillar_tab_${topic.pillar.name.lowercase()}"),
                        shape = MaterialTheme.shapes.large,
                        color = ext.card,
                        shadowElevation = 1.5.dp,
                        border = BorderStroke(1.dp, ext.hairline)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = topic.icon,
                                            contentDescription = topic.title,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                StatusBadge(
                                    label = topic.countBadge,
                                    containerColor = ext.tint,
                                    contentColor = ext.secondaryInk
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = topic.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RaagPillarContent(
    raags: List<CurriculumItemEntity>,
    activeRaag: CurriculumItemEntity?,
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onSelectRaag: (CurriculumItemEntity) -> Unit,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onPlaySingleSwara: (SwaraToken, String) -> Unit,
    onStopAudio: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    onSaveNote: (String, String) -> Unit,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {}
) {
    val ext = NaadTheme.colors
    var noteDraft by remember(activeRaag?.id) { mutableStateOf(activeRaag?.studentNote.orEmpty()) }
    var expandedSection by rememberSaveable(activeRaag?.id) {
        mutableStateOf<RaagAccordionSection?>(RaagAccordionSection.AROH)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                raags.forEach { raag ->
                    val isSelected = raag.id == activeRaag?.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectRaag(raag) },
                        label = { Text("${raag.raagOrTopic} · L${raag.levelOrder}") },
                        colors = naadCanvasFilterChipColors(),
                        border = naadCanvasFilterChipBorder(isSelected),
                        modifier = Modifier.testTag("select_raag_${raag.id}")
                    )
                }
            }
        }

        if (activeRaag != null) {
            // Concise Warm Tinted Overview Card
            item {
                ManuscriptCard(useParchmentTint = true) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeRaag.localizedTitle(language),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ext.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            StatusBadge(
                                label = activeRaag.thaatOrGroup,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = activeRaag.localizedBody(language),
                            style = if (language == NaadLanguage.MR) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                            color = ext.ink
                        )
                        Text(
                            text = "${activeRaag.sourceId} · ${activeRaag.sourceCitation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }
                }
            }

            val aroh = NotationParser.parseSwaraTokens(activeRaag.arohTokens)
            val avroh = NotationParser.parseSwaraTokens(activeRaag.avrohTokens)
            val pakad = NotationParser.parseSwaraTokens(activeRaag.pakadTokens)
            val palte = NotationParser.parseSwaraTokens(activeRaag.palteTokens)

            if (aroh.isNotEmpty()) {
                item {
                    val isOpen = expandedSection == RaagAccordionSection.AROH
                    ExpandableSectionCard(
                        title = strings.arohTitle,
                        summary = swaraSummaryLine(aroh, language),
                        expanded = isOpen,
                        onToggle = {
                            expandedSection = if (isOpen) null else RaagAccordionSection.AROH
                        },
                        leadingIcon = Icons.Filled.MusicNote,
                        testTag = "accordion_aroh"
                    ) {
                        SwaraNotationPlayerBody(
                            streamId = "aroh_${activeRaag.id}",
                            sectionTitle = null,
                            tokens = aroh,
                            language = language,
                            saTonic = saTonic,
                            playbackState = playbackState,
                            strings = strings,
                            onPlaySequence = { onPlaySwaraTokens("aroh_${activeRaag.id}", aroh, true) },
                            onStop = onStopAudio,
                            onPlaySingleToken = { onPlaySingleSwara(it, "aroh_${activeRaag.id}") },
                            onSelectTonic = onSelectTonic,
                            notationSystem = notationSystem,
                            onSelectNotation = onSelectNotation
                        )
                    }
                }
            }

            if (avroh.isNotEmpty()) {
                item {
                    val isOpen = expandedSection == RaagAccordionSection.AVROH
                    ExpandableSectionCard(
                        title = strings.avrohTitle,
                        summary = swaraSummaryLine(avroh, language),
                        expanded = isOpen,
                        onToggle = {
                            expandedSection = if (isOpen) null else RaagAccordionSection.AVROH
                        },
                        leadingIcon = Icons.Filled.GraphicEq,
                        testTag = "accordion_avroh"
                    ) {
                        SwaraNotationPlayerBody(
                            streamId = "avroh_${activeRaag.id}",
                            sectionTitle = null,
                            tokens = avroh,
                            language = language,
                            saTonic = saTonic,
                            playbackState = playbackState,
                            strings = strings,
                            onPlaySequence = { onPlaySwaraTokens("avroh_${activeRaag.id}", avroh, true) },
                            onStop = onStopAudio,
                            onPlaySingleToken = { onPlaySingleSwara(it, "avroh_${activeRaag.id}") },
                            onSelectTonic = onSelectTonic,
                            notationSystem = notationSystem,
                            onSelectNotation = onSelectNotation
                        )
                    }
                }
            }

            if (pakad.isNotEmpty()) {
                item {
                    val isOpen = expandedSection == RaagAccordionSection.PAKAD
                    ExpandableSectionCard(
                        title = strings.pakadTitle,
                        summary = swaraSummaryLine(pakad, language),
                        expanded = isOpen,
                        onToggle = {
                            expandedSection = if (isOpen) null else RaagAccordionSection.PAKAD
                        },
                        leadingIcon = Icons.Filled.QueueMusic,
                        testTag = "accordion_pakad"
                    ) {
                        SwaraNotationPlayerBody(
                            streamId = "pakad_${activeRaag.id}",
                            sectionTitle = null,
                            tokens = pakad,
                            language = language,
                            saTonic = saTonic,
                            playbackState = playbackState,
                            strings = strings,
                            onPlaySequence = { onPlaySwaraTokens("pakad_${activeRaag.id}", pakad, true) },
                            onStop = onStopAudio,
                            onPlaySingleToken = { onPlaySingleSwara(it, "pakad_${activeRaag.id}") },
                            onSelectTonic = onSelectTonic,
                            notationSystem = notationSystem,
                            onSelectNotation = onSelectNotation
                        )
                    }
                }
            }

            if (palte.isNotEmpty()) {
                item {
                    val isOpen = expandedSection == RaagAccordionSection.PALTE
                    ExpandableSectionCard(
                        title = strings.palteTitle,
                        summary = if (language == NaadLanguage.MR) "${palte.size} स्वर सराव" else "${palte.size} swaras",
                        expanded = isOpen,
                        onToggle = {
                            expandedSection = if (isOpen) null else RaagAccordionSection.PALTE
                        },
                        leadingIcon = Icons.Filled.LibraryMusic,
                        testTag = "accordion_palte"
                    ) {
                        SwaraNotationPlayerBody(
                            streamId = "palte_${activeRaag.id}",
                            sectionTitle = null,
                            tokens = palte,
                            language = language,
                            saTonic = saTonic,
                            playbackState = playbackState,
                            strings = strings,
                            onPlaySequence = { onPlaySwaraTokens("palte_${activeRaag.id}", palte, true) },
                            onStop = onStopAudio,
                            onPlaySingleToken = { onPlaySingleSwara(it, "palte_${activeRaag.id}") },
                            onSelectTonic = onSelectTonic,
                            notationSystem = notationSystem,
                            onSelectNotation = onSelectNotation
                        )
                    }
                }
            }

            if (activeRaag.bandishTitle.isNotBlank()) {
                item {
                    val isOpen = expandedSection == RaagAccordionSection.BANDISH
                    val compStreamId = "comp_${activeRaag.id}"
                    val isCompPlaying = playbackState.isPlaying && playbackState.activeStreamId == compStreamId
                    val refPhrase = (pakad + aroh.take(4)).ifEmpty { aroh }
                    val lyricsText = if (language == NaadLanguage.MR) {
                        activeRaag.bandishLyricsDevanagari
                    } else {
                        activeRaag.bandishLyricsRoman.ifBlank { activeRaag.bandishLyricsDevanagari }
                    }

                    ExpandableSectionCard(
                        title = activeRaag.bandishTitle,
                        summary = "${activeRaag.bandishTaal} · ${strings.verifiedVocalAudioLabel}",
                        expanded = isOpen,
                        onToggle = {
                            expandedSection = if (isOpen) null else RaagAccordionSection.BANDISH
                        },
                        leadingIcon = Icons.Filled.AutoStories,
                        testTag = "accordion_bandish"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (refPhrase.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        if (isCompPlaying) onStopAudio()
                                        else onPlaySwaraTokens(compStreamId, refPhrase, true)
                                    },
                                    border = BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Icon(
                                        imageVector = if (isCompPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isCompPlaying) strings.stopPreview else strings.auditionPhrase)
                                }
                            }
                            Text(
                                text = lyricsText,
                                style = if (language == NaadLanguage.MR) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                color = ext.ink
                            )
                        }
                    }
                }
            }

            item {
                val isOpen = expandedSection == RaagAccordionSection.NOTES
                val noteSummary = if (noteDraft.isNotBlank()) {
                    noteDraft.lineSequence().firstOrNull().orEmpty()
                } else {
                    if (language == NaadLanguage.MR) "नोंद जोडण्यासाठी टॅप करा" else "Tap to add tanpura pitch or tips"
                }

                ExpandableSectionCard(
                    title = strings.personalNotesLabel,
                    summary = noteSummary,
                    expanded = isOpen,
                    onToggle = {
                        expandedSection = if (isOpen) null else RaagAccordionSection.NOTES
                    },
                    leadingIcon = Icons.Filled.EditNote,
                    testTag = "accordion_notes"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            placeholder = {
                                Text(
                                    if (language == NaadLanguage.MR) {
                                        "तानपुरा पट्टी, श्वास किंवा गुरूंच्या टिप्स लिहा..."
                                    } else {
                                        "Add tanpura pitch, breath marks, or Guru tips..."
                                    }
                                )
                            }
                        )
                        Button(
                            onClick = { onSaveNote(activeRaag.id, noteDraft) },
                            modifier = Modifier.testTag("save_raag_note_button")
                        ) {
                            Text(strings.saveNotesLabel)
                        }
                    }
                }
            }
        }
    }
}

private fun swaraSummaryLine(tokens: List<SwaraToken>, language: NaadLanguage): String =
    tokens.joinToString(" ") { if (language == NaadLanguage.MR) it.devanagari else it.roman }

@Composable
private fun TaalPillarContent(
    items: List<CurriculumItemEntity>,
    language: NaadLanguage,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onPlayTaalGrid: (String, List<TaalMatra>) -> Unit,
    onStopAudio: () -> Unit,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items, key = { it.id }) { taal ->
            val matras = remember(taal.taalBolGrid) { NotationParser.parseTaalGrid(taal.taalBolGrid) }
            TaalBolGridCard(
                streamId = "taal_${taal.id}",
                title = taal.localizedTitle(language),
                subtitle = taal.localizedBody(language),
                matras = matras,
                language = language,
                playbackState = playbackState,
                strings = strings,
                onPlayTaal = { onPlayTaalGrid("taal_${taal.id}", matras) },
                onStop = onStopAudio,
                notationSystem = notationSystem,
                onSelectNotation = onSelectNotation
            )
        }
    }
}

@Composable
private fun ChartsPillarContent(
    items: List<CurriculumItemEntity>,
    language: NaadLanguage,
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isGuest) {
            item(key = "charts_guest_banner") {
                GuestDisclaimerBanner(
                    language = language,
                    compact = true,
                    onSignUpClick = { onPromptSignIn(null) }
                )
            }
        }
        items(items, key = { it.id }) { chart ->
            val isLocked = isGuest && chart.levelOrder > 1
            ManuscriptCard(
                modifier = if (isLocked) {
                    Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable { onPromptSignIn(chart.localizedTitle(language)) }
                } else {
                    Modifier
                }
            ) {
                Column(
                    modifier = Modifier
                        .alpha(if (isLocked) 0.58f else 1f)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = chart.localizedTitle(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.ink,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        if (isLocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = if (isMr) "कुलूपबंद. उघडण्यासाठी साइन अप करा" else "Locked. Sign up to unlock",
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        StatusBadge(
                            label = if (chart.levelOrder == 1) {
                                if (isMr) "प्रारंभिक" else "Prarambhik"
                            } else {
                                if (isMr) "स्तर ${chart.levelOrder}" else "Level ${chart.levelOrder}"
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (!isLocked) {
                        HorizontalDivider(color = ext.hairline)
                        Text(
                            text = chart.localizedBody(language),
                            style = if (language == NaadLanguage.MR) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                            color = ext.ink
                        )
                        Text(
                            text = "${chart.sourceId} · ${chart.sourceCitation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    } else {
                        Text(
                            text = if (isMr) "साइन अप करून तक्ता पहा" else "Sign up to unlock this chart",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentQuizPillarContent(
    quizGenState: QuizGenState,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    attempts: List<com.example.data.local.QuizAttemptEntity>,
    strings: NaadStrings,
    language: NaadLanguage,
    onGenerateQuiz: (QuizCategory, QuizDifficulty, Int) -> Unit,
    onSubmitQuiz: (QuizCategory, QuizDifficulty, List<GroundedQuizQuestion>, Map<Int, Int>) -> Unit,
    onResetQuiz: () -> Unit,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onPlaySingleSwara: (SwaraToken, String) -> Unit,
    onStopAudio: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {}
) {
    val ext = NaadTheme.colors
    var selectedCategory by remember { mutableStateOf(QuizCategory.RAAG_RECOGNITION) }
    var selectedDifficulty by remember { mutableStateOf(QuizDifficulty.FOUNDATION) }
    var selectedCount by remember { mutableIntStateOf(5) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableStateOf(false) }
    var setupExpanded by remember { mutableStateOf(true) }

    LaunchedEffect(quizGenState) {
        if (quizGenState is QuizGenState.Ready) {
            setupExpanded = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            val diffLabel = if (language == NaadLanguage.MR) selectedDifficulty.labelMr else selectedDifficulty.labelEn
            val setupSummary = "${selectedCategory.localizedName(language)} · $diffLabel · $selectedCount"

            if (quizGenState is QuizGenState.Ready && !setupExpanded) {
                ManuscriptCard(useParchmentTint = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == NaadLanguage.MR) "स्वयं-सराव AI चाचणी" else "Self-Practice Quiz",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.ink
                            )
                            Text(
                                text = setupSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { setupExpanded = true }) {
                            Text(strings.configureQuizLabel)
                        }
                    }
                }
            } else {
                ManuscriptCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (language == NaadLanguage.MR) "स्वयं-सराव AI चाचणी" else "Self-Practice Quiz",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.ink
                                )
                            }
                            if (quizGenState is QuizGenState.Ready) {
                                TextButton(onClick = { setupExpanded = false }) {
                                    Text(strings.hideConfigureLabel)
                                }
                            }
                        }
                        Text(
                            text = if (language == NaadLanguage.MR) {
                                "प्रत्येक प्रश्न अधिकृत ABGMV स्रोतांवर आधारित आहे. सरावाचे गुण अधिकृत गुणांवर परिणाम करत नाहीत."
                            } else {
                                "Every question cites an authorized ABGMV source ID. Practice scores never affect formal marks."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuizCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = cat == selectedCategory,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.localizedName(language)) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 20).forEach { count ->
                                FilterChip(
                                    selected = selectedCount == count,
                                    onClick = { selectedCount = count },
                                    label = { Text("$count") }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuizDifficulty.entries.forEach { diff ->
                                FilterChip(
                                    selected = diff == selectedDifficulty,
                                    onClick = { selectedDifficulty = diff },
                                    label = {
                                        Text(if (language == NaadLanguage.MR) diff.labelMr else diff.labelEn)
                                    }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                selectedAnswers.clear()
                                submitted = false
                                onGenerateQuiz(selectedCategory, selectedDifficulty, selectedCount)
                            },
                            enabled = quizGenState !is QuizGenState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_student_quiz_button")
                        ) {
                            Text(strings.generateAiQuiz)
                        }
                    }
                }
            }
        }

        when (quizGenState) {
            is QuizGenState.Loading -> {
                item {
                    ManuscriptCard(useParchmentTint = true) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (language == NaadLanguage.MR) "ABGMV स्रोतांवर आधारित प्रश्न तयार होत आहेत..." else "Generating source-grounded ABGMV questions...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.ink
                            )
                        }
                    }
                }
            }

            is QuizGenState.Error -> {
                item {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (language == NaadLanguage.MR) "चाचणी तयार करता आली नाही" else "Unable to generate quiz",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(quizGenState.message, style = MaterialTheme.typography.bodySmall, color = ext.ink)
                            OutlinedButton(
                                onClick = { onGenerateQuiz(selectedCategory, selectedDifficulty, selectedCount) },
                                border = BorderStroke(1.dp, ext.hairline)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (language == NaadLanguage.MR) "पुन्हा प्रयत्न करा" else "Retry")
                            }
                        }
                    }
                }
            }

            is QuizGenState.Ready -> {
                val questions = quizGenState.questions
                items(questions.size) { qIdx ->
                    val q = questions[qIdx]
                    val chosen = selectedAnswers[qIdx]
                    ManuscriptCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (language == NaadLanguage.MR) {
                                        "प्र.${toDevanagariDigits((qIdx + 1).toString())} / ${toDevanagariDigits(questions.size.toString())}"
                                    } else {
                                        "Q${qIdx + 1} / ${questions.size}"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatusBadge(
                                    label = q.sourceId,
                                    containerColor = ext.tint,
                                    contentColor = ext.ink
                                )
                            }
                            Text(q.question, style = MaterialTheme.typography.bodyLarge, color = ext.ink)

                            if (q.playableSwaraTokens.isNotBlank()) {
                                val tokens = NotationParser.parseSwaraTokens(q.playableSwaraTokens)
                                if (tokens.isNotEmpty()) {
                                    SwaraNotationPlayerCard(
                                        streamId = "quiz_q_$qIdx",
                                        sectionTitle = if (language == NaadLanguage.MR) "स्वर नमुना" else "Audio Cue",
                                        tokens = tokens,
                                        language = language,
                                        saTonic = saTonic,
                                        playbackState = playbackState,
                                        strings = strings,
                                        onPlaySequence = { onPlaySwaraTokens("quiz_q_$qIdx", tokens, true) },
                                        onStop = onStopAudio,
                                        onPlaySingleToken = { onPlaySingleSwara(it, "quiz_q_$qIdx") },
                                        onSelectTonic = onSelectTonic,
                                        notationSystem = notationSystem,
                                        onSelectNotation = onSelectNotation
                                    )
                                }
                            }

                            q.options.forEachIndexed { oIdx, opt ->
                                val isSelected = chosen == oIdx
                                val isCorrect = oIdx == q.correctIndex
                                val bg = when {
                                    submitted && isCorrect -> ext.sageContainer
                                    submitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                    isSelected -> ext.tint
                                    else -> ext.card
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !submitted) {
                                            selectedAnswers[qIdx] = oIdx
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else ext.hairline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${'A' + oIdx}. $opt",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ext.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (submitted && isCorrect) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = if (language == NaadLanguage.MR) "बरोबर" else "Correct",
                                                tint = ext.sageLogged
                                            )
                                        }
                                    }
                                }
                            }

                            if (submitted) {
                                HorizontalDivider(color = ext.hairline)
                                Text(
                                    text = "${q.explanation} (${q.sourceCitation})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                            }
                        }
                    }
                }

                item {
                    if (!submitted) {
                        Button(
                            onClick = {
                                submitted = true
                                onSubmitQuiz(selectedCategory, selectedDifficulty, questions, selectedAnswers.toMap())
                            },
                            enabled = selectedAnswers.size == questions.size,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_quiz_button")
                        ) {
                            Text(
                                if (language == NaadLanguage.MR) {
                                    "सादर करा (${selectedAnswers.size}/${questions.size})"
                                } else {
                                    "Submit (${selectedAnswers.size}/${questions.size})"
                                }
                            )
                        }
                    } else {
                        val score = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                        ManuscriptCard(useParchmentTint = true) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (language == NaadLanguage.MR) "गुण: $score / ${questions.size}" else "Score: $score / ${questions.size}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ext.sageLogged
                                )
                                Text(
                                    text = if (language == NaadLanguage.MR) {
                                        "स्वयं-सराव इतिहासात जतन केले (अधिकृत गुणांवर परिणाम नाही)."
                                    } else {
                                        "Saved to Self-Practice History (formal marks unaffected)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                                OutlinedButton(
                                    onClick = {
                                        selectedAnswers.clear()
                                        submitted = false
                                        setupExpanded = true
                                        onResetQuiz()
                                    },
                                    border = BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Text(if (language == NaadLanguage.MR) "नवीन संच वापरून पहा" else "Try Fresh Set")
                                }
                            }
                        }
                    }
                }
            }

            else -> Unit
        }

        if (attempts.isNotEmpty()) {
            item {
                Text(
                    text = if (language == NaadLanguage.MR) "मागील सराव चाचण्या" else "Recent Practice Attempts",
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.onCanvas
                )
            }
            items(attempts.take(5), key = { it.id }) { attempt ->
                ManuscriptCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(attempt.category.replace("_", " "), style = MaterialTheme.typography.titleSmall, color = ext.ink)
                            val sourceLabel = if (attempt.assignedByTeacher) {
                                if (language == NaadLanguage.MR) "गुरू मान्यताप्राप्त" else "Teacher Approved"
                            } else {
                                if (language == NaadLanguage.MR) "स्वयं-सराव" else "Self-Practice"
                            }
                            Text("${attempt.difficulty} · $sourceLabel", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                        }
                        StatusBadge(
                            label = "${attempt.score}/${attempt.questionCount}",
                            containerColor = ext.sageContainer,
                            contentColor = ext.sageLogged
                        )
                    }
                }
            }
        }
    }
}
