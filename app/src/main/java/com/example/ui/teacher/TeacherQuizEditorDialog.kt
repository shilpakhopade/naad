package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CurriculumItemEntity
import com.example.ui.student.PreloadedQuizCategory
import com.example.ui.student.PreloadedQuizDifficulty
import com.example.ui.student.PreloadedQuizQuestion
import com.example.ui.student.TeacherQuizJsonCodec
import com.example.ui.theme.NaadTheme

private data class EditableQuizQuestionDraft(
    val id: String,
    val prompt: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctIndex: Int = 0,
    val explanation: String = ""
)

internal fun buildWhatsAppTeacherQuizMessage(
    title: String,
    category: PreloadedQuizCategory,
    levelOrder: Int,
    isPublic: Boolean,
    questions: List<PreloadedQuizQuestion>,
    studentName: String?,
    isMr: Boolean
): String = buildString {
    if (isMr) {
        append("*नाद संगीत — प्रश्नमंजुषा: $title*\n")
        if (!studentName.isNullOrBlank()) append("नमस्ते $studentName,\n")
        append("विषय: ${category.labelMr} · स्तर $levelOrder")
        append(if (isPublic) " (सार्वजनिक)\n\n" else "\n\n")
        questions.forEachIndexed { idx, q ->
            append("${idx + 1}. ${q.prompt}\n")
            q.options.forEachIndexed { oIdx, opt ->
                append("   ${('A' + oIdx)}) $opt\n")
            }
            append("\n")
        }
        append("नाद अ‍ॅपमध्ये सोडवा.")
    } else {
        append("*Naad Music — Quiz: $title*\n")
        if (!studentName.isNullOrBlank()) append("Namaste $studentName,\n")
        append("Topic: ${category.labelEn} · Level $levelOrder")
        append(if (isPublic) " (Public)\n\n" else "\n\n")
        questions.forEachIndexed { idx, q ->
            append("${idx + 1}. ${q.prompt}\n")
            q.options.forEachIndexed { oIdx, opt ->
                append("   ${('A' + oIdx)}) $opt\n")
            }
            append("\n")
        }
        append("Open Quizzes in the Naad app to practice.")
    }
}.trim()

@Composable
internal fun TeacherQuizEditorDialog(
    existingItem: CurriculumItemEntity? = null,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: PreloadedQuizCategory,
        levelOrder: Int,
        isPublic: Boolean,
        questions: List<PreloadedQuizQuestion>
    ) -> Unit
) {
    val ext = NaadTheme.colors
    val decoded = remember(existingItem?.id) {
        existingItem?.let { TeacherQuizJsonCodec.decode(it.compositionsJson) }
    }
    val selectableCategories = remember {
        PreloadedQuizCategory.entries.filter { it != PreloadedQuizCategory.ALL }
    }

    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.titleEn.orEmpty()) }
    var selectedCategory by remember(existingItem?.id) {
        mutableStateOf(decoded?.category ?: PreloadedQuizCategory.RAAG_TAAL_INFO)
    }
    var selectedLevel by remember(existingItem?.id) {
        mutableIntStateOf((existingItem?.levelOrder ?: 1).coerceIn(1, 7))
    }
    var isPublic by remember(existingItem?.id) {
        mutableStateOf(existingItem?.sharingTier == "PUBLIC_APPROVED")
    }

    val questionDrafts = remember(existingItem?.id) {
        mutableStateListOf<EditableQuizQuestionDraft>().apply {
            val existingQs = decoded?.questions.orEmpty()
            if (existingQs.isNotEmpty()) {
                existingQs.forEach { q ->
                    val padded = (q.options + listOf("", "", "", "")).take(4)
                    add(
                        EditableQuizQuestionDraft(
                            id = q.id,
                            prompt = q.prompt,
                            options = padded,
                            correctIndex = q.correctIndex.coerceIn(0, 3),
                            explanation = q.explanation
                        )
                    )
                }
            } else {
                add(EditableQuizQuestionDraft(id = "tq_1"))
            }
        }
    }

    val validQuestions = questionDrafts.mapNotNull { draft ->
        val cleanPrompt = draft.prompt.trim()
        val nonBlankIndexed = draft.options.mapIndexedNotNull { idx, opt ->
            val trimmed = opt.trim()
            if (trimmed.isNotBlank()) idx to trimmed else null
        }
        if (cleanPrompt.isBlank() || nonBlankIndexed.size < 2) {
            null
        } else {
            val mappedCorrect = nonBlankIndexed.indexOfFirst { it.first == draft.correctIndex }
                .takeIf { it >= 0 } ?: 0
            val difficulty = when {
                selectedLevel <= 2 -> PreloadedQuizDifficulty.FOUNDATION
                selectedLevel <= 4 -> PreloadedQuizDifficulty.INTERMEDIATE
                else -> PreloadedQuizDifficulty.EXAM_READINESS
            }
            PreloadedQuizQuestion(
                id = draft.id,
                category = selectedCategory,
                difficulty = difficulty,
                prompt = cleanPrompt,
                options = nonBlankIndexed.map { it.second },
                correctIndex = mappedCorrect,
                explanation = draft.explanation.trim()
            )
        }
    }

    val canSave = title.trim().isNotEmpty() && validQuestions.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = if (existingItem == null) {
                        if (isMr) "नवीन प्रश्नमंजुषा" else "Create Quiz"
                    } else {
                        if (isMr) "प्रश्नमंजुषा संपादित करा" else "Edit Quiz"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(if (isMr) "शीर्षक *" else "Quiz Title *") },
                    placeholder = { Text(if (isMr) "उदा. यमन व भूप सराव" else "e.g. Yaman & Bhupali Check") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_editor_title_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeacherDropdownField(
                        label = if (isMr) "विषय" else "Topic",
                        selectedLabel = if (isMr) selectedCategory.labelMr else selectedCategory.labelEn,
                        options = selectableCategories.map { it.id },
                        optionLabel = { catId ->
                            val cat = selectableCategories.firstOrNull { it.id == catId }
                            if (cat != null) {
                                if (isMr) cat.labelMr else cat.labelEn
                            } else {
                                catId
                            }
                        },
                        onSelect = { catId ->
                            selectableCategories.firstOrNull { it.id == catId }?.let {
                                selectedCategory = it
                            }
                        },
                        modifier = Modifier.weight(1.4f)
                    )
                    TeacherDropdownField(
                        label = if (isMr) "स्तर" else "Level",
                        selectedLabel = if (isMr) "स्तर $selectedLevel" else "Level $selectedLevel",
                        options = (1..7).map { it.toString() },
                        optionLabel = { lvl -> if (isMr) "स्तर $lvl" else "Level $lvl" },
                        onSelect = { lvl -> selectedLevel = lvl.toIntOrNull() ?: 1 },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Restricted vs Public visibility
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isPublic,
                        onClick = { isPublic = false },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(if (isMr) "माझे विद्यार्थी" else "Restricted") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quiz_editor_visibility_restricted")
                    )
                    FilterChip(
                        selected = isPublic,
                        onClick = { isPublic = true },
                        leadingIcon = {
                            Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(if (isMr) "सार्वजनिक" else "Public") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quiz_editor_visibility_public")
                    )
                }

                HorizontalDivider(color = ext.hairline)

                questionDrafts.forEachIndexed { qIdx, draft ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.tint,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isMr) "प्रश्न ${qIdx + 1}" else "Question ${qIdx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (questionDrafts.size > 1) {
                                    IconButton(
                                        onClick = { questionDrafts.removeAt(qIdx) },
                                        modifier = Modifier.testTag("quiz_editor_remove_q_$qIdx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = if (isMr) "प्रश्न काढा" else "Remove question",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = draft.prompt,
                                onValueChange = { newText ->
                                    questionDrafts[qIdx] = draft.copy(prompt = newText)
                                },
                                label = { Text(if (isMr) "प्रश्न *" else "Question *") },
                                minLines = 1,
                                maxLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_editor_q_prompt_$qIdx")
                            )

                            draft.options.forEachIndexed { optIdx, optVal ->
                                val isCorrect = draft.correctIndex == optIdx
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    RadioButton(
                                        selected = isCorrect,
                                        onClick = {
                                            questionDrafts[qIdx] = draft.copy(correctIndex = optIdx)
                                        },
                                        modifier = Modifier.testTag("quiz_editor_q_${qIdx}_correct_$optIdx")
                                    )
                                    OutlinedTextField(
                                        value = optVal,
                                        onValueChange = { newOpt ->
                                            val updatedOpts = draft.options.toMutableList()
                                            updatedOpts[optIdx] = newOpt
                                            questionDrafts[qIdx] = draft.copy(options = updatedOpts)
                                        },
                                        label = {
                                            Text(
                                                if (isCorrect) {
                                                    if (isMr) "पर्याय ${'A' + optIdx} (बरोबर)" else "Option ${'A' + optIdx} (Correct)"
                                                } else {
                                                    if (isMr) "पर्याय ${'A' + optIdx}" else "Option ${'A' + optIdx}"
                                                }
                                            )
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("quiz_editor_q_${qIdx}_opt_$optIdx")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draft.explanation,
                                onValueChange = { newExp ->
                                    questionDrafts[qIdx] = draft.copy(explanation = newExp)
                                },
                                label = { Text(if (isMr) "स्पष्टीकरण (ऐच्छिक)" else "Explanation (optional)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_editor_q_exp_$qIdx")
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        questionDrafts.add(
                            EditableQuizQuestionDraft(id = "tq_${System.currentTimeMillis()}_${questionDrafts.size + 1}")
                        )
                    },
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("quiz_editor_add_question_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isMr) "आणखी प्रश्न जोडा" else "Add Question")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        title.trim(),
                        selectedCategory,
                        selectedLevel,
                        isPublic,
                        validQuestions
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("quiz_editor_save_btn")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isMr) "जतन करा" else "Save Quiz")
            }
        }
    )
}
