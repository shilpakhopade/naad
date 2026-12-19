package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.NotationParser
import com.example.audio.PlaybackState
import com.example.audio.SwaraToken
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.SaTonic
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.SaTonicSelectorChip
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadScriptStyles
import com.example.ui.theme.NaadTheme

private val raagPrefixRegex = Regex("^(?:Raag|Raga|राग)\\s+", RegexOption.IGNORE_CASE)

private fun raagCleanName(raag: CurriculumItemEntity, language: NaadLanguage): String {
    val raw = when (language) {
        NaadLanguage.MR -> raag.localizedTitle(language)
        NaadLanguage.EN -> raag.raagOrTopic.ifBlank { raag.localizedTitle(language) }
    }
    return raw
        .substringBefore("—")
        .substringBefore(" - ")
        .replace(raagPrefixRegex, "")
        .trim()
        .ifBlank { raag.raagOrTopic.ifBlank { raag.titleEn } }
}

private fun levelDisplayName(
    levelOrder: Int,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage
): String {
    val matched = levels.firstOrNull { it.levelOrder == levelOrder }
    val name = matched?.localizedName(language)?.substringBefore(" (")?.trim()
    return if (!name.isNullOrBlank()) {
        name
    } else if (language == NaadLanguage.MR) {
        "स्तर $levelOrder"
    } else {
        "Level $levelOrder"
    }
}

private enum class RaagDetailTab {
    OVERVIEW,
    BANDISH,
    NOTES
}

private data class ParsedRaagFacts(
    val thaat: String,
    val jaati: String,
    val singingTime: String,
    val extraNote: String
)

private fun parseRaagFacts(raag: CurriculumItemEntity, language: NaadLanguage): ParsedRaagFacts {
    val raw = raag.localizedBody(language)
    val parts = raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    var thaat = raag.thaatOrGroup.trim()
    var jaati = ""
    var time = ""
    val noteParts = mutableListOf<String>()

    parts.forEach { part ->
        val colonIdx = part.indexOf(':')
        if (colonIdx > 0) {
            val key = part.substring(0, colonIdx).trim().lowercase()
            val value = part.substring(colonIdx + 1).trim()
            val afterSentence = value.indexOf(". ")
            val cleanVal = if (afterSentence > 0 && key in listOf("time", "समय")) {
                noteParts.add(value.substring(afterSentence + 2).trim())
                value.substring(0, afterSentence).trim()
            } else {
                value.removeSuffix(".")
            }

            when {
                key == "thaat" || key == "थाट" -> if (thaat.isBlank()) thaat = cleanVal
                key == "jaati" || key == "जाति" || key == "जाती" -> jaati = cleanVal
                key == "time" || key == "समय" -> time = cleanVal
                key == "vadi" || key == "samvadi" || key == "वादी" || key == "संवादी" -> Unit
                else -> noteParts.add(part)
            }
        } else {
            noteParts.add(part)
        }
    }

    return ParsedRaagFacts(
        thaat = thaat.ifBlank { "—" },
        jaati = jaati.ifBlank { "—" },
        singingTime = time.ifBlank { "—" },
        extraNote = noteParts.joinToString(" · ")
    )
}

@Composable
fun StudentRaagJourney(
    raags: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity> = emptyList(),
    selectedRaagId: String?,
    featuredRaagId: String = "",
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onBackToHome: () -> Unit,
    onSelectRaag: (String?) -> Unit,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onPlaySingleSwara: (SwaraToken, String) -> Unit,
    onToggleTanpura: () -> Unit = {},
    onStopAudio: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    onSaveNote: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val directoryRaags = remember(raags) {
        raags.filter { it.subType != "BANDISH" }
    }
    val activeRaag = remember(directoryRaags, selectedRaagId) {
        selectedRaagId?.let { id -> directoryRaags.firstOrNull { it.id == id } }
    }

    AnimatedContent(
        targetState = activeRaag,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "raag_journey_transition",
        modifier = modifier.fillMaxSize()
    ) { raag ->
        if (raag == null) {
            RaagDirectoryScreen(
                raags = directoryRaags,
                levels = levels,
                featuredRaagId = featuredRaagId,
                language = language,
                strings = strings,
                onBackToHome = onBackToHome,
                onOpenRaag = { onSelectRaag(it.id) }
            )
        } else {
            val cleanEnName = raagCleanName(raag, NaadLanguage.EN).lowercase()
            val extraBandishes = remember(raags, raag.id, cleanEnName) {
                raags.filter { item ->
                    item.subType == "BANDISH" && (
                        item.sourceId.startsWith("${raag.id}:") ||
                            raagCleanName(item, NaadLanguage.EN).lowercase() == cleanEnName
                        )
                }
            }
            RaagFocusedDetailScreen(
                raag = raag,
                extraBandishItems = extraBandishes,
                levels = levels,
                language = language,
                saTonic = saTonic,
                playbackState = playbackState,
                strings = strings,
                onBackToList = {
                    onStopAudio()
                    onSelectRaag(null)
                },
                onPlaySwaraTokens = onPlaySwaraTokens,
                onPlaySingleSwara = onPlaySingleSwara,
                onToggleTanpura = onToggleTanpura,
                onStopAudio = onStopAudio,
                onSelectTonic = onSelectTonic,
                onSaveNote = onSaveNote
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaagDirectoryScreen(
    raags: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    featuredRaagId: String,
    language: NaadLanguage,
    strings: NaadStrings,
    onBackToHome: () -> Unit,
    onOpenRaag: (CurriculumItemEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val orderedLevels = remember(levels, raags) {
        if (levels.isNotEmpty()) {
            levels.sortedBy { it.levelOrder }
        } else {
            raags.map { it.levelOrder }.distinct().sorted().map { lvl ->
                AbgmvLevelEntity(
                    levelOrder = lvl,
                    code = "L$lvl",
                    nameEn = "Level $lvl",
                    nameHi = "स्तर $lvl",
                    nameMr = "स्तर $lvl",
                    summaryEn = "",
                    summaryHi = "",
                    summaryMr = ""
                )
            }
        }
    }
    var selectedLevel by rememberSaveable { mutableStateOf<Int?>(null) }
    var showLevelSheet by remember { mutableStateOf(false) }

    val visibleRaags = remember(raags, selectedLevel, language) {
        val filtered = if (selectedLevel == null) raags else raags.filter { it.levelOrder <= selectedLevel!! }
        filtered.sortedBy { raagCleanName(it, language).lowercase() }
    }

    val pickerLabel = selectedLevel?.let { levelDisplayName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    Column(modifier = Modifier.fillMaxSize()) {
        // Clean Directory Header with compact Level Picker pill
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
                            modifier = Modifier.testTag("raag_list_back_home")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.navHome,
                                tint = ext.ink
                            )
                        }
                        Text(
                            text = strings.pillarRaag,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { showLevelSheet = true }
                            .testTag("raag_level_picker_button"),
                        shape = RoundedCornerShape(50),
                        color = if (selectedLevel != null) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            ext.tint
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selectedLevel != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                ext.hairline
                            }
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
                                color = if (selectedLevel != null) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    ext.ink
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (isMr) "स्तर निवडा" else "Choose level",
                                tint = if (selectedLevel != null) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    ext.secondaryInk
                                },
                                modifier = Modifier.size(18.dp)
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (visibleRaags.isEmpty()) {
                item {
                    ManuscriptCard {
                        Text(
                            text = if (isMr) "या स्तरासाठी कोणतेही राग उपलब्ध नाहीत." else "No Raags available for this level yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(visibleRaags, key = { it.id }) { raag ->
                    RaagListCard(
                        raag = raag,
                        levelLabel = levelDisplayName(raag.levelOrder, orderedLevels, language),
                        isFeatured = featuredRaagId.isNotBlank() && raag.id == featuredRaagId,
                        language = language,
                        onClick = { onOpenRaag(raag) }
                    )
                }
            }
        }
    }

    if (showLevelSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLevelSheet = false },
            sheetState = sheetState,
            containerColor = ext.sheetBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isMr) "स्तर निवडा" else "Select Level",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                LevelPickerRow(
                    label = if (isMr) "सर्व स्तर" else "All Levels",
                    count = raags.size,
                    selected = selectedLevel == null,
                    testTag = "raag_level_option_all",
                    onClick = {
                        selectedLevel = null
                        showLevelSheet = false
                    }
                )
                orderedLevels.forEach { lvl ->
                    val count = raags.count { it.levelOrder <= lvl.levelOrder }
                    LevelPickerRow(
                        label = levelDisplayName(lvl.levelOrder, orderedLevels, language),
                        count = count,
                        selected = selectedLevel == lvl.levelOrder,
                        testTag = "raag_level_option_${lvl.levelOrder}",
                        onClick = {
                            selectedLevel = lvl.levelOrder
                            showLevelSheet = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelPickerRow(
    label: String,
    count: Int,
    selected: Boolean,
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
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.card,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (count > 0 || selected) ext.ink else ext.secondaryInk,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(
                    label = "$count",
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    } else {
                        ext.tint
                    },
                    contentColor = if (count > 0 || selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        ext.secondaryInk
                    }
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RaagListCard(
    raag: CurriculumItemEntity,
    levelLabel: String,
    isFeatured: Boolean,
    language: NaadLanguage,
    onClick: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val cleanTitle = remember(raag, language) { raagCleanName(raag, language) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("open_raag_${raag.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ext.card,
        shadowElevation = if (ext.isDarkCanvas) 3.dp else 1.dp,
        border = BorderStroke(1.dp, if (ext.isDarkCanvas) ext.cardBorder else ext.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = cleanTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (raag.thaatOrGroup.isNotBlank()) {
                        StatusBadge(
                            label = raag.thaatOrGroup,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    StatusBadge(
                        label = levelLabel,
                        containerColor = ext.tint,
                        contentColor = ext.secondaryInk
                    )
                    if (isFeatured) {
                        StatusBadge(
                            label = if (isMr) "विशेष" else "Featured",
                            containerColor = ext.saffronContainer,
                            contentColor = ext.saffronToday
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $cleanTitle",
                tint = ext.secondaryInk.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RaagFocusedDetailScreen(
    raag: CurriculumItemEntity,
    extraBandishItems: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onBackToList: () -> Unit,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onPlaySingleSwara: (SwaraToken, String) -> Unit,
    onToggleTanpura: () -> Unit = {},
    onStopAudio: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    onSaveNote: (String, String) -> Unit
) {
    BackHandler(onBack = onBackToList)

    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    var activeTab by rememberSaveable(raag.id) { mutableStateOf(RaagDetailTab.OVERVIEW) }
    var noteDraft by remember(raag.id) { mutableStateOf(raag.studentNote) }
    var showSourceDialog by remember { mutableStateOf(false) }

    val aroh = remember(raag.arohTokens) { NotationParser.parseSwaraTokens(raag.arohTokens) }
    val avroh = remember(raag.avrohTokens) { NotationParser.parseSwaraTokens(raag.avrohTokens) }
    val pakad = remember(raag.pakadTokens) { NotationParser.parseSwaraTokens(raag.pakadTokens) }
    val fallbackBandishPlay = remember(pakad, aroh) { (pakad + aroh.take(4)).ifEmpty { aroh } }

    val facts = remember(raag, language) { parseRaagFacts(raag, language) }
    val bandishes = remember(raag, extraBandishItems, fallbackBandishPlay) {
        buildBandishesForRaag(raag, extraBandishItems, fallbackBandishPlay)
    }
    var selectedBandishIndex by rememberSaveable(raag.id) { mutableStateOf(0) }
    val safeBandishIndex = selectedBandishIndex.coerceIn(0, (bandishes.size - 1).coerceAtLeast(0))

    Column(modifier = Modifier.fillMaxSize()) {
        // Focused Raag Header: Clean Name, Level, Info icon, and Sa tonic selector
        Surface(color = ext.card, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackToList,
                            modifier = Modifier.testTag("raag_detail_back_list")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.pillarRaag,
                                tint = ext.ink
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = raagCleanName(raag, language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = levelDisplayName(raag.levelOrder, levels, language),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { showSourceDialog = true },
                            modifier = Modifier.testTag("raag_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = if (isMr) "संदर्भ माहिती" else "Syllabus info",
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        SaTonicSelectorChip(
                            selectedTonic = saTonic,
                            label = strings.saTonicLabel,
                            language = language,
                            onSelectTonic = onSelectTonic
                        )
                    }
                }
                HorizontalDivider(color = ext.hairline)
            }
        }

        // Clean 3-tab pill bar: Overview · Bandish (N) · Notes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val bandishTabLabel = if (isMr) {
                "बंदिश (${bandishes.size})"
            } else {
                "Bandish (${bandishes.size})"
            }
            val tabs = listOf(
                RaagDetailTab.OVERVIEW to (if (isMr) "माहिती" else "Overview"),
                RaagDetailTab.BANDISH to bandishTabLabel,
                RaagDetailTab.NOTES to (if (isMr) "नोंदी" else "Notes")
            )
            tabs.forEach { (tab, label) ->
                val selected = activeTab == tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { activeTab = tab }
                        .testTag("raag_tab_${tab.name.lowercase()}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) ext.canvasChipSelectedContainer else ext.canvasChipContainer,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) ext.canvasChipSelectedBorder else ext.canvasChipBorder
                    )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ext.canvasChipSelectedLabel else ext.canvasChipLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTab) {
                RaagDetailTab.OVERVIEW -> {
                    // Card 1: Clean Thaat · Jaati · Singing Time summary (no nested box clutter)
                    item {
                        ManuscriptCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    RaagInlineFact(
                                        label = if (isMr) "थाट" else "Thaat",
                                        value = facts.thaat,
                                        modifier = Modifier.weight(1f)
                                    )
                                    RaagInlineFact(
                                        label = if (isMr) "जाती" else "Jaati",
                                        value = facts.jaati,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                HorizontalDivider(color = ext.hairline)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RaagInlineFact(
                                        label = if (isMr) "गायन समय" else "Singing Time",
                                        value = facts.singingTime,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (facts.extraNote.isNotBlank()) {
                                    HorizontalDivider(color = ext.hairline)
                                    Text(
                                        text = facts.extraNote,
                                        style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyMedium,
                                        color = ext.secondaryInk,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Card 2: Unified Aroh, Avroh, Pakad with interactive Swara chips & Listen controls
                    val phraseSections = listOf(
                        Triple("aroh_${raag.id}", strings.arohTitle, aroh),
                        Triple("avroh_${raag.id}", strings.avrohTitle, avroh),
                        Triple("pakad_${raag.id}", strings.pakadTitle, pakad)
                    ).filter { it.third.isNotEmpty() }

                    if (phraseSections.isNotEmpty()) {
                        item {
                            ManuscriptCard {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    phraseSections.forEachIndexed { idx, (streamId, title, tokens) ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = ext.hairline)
                                        }
                                        RaagPhraseRow(
                                            streamId = streamId,
                                            title = title,
                                            tokens = tokens,
                                            language = language,
                                            playbackState = playbackState,
                                            strings = strings,
                                            onPlaySequence = { onPlaySwaraTokens(streamId, tokens, true) },
                                            onStop = onStopAudio,
                                            onPlaySingleToken = { onPlaySingleSwara(it, streamId) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = strings.pianoProvenanceNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ext.isDarkCanvas) {
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                            } else {
                                ext.secondaryInk
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                RaagDetailTab.BANDISH -> {
                    if (bandishes.isEmpty()) {
                        item {
                            ManuscriptCard {
                                Text(
                                    text = if (isMr) {
                                        "या रागासाठी बंदिश लवकरच जोडली जाईल."
                                    } else {
                                        "Bandish compositions are not added for this Raag yet."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.secondaryInk,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        // Show clean selector row only when there are multiple Bandishes
                        if (bandishes.size > 1) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    bandishes.forEachIndexed { idx, item ->
                                        val selected = idx == safeBandishIndex
                                        Surface(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    onStopAudio()
                                                    selectedBandishIndex = idx
                                                }
                                                .testTag("bandish_select_$idx"),
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) {
                                                ext.canvasChipSelectedContainer
                                            } else {
                                                ext.canvasChipContainer
                                            },
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = if (selected) {
                                                    ext.canvasChipSelectedBorder
                                                } else {
                                                    ext.canvasChipBorder
                                                }
                                            )
                                        ) {
                                            Text(
                                                text = "${idx + 1}. ${item.title}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (selected) {
                                                    ext.canvasChipSelectedLabel
                                                } else {
                                                    ext.canvasChipLabel
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val bandish = bandishes[safeBandishIndex]
                        item(key = bandish.id) {
                            val compStreamId = "bandish_${bandish.id}"
                            val bandishLaya = bandish.layaTag
                            var includeTablaCue by remember(bandish.id) { mutableStateOf(true) }
                            val isAnyBandishStreamActive = playbackState.isPlaying &&
                                (playbackState.activeStreamId == compStreamId ||
                                    playbackState.activeStreamId?.startsWith("bandish_sec_${bandish.id}_") == true ||
                                    playbackState.activeStreamId?.startsWith("bandish_cell_${bandish.id}_") == true)
                            val isFullPlaying = playbackState.isPlaying && playbackState.activeStreamId == compStreamId
                            val activeCellIdx = if (isAnyBandishStreamActive) playbackState.activeMatraIndex else -1
                            val hasNotation = bandish.sections.isNotEmpty()
                            val fullTokens = remember(bandish, includeTablaCue) {
                                buildPlaybackTokensForBandish(bandish, bandishLaya, includeTablaCue = includeTablaCue)
                            }

                            ManuscriptCard {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // Header row: Bandish title, tags (Form, Taal, Laya), and Play button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = bandish.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ext.ink
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                StatusBadge(
                                                    label = if (isMr) bandish.formMr else bandish.formEn,
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                if (bandish.taal.isNotBlank()) {
                                                    StatusBadge(
                                                        label = bandish.taal,
                                                        containerColor = ext.tint,
                                                        contentColor = ext.ink
                                                    )
                                                }
                                                StatusBadge(
                                                    label = bandish.layaTag.localizedLabel(language),
                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }

                                        if (fullTokens.isNotEmpty()) {
                                            Spacer(Modifier.width(8.dp))
                                            IconButton(
                                                onClick = {
                                                    if (isFullPlaying) {
                                                        onStopAudio()
                                                    } else {
                                                        onPlaySwaraTokens(compStreamId, fullTokens, true)
                                                    }
                                                },
                                                modifier = Modifier.testTag("play_bandish_${bandish.id}")
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isFullPlaying) ext.ink else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = if (isFullPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                            contentDescription = if (isFullPlaying) strings.stopPreview else strings.playPreview,
                                                            tint = if (isFullPlaying) {
                                                                if (ext.isDarkCardTheme) ext.canvas else Color.White
                                                            } else {
                                                                MaterialTheme.colorScheme.onPrimary
                                                            },
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (hasNotation) {
                                        // Companion audio toggles: continuous Tanpura drone & soft Tabla Sam/beat cues
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val tanpuraActive = playbackState.isTanpuraPlaying
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable(onClick = onToggleTanpura)
                                                    .testTag("bandish_tanpura_toggle"),
                                                shape = RoundedCornerShape(50),
                                                color = if (tanpuraActive) ext.saffronContainer else ext.tint,
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (tanpuraActive) ext.saffronToday else ext.hairline
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.GraphicEq,
                                                        contentDescription = null,
                                                        tint = if (tanpuraActive) ext.saffronToday else ext.secondaryInk,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (isMr) {
                                                            if (tanpuraActive) "तानपुरा चालू" else "तानपुरा"
                                                        } else {
                                                            if (tanpuraActive) "Tanpura On" else "Tanpura"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (tanpuraActive) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (tanpuraActive) ext.saffronToday else ext.ink,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable {
                                                        val nextTabla = !includeTablaCue
                                                        includeTablaCue = nextTabla
                                                        val activeId = playbackState.activeStreamId
                                                        if (playbackState.isPlaying && activeId == compStreamId) {
                                                            val updatedTokens = buildPlaybackTokensForBandish(
                                                                bandish = bandish,
                                                                laya = bandishLaya,
                                                                includeTablaCue = nextTabla
                                                            )
                                                            onPlaySwaraTokens(compStreamId, updatedTokens, true)
                                                        } else if (playbackState.isPlaying && activeId?.startsWith("bandish_sec_${bandish.id}_") == true) {
                                                            val secIdx = activeId.substringAfterLast("_").toIntOrNull()
                                                            if (secIdx != null && secIdx in bandish.sections.indices) {
                                                                val secStart = bandish.sections.take(secIdx).sumOf(::countSectionCells)
                                                                val secTokens = buildPlaybackTokensForSection(
                                                                    section = bandish.sections[secIdx],
                                                                    laya = bandishLaya,
                                                                    startCellIndex = secStart,
                                                                    includeTablaCue = nextTabla
                                                                )
                                                                onPlaySwaraTokens(activeId, secTokens, true)
                                                            }
                                                        }
                                                    }
                                                    .testTag("bandish_tabla_toggle"),
                                                shape = RoundedCornerShape(50),
                                                color = if (includeTablaCue) MaterialTheme.colorScheme.secondaryContainer else ext.tint,
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (includeTablaCue) MaterialTheme.colorScheme.secondary else ext.hairline
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.MusicNote,
                                                        contentDescription = null,
                                                        tint = if (includeTablaCue) {
                                                            MaterialTheme.colorScheme.onSecondaryContainer
                                                        } else {
                                                            ext.secondaryInk
                                                        },
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (isMr) {
                                                            if (includeTablaCue) "तबला चालू" else "तबला बंद"
                                                        } else {
                                                            if (includeTablaCue) "Tabla Cue On" else "Tabla Cue Off"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (includeTablaCue) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (includeTablaCue) {
                                                            MaterialTheme.colorScheme.onSecondaryContainer
                                                        } else {
                                                            ext.ink
                                                        },
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    val startCue = if (isMr) bandish.startNoteMr else bandish.startNoteEn
                                    if (startCue.isNotBlank()) {
                                        Text(
                                            text = startCue,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk
                                        )
                                    }

                                    HorizontalDivider(color = ext.hairline)

                                    if (hasNotation) {
                                        var secStartOffset = 0
                                        bandish.sections.forEachIndexed { secIdx, section ->
                                            val currentStart = secStartOffset
                                            secStartOffset += countSectionCells(section)
                                            val secStreamId = "bandish_sec_${bandish.id}_$secIdx"
                                            val isSecPlaying = playbackState.isPlaying && playbackState.activeStreamId == secStreamId
                                            if (secIdx > 0) {
                                                HorizontalDivider(color = ext.hairline)
                                            }
                                            BhatkhandeSectionGrid(
                                                section = section,
                                                language = language,
                                                startCellIndex = currentStart,
                                                activeCellIndex = activeCellIdx,
                                                isSectionPlaying = isSecPlaying,
                                                onPlaySection = {
                                                    if (isSecPlaying) {
                                                        onStopAudio()
                                                    } else {
                                                        val secTokens = buildPlaybackTokensForSection(
                                                            section = section,
                                                            laya = bandishLaya,
                                                            startCellIndex = currentStart,
                                                            includeTablaCue = includeTablaCue
                                                        )
                                                        onPlaySwaraTokens(secStreamId, secTokens, true)
                                                    }
                                                },
                                                onCellTap = { cell, cellIdx ->
                                                    val prevSemi = previousSemitoneBeforeCell(bandish, cellIdx)
                                                    val (cellTokens, _) = buildTokensForCell(
                                                        cell = cell,
                                                        previousSemitone = prevSemi,
                                                        beatMs = bandishLaya.beatMs,
                                                        beatIndex = cellIdx,
                                                        includeTablaCue = includeTablaCue
                                                    )
                                                    onPlaySwaraTokens(
                                                        "bandish_cell_${bandish.id}_$cellIdx",
                                                        cellTokens,
                                                        true
                                                    )
                                                }
                                            )
                                        }
                                    } else {
                                        val lyricsText = if (isMr) {
                                            bandish.lyricsDevanagari
                                        } else {
                                            bandish.lyricsRoman.ifBlank { bandish.lyricsDevanagari }
                                        }
                                        Text(
                                            text = lyricsText,
                                            style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                            color = ext.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                RaagDetailTab.NOTES -> {
                    item {
                        ManuscriptCard {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = strings.personalNotesLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.ink
                                )
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { noteDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 5,
                                    placeholder = {
                                        Text(
                                            if (isMr) {
                                                "तानपुरा पट्टी, श्वास किंवा गुरूंच्या टिप्स लिहा..."
                                            } else {
                                                "Add tanpura pitch, breath marks, or Guru tips..."
                                            }
                                        )
                                    }
                                )
                                Button(
                                    onClick = { onSaveNote(raag.id, noteDraft) },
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
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            containerColor = ext.card,
            title = {
                Text(
                    text = if (isMr) "संदर्भ व माहिती" else "Syllabus & Audio Info",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.ink
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (raag.sourceId.isNotBlank()) {
                        Text(
                            text = "${if (isMr) "संदर्भ क्रमांक" else "Reference"}: ${raag.sourceId}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                    }
                    if (raag.sourceCitation.isNotBlank()) {
                        Text(
                            text = raag.sourceCitation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk
                        )
                    }
                    HorizontalDivider(color = ext.hairline)
                    Text(
                        text = strings.pianoProvenanceNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSourceDialog = false }) {
                    Text(if (isMr) "ठीक आहे" else "Close")
                }
            }
        )
    }
}

@Composable
private fun RaagInlineFact(
    label: String,
    value: String,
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
            color = ext.secondaryInk
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = ext.ink
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RaagPhraseRow(
    streamId: String,
    title: String,
    tokens: List<SwaraToken>,
    language: NaadLanguage,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onPlaySequence: () -> Unit,
    onStop: () -> Unit,
    onPlaySingleToken: (SwaraToken) -> Unit
) {
    val ext = NaadTheme.colors
    val isThisPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = ext.ink,
                modifier = Modifier.weight(1f)
            )
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { if (isThisPlaying) onStop() else onPlaySequence() }
                    .testTag("play_notation_$streamId"),
                shape = RoundedCornerShape(50),
                color = if (isThisPlaying) ext.ink else MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isThisPlaying) strings.stopPreview else strings.playPreview,
                        tint = if (isThisPlaying) {
                            if (ext.isDarkCardTheme) ext.canvas else Color.White
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isThisPlaying) strings.stopPreview else strings.playPreview,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isThisPlaying) {
                            if (ext.isDarkCardTheme) ext.canvas else Color.White
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tokens.forEachIndexed { index, token ->
                val isHighlighted = isThisPlaying && playbackState.activeTokenIndex == index
                val bgColor by animateColorAsState(
                    targetValue = if (isHighlighted) ext.activeNoteFill else ext.tint,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "raag_swara_bg"
                )
                val borderWidth by animateDpAsState(
                    targetValue = if (isHighlighted) 1.5.dp else 1.dp,
                    label = "raag_swara_border"
                )
                val textColor = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else ext.ink
                val bhatkhandeSwara = remember(token) { swaraFromToken(token) }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPlaySingleToken(token) },
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(
                        borderWidth,
                        if (isHighlighted) ext.activeNoteBorder else ext.hairline
                    )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        BhatkhandeSwaraGlyph(
                            swara = bhatkhandeSwara,
                            language = language,
                            color = textColor,
                            fontSize = if (language == NaadLanguage.MR) 16.sp else 15.sp
                        )
                    }
                }
            }
        }
    }
}
