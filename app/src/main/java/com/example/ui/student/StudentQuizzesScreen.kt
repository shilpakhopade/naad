package com.example.ui.student

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.NaadTheme

@Composable
fun StudentQuizzesScreen(
    state: NaadAppState,
    onQuizCompleted: (quiz: PreloadedQuiz, score: Int, answersJson: String) -> Unit,
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    val studentId = state.currentStudent?.id ?: "stu_ananya"
    val allQuizzes = remember(isGuest) {
        if (isGuest) {
            PreloadedQuizzesCatalog.quizzes.sortedByDescending { it.isGuestFree }
        } else {
            PreloadedQuizzesCatalog.quizzes
        }
    }

    var activeQuiz by remember { mutableStateOf<PreloadedQuiz?>(null) }
    var currentQuestionIdx by remember { mutableIntStateOf(0) }
    var pendingOptionIdx by remember { mutableStateOf<Int?>(null) }
    var checkedAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var savedReviewScore by remember { mutableStateOf<Int?>(null) }
    var showResults by remember { mutableStateOf(false) }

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
        activeQuiz = target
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
        activeQuiz = target
        currentQuestionIdx = 0
        pendingOptionIdx = null
        checkedAnswers = parsed
        savedReviewScore = score
        showResults = true
    }

    fun closeQuiz() {
        activeQuiz = null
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
                                                contentDescription = if (isCorrect) "Correct" else "Incorrect",
                                                tint = if (isCorrect) ext.sageLogged else MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = "Q${idx + 1}. ${q.prompt}",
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
                                contentDescription = "Close quiz",
                                tint = ext.onCanvas
                            )
                        }
                        Text(
                            text = "Q ${currentQuestionIdx + 1} / ${quiz.questions.size}",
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
                                            contentDescription = "Correct answer",
                                            tint = ext.sageLogged,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (isPickedWrong) {
                                        Icon(
                                            imageVector = Icons.Filled.Cancel,
                                            contentDescription = "Incorrect answer",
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

    // --- GROUPED QUIZ ROWS LANDING PAGE ---
    val completedCount = allQuizzes.count { latestAttemptByQuizId.containsKey(it.id) }
    val unlockedCount = allQuizzes.count { it.isGuestFree }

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
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isMr) "उपलब्ध प्रश्नमंजुषा" else "Available Quizzes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.onCanvas
                )
                StatusBadge(
                    label = when {
                        isGuest -> if (isMr) "$unlockedCount/${allQuizzes.size} प्रारंभिक" else "$unlockedCount/${allQuizzes.size} Prarambhik"
                        completedCount > 0 -> if (isMr) "$completedCount/${allQuizzes.size} पूर्ण" else "$completedCount/${allQuizzes.size} done"
                        else -> if (isMr) "${allQuizzes.size} प्रश्नमंजुषा" else "${allQuizzes.size} quizzes"
                    },
                    containerColor = ext.onCanvas.copy(alpha = 0.14f),
                    contentColor = ext.onCanvas
                )
            }
        }

        item {
            ManuscriptCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    allQuizzes.forEachIndexed { idx, item ->
                        val isLocked = isGuest && !item.isGuestFree
                        val prev = if (isLocked) null else latestAttemptByQuizId[item.id]
                        if (idx > 0) {
                            HorizontalDivider(
                                color = ext.hairline,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        QuizListRow(
                            quiz = item,
                            isMr = isMr,
                            isLocked = isLocked,
                            scoreLabel = prev?.let { "${it.score}/${it.questionCount}" },
                            onStart = {
                                if (isLocked) {
                                    onPromptSignIn(if (isMr) item.titleMr else item.title)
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
    val icon: ImageVector = when (quiz.category) {
        PreloadedQuizCategory.RAAG_RECOGNITION -> Icons.Filled.MusicNote
        PreloadedQuizCategory.RAAG_TAAL_INFO -> Icons.Filled.Timer
        PreloadedQuizCategory.CONCEPTS -> Icons.Filled.AutoStories
        PreloadedQuizCategory.HISTORY -> Icons.Filled.HistoryEdu
        else -> Icons.Filled.QueueMusic
    }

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
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isLocked) ext.secondaryInk else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isMr) quiz.titleMr else quiz.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isLocked) {
                        val base = if (isMr) "${quiz.questions.size} प्रश्न" else "${quiz.questions.size} questions"
                        val suffix = if (isMr) "साइन अप करा" else "Sign up to unlock"
                        "$base · $suffix"
                    } else {
                        if (isMr) "${quiz.questions.size} प्रश्न" else "${quiz.questions.size} questions"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
            }

            if (isLocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "${if (isMr) quiz.titleMr else quiz.title} locked. Sign up to unlock",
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
