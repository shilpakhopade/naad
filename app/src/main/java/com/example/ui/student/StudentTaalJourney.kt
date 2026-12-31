package com.example.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.NotationParser
import com.example.audio.TaalAccent
import com.example.audio.TaalMatra
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.NotationViewButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme
import com.example.ui.theme.NotoSansDevanagariFamily

private fun taalCleanName(taal: CurriculumItemEntity, language: NaadLanguage): String {
    val raw = when (language) {
        NaadLanguage.MR -> taal.localizedTitle(language)
        NaadLanguage.EN -> taal.raagOrTopic.ifBlank { taal.localizedTitle(language) }
    }
    return raw.substringBefore("—").substringBefore(" - ").trim()
        .ifBlank { taal.titleEn }
}

private fun taalLevelName(
    levelOrder: Int,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage
): String {
    val matched = levels.firstOrNull { it.levelOrder == levelOrder }
    val name = matched?.localizedName(language)?.substringBefore(" (")?.trim()
    return if (!name.isNullOrBlank()) name
    else if (language == NaadLanguage.MR) "स्तर $levelOrder"
    else "Level $levelOrder"
}

/**
 * Groups flat TaalMatras into rhythmic Vibhags using each SAM/TAALI/KHAALI marker.
 */
private fun groupMatrasIntoVibhags(matras: List<TaalMatra>): List<List<TaalMatra>> {
    if (matras.isEmpty()) return emptyList()
    val groups = mutableListOf<MutableList<TaalMatra>>()
    matras.forEachIndexed { idx, matra ->
        val startsNewVibhag = idx == 0 ||
            matra.vibhagMarker.isNotBlank() ||
            matra.accentType == TaalAccent.SAM ||
            matra.accentType == TaalAccent.TAALI ||
            matra.accentType == TaalAccent.KHAALI
        if (startsNewVibhag) {
            groups.add(mutableListOf(matra))
        } else {
            groups.last().add(matra)
        }
    }
    return groups
}

private data class ParsedTaalSummary(
    val matrasLabel: String,
    val vibhagsLabel: String,
    val taaliBeats: String,
    val khaaliBeats: String
)

private fun buildTaalSummary(
    taal: CurriculumItemEntity,
    matras: List<TaalMatra>,
    vibhags: List<List<TaalMatra>>,
    language: NaadLanguage
): ParsedTaalSummary {
    val isMr = language == NaadLanguage.MR
    val beatCount = if (taal.taalBeatsPerCycle > 0) taal.taalBeatsPerCycle else matras.size
    val structure = vibhags.joinToString("-") { "${it.size}" }
    val taalis = matras.filter {
        it.accentType == TaalAccent.SAM || it.accentType == TaalAccent.TAALI
    }.map { it.matraNumber }
    val khaalis = matras.filter { it.accentType == TaalAccent.KHAALI }.map { it.matraNumber }

    return ParsedTaalSummary(
        matrasLabel = if (isMr) "$beatCount मात्रा" else "$beatCount Matras",
        vibhagsLabel = if (structure.isNotBlank()) "${vibhags.size} ($structure)" else "${vibhags.size}",
        taaliBeats = if (taalis.isNotEmpty()) taalis.joinToString(", ") else "—",
        khaaliBeats = if (khaalis.isNotEmpty()) khaalis.joinToString(", ") else "—"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTaalJourney(
    taals: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    strings: NaadStrings,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {},
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {},
    selectedLevelFilter: Int? = null,
    onSelectLevelFilter: (Int?) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR

    val orderedLevels = remember(levels, taals) {
        if (levels.isNotEmpty()) levels.sortedBy { it.levelOrder }
        else taals.map { it.levelOrder }.distinct().sorted().map { lvl ->
            AbgmvLevelEntity(lvl, "L$lvl", "Level $lvl", "स्तर $lvl", "स्तर $lvl", "", "", "")
        }
    }
    val selectedLevel = if (isGuest) 1 else selectedLevelFilter
    var showLevelSheet by remember { mutableStateOf(false) }
    var expandedTaalIds by remember { mutableStateOf(setOf<String>()) }

    val visibleTaals = remember(taals, selectedLevel, language, isGuest) {
        val filtered = if (selectedLevel == null) taals else taals.filter { it.levelOrder <= selectedLevel!! }
        if (isGuest) {
            filtered.sortedWith(
                compareBy<CurriculumItemEntity> { if (it.levelOrder <= 1) 0 else 1 }
                    .thenBy { it.levelOrder }
                    .thenBy { if (it.taalBeatsPerCycle > 0) it.taalBeatsPerCycle else Int.MAX_VALUE }
                    .thenBy { taalCleanName(it, language).lowercase() }
            )
        } else {
            filtered.sortedWith(
                compareBy<CurriculumItemEntity> {
                    if (it.taalBeatsPerCycle > 0) it.taalBeatsPerCycle else Int.MAX_VALUE
                }.thenBy { taalCleanName(it, language).lowercase() }
            )
        }
    }

    val pickerLabel = selectedLevel?.let { taalLevelName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    Column(modifier = modifier.fillMaxSize()) {
        // Header with Level Picker matching Theory & Thaat screens
        Surface(color = ext.card, modifier = Modifier.fillMaxWidth()) {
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
                            modifier = Modifier.testTag("taal_list_back_home")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.navHome,
                                tint = ext.ink
                            )
                        }
                        Text(
                            text = strings.pillarTaals,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }

                    val isFiltered = !isGuest && selectedLevel != null
                    Surface(
                        onClick = { showLevelSheet = true },
                        enabled = !isGuest,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("taal_level_picker_button"),
                        shape = RoundedCornerShape(50),
                        color = if (isFiltered) MaterialTheme.colorScheme.primaryContainer else ext.tint,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isFiltered) MaterialTheme.colorScheme.primary else ext.hairline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = pickerLabel,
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
                HorizontalDivider(color = ext.hairline)
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isGuest) {
                item(key = "taal_guest_banner") {
                    GuestDisclaimerBanner(
                        language = language,
                        compact = true,
                        onSignUpClick = { onPromptSignIn(null) }
                    )
                }
            }
            item {
                val summaryText = if (isMr) {
                    if (selectedLevel != null) "${visibleTaals.size} ताल · $pickerLabel पर्यंत"
                    else "${visibleTaals.size} ताल"
                } else {
                    if (selectedLevel != null) "${visibleTaals.size} taals · Up to $pickerLabel"
                    else "${visibleTaals.size} taals"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.onCanvasMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            if (visibleTaals.isEmpty()) {
                item {
                    ManuscriptCard(modifier = Modifier.widthIn(max = 720.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = if (isMr) "या स्तरासाठी ताल उपलब्ध नाहीत." else "No Taals available for this level yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk
                            )
                        }
                    }
                }
            } else {
                item(key = "taal_grouped_card") {
                    ManuscriptCard(modifier = Modifier.widthIn(max = 720.dp)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            visibleTaals.forEachIndexed { idx, taal ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = ext.hairline,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                val isLocked = isGuest && taal.levelOrder > 1
                                val isExpanded = !isLocked && (taal.id in expandedTaalIds)
                                CollapsibleTaalRow(
                                    taal = taal,
                                    levelName = taalLevelName(taal.levelOrder, orderedLevels, language),
                                    language = language,
                                    notationSystem = notationSystem,
                                    expanded = isExpanded,
                                    isLocked = isLocked,
                                    onToggle = {
                                        if (isLocked) {
                                            onPromptSignIn(taalCleanName(taal, language))
                                        } else {
                                            expandedTaalIds = if (isExpanded) {
                                                expandedTaalIds - taal.id
                                            } else {
                                                expandedTaalIds + taal.id
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isMr) "स्तर" else "Level",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                TaalLevelRow(
                    label = if (isMr) "सर्व स्तर" else "All Levels",
                    count = taals.size,
                    selected = selectedLevel == null,
                    isLocked = false,
                    isMr = isMr,
                    testTag = "taal_level_option_all",
                    onClick = {
                        onSelectLevelFilter(null)
                        showLevelSheet = false
                    }
                )
                orderedLevels.forEach { lvl ->
                    val count = taals.count { it.levelOrder <= lvl.levelOrder }
                    if (count > 0) {
                        TaalLevelRow(
                            label = taalLevelName(lvl.levelOrder, orderedLevels, language),
                            count = count,
                            selected = selectedLevel == lvl.levelOrder,
                            isLocked = isGuest && lvl.levelOrder > 1,
                            isMr = isMr,
                            testTag = "taal_level_option_${lvl.levelOrder}",
                            onClick = {
                                onSelectLevelFilter(lvl.levelOrder)
                                showLevelSheet = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollapsibleTaalRow(
    taal: CurriculumItemEntity,
    levelName: String,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    expanded: Boolean,
    isLocked: Boolean = false,
    onToggle: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    var previewNotation by remember(taal.id, notationSystem) { mutableStateOf(notationSystem) }
    val isPaluskar = previewNotation == NotationSystem.PALUSKAR

    val cleanName = remember(taal, language) { taalCleanName(taal, language) }
    val matras = remember(taal.taalBolGrid) { NotationParser.parseTaalGrid(taal.taalBolGrid) }
    val vibhags = remember(matras) { groupMatrasIntoVibhags(matras) }
    val summary = remember(taal, matras, vibhags, language) {
        buildTaalSummary(taal, matras, vibhags, language)
    }

    val samColor = MaterialTheme.colorScheme.primary
    val samBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
    val taaliColor = ext.saffronToday
    val taaliBg = ext.saffronContainer
    val khaaliColor = ext.slateInfo
    val khaaliBg = ext.slateContainer

    Column(modifier = Modifier.fillMaxWidth()) {
        // Collapsed header: Name, number of matras, level tag, chevron/lock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle)
                .then(if (isLocked) Modifier.background(ext.tint.copy(alpha = 0.5f)) else Modifier)
                .alpha(if (isLocked) 0.58f else 1f)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("taal_row_${taal.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = cleanName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (expanded) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (expanded) MaterialTheme.colorScheme.primary else ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isLocked) {
                        val suffix = if (isMr) "साइन अप करा" else "Sign up to unlock"
                        "${summary.matrasLabel} · $suffix"
                    } else {
                        summary.matrasLabel
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StatusBadge(
                label = levelName,
                containerColor = if (expanded) MaterialTheme.colorScheme.primaryContainer else ext.tint,
                contentColor = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else ext.secondaryInk
            )
            Icon(
                imageVector = when {
                    isLocked -> Icons.Filled.Lock
                    expanded -> Icons.Filled.KeyboardArrowUp
                    else -> Icons.Filled.KeyboardArrowDown
                },
                contentDescription = when {
                    isLocked -> "$cleanName locked. Sign up to unlock"
                    expanded -> if (isMr) "लपवा" else "Collapse"
                    else -> if (isMr) "विस्तार करा" else "Expand"
                },
                tint = if (expanded) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                modifier = Modifier.size(if (isLocked) 18.dp else 20.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded && !isLocked,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ext.hairline)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.tint.copy(alpha = 0.7f))
                        .drawBehind {
                            drawRect(
                                color = samColor,
                                size = Size(width = 3.dp.toPx(), height = size.height)
                            )
                        }
                        .padding(start = 19.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Structured Details Row (Vibhags, Taali, Khaali)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TaalDetailFact(
                            label = if (isMr) "विभाग" else "Vibhags",
                            value = summary.vibhagsLabel,
                            labelColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1.1f)
                        )
                        TaalDetailFact(
                            label = if (isMr) "ताली (सम सह)" else "Taali (incl. Sam)",
                            value = summary.taaliBeats,
                            labelColor = taaliColor,
                            modifier = Modifier.weight(1f)
                        )
                        TaalDetailFact(
                            label = if (isMr) "खाली" else "Khaali",
                            value = summary.khaaliBeats,
                            labelColor = khaaliColor,
                            modifier = Modifier.weight(0.7f)
                        )
                    }

                    HorizontalDivider(color = ext.hairline)

                    // Color-coded Bol & Vibhags grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMr) "बोल" else "Bol",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            NotationViewButton(
                                notationSystem = previewNotation,
                                language = language,
                                onToggle = {
                                    previewNotation = if (previewNotation == NotationSystem.BHATKHANDE) {
                                        NotationSystem.PALUSKAR
                                    } else {
                                        NotationSystem.BHATKHANDE
                                    }
                                },
                                onCanvasStyle = false
                            )
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            vibhags.forEach { vibhag ->
                                Surface(
                                    shape = RoundedCornerShape(if (isPaluskar) 8.dp else 12.dp),
                                    color = if (isPaluskar) Color.Transparent else ext.card,
                                    border = if (isPaluskar) null else BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        vibhag.forEach { matra ->
                                            val cellBg = when (matra.accentType) {
                                                TaalAccent.SAM -> samBg
                                                TaalAccent.TAALI -> taaliBg
                                                TaalAccent.KHAALI -> khaaliBg
                                                TaalAccent.BEAT -> Color.Transparent
                                            }
                                            val cellBorder = when (matra.accentType) {
                                                TaalAccent.SAM -> samColor.copy(alpha = 0.55f)
                                                TaalAccent.TAALI -> taaliColor.copy(alpha = 0.55f)
                                                TaalAccent.KHAALI -> khaaliColor.copy(alpha = 0.55f)
                                                TaalAccent.BEAT -> Color.Transparent
                                            }
                                            val markerColor = when (matra.accentType) {
                                                TaalAccent.SAM -> samColor
                                                TaalAccent.TAALI -> taaliColor
                                                TaalAccent.KHAALI -> khaaliColor
                                                TaalAccent.BEAT -> ext.secondaryInk.copy(alpha = 0.45f)
                                            }
                                            val bolText = if (isMr) matra.bolDevanagari else matra.bolRoman
                                            val marker = formatTaalSign(
                                                bhatkhandeSign = matra.vibhagMarker,
                                                matraNumber = matra.matraNumber,
                                                notationSystem = previewNotation,
                                                language = language
                                            )

                                            Column(
                                                modifier = Modifier
                                                    .widthIn(min = 42.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(cellBg)
                                                    .then(
                                                        if (cellBorder != Color.Transparent) {
                                                            Modifier.border(
                                                                width = 1.dp,
                                                                color = cellBorder,
                                                                shape = RoundedCornerShape(8.dp)
                                                            )
                                                        } else Modifier
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                            ) {
                                                Text(
                                                    text = "${matra.matraNumber}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = ext.secondaryInk
                                                )
                                                Text(
                                                    text = bolText,
                                                    fontFamily = if (isMr) NotoSansDevanagariFamily else MaterialTheme.typography.titleSmall.fontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (matra.accentType == TaalAccent.BEAT) FontWeight.Medium else FontWeight.SemiBold,
                                                    color = ext.ink,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = marker.ifBlank { "·" },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = markerColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Compact color-coding legend
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            TaalLegendChip(
                                dotColor = samColor,
                                label = when {
                                    isPaluskar && isMr -> "सम (१)"
                                    isPaluskar -> "Sam (1)"
                                    isMr -> "सम (×)"
                                    else -> "Sam (×)"
                                }
                            )
                            TaalLegendChip(
                                dotColor = taaliColor,
                                label = when {
                                    isPaluskar && isMr -> "ताली (मात्रा क्र.)"
                                    isPaluskar -> "Taali (Beat #)"
                                    isMr -> "ताली (२/३/४)"
                                    else -> "Taali (2, 3, 4)"
                                }
                            )
                            TaalLegendChip(
                                dotColor = khaaliColor,
                                label = when {
                                    isPaluskar && isMr -> "खाली (+)"
                                    isPaluskar -> "Khaali (+)"
                                    isMr -> "खाली (०)"
                                    else -> "Khaali (0)"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaalDetailFact(
    label: String,
    value: String,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = ext.ink
        )
    }
}

@Composable
private fun TaalLegendChip(
    dotColor: Color,
    label: String
) {
    val ext = NaadTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryInk
        )
    }
}

@Composable
private fun TaalLevelRow(
    label: String,
    count: Int,
    selected: Boolean,
    isLocked: Boolean = false,
    isMr: Boolean = false,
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isLocked) ext.secondaryInk else ext.ink
                )
                StatusBadge(
                    label = "$count",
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
