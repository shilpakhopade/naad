package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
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
import com.example.audio.TaalAccent
import com.example.audio.TaalMatra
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
 * Groups flat TaalMatras into actual rhythmic Vibhags using each SAM/TAALI/KHAALI marker.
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

@Composable
fun StudentTaalJourney(
    taals: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onBackToHome: () -> Unit,
    onPlayTaalGrid: (String, List<TaalMatra>, Int) -> Unit,
    onPlaySingleBol: (TaalAccent, String) -> Unit,
    onToggleTanpura: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTaalId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeTaal = remember(taals, selectedTaalId) {
        selectedTaalId?.let { id -> taals.firstOrNull { it.id == id } }
    }

    AnimatedContent(
        targetState = activeTaal,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "taal_journey_transition",
        modifier = modifier.fillMaxSize()
    ) { taal ->
        if (taal == null) {
            TaalDirectoryScreen(
                taals = taals,
                levels = levels,
                language = language,
                strings = strings,
                onBackToHome = onBackToHome,
                onOpenTaal = { selectedTaalId = it.id }
            )
        } else {
            TaalFocusedDetailScreen(
                taal = taal,
                levels = levels,
                language = language,
                saTonic = saTonic,
                playbackState = playbackState,
                strings = strings,
                onBackToList = {
                    onStopAudio()
                    selectedTaalId = null
                },
                onPlayTaalGrid = onPlayTaalGrid,
                onPlaySingleBol = onPlaySingleBol,
                onToggleTanpura = onToggleTanpura,
                onSelectTonic = onSelectTonic,
                onStopAudio = onStopAudio
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaalDirectoryScreen(
    taals: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    strings: NaadStrings,
    onBackToHome: () -> Unit,
    onOpenTaal: (CurriculumItemEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val orderedLevels = remember(levels, taals) {
        if (levels.isNotEmpty()) levels.sortedBy { it.levelOrder }
        else taals.map { it.levelOrder }.distinct().sorted().map { lvl ->
            AbgmvLevelEntity(lvl, "L$lvl", "Level $lvl", "स्तर $lvl", "स्तर $lvl", "", "", "")
        }
    }
    var selectedLevel by rememberSaveable { mutableStateOf<Int?>(null) }
    var showLevelSheet by remember { mutableStateOf(false) }

    val visibleTaals = remember(taals, selectedLevel, language) {
        val filtered = if (selectedLevel == null) taals else taals.filter { it.levelOrder <= selectedLevel!! }
        filtered.sortedBy { taalCleanName(it, language).lowercase() }
    }
    val pickerLabel = selectedLevel?.let { taalLevelName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    Column(modifier = Modifier.fillMaxSize()) {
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

                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { showLevelSheet = true }
                            .testTag("taal_level_picker_button"),
                        shape = RoundedCornerShape(50),
                        color = if (selectedLevel != null) MaterialTheme.colorScheme.primaryContainer else ext.tint,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selectedLevel != null) MaterialTheme.colorScheme.primary else ext.hairline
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
                                color = if (selectedLevel != null) MaterialTheme.colorScheme.onPrimaryContainer else ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (isMr) "स्तर निवडा" else "Choose level",
                                tint = if (selectedLevel != null) MaterialTheme.colorScheme.onPrimaryContainer else ext.secondaryInk,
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
            if (visibleTaals.isEmpty()) {
                item {
                    ManuscriptCard {
                        Text(
                            text = if (isMr) "या स्तरासाठी ताल उपलब्ध नाहीत." else "No Taals available for this level yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(visibleTaals, key = { it.id }) { taal ->
                    val cleanName = remember(taal, language) { taalCleanName(taal, language) }
                    val matraLabel = if (taal.taalBeatsPerCycle > 0) {
                        if (isMr) "${taal.taalBeatsPerCycle} मात्रा" else "${taal.taalBeatsPerCycle} Matras"
                    } else {
                        taal.thaatOrGroup
                    }
                    val levelLabel = taalLevelName(taal.levelOrder, orderedLevels, language)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenTaal(taal) }
                            .testTag("open_taal_${taal.id}"),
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
                                    Text(
                                        text = if (taal.taalBeatsPerCycle > 0) "${taal.taalBeatsPerCycle}" else "♪",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = cleanName,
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
                                    if (matraLabel.isNotBlank()) {
                                        StatusBadge(
                                            label = matraLabel,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    StatusBadge(
                                        label = levelLabel,
                                        containerColor = ext.tint,
                                        contentColor = ext.secondaryInk
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open $cleanName",
                                tint = ext.secondaryInk.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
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
                TaalLevelRow(
                    label = if (isMr) "सर्व स्तर" else "All Levels",
                    count = taals.size,
                    selected = selectedLevel == null,
                    onClick = {
                        selectedLevel = null
                        showLevelSheet = false
                    }
                )
                orderedLevels.forEach { lvl ->
                    val count = taals.count { it.levelOrder <= lvl.levelOrder }
                    TaalLevelRow(
                        label = taalLevelName(lvl.levelOrder, orderedLevels, language),
                        count = count,
                        selected = selectedLevel == lvl.levelOrder,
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
private fun TaalLevelRow(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = NaadTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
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
                    containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else ext.tint,
                    contentColor = if (count > 0 || selected) MaterialTheme.colorScheme.primary else ext.secondaryInk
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
private fun TaalFocusedDetailScreen(
    taal: CurriculumItemEntity,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onBackToList: () -> Unit,
    onPlayTaalGrid: (String, List<TaalMatra>, Int) -> Unit,
    onPlaySingleBol: (TaalAccent, String) -> Unit,
    onToggleTanpura: () -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    onStopAudio: () -> Unit
) {
    BackHandler(onBack = onBackToList)
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR

    val matras = remember(taal.taalBolGrid) { NotationParser.parseTaalGrid(taal.taalBolGrid) }
    val vibhags = remember(matras) { groupMatrasIntoVibhags(matras) }
    val summary = remember(taal, matras, vibhags, language) {
        buildTaalSummary(taal, matras, vibhags, language)
    }

    var selectedLaya by rememberSaveable(taal.id) { mutableStateOf(BandishLaya.MADHYA) }
    val streamId = "taal_${taal.id}"
    val isPlayingCycle = playbackState.isPlaying && playbackState.activeStreamId == streamId
    val isActiveSingleBol = playbackState.isPlaying && playbackState.activeStreamId?.startsWith("bol_${taal.id}_") == true
    val activeBeatIndex = when {
        isPlayingCycle -> playbackState.activeMatraIndex
        isActiveSingleBol -> playbackState.activeStreamId?.substringAfterLast("_")?.toIntOrNull() ?: -1
        else -> -1
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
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
                            modifier = Modifier.testTag("taal_detail_back_list")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.pillarTaals,
                                tint = ext.ink
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = taalCleanName(taal, language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = taalLevelName(taal.levelOrder, levels, language),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }
                    SaTonicSelectorChip(
                        selectedTonic = saTonic,
                        label = strings.saTonicLabel,
                        language = language,
                        onSelectTonic = onSelectTonic
                    )
                }
                HorizontalDivider(color = ext.hairline)
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Clean Summary Facts (no raw pipes)
            item {
                ManuscriptCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TaalInlineFact(
                                label = if (isMr) "मात्रा" else "Matras",
                                value = summary.matrasLabel,
                                modifier = Modifier.weight(1f)
                            )
                            TaalInlineFact(
                                label = if (isMr) "विभाग" else "Vibhags",
                                value = summary.vibhagsLabel,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = ext.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TaalInlineFact(
                                label = if (isMr) "ताली (सम सह)" else "Taali (incl. Sam)",
                                value = summary.taaliBeats,
                                modifier = Modifier.weight(1f)
                            )
                            TaalInlineFact(
                                label = if (isMr) "खाली" else "Khaali",
                                value = summary.khaaliBeats,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Card 2: Interactive Vibhag Grid with Vilambit/Madhya/Drut + Tanpura + Play
            item {
                ManuscriptCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMr) "बोल आणि विभाग" else "Bol & Vibhags",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onToggleTanpura)
                                        .testTag("taal_tanpura_toggle"),
                                    shape = RoundedCornerShape(50),
                                    color = if (playbackState.isTanpuraPlaying) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        ext.tint
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (playbackState.isTanpuraPlaying) MaterialTheme.colorScheme.secondary else ext.hairline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.GraphicEq,
                                            contentDescription = if (isMr) "तानपुरा" else "Tanpura",
                                            tint = if (playbackState.isTanpuraPlaying) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                ext.secondaryInk
                                            },
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (isMr) "तानपुरा" else "Tanpura",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (playbackState.isTanpuraPlaying) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                ext.ink
                                            }
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (isPlayingCycle) onStopAudio()
                                        else onPlayTaalGrid(streamId, matras, selectedLaya.beatMs)
                                    },
                                    modifier = Modifier.testTag("play_taal_$streamId")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isPlayingCycle) ext.ink else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isPlayingCycle) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                contentDescription = if (isPlayingCycle) strings.stopPreview else strings.playPreview,
                                                tint = if (isPlayingCycle) {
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

                        // Compact Vilambit / Madhya / Drut speed selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BandishLaya.entries.forEach { layaOption ->
                                val selected = selectedLaya == layaOption
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedLaya = layaOption
                                            if (isPlayingCycle) {
                                                onPlayTaalGrid(streamId, matras, layaOption.beatMs)
                                            }
                                        }
                                        .testTag("taal_laya_${layaOption.name.lowercase()}"),
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) MaterialTheme.colorScheme.primary else ext.tint,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                                    )
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = layaOption.localizedLabel(language),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else ext.ink,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = ext.hairline)

                        // Interactive Vibhag-grouped bol grid
                        var flatIdx = 0
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            vibhags.forEach { vibhag ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.tint,
                                    border = BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        vibhag.forEach { matra ->
                                            val thisIdx = flatIdx++
                                            val isActive = activeBeatIndex == thisIdx
                                            val bg = when {
                                                isActive -> ext.activeNoteFill
                                                matra.accentType == TaalAccent.SAM -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                                matra.accentType == TaalAccent.KHAALI -> ext.slateContainer
                                                else -> Color.Transparent
                                            }
                                            val fg = if (isActive) MaterialTheme.colorScheme.onPrimary else ext.ink
                                            val subFg = if (isActive) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else ext.secondaryInk
                                            val bolText = if (isMr) matra.bolDevanagari else matra.bolRoman
                                            val marker = if (isMr) {
                                                matra.vibhagMarker
                                                    .replace("X", "×")
                                                    .replace("0", "०")
                                                    .replace("2", "२")
                                                    .replace("3", "३")
                                                    .replace("4", "४")
                                            } else {
                                                matra.vibhagMarker.replace("X", "×")
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .widthIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(bg)
                                                    .clickable {
                                                        onPlaySingleBol(
                                                            matra.accentType,
                                                            "bol_${taal.id}_$thisIdx"
                                                        )
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "${matra.matraNumber}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = subFg
                                                )
                                                Text(
                                                    text = bolText,
                                                    fontFamily = if (isMr) NotoSansDevanagariFamily else MaterialTheme.typography.titleSmall.fontFamily,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = fg,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = marker.ifBlank { "·" },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = when {
                                                        isActive -> fg
                                                        matra.accentType == TaalAccent.SAM -> MaterialTheme.colorScheme.primary
                                                        matra.accentType == TaalAccent.TAALI || matra.accentType == TaalAccent.KHAALI -> ext.saffronToday
                                                        else -> ext.secondaryInk.copy(alpha = 0.5f)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (isMr) {
                                "× सम · २/३/४ ताली · ० खाली · बोल ऐकण्यासाठी मात्रा टॅप करा"
                            } else {
                                "× Sam · 2/3/4 Taali · 0 Khaali · Tap any matra to hear its bol"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaalInlineFact(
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
