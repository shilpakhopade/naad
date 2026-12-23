package com.example.ui.student

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.RiyaazRoutineEntity
import com.example.model.NaadLanguage
import com.example.model.StudyPillar
import com.example.ui.NaadAppState
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

private data class DashboardTile(
    val title: String,
    val countLabel: String,
    @param:DrawableRes val iconRes: Int,
    val countColor: Color,
    val testTag: String,
    val isLocked: Boolean = false,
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
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val isMr = state.prefs.language == NaadLanguage.MR
    val student = state.currentStudent
    val studentId = student?.id ?: "stu_ananya"
    val studentGroup = student?.groupName ?: ""
    val curriculum = if (isGuest) state.guestPreviewCatalog else state.studentApprovedCurriculum

    val raagCount = curriculum.count { it.pillar == "RAAG" }
    val raagL1Count = curriculum.count { it.pillar == "RAAG" && it.levelOrder <= 1 }
    val theoryCount = curriculum.count { it.pillar == "THEORY" }
    val theoryL1Count = curriculum.count { it.pillar == "THEORY" && it.levelOrder <= 1 }
    val taalCount = curriculum.count { it.pillar == "TAALS" }
    val taalL1Count = curriculum.count { it.pillar == "TAALS" && it.levelOrder <= 1 }
    val pendingHwCount = state.homework.count { it.studentId == studentId && it.status == "ASSIGNED" }
    val effectiveRoutine = resolveEffectiveRoutine(state.routines, studentId, studentGroup, dayOfWeek = 5)
    val riyaazMinutes = effectiveRoutine?.targetMinutes ?: 30
    val quizTotal = PreloadedQuizzesCatalog.quizzes.size
    val quizL1Count = PreloadedQuizzesCatalog.quizzes.count { it.isGuestFree }
    val quizCompleted = if (isGuest) {
        0
    } else {
        state.quizAttempts
            .filter { it.studentId == studentId }
            .map { it.category }
            .toSet()
            .size
    }

    val lockedLabel = if (isMr) "साइन अप करा" else "Sign up to unlock"

    val hwCountLabel = when {
        isGuest -> lockedLabel
        pendingHwCount > 0 && isMr -> "$pendingHwCount बाकी"
        pendingHwCount > 0 -> "$pendingHwCount due"
        isMr -> "पूर्ण"
        else -> "All done"
    }

    val rows = listOf(
        listOf(
            DashboardTile(
                title = if (isMr) strings.pillarRaag else "Raags",
                countLabel = when {
                    isGuest && isMr -> "$raagL1Count प्रारंभिक · $raagCount सर्व"
                    isGuest -> "$raagL1Count Prarambhik · $raagCount total"
                    isMr -> "$raagCount राग"
                    raagCount == 1 -> "1 Raag"
                    else -> "$raagCount Raags"
                },
                iconRes = R.drawable.img_home_raags,
                countColor = ext.secondaryInk,
                testTag = "home_pillar_raag",
                onClick = { onOpenPillar(StudyPillar.RAAG, null) }
            ),
            DashboardTile(
                title = strings.pillarTaals,
                countLabel = when {
                    isGuest && isMr -> "$taalL1Count प्रारंभिक · $taalCount सर्व"
                    isGuest -> "$taalL1Count Prarambhik · $taalCount total"
                    isMr -> "$taalCount ताल"
                    taalCount == 1 -> "1 Taal"
                    else -> "$taalCount Taals"
                },
                iconRes = R.drawable.img_home_taals,
                countColor = ext.secondaryInk,
                testTag = "home_pillar_taals",
                onClick = { onOpenPillar(StudyPillar.TAALS, null) }
            )
        ),
        listOf(
            DashboardTile(
                title = strings.pillarTheory,
                countLabel = when {
                    isGuest && isMr -> "$theoryL1Count प्रारंभिक · $theoryCount सर्व"
                    isGuest -> "$theoryL1Count Prarambhik · $theoryCount total"
                    isMr -> "$theoryCount धडे"
                    theoryCount == 1 -> "1 lesson"
                    else -> "$theoryCount lessons"
                },
                iconRes = R.drawable.img_home_theory,
                countColor = ext.secondaryInk,
                testTag = "home_pillar_theory",
                onClick = { onOpenPillar(StudyPillar.THEORY, null) }
            ),
            DashboardTile(
                title = strings.cardAssessment,
                countLabel = when {
                    isGuest && isMr -> "$quizL1Count प्रारंभिक · $quizTotal सर्व"
                    isGuest -> "$quizL1Count Prarambhik · $quizTotal total"
                    quizCompleted > 0 -> if (isMr) "$quizCompleted/$quizTotal सोडवले" else "$quizCompleted/$quizTotal done"
                    isMr -> "$quizTotal प्रश्नमंजुषा"
                    else -> "$quizTotal quizzes"
                },
                iconRes = R.drawable.img_home_quizzes,
                countColor = ext.secondaryInk,
                testTag = "home_tile_quizzes",
                onClick = onOpenAssessment
            )
        ),
        listOf(
            DashboardTile(
                title = strings.navRiyaaz,
                countLabel = when {
                    isGuest -> lockedLabel
                    isMr -> "$riyaazMinutes मि. आज"
                    else -> "$riyaazMinutes min today"
                },
                iconRes = R.drawable.img_home_riyaaz,
                countColor = ext.secondaryInk,
                testTag = "home_tile_riyaaz",
                isLocked = isGuest,
                onClick = {
                    if (isGuest) onPromptSignIn(strings.navRiyaaz) else onOpenRiyaaz()
                }
            ),
            DashboardTile(
                title = strings.navHomework,
                countLabel = hwCountLabel,
                iconRes = R.drawable.img_home_homework,
                countColor = when {
                    isGuest -> ext.secondaryInk
                    pendingHwCount > 0 -> ext.saffronToday
                    else -> ext.sageLogged
                },
                testTag = "home_tile_homework",
                isLocked = isGuest,
                onClick = {
                    if (isGuest) onPromptSignIn(strings.navHomework) else onOpenHomework()
                }
            )
        )
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isGuest) {
                GuestDisclaimerBanner(
                    language = state.prefs.language,
                    onSignUpClick = { onPromptSignIn(null) }
                )
            }

            val serverAnnouncement = state.prefs.serverConfig.announcement.trim()
            if (serverAnnouncement.isNotEmpty() && !isGuest) {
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
        color = if (tile.isLocked) ext.tint else ext.card,
        shadowElevation = when {
            tile.isLocked -> 0.dp
            ext.isDarkCanvas -> 4.dp
            else -> 1.5.dp
        },
        border = BorderStroke(1.dp, if (ext.isDarkCanvas && !tile.isLocked) ext.cardBorder else ext.hairline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 152.dp)
                .alpha(if (tile.isLocked) 0.62f else 1f)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (tile.isLocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "${tile.title} locked. Sign up to unlock",
                    tint = ext.secondaryInk.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                Image(
                    painter = painterResource(id = tile.iconRes),
                    contentDescription = tile.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.countLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = tile.countColor,
                    textAlign = TextAlign.Center,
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
