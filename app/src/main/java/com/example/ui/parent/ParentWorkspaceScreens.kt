package com.example.ui.parent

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.NaadAppState
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedName
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

@Composable
fun ParentReadOnlyWorkspaceScreen(
    state: NaadAppState,
    strings: NaadStrings,
    onSelectChild: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val lang = state.prefs.language
    val isMr = lang == com.example.model.NaadLanguage.MR
    // Verified linked children for Smt. Kavita Sharma (Ananya & Aarav)
    val linkedChildren = state.students.filter { it.id == "stu_ananya" || it.id == "stu_aarav" }
    val activeChild = linkedChildren.firstOrNull { it.id == state.prefs.activeParentChildId }
        ?: linkedChildren.firstOrNull()
    val childId = activeChild?.id ?: "stu_ananya"
    val level = state.levels.firstOrNull { it.levelOrder == (activeChild?.approvedLevelOrder ?: 3) }
    val childLogs = state.riyaazLogs.filter { it.studentId == childId }
    val childHw = state.homework.filter { it.studentId == childId }
    val childQuizzes = state.quizAttempts.filter { it.studentId == childId }
    val totalPracticeMins = childLogs.sumOf { it.loggedSeconds } / 60

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 860.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Explicit Read-Only Banner (zero edit controls)
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = ext.slateContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = ext.slateInfo, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.readOnlyParentBanner,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.slateInfo
                    )
                }
            }
        }

        // Child selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                linkedChildren.forEach { child ->
                    val isSelected = child.id == childId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectChild(child.id) },
                        label = { Text("${child.name} · L${child.approvedLevelOrder}") },
                        colors = naadCanvasFilterChipColors(),
                        border = naadCanvasFilterChipBorder(isSelected),
                        modifier = Modifier.testTag("parent_select_child_${child.id}")
                    )
                }
            }
        }

        // Child Progress Summary
        item {
            ManuscriptCard(useParchmentTint = true) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeChild?.name ?: "Student", style = MaterialTheme.typography.headlineSmall, color = ext.ink)
                            Text(activeChild?.groupName.orEmpty(), style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                        }
                        StatusBadge(
                            label = level?.localizedName(lang) ?: "Level ${activeChild?.approvedLevelOrder ?: 3}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ManuscriptCard(modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("${childLogs.size}", style = MaterialTheme.typography.headlineSmall, color = ext.sageLogged)
                                Text(if (isMr) "सराव दिवस" else "Practice Days", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                            }
                        }
                        ManuscriptCard(modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("$totalPracticeMins", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                                Text(if (isMr) "एकूण मिनिटे" else "Minutes Logged", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                            }
                        }
                    }
                    activeChild?.teacherNote?.takeIf { it.isNotBlank() }?.let { note ->
                        Text(
                            text = if (isMr) "गुरू निरीक्षण: $note" else "Guru Observation: $note",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.ink
                        )
                    }
                }
            }
        }

        // Homework (3 statuses, read-only)
        item {
            Text(
                text = if (isMr) "गृहपाठ आढावा" else "Homework Overview",
                style = MaterialTheme.typography.titleMedium,
                color = ext.onCanvas
            )
        }
        items(childHw, key = { it.id }) { hw ->
            ManuscriptCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(hw.title, style = MaterialTheme.typography.titleSmall, color = ext.ink, modifier = Modifier.weight(1f))
                        StatusBadge(
                            label = hw.status,
                            containerColor = when (hw.status) {
                                "ASSIGNED" -> ext.saffronContainer
                                "SUBMITTED" -> ext.slateContainer
                                else -> ext.sageContainer
                            },
                            contentColor = when (hw.status) {
                                "ASSIGNED" -> ext.saffronToday
                                "SUBMITTED" -> ext.slateInfo
                                else -> ext.sageLogged
                            }
                        )
                    }
                    Text("Due: ${hw.dueDateIso}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                    if (hw.teacherFeedback.isNotBlank()) {
                        Text(
                            text = if (isMr) "गुरू अभिप्राय: ${hw.teacherFeedback}" else "Guru Feedback: ${hw.teacherFeedback}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Practice Quizzes (no official ABGMV exam records stored for privacy)
        item {
            Text(
                text = if (isMr) "सराव प्रश्नमंजुषा" else "Practice Quizzes",
                style = MaterialTheme.typography.titleMedium,
                color = ext.onCanvas
            )
        }
        if (childQuizzes.isEmpty()) {
            item {
                ManuscriptCard {
                    Text(
                        text = if (isMr) "अद्याप कोणतीही प्रश्नमंजुषा सोडवलेली नाही." else "No practice quizzes completed yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(childQuizzes, key = { it.id }) { attempt ->
                ManuscriptCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusBadge(
                                label = if (isMr) "सराव प्रश्नमंजुषा" else "Practice Quiz",
                                containerColor = ext.sageContainer,
                                contentColor = ext.sageLogged
                            )
                            Text("${attempt.score}/${attempt.questionCount}", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                        }
                        Text(attempt.category.replace('_', ' '), style = MaterialTheme.typography.titleSmall, color = ext.ink)
                    }
                }
            }
        }
    }
}
