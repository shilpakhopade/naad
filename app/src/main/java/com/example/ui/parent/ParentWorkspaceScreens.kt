package com.example.ui.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HomeworkEntity
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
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
    val isMr = state.prefs.language == NaadLanguage.MR

    // Verified linked children for parent account
    val linkedChildren = remember(state.students) {
        state.students.filter { it.id == "stu_ananya" || it.id == "stu_aarav" }
            .ifEmpty { state.students.take(2) }
    }
    val activeChild = linkedChildren.firstOrNull { it.id == state.prefs.activeParentChildId }
        ?: linkedChildren.firstOrNull()
    val childId = activeChild?.id ?: "stu_ananya"

    val childHw = remember(state.homework, childId) {
        state.homework.filter { it.studentId == childId }
            .sortedWith(
                compareBy<HomeworkEntity> {
                    when (it.status) {
                        "ASSIGNED" -> 0
                        "SUBMITTED" -> 1
                        else -> 2
                    }
                }.thenBy { it.dueDateIso }
            )
    }

    val pendingCount = remember(childHw) { childHw.count { it.status == "ASSIGNED" } }
    val submittedCount = remember(childHw) { childHw.count { it.status == "SUBMITTED" } }
    val reviewedCount = remember(childHw) { childHw.count { it.status == "REVIEWED" } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Child switcher (clean names only)
            if (linkedChildren.size > 1) {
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
                                label = {
                                    Text(
                                        text = child.name,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                },
                                colors = naadCanvasFilterChipColors(),
                                border = naadCanvasFilterChipBorder(isSelected),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("parent_select_child_${child.id}")
                            )
                        }
                    }
                }
            }

            // Kid's Name Header Card + Slim Homework Counts
            item {
                val childName = activeChild?.name ?: (if (isMr) "विद्यार्थी" else "Student")
                val initials = activeChild?.avatarInitials?.ifBlank { null }
                    ?: childName.split(" ").take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "S" }

                ManuscriptCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ext.tint)
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Text(
                                text = childName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = ext.hairline)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ParentHomeworkStatCell(
                                count = pendingCount,
                                label = if (isMr) "प्रलंबित" else "Pending",
                                accentColor = ext.saffronToday,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(34.dp),
                                color = ext.hairline
                            )
                            ParentHomeworkStatCell(
                                count = submittedCount,
                                label = if (isMr) "सादर" else "Submitted",
                                accentColor = ext.slateInfo,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(34.dp),
                                color = ext.hairline
                            )
                            ParentHomeworkStatCell(
                                count = reviewedCount,
                                label = if (isMr) "तपासलेले" else "Reviewed",
                                accentColor = ext.sageLogged,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Homework Overview Header
            item {
                Text(
                    text = if (isMr) "गृहपाठ आढावा" else "Homework Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.onCanvas
                )
            }

            // Homework Overview List
            if (childHw.isEmpty()) {
                item {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Assignment,
                                contentDescription = null,
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (isMr) "सध्या कोणताही गृहपाठ नाही." else "No homework assigned yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                item {
                    ManuscriptCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            childHw.forEachIndexed { idx, hw ->
                                if (idx > 0) {
                                    HorizontalDivider(color = ext.hairline)
                                }
                                ParentHomeworkRow(homework = hw, isMr = isMr)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ParentHomeworkStatCell(
    count: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ParentHomeworkRow(
    homework: HomeworkEntity,
    isMr: Boolean
) {
    val ext = NaadTheme.colors
    val statusLabel = when (homework.status) {
        "SUBMITTED" -> if (isMr) "सादर" else "Submitted"
        "REVIEWED" -> if (isMr) "तपासलेले" else "Reviewed"
        else -> if (isMr) "प्रलंबित" else "Pending"
    }
    val statusContainer = when (homework.status) {
        "SUBMITTED" -> ext.slateContainer
        "REVIEWED" -> ext.sageContainer
        else -> ext.saffronContainer
    }
    val statusContent = when (homework.status) {
        "SUBMITTED" -> ext.slateInfo
        "REVIEWED" -> ext.sageLogged
        else -> ext.saffronToday
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = homework.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ext.ink,
                modifier = Modifier.weight(1f)
            )
            StatusBadge(
                label = statusLabel,
                containerColor = statusContainer,
                contentColor = statusContent
            )
        }
        Text(
            text = if (isMr) "अंतिम दिनांक: ${homework.dueDateIso}" else "Due ${homework.dueDateIso}",
            style = MaterialTheme.typography.bodySmall,
            color = ext.secondaryInk
        )
        if (homework.teacherFeedback.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ext.tint,
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isMr) "गुरू अभिप्राय" else "Teacher Feedback",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.sageLogged
                    )
                    Text(
                        text = homework.teacherFeedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.ink
                    )
                }
            }
        }
    }
}
