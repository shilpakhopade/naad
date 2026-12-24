package com.example.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.RiyaazRoutineEntity
import com.example.model.NaadLanguage
import com.example.model.StudyPillar
import com.example.ui.NaadAppState
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

private data class DashboardTile(
    val title: String,
    val countLabel: String,
    val icon: ImageVector,
    val badgeBg: Color,
    val badgeTint: Color,
    val countColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun StudentDashboardScreen(
    state: NaadAppState,
    strings: NaadStrings,
    onOpenPillar: (StudyPillar, CurriculumItemEntity?) -> Unit,
    onOpenRiyaaz: () -> Unit,
    onOpenHomework: () -> Unit,
    onOpenAssessment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    val student = state.currentStudent
    val studentId = student?.id ?: "stu_ananya"
    val studentGroup = student?.groupName ?: ""
    val approvedCurriculum = state.studentApprovedCurriculum

    val raagCount = approvedCurriculum.count { it.pillar == "RAAG" && it.subType != "BANDISH" }
    val theoryCount = approvedCurriculum.count { it.pillar == "THEORY" }
    val taalCount = approvedCurriculum.count { it.pillar == "TAALS" }
    val pendingHwCount = state.homework.count { it.studentId == studentId && it.status == "ASSIGNED" }
    val effectiveRoutine = resolveEffectiveRoutine(state.routines, studentId, studentGroup, dayOfWeek = 5)
    val riyaazMinutes = effectiveRoutine?.targetMinutes ?: 30
    val quizTotal = PreloadedQuizzesCatalog.quizzes.size
    val quizCompleted = state.quizAttempts
        .filter { it.studentId == studentId }
        .map { it.category }
        .toSet()
        .size

    val hwCountLabel = when {
        pendingHwCount > 0 && isMr -> "$pendingHwCount बाकी"
        pendingHwCount > 0 -> "$pendingHwCount due"
        isMr -> "पूर्ण"
        else -> "All done"
    }

    val rows = listOf(
        listOf(
            DashboardTile(
                title = strings.pillarRaag,
                countLabel = if (isMr) "$raagCount राग" else if (raagCount == 1) "1 Raag" else "$raagCount Raags",
                icon = Icons.Filled.MusicNote,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeTint = MaterialTheme.colorScheme.primary,
                countColor = ext.secondaryInk,
                testTag = "home_pillar_raag",
                onClick = { onOpenPillar(StudyPillar.RAAG, null) }
            ),
            DashboardTile(
                title = strings.pillarTheory,
                countLabel = if (isMr) "$theoryCount धडे" else if (theoryCount == 1) "1 lesson" else "$theoryCount lessons",
                icon = Icons.Filled.AutoStories,
                badgeBg = ext.slateContainer,
                badgeTint = ext.slateInfo,
                countColor = ext.secondaryInk,
                testTag = "home_pillar_theory",
                onClick = { onOpenPillar(StudyPillar.THEORY, null) }
            )
        ),
        listOf(
            DashboardTile(
                title = strings.pillarTaals,
                countLabel = if (isMr) "$taalCount ताल" else if (taalCount == 1) "1 Taal" else "$taalCount Taals",
                icon = Icons.Filled.Timer,
                badgeBg = ext.saffronContainer,
                badgeTint = ext.saffronToday,
                countColor = ext.secondaryInk,
                testTag = "home_pillar_taals",
                onClick = { onOpenPillar(StudyPillar.TAALS, null) }
            ),
            DashboardTile(
                title = strings.navHomework,
                countLabel = hwCountLabel,
                icon = Icons.Filled.Assignment,
                badgeBg = if (pendingHwCount > 0) ext.saffronContainer else ext.sageContainer,
                badgeTint = if (pendingHwCount > 0) ext.saffronToday else ext.sageLogged,
                countColor = if (pendingHwCount > 0) ext.saffronToday else ext.sageLogged,
                testTag = "home_tile_homework",
                onClick = onOpenHomework
            )
        ),
        listOf(
            DashboardTile(
                title = strings.navRiyaaz,
                countLabel = if (isMr) "$riyaazMinutes मि. आज" else "$riyaazMinutes min today",
                icon = Icons.Filled.GraphicEq,
                badgeBg = ext.sageContainer,
                badgeTint = ext.sageLogged,
                countColor = ext.secondaryInk,
                testTag = "home_tile_riyaaz",
                onClick = onOpenRiyaaz
            ),
            DashboardTile(
                title = strings.cardAssessment,
                countLabel = if (quizCompleted > 0) {
                    if (isMr) "$quizCompleted/$quizTotal सोडवले" else "$quizCompleted/$quizTotal done"
                } else {
                    if (isMr) "$quizTotal प्रश्नमंजुषा" else "$quizTotal quizzes"
                },
                icon = Icons.Filled.Quiz,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeTint = MaterialTheme.colorScheme.primary,
                countColor = ext.secondaryInk,
                testTag = "home_tile_quizzes",
                onClick = onOpenAssessment
            )
        )
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val serverAnnouncement = state.prefs.serverConfig.announcement.trim()
            if (serverAnnouncement.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.saffronContainer,
                    border = BorderStroke(1.dp, ext.saffronToday.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("server_announcement_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = ext.saffronToday,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = serverAnnouncement,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.ink,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { tile ->
                        StudentDashboardTileCard(
                            tile = tile,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentDashboardTileCard(
    tile: DashboardTile,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    Surface(
        modifier = modifier
            .heightIn(min = 152.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = tile.onClick)
            .testTag(tile.testTag),
        shape = RoundedCornerShape(22.dp),
        color = ext.card,
        shadowElevation = if (ext.isDarkCanvas) 4.dp else 1.5.dp,
        border = BorderStroke(1.dp, if (ext.isDarkCanvas) ext.cardBorder else ext.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = tile.badgeBg,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = tile.icon,
                            contentDescription = tile.title,
                            tint = tile.badgeTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = ext.secondaryInk.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.countLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = tile.countColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun resolveEffectiveRoutine(
    routines: List<RiyaazRoutineEntity>,
    studentId: String,
    groupName: String,
    dayOfWeek: Int
): RiyaazRoutineEntity? {
    val active = routines.filter { !it.isDraft && it.dayOfWeek == dayOfWeek }
    return active.firstOrNull { it.scope == "STUDENT" && it.targetId == studentId }
        ?: active.firstOrNull { it.scope == "GROUP" && it.targetId == groupName }
        ?: active.firstOrNull { it.scope == "DEFAULT" }
}
