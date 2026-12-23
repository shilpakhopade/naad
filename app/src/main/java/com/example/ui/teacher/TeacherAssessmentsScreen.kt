package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.ai.GroundedQuizQuestion
import com.example.model.NaadLanguage
import com.example.model.QuizCategory
import com.example.model.QuizDifficulty
import com.example.ui.NaadAppState
import com.example.ui.QuizGenState
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.localization.localizedName
import com.example.ui.theme.NaadScriptStyles
import com.example.ui.theme.NaadTheme

@Composable
fun TeacherAssessmentsAndQuizScreen(
    state: NaadAppState,
    teacherQuizDraftState: QuizGenState,
    onRecordAssessment: (String, String, Int, Int, Int, String) -> Unit,
    onGenerateTeacherQuiz: (QuizCategory, QuizDifficulty, Int, Int) -> Unit,
    onApproveAndAssignQuiz: (String, QuizCategory, QuizDifficulty, List<GroundedQuizQuestion>) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val lang = state.prefs.language
    var selectedStudent by remember { mutableStateOf(state.students.firstOrNull()?.id ?: "stu_ananya") }
    var asmtTitle by remember { mutableStateOf("") }
    var scoreStr by remember { mutableStateOf("45") }
    var maxScoreStr by remember { mutableStateOf("50") }
    var remarks by remember { mutableStateOf("") }

    var quizCategory by remember { mutableStateOf(QuizCategory.RAAG_TAAL_INFO) }
    var quizDifficulty by remember { mutableStateOf(QuizDifficulty.INTERMEDIATE) }
    var quizCount by remember { mutableIntStateOf(5) }
    val targetLevel = state.students.firstOrNull { it.id == selectedStudent }?.approvedLevelOrder ?: 3
    var openSection by remember { mutableIntStateOf(0) } // 0 = Record Assessment, 1 = AI Quiz, -1 = none

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExpandableSectionCard(
                title = "Record Teacher Assessment",
                summary = "Log formal marks & teacher remarks for a student",
                expanded = openSection == 0,
                onToggle = { openSection = if (openSection == 0) -1 else 0 },
                leadingIcon = Icons.Filled.Assessment
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.students.forEach { stu ->
                            FilterChip(selected = selectedStudent == stu.id, onClick = { selectedStudent = stu.id }, label = { Text("${stu.name} (L${stu.approvedLevelOrder})") })
                        }
                    }
                    OutlinedTextField(value = asmtTitle, onValueChange = { asmtTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Assessment Title") })
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = scoreStr, onValueChange = { scoreStr = it.filter { c -> c.isDigit() } }, modifier = Modifier.weight(1f), label = { Text("Score") })
                        OutlinedTextField(value = maxScoreStr, onValueChange = { maxScoreStr = it.filter { c -> c.isDigit() } }, modifier = Modifier.weight(1f), label = { Text("Max Score") })
                    }
                    OutlinedTextField(value = remarks, onValueChange = { remarks = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Assessment Remarks") })
                    Button(
                        onClick = {
                            if (asmtTitle.isNotBlank()) {
                                onRecordAssessment(
                                    selectedStudent,
                                    asmtTitle,
                                    scoreStr.toIntOrNull() ?: 40,
                                    maxScoreStr.toIntOrNull() ?: 50,
                                    targetLevel,
                                    remarks.ifBlank { "Recorded by teacher." }
                                )
                                asmtTitle = ""
                                remarks = ""
                            }
                        },
                        enabled = asmtTitle.isNotBlank(),
                        modifier = Modifier.testTag("record_teacher_assessment_button")
                    ) {
                        Text("Save Teacher Assessment")
                    }
                }
            }
        }

        item {
            ExpandableSectionCard(
                title = "Teacher AI Quiz Generator",
                summary = "Generate ABGMV source-grounded quizzes & assign",
                expanded = openSection == 1,
                onToggle = { openSection = if (openSection == 1) -1 else 1 },
                leadingIcon = Icons.Filled.Quiz
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Generate ABGMV source-grounded quiz sets, inspect cited source IDs, and approve for student practice.", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuizCategory.entries.forEach { cat ->
                            FilterChip(selected = quizCategory == cat, onClick = { quizCategory = cat }, label = { Text(cat.localizedName(lang)) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuizDifficulty.entries.forEach { diff ->
                            FilterChip(selected = quizDifficulty == diff, onClick = { quizDifficulty = diff }, label = { Text(if (lang == NaadLanguage.MR) diff.labelMr else diff.labelEn) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10).forEach { cnt ->
                            FilterChip(selected = quizCount == cnt, onClick = { quizCount = cnt }, label = { Text("$cnt Questions") })
                        }
                    }
                    Button(
                        onClick = { onGenerateTeacherQuiz(quizCategory, quizDifficulty, quizCount, targetLevel) },
                        enabled = teacherQuizDraftState !is QuizGenState.Loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Generate & Preview AI Quiz (Level $targetLevel)")
                    }
                }
            }
        }

        when (teacherQuizDraftState) {
            is QuizGenState.Loading -> {
                item {
                    ManuscriptCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Generating teacher preview...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            is QuizGenState.Error -> {
                item {
                    ManuscriptCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Quiz preview error: ${teacherQuizDraftState.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(onClick = { onGenerateTeacherQuiz(quizCategory, quizDifficulty, quizCount, targetLevel) }, border = BorderStroke(1.dp, ext.hairline)) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
            is QuizGenState.Ready -> {
                item {
                    ManuscriptCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Preview (${teacherQuizDraftState.questions.size} Verified Questions)", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                            teacherQuizDraftState.questions.forEachIndexed { idx, q ->
                                HorizontalDivider(color = ext.hairline)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Q${idx + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    StatusBadge(q.sourceId, ext.tint, ext.ink)
                                }
                                Text(
                                    text = q.question,
                                    style = if (lang == NaadLanguage.MR) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                    color = ext.ink
                                )
                                Text("Answer: ${q.options.getOrNull(q.correctIndex).orEmpty()}", style = MaterialTheme.typography.bodySmall, color = ext.sageLogged)
                            }
                            Button(
                                onClick = {
                                    onApproveAndAssignQuiz(selectedStudent, quizCategory, quizDifficulty, teacherQuizDraftState.questions)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Approve & Assign to Student")
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }
}
