package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AbgmvLevelEntity
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedName
import com.example.ui.theme.NaadTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentQuizzesScreen(
    state: NaadAppState,
    onQuizCompleted: (quiz: PreloadedQuiz, score: Int, answersJson: String) -> Unit,
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {},
    onSelectLevelFilter: (Int?) -> Unit = {},
    useFullCatalog: Boolean = false
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    val studentId = state.currentStudent?.id ?: "stu_shilpa"
    val orderedLevels = remember(state.levels) {
        state.levels.sortedBy { it.levelOrder }
    }
    val sourceCurriculum = when {
        isGuest -> state.guestPreviewCatalog
        useFullCatalog -> state.teacherLibraryCatalog
        else -> state.studentApprovedCurriculum
    }
    val taalItems = remember(sourceCurriculum) {
        sourceCurriculum.filter { it.pillar == "TAALS" }
    }
    val teacherQuizItems = remember(sourceCurriculum) {
        sourceCurriculum.mapNotNull { it.toPreloadedQuiz() }
    }
    val allQuizzes = remember(taalItems, orderedLevels, teacherQuizItems, isMr, isGuest) {
        val taalQuizzes = TaalQuizGenerator.buildQuizzes(
            taals = taalItems,
            levels = orderedLevels,
            isMr = isMr
        )
        val raagInfoQuizzes =
            PrarambhikRaagQuizzes.buildQuizzes(isMr = isMr) +
                PraveshikaPrathamRaagQuizzes.buildQuizzes(isMr = isMr) +
                PraveshikaPoornaQuizzes.buildQuizzes(isMr = isMr)
        val combined = teacherQuizItems + taalQuizzes + raagInfoQuizzes + PreloadedQuizzesCatalog.quizzes
        if (isGuest) {
            combined.sortedByDescending { it.isGuestFree }
        } else {
            combined
        }
    }

    val selectedLevel = if (isGuest) 1 else state.prefs.selectedLevelFilter
    var showLevelSheet by remember { mutableStateOf(false) }
    val expandedTopics = remember { mutableStateMapOf<PreloadedQuizCategory, Boolean>() }

    var activeQuizId by remember { mutableStateOf<String?>(null) }
    var currentQuestionIdx by remember { mutableIntStateOf(0) }
    var pendingOptionIdx by remember { mutableStateOf<Int?>(null) }
    var checkedAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var savedReviewScore by remember { mutableStateOf<Int?>(null) }
    var showResults by remember { mutableStateOf(false) }

    val activeQuiz = remember(activeQuizId, allQuizzes) {
        activeQuizId?.let { id -> allQuizzes.firstOrNull { it.id == id } }
    }

    val latestAttemptByQuizId = remember(state.quizAttempts, studentId, isGuest) {
        if (isGuest) {
            emptyMap()
        } else {
            state.quizAttempts
                .filter { it.studentId == studentId }
                .sortedByDescending { it.createdAtMs }
                .groupBy { it.category }
                .mapValues { it.value.first() }
        }
    }

    fun startQuiz(target: PreloadedQuiz) {
        activeQuizId = target.id
        currentQuestionIdx = 0
        pendingOptionIdx = null
        checkedAnswers = emptyMap()
        savedReviewScore = null
        showResults = false
    }

    fun openReview(target: PreloadedQuiz, savedAnswersRaw: String, score: Int) {
        val parsed = savedAnswersRaw
            .split(",")
            .mapIndexedNotNull { idx, raw ->
                raw.trim().toIntOrNull()?.let { opt -> idx to opt }
            }
            .toMap()
        activeQuizId = target.id
        currentQuestionIdx = 0
        pendingOptionIdx = null
        checkedAnswers = parsed
        savedReviewScore = score
        showResults = true
    }

    fun closeQuiz() {
        activeQuizId = null
        currentQuestionIdx = 0
        pendingOptionIdx = null
        checkedAnswers = emptyMap()
        savedReviewScore = null
        showResults = false
    }

    val quiz = activeQuiz
    if (quiz != null) {
        BackHandler { closeQuiz() }

        // --- RESULTS / REVIEW VIEW ---
        if (showResults) {
            val total = quiz.questions.size
            val score = savedReviewScore ?: quiz.questions.indices.count { idx ->
                checkedAnswers[idx] == quiz.questions[idx].correctIndex
            }
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            StatusBadge(
                                label = if (isMr) quiz.titleMr else quiz.title,
                                containerColor = ext.sageContainer,
                                contentColor = ext.sageLogged
                            )
                            Text(
                                text = "$score / $total",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink
                            )
                            Text(
                                text = when {
                                    score == total -> if (isMr) "उत्तम! सर्व उत्तरे बरोबर आहेत." else "Excellent! Every answer is spot on."
                                    score >= (total + 1) / 2 -> if (isMr) "छान प्रयत्न! खाली स्पष्टीकरण पाहा." else "Great effort! Check the answers below."
                                    else -> if (isMr) "सराव सुरू ठेवा! खालील स्पष्टीकरण वाचा." else "Keep practicing! Review the answers below."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { closeQuiz() },
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("quiz_back_to_list_button")
                                ) {
                                    Text(if (isMr) "सर्व प्रश्नमंजुषा" else "All quizzes")
                                }
                                Button(
                                    onClick = { startQuiz(quiz) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ext.accent,
                                        contentColor = ext.canvasChipSelectedLabel
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("quiz_retry_button")
                                ) {
                                    Text(
                                        if (isMr) "पुन्हा प्रयत्न" else "Retake",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (isMr) "उत्तरे व स्पष्टीकरण" else "Answer Review",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.onCanvas,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                item {
                    ManuscriptCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            quiz.questions.forEachIndexed { idx, q ->
                                val picked = checkedAnswers[idx]
                                val isCorrect = picked == q.correctIndex
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = ext.hairline,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (picked != null) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                                contentDescription = if (isCorrect) {
                                                    if (isMr) "बरोबर" else "Correct"
                                                } else {
                                                    if (isMr) "चूक" else "Incorrect"
                                                },
                                                tint = if (isCorrect) ext.sageLogged else MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isMr) "प्र.${toDevanagariDigits((idx + 1).toString())}. ${q.prompt}" else "Q${idx + 1}. ${q.prompt}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.ink
                                        )
                                    }
                                    if (picked != null && !isCorrect) {
                                        Text(
                                            text = if (isMr) "तुमचे उत्तर: ${q.options[picked]}" else "Your answer: ${q.options[picked]}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Text(
                                        text = if (isMr) "योग्य उत्तर: ${q.options[q.correctIndex]}" else "Answer: ${q.options[q.correctIndex]}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.sageLogged
                                    )
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
            return
        }

        // --- QUESTION RUNNER VIEW ---
        val q = quiz.questions[currentQuestionIdx]
        val confirmedIdx = checkedAnswers[currentQuestionIdx]
        val isChecked = confirmedIdx != null
        val isLast = currentQuestionIdx == quiz.questions.lastIndex

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { closeQuiz() },
                            modifier = Modifier.testTag("quiz_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isMr) "प्रश्नमंजुषा बंद करा" else "Close quiz",
                                tint = ext.onCanvas
                            )
                        }
                        Text(
                            text = if (isMr) {
                                "प्र. ${toDevanagariDigits((currentQuestionIdx + 1).toString())} / ${toDevanagariDigits(quiz.questions.size.toString())}"
                            } else {
                                "Q ${currentQuestionIdx + 1} / ${quiz.questions.size}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ext.onCanvas
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.card,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = if (isMr) quiz.titleMr else quiz.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = ext.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            item {
                ManuscriptCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ext.ink
                        )

                        q.options.forEachIndexed { optIdx, optText ->
                            val isSelected = pendingOptionIdx == optIdx
                            val isCorrectOpt = optIdx == q.correctIndex
                            val isPickedWrong = isChecked && confirmedIdx == optIdx && !isCorrectOpt

                            val bgColor = when {
                                isChecked && isCorrectOpt -> ext.sageContainer
                                isPickedWrong -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                else -> ext.card
                            }
                            val borderColor = when {
                                isChecked && isCorrectOpt -> ext.sageLogged
                                isPickedWrong -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> ext.hairline
                            }
                            val borderWidth = if (isSelected || (isChecked && (isCorrectOpt || isPickedWrong))) 2.dp else 1.dp
                            val textColor = when {
                                isChecked && isCorrectOpt -> ext.sageLogged
                                isPickedWrong -> MaterialTheme.colorScheme.error
                                else -> ext.ink
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(borderWidth, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !isChecked) {
                                        pendingOptionIdx = optIdx
                                    }
                                    .testTag("quiz_option_${currentQuestionIdx}_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected || (isChecked && isCorrectOpt)) FontWeight.SemiBold else FontWeight.Normal,
                                        color = textColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isChecked && isCorrectOpt) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = if (isMr) "बरोबर उत्तर" else "Correct answer",
                                            tint = ext.sageLogged,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (isPickedWrong) {
                                        Icon(
                                            imageVector = Icons.Filled.Cancel,
                                            contentDescription = if (isMr) "चुकीचे उत्तर" else "Incorrect answer",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isChecked) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (confirmedIdx == q.correctIndex) {
                                            if (isMr) "बरोबर!" else "Correct!"
                                        } else {
                                            if (isMr) "योग्य उत्तर: ${q.options[q.correctIndex]}" else "Correct answer: ${q.options[q.correctIndex]}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (confirmedIdx == q.correctIndex) ext.sageLogged else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (!isChecked) {
                            val chosen = pendingOptionIdx ?: return@Button
                            checkedAnswers = checkedAnswers + (currentQuestionIdx to chosen)
                        } else if (isLast) {
                            val score = quiz.questions.indices.count { idx ->
                                checkedAnswers[idx] == quiz.questions[idx].correctIndex
                            }
                            val answersCsv = quiz.questions.indices.joinToString(",") { idx ->
                                checkedAnswers[idx]?.toString().orEmpty()
                            }
                            onQuizCompleted(quiz, score, answersCsv)
                            savedReviewScore = score
                            showResults = true
                        } else {
                            currentQuestionIdx += 1
                            pendingOptionIdx = null
                        }
                    },
                    enabled = isChecked || pendingOptionIdx != null,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.accent,
                        contentColor = ext.canvasChipSelectedLabel,
                        disabledContainerColor = ext.accent.copy(alpha = 0.45f),
                        disabledContentColor = ext.canvasChipSelectedLabel.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag(if (!isChecked) "quiz_check_answer_button" else "quiz_next_button")
                ) {
                    Text(
                        text = when {
                            !isChecked -> if (isMr) "उत्तर तपासा" else "Check answer"
                            isLast -> if (isMr) "निकाल पाहा" else "See results"
                            else -> if (isMr) "पुढील प्रश्न" else "Next question"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        return
    }

    // --- TOPIC-GROUPED & LEVEL-FILTERED QUIZ LANDING PAGE ---
    val topicOrder = listOf(
        PreloadedQuizCategory.TAAL,
        PreloadedQuizCategory.PRARAMBHIK_RAAG,
        PreloadedQuizCategory.RAAG_RECOGNITION,
        PreloadedQuizCategory.RAAG_TAAL_INFO,
        PreloadedQuizCategory.CONCEPTS,
        PreloadedQuizCategory.HISTORY,
        PreloadedQuizCategory.MUSIC_NOTATION
    )
    val filteredQuizzes = remember(allQuizzes, selectedLevel) {
        if (selectedLevel == null) {
            allQuizzes
        } else {
            allQuizzes.filter { it.levelOrder <= selectedLevel }
        }
    }
    val groupedQuizzes = remember(filteredQuizzes, selectedLevel) {
        val byCat = filteredQuizzes.groupBy { it.category }
        topicOrder.mapNotNull { cat ->
            val raw = byCat[cat].orEmpty()
            if (raw.isEmpty()) {
                null
            } else {
                val indexed = raw.withIndex()
                val ordered = if (selectedLevel != null) {
                    indexed.sortedWith(
                        compareByDescending<IndexedValue<PreloadedQuiz>> { it.value.levelOrder }
                            .thenBy { it.index }
                    ).map { it.value }
                } else {
                    indexed.sortedWith(
                        compareBy<IndexedValue<PreloadedQuiz>> { it.value.levelOrder }
                            .thenBy { it.index }
                    ).map { it.value }
                }
                cat to ordered
            }
        }
    }
    val levelPickerLabel = selectedLevel?.let { lvlOrder ->
        quizLevelShortName(lvlOrder, orderedLevels, state.prefs.language)
    } ?: if (isMr) "सर्व स्तर" else "All Levels"

    val completedCount = filteredQuizzes.count { latestAttemptByQuizId.containsKey(it.id) }
    val unlockedCount = filteredQuizzes.count { it.isGuestFree }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isGuest) {
            item(key = "quiz_guest_banner") {
                GuestDisclaimerBanner(
                    language = state.prefs.language,
                    compact = true,
                    onSignUpClick = { onPromptSignIn(null) }
                )
            }
        }

        item(key = "quiz_header_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isMr) "उपलब्ध प्रश्नमंजुषा" else "Available Quizzes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.onCanvas
                    )
                    Text(
                        text = when {
                            isGuest -> if (isMr) {
                                "${toDevanagariDigits(unlockedCount.toString())}/${toDevanagariDigits(filteredQuizzes.size.toString())} प्रारंभिक"
                            } else {
                                "$unlockedCount/${filteredQuizzes.size} Prarambhik"
                            }
                            completedCount > 0 -> if (isMr) {
                                "${toDevanagariDigits(completedCount.toString())}/${toDevanagariDigits(filteredQuizzes.size.toString())} पूर्ण"
                            } else {
                                "$completedCount/${filteredQuizzes.size} done"
                            }
                            else -> if (isMr) {
                                "${toDevanagariDigits(filteredQuizzes.size.toString())} प्रश्नमंजुषा"
                            } else {
                                "${filteredQuizzes.size} quizzes"
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.onCanvasMuted
                    )
                }

                val isFiltered = !isGuest && selectedLevel != null
                Surface(
                    onClick = { showLevelSheet = true },
                    enabled = !isGuest,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_level_picker_button"),
                    shape = RoundedCornerShape(50),
                    color = if (isFiltered) MaterialTheme.colorScheme.primaryContainer else ext.card,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isFiltered) MaterialTheme.colorScheme.primary else ext.cardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = levelPickerLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = when {
                                isGuest -> ext.secondaryInk
                                isFiltered -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> ext.ink
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = if (isGuest) Icons.Filled.Lock else Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (isGuest) {
                                if (isMr) "कुलूपबंद" else "Locked"
                            } else {
                                if (isMr) "स्तर निवडा" else "Choose level"
                            },
                            tint = if (isFiltered) MaterialTheme.colorScheme.onPrimaryContainer else ext.secondaryInk,
                            modifier = Modifier.size(if (isGuest) 14.dp else 18.dp)
                        )
                    }
                }
            }
        }

        groupedQuizzes.forEach { (topic, quizzesInTopic) ->
            val isExpanded = expandedTopics[topic] ?: true
            val topicDoneCount = quizzesInTopic.count { latestAttemptByQuizId.containsKey(it.id) }

            item(key = "quiz_topic_${topic.id}") {
                val chevronRotation by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    label = "quiz_topic_chevron_${topic.id}"
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { expandedTopics[topic] = !isExpanded }
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                            .testTag("quiz_topic_header_${topic.id.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = topicIcon(topic),
                                contentDescription = null,
                                tint = ext.onCanvas,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isMr) topic.labelMr else topic.labelEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.onCanvas,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            StatusBadge(
                                label = if (isMr) toDevanagariDigits(quizzesInTopic.size.toString()) else "${quizzesInTopic.size}",
                                containerColor = ext.canvasChipSelectedContainer,
                                contentColor = ext.canvasChipSelectedLabel
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (topicDoneCount > 0) {
                                Text(
                                    text = if (isMr) {
                                        "${toDevanagariDigits(topicDoneCount.toString())}/${toDevanagariDigits(quizzesInTopic.size.toString())} पूर्ण"
                                    } else {
                                        "$topicDoneCount/${quizzesInTopic.size} done"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.onCanvasMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (isExpanded) {
                                    if (isMr) "संक्षिप्त करा" else "Collapse"
                                } else {
                                    if (isMr) "विस्तार करा" else "Expand"
                                },
                                tint = ext.onCanvas,
                                modifier = Modifier
                                    .size(22.dp)
                                    .rotate(chevronRotation)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            quizzesInTopic.forEach { item ->
                                val isLocked = isGuest && !item.isGuestFree
                                val prev = if (isLocked) null else latestAttemptByQuizId[item.id]
                                val displayTitle = if (isMr) item.titleMr else item.title
                                ManuscriptCard {
                                    QuizListRow(
                                        quiz = item,
                                        isMr = isMr,
                                        isLocked = isLocked,
                                        scoreLabel = prev?.let { "${it.score}/${it.questionCount}" },
                                        onStart = {
                                            if (isLocked) {
                                                onPromptSignIn(displayTitle)
                                            } else {
                                                startQuiz(item)
                                            }
                                        },
                                        onReview = prev?.let { attempt ->
                                            { openReview(item, attempt.questionsJson, attempt.score) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLevelSheet && !isGuest) {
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isMr) "स्तर" else "Level",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = if (isMr) {
                        "प्रत्येक स्तरात त्या स्तराचा आणि खालच्या सर्व स्तरांचा अभ्यासक्रम समाविष्ट आहे."
                    } else {
                        "Each level includes quizzes from that level and all levels below it."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                QuizLevelOptionRow(
                    label = if (isMr) "सर्व स्तर" else "All Levels",
                    count = allQuizzes.size,
                    selected = selectedLevel == null,
                    isLocked = false,
                    isMr = isMr,
                    testTag = "quiz_level_option_all",
                    onClick = {
                        onSelectLevelFilter(null)
                        showLevelSheet = false
                    }
                )
                orderedLevels.forEach { lvl ->
                    val count = allQuizzes.count { it.levelOrder <= lvl.levelOrder }
                    if (count > 0) {
                        QuizLevelOptionRow(
                            label = lvl.localizedName(state.prefs.language),
                            count = count,
                            selected = selectedLevel == lvl.levelOrder,
                            isLocked = isGuest && lvl.levelOrder > 1,
                            isMr = isMr,
                            testTag = "quiz_level_option_${lvl.levelOrder}",
                            onClick = {
                                if (isGuest && lvl.levelOrder > 1) {
                                    showLevelSheet = false
                                    onPromptSignIn(lvl.localizedName(state.prefs.language))
                                } else {
                                    onSelectLevelFilter(lvl.levelOrder)
                                    showLevelSheet = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun topicIcon(category: PreloadedQuizCategory): ImageVector = when (category) {
    PreloadedQuizCategory.TAAL -> Icons.Filled.Timer
    PreloadedQuizCategory.PRARAMBHIK_RAAG -> Icons.Filled.MusicNote
    PreloadedQuizCategory.RAAG_RECOGNITION -> Icons.Filled.MusicNote
    PreloadedQuizCategory.RAAG_TAAL_INFO -> Icons.Filled.QueueMusic
    PreloadedQuizCategory.CONCEPTS -> Icons.Filled.AutoStories
    PreloadedQuizCategory.HISTORY -> Icons.Filled.HistoryEdu
    PreloadedQuizCategory.MUSIC_NOTATION -> Icons.Filled.MusicNote
    PreloadedQuizCategory.ALL -> Icons.Filled.QueueMusic
}

private fun quizLevelShortName(
    levelOrder: Int,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage
): String {
    val full = levels.firstOrNull { it.levelOrder == levelOrder }?.localizedName(language)
    return full?.substringBefore(" (")?.trim()
        ?: if (language == NaadLanguage.MR) "स्तर ${toDevanagariDigits(levelOrder.toString())}" else "Level $levelOrder"
}

@Composable
private fun QuizLevelOptionRow(
    label: String,
    count: Int,
    selected: Boolean,
    isLocked: Boolean,
    isMr: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = NaadTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else ext.card
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isLocked) ext.secondaryInk else ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StatusBadge(
                    label = if (isMr) toDevanagariDigits(count.toString()) else "$count",
                    containerColor = ext.tint,
                    contentColor = ext.secondaryInk
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = if (isMr) "स्तर उघडण्यासाठी साइन अप करा" else "Sign up to unlock level",
                        tint = ext.secondaryInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizListRow(
    quiz: PreloadedQuiz,
    isMr: Boolean,
    isLocked: Boolean = false,
    scoreLabel: String?,
    onStart: () -> Unit,
    onReview: (() -> Unit)?
) {
    val ext = NaadTheme.colors
    val icon: ImageVector = topicIcon(quiz.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isLocked) Modifier.clickable(onClick = onStart) else Modifier)
            .alpha(if (isLocked) 0.58f else 1f)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isLocked) ext.tint else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isLocked) ext.secondaryInk else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isMr) quiz.titleMr else quiz.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(
                            if (isMr) {
                                "${toDevanagariDigits(quiz.questions.size.toString())} प्रश्न"
                            } else {
                                "${quiz.questions.size} questions"
                            }
                        )
                        if (isLocked) {
                            append(" · ")
                            append(if (isMr) "साइन अप करा" else "Sign up to unlock")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
            }

            if (isLocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = if (isMr) {
                        "${quiz.titleMr} कुलूपबंद. उघडण्यासाठी साइन अप करा"
                    } else {
                        "${quiz.title} locked. Sign up to unlock"
                    },
                    tint = ext.secondaryInk,
                    modifier = Modifier.size(20.dp)
                )
            } else if (scoreLabel != null) {
                StatusBadge(
                    label = scoreLabel,
                    containerColor = ext.sageContainer,
                    contentColor = ext.sageLogged
                )
            } else {
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.accent,
                        contentColor = ext.canvasChipSelectedLabel
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quiz_start_${quiz.id}")
                ) {
                    Text(
                        text = if (isMr) "सुरू करा" else "Start",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (onReview != null && !isLocked) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReview,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("quiz_review_${quiz.id}")
                ) {
                    Text(
                        text = if (isMr) "उत्तरे पाहा" else "Review",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = ext.ink
                    )
                }
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.accent,
                        contentColor = ext.canvasChipSelectedLabel
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("quiz_retry_${quiz.id}")
                ) {
                    Text(
                        text = if (isMr) "पुन्हा प्रयत्न" else "Retake",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
