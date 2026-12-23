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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.SaTonicSelectorChip
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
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

private data class ParsedRaagFacts(
    val thaat: String,
    val jaati: String,
    val vadi: String,
    val samvadi: String,
    val singingTime: String,
    val extraNote: String
)

private fun parseRaagFacts(raag: CurriculumItemEntity, language: NaadLanguage): ParsedRaagFacts {
    val raw = raag.localizedBody(language)
    val parts = raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    var thaat = ""
    var jaati = ""
    var vadi = ""
    var samvadi = ""
    var time = ""
    val noteParts = mutableListOf<String>()

    parts.forEach { part ->
        val colonIdx = part.indexOf(':')
        if (colonIdx > 0) {
            val key = part.substring(0, colonIdx).trim().lowercase()
            val value = part.substring(colonIdx + 1).trim()
            val afterSentence = value.indexOf(". ")
            val cleanVal = if (afterSentence > 0 && key in listOf("time", "समय")) {
                val remainder = value.substring(afterSentence + 2).trim().removeSuffix(".")
                if (remainder.isNotBlank()) noteParts.add(remainder)
                value.substring(0, afterSentence).trim()
            } else {
                value.removeSuffix(".")
            }

            when {
                key == "thaat" || key == "थाट" -> thaat = cleanVal
                key == "jaati" || key == "जाति" || key == "जाती" ->
                    jaati = cleanVal.substringBefore("(").trim().removeSuffix(".")
                key == "vadi" || key == "वादी" -> vadi = cleanVal
                key == "samvadi" || key == "संवादी" -> samvadi = cleanVal
                key == "time" || key == "समय" -> time = cleanVal
                else -> noteParts.add(part.removeSuffix("."))
            }
        } else {
            noteParts.add(part.removeSuffix("."))
        }
    }

    val resolvedThaat = thaat.ifBlank { raag.thaatOrGroup.trim() }
        .removeSuffix(" Thaat")
        .removeSuffix(" थाट")
        .trim()
        .ifBlank { "—" }

    return ParsedRaagFacts(
        thaat = resolvedThaat,
        jaati = jaati.ifBlank { "—" },
        vadi = vadi.ifBlank { "—" },
        samvadi = samvadi.ifBlank { "—" },
        singingTime = time.ifBlank { "—" },
        extraNote = noteParts.joinToString(" · ")
    )
}

private enum class SwaraRole {
    NONE,
    VADI,
    SAMVADI
}

private data class SwaraMatcher(
    val baseNameEn: String,
    val isKomal: Boolean? = null,
    val isTeevra: Boolean? = null
) {
    fun matches(swara: BhatkhandeSwara): Boolean {
        if (swara.isSustain || !swara.glyphEn.equals(baseNameEn, ignoreCase = true)) return false
        if (isKomal != null && swara.isKomal != isKomal) return false
        if (isTeevra != null && swara.isTeevra != isTeevra) return false
        return true
    }
}

private val swaraEnWordRegex = Regex("\\b(sa|re|ga|ma|pa|dha|ni)\\b", RegexOption.IGNORE_CASE)

private fun parseSwaraMatcher(rawText: String): SwaraMatcher? {
    val normalized = rawText.trim()
    if (normalized.isBlank() || normalized == "—") return null
    val lower = normalized.lowercase()
    val stripped = lower
        .replace("shuddha", " ")
        .replace("komal", " ")
        .replace("teevra", " ")
        .replace("शुद्ध", " ")
        .replace("कोमल", " ")
        .replace("तीव्र", " ")
    val enMatch = swaraEnWordRegex.find(stripped)?.groupValues?.getOrNull(1)?.lowercase()
    val baseName = when {
        enMatch != null -> when (enMatch) {
            "sa" -> "Sa"
            "re" -> "Re"
            "ga" -> "Ga"
            "ma" -> "Ma"
            "pa" -> "Pa"
            "dha" -> "Dha"
            "ni" -> "Ni"
            else -> return null
        }
        stripped.contains("सा") -> "Sa"
        stripped.contains("रे") -> "Re"
        stripped.contains("ग") -> "Ga"
        stripped.contains("म") -> "Ma"
        stripped.contains("प") -> "Pa"
        stripped.contains("ध") -> "Dha"
        stripped.contains("नि") -> "Ni"
        else -> return null
    }
    val hasKomal = lower.contains("komal") || normalized.contains("कोमल") || normalized.contains('\u0952')
    val hasTeevra = lower.contains("teevra") || normalized.contains("तीव्र") || normalized.contains('\'') || normalized.contains('\u0951')
    val hasShuddha = lower.contains("shuddha") || normalized.contains("शुद्ध")
    val isKomal = when {
        hasKomal -> true
        hasShuddha || hasTeevra -> false
        else -> null
    }
    val isTeevra = when {
        hasTeevra -> true
        hasShuddha || hasKomal -> false
        baseName == "Ma" -> false
        else -> null
    }
    return SwaraMatcher(baseNameEn = baseName, isKomal = isKomal, isTeevra = isTeevra)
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
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {}
) {
    val directoryRaags = remember(raags) {
        raags.filter { it.subType != "BANDISH" }
    }
    val activeRaag = remember(directoryRaags, selectedRaagId, isGuest) {
        selectedRaagId?.let { id ->
            directoryRaags.firstOrNull { it.id == id }?.takeIf { !isGuest || it.levelOrder <= 1 }
        }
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
                isGuest = isGuest,
                onPromptSignIn = onPromptSignIn,
                onBackToHome = onBackToHome,
                onOpenRaag = { item ->
                    if (isGuest && item.levelOrder > 1) {
                        onPromptSignIn(raagCleanName(item, language))
                    } else {
                        onSelectRaag(item.id)
                    }
                }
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
                onSelectTonic = onSelectTonic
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
    isGuest: Boolean,
    onPromptSignIn: (String?) -> Unit,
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
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showLevelSheet by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val searchInteractionSource = remember { MutableInteractionSource() }

    val visibleRaags = remember(raags, selectedLevel, searchQuery, language, isGuest) {
        val levelFiltered = if (selectedLevel == null) raags else raags.filter { it.levelOrder <= selectedLevel!! }
        val query = searchQuery.trim().lowercase()
        val searchFiltered = if (query.isEmpty()) {
            levelFiltered
        } else {
            levelFiltered.filter { raag ->
                raagCleanName(raag, NaadLanguage.EN).lowercase().contains(query) ||
                    raagCleanName(raag, NaadLanguage.MR).lowercase().contains(query) ||
                    raag.thaatOrGroup.lowercase().contains(query)
            }
        }
        if (isGuest) {
            searchFiltered.sortedWith(
                compareBy<CurriculumItemEntity> { if (it.levelOrder <= 1) 0 else 1 }
                    .thenBy { it.levelOrder }
                    .thenBy { raagCleanName(it, language).lowercase() }
            )
        } else {
            searchFiltered.sortedBy { raagCleanName(it, language).lowercase() }
        }
    }

    val pickerLabel = selectedLevel?.let { levelDisplayName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    Column(modifier = Modifier.fillMaxSize()) {
        // Clean Directory Header with inline Search next to Raag and compact Level Picker pill
        Surface(color = ext.card, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                        color = ext.ink,
                        maxLines = 1
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable(
                                interactionSource = searchInteractionSource,
                                indication = null
                            ) { searchFocusRequester.requestFocus() },
                        shape = RoundedCornerShape(50),
                        color = ext.tint,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (searchQuery.isNotBlank()) MaterialTheme.colorScheme.primary else ext.hairline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 12.dp,
                                    end = if (searchQuery.isNotEmpty()) 2.dp else 12.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = if (isMr) "राग शोधा" else "Search Raag",
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = if (isMr) "शोधा" else "Search Raag",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.secondaryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ext.ink),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(searchFocusRequester)
                                        .testTag("raag_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("raag_search_clear")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = if (isMr) "शोध पुसा" else "Clear search",
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 114.dp)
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
            if (isGuest) {
                item(key = "raag_guest_banner") {
                    GuestDisclaimerBanner(
                        language = language,
                        compact = true,
                        onSignUpClick = { onPromptSignIn(null) }
                    )
                }
            }
            if (visibleRaags.isEmpty()) {
                item {
                    ManuscriptCard {
                        Text(
                            text = when {
                                searchQuery.isNotBlank() && isMr -> "\"$searchQuery\" शी जुळणारा राग सापडला नाही."
                                searchQuery.isNotBlank() -> "No Raags match \"$searchQuery\"."
                                isMr -> "या स्तरासाठी कोणतेही राग उपलब्ध नाहीत."
                                else -> "No Raags available for this level yet."
                            },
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
                        isLocked = isGuest && raag.levelOrder > 1,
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
                    isLocked = false,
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
                        isLocked = isGuest && lvl.levelOrder > 1,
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
    isLocked: Boolean = false,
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
                color = if (isLocked) ext.secondaryInk else if (count > 0 || selected) ext.ink else ext.secondaryInk,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Sign up to unlock level",
                        tint = ext.secondaryInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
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
    isLocked: Boolean = false,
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
        color = if (isLocked) ext.tint else ext.card,
        shadowElevation = when {
            isLocked -> 0.dp
            ext.isDarkCanvas -> 3.dp
            else -> 1.dp
        },
        border = BorderStroke(1.dp, if (ext.isDarkCanvas && !isLocked) ext.cardBorder else ext.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isLocked) 0.6f else 1f)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    StatusBadge(
                        label = levelLabel,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (isFeatured && !isLocked) {
                        StatusBadge(
                            label = if (isMr) "विशेष" else "Featured",
                            containerColor = ext.saffronContainer,
                            contentColor = ext.saffronToday
                        )
                    }
                    if (isLocked) {
                        StatusBadge(
                            label = if (isMr) "साइन अप करा" else "Sign up to unlock",
                            containerColor = ext.card,
                            contentColor = ext.secondaryInk
                        )
                    }
                }
            }

            Icon(
                imageVector = if (isLocked) Icons.Filled.Lock else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = if (isLocked) "$cleanTitle locked. Sign up to unlock" else "Open $cleanTitle",
                tint = ext.secondaryInk.copy(alpha = if (isLocked) 0.85f else 0.7f),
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
    onSelectTonic: (SaTonic) -> Unit
) {
    BackHandler(onBack = onBackToList)

    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR

    val aroh = remember(raag.arohTokens) { NotationParser.parseSwaraTokens(raag.arohTokens) }
    val avroh = remember(raag.avrohTokens) { NotationParser.parseSwaraTokens(raag.avrohTokens) }
    val pakad = remember(raag.pakadTokens) { NotationParser.parseSwaraTokens(raag.pakadTokens) }
    val fallbackBandishPlay = remember(pakad, aroh) { (pakad + aroh.take(4)).ifEmpty { aroh } }

    val facts = remember(raag, language) { parseRaagFacts(raag, language) }
    val vadiMatcher = remember(facts.vadi) { parseSwaraMatcher(facts.vadi) }
    val samvadiMatcher = remember(facts.samvadi) { parseSwaraMatcher(facts.samvadi) }
    val bandishes = remember(raag, extraBandishItems, fallbackBandishPlay) {
        buildBandishesForRaag(raag, extraBandishItems, fallbackBandishPlay)
    }
    val bandishesByCategory = remember(bandishes) {
        bandishes.groupBy { it.compositionCategory() }
    }
    val defaultCategory = remember(bandishesByCategory) {
        CompositionCategory.entries.firstOrNull { !bandishesByCategory[it].isNullOrEmpty() }
            ?: CompositionCategory.SARGAMGEET
    }
    var selectedCategory by rememberSaveable(raag.id) { mutableStateOf(defaultCategory) }
    var selectedBandishIndex by rememberSaveable(raag.id, selectedCategory) { mutableStateOf(0) }

    val categoryBandishes = bandishesByCategory[selectedCategory].orEmpty()
    val safeBandishIndex = selectedBandishIndex.coerceIn(0, (categoryBandishes.size - 1).coerceAtLeast(0))

    Column(modifier = Modifier.fillMaxSize()) {
        // Clean Raag Header: Back arrow, Raag Name + Level, and Sa tonic chip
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Raag Info
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RaagSectionHeader(
                        title = if (isMr) "राग माहिती" else "Raag Info"
                    )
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
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                RaagInlineFact(
                                    label = if (isMr) "वादी" else "Vadi",
                                    value = facts.vadi,
                                    modifier = Modifier.weight(1f)
                                )
                                RaagInlineFact(
                                    label = if (isMr) "संवादी" else "Samvadi",
                                    value = facts.samvadi,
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
            }

            // Section 2: Aaroh, Avroh & Pakad
            val phraseSections = listOf(
                Triple("aroh_${raag.id}", strings.arohTitle, aroh),
                Triple("avroh_${raag.id}", strings.avrohTitle, avroh),
                Triple("pakad_${raag.id}", strings.pakadTitle, pakad)
            ).filter { it.third.isNotEmpty() }

            if (phraseSections.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RaagSectionHeader(
                            title = if (isMr) "आरोह, अवरोह आणि पकड" else "Aaroh, Avroh & Pakad"
                        )
                        ManuscriptCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (vadiMatcher != null || samvadiMatcher != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (vadiMatcher != null) {
                                            SwaraRoleLegendPill(
                                                label = if (isMr) "वादी" else "Vadi",
                                                containerColor = ext.saffronContainer,
                                                borderColor = ext.saffronToday
                                            )
                                        }
                                        if (samvadiMatcher != null) {
                                            SwaraRoleLegendPill(
                                                label = if (isMr) "संवादी" else "Samvadi",
                                                containerColor = ext.slateContainer,
                                                borderColor = ext.slateInfo
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = ext.hairline)
                                }
                                phraseSections.forEachIndexed { idx, (streamId, title, tokens) ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = ext.hairline)
                                    }
                                    val highlightRoles = streamId.startsWith("aroh_") || streamId.startsWith("avroh_")
                                    RaagPhraseRow(
                                        streamId = streamId,
                                        title = title,
                                        tokens = tokens,
                                        language = language,
                                        playbackState = playbackState,
                                        strings = strings,
                                        vadiMatcher = if (highlightRoles) vadiMatcher else null,
                                        samvadiMatcher = if (highlightRoles) samvadiMatcher else null,
                                        onPlaySequence = { onPlaySwaraTokens(streamId, tokens, true) },
                                        onStop = onStopAudio,
                                        onPlaySingleToken = { onPlaySingleSwara(it, streamId) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Compositions across the 7 Hindustani forms
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RaagSectionHeader(
                        title = if (isMr) "रचना" else "Compositions",
                        countBadge = if (bandishes.isNotEmpty()) "${bandishes.size}" else null
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompositionCategory.entries.forEach { category ->
                            val selected = category == selectedCategory
                            val hasItems = !bandishesByCategory[category].isNullOrEmpty()
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onStopAudio()
                                        selectedCategory = category
                                        selectedBandishIndex = 0
                                    }
                                    .testTag("raag_comp_cat_${category.name.lowercase()}"),
                                shape = RoundedCornerShape(50),
                                color = when {
                                    selected -> ext.canvasChipSelectedContainer
                                    hasItems -> ext.canvasChipContainer
                                    else -> ext.canvasChipContainer.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = when {
                                        selected -> ext.canvasChipSelectedBorder
                                        hasItems -> ext.canvasChipBorder
                                        else -> ext.canvasChipBorder.copy(alpha = 0.45f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (hasItems && !selected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = ext.accent,
                                            modifier = Modifier.size(6.dp)
                                        ) {}
                                    }
                                    Text(
                                        text = category.localizedLabel(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected || hasItems) FontWeight.SemiBold else FontWeight.Normal,
                                        color = when {
                                            selected -> ext.canvasChipSelectedLabel
                                            hasItems -> ext.canvasChipLabel
                                            else -> ext.canvasChipLabel.copy(alpha = 0.62f)
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (categoryBandishes.isEmpty()) {
                        ManuscriptCard {
                            Text(
                                text = if (isMr) {
                                    "${raagCleanName(raag, language)} साठी ${selectedCategory.labelMr} अद्याप जोडलेले नाही."
                                } else {
                                    "No ${selectedCategory.labelEn} added for ${raagCleanName(raag, language)} yet."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                            )
                        }
                    } else {
                        if (categoryBandishes.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categoryBandishes.forEachIndexed { idx, item ->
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

                        val bandish = categoryBandishes[safeBandishIndex]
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
                        val metaLine = remember(bandish, language) {
                            listOfNotNull(
                                bandish.taal.takeIf { it.isNotBlank() },
                                bandish.layaTag.localizedLabel(language)
                            ).joinToString(" · ")
                        }

                        ManuscriptCard {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Clean composition header: Title + Taal/Laya line + Play button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = bandish.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.ink
                                        )
                                        if (metaLine.isNotBlank()) {
                                            Text(
                                                text = metaLine,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.secondaryInk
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
        }
    }
}

@Composable
private fun RaagSectionHeader(
    title: String,
    countBadge: String? = null
) {
    val ext = NaadTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = ext.onCanvas
        )
        if (!countBadge.isNullOrBlank()) {
            StatusBadge(
                label = countBadge,
                containerColor = ext.onCanvas.copy(alpha = 0.14f),
                contentColor = ext.onCanvas
            )
        }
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

@Composable
private fun SwaraRoleLegendPill(
    label: String,
    containerColor: Color,
    borderColor: Color
) {
    val ext = NaadTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = borderColor,
                modifier = Modifier.size(6.dp)
            ) {}
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = ext.ink
            )
        }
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
    vadiMatcher: SwaraMatcher? = null,
    samvadiMatcher: SwaraMatcher? = null,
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
                val bhatkhandeSwara = remember(token) { swaraFromToken(token) }
                val swaraRole = remember(bhatkhandeSwara, vadiMatcher, samvadiMatcher) {
                    when {
                        vadiMatcher?.matches(bhatkhandeSwara) == true -> SwaraRole.VADI
                        samvadiMatcher?.matches(bhatkhandeSwara) == true -> SwaraRole.SAMVADI
                        else -> SwaraRole.NONE
                    }
                }
                val bgColor by animateColorAsState(
                    targetValue = when {
                        isHighlighted -> ext.activeNoteFill
                        swaraRole == SwaraRole.VADI -> ext.saffronContainer
                        swaraRole == SwaraRole.SAMVADI -> ext.slateContainer
                        else -> ext.tint
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "raag_swara_bg"
                )
                val borderColor = when {
                    isHighlighted -> ext.activeNoteBorder
                    swaraRole == SwaraRole.VADI -> ext.saffronToday
                    swaraRole == SwaraRole.SAMVADI -> ext.slateInfo
                    else -> ext.hairline
                }
                val borderWidth by animateDpAsState(
                    targetValue = if (isHighlighted || swaraRole != SwaraRole.NONE) 1.5.dp else 1.dp,
                    label = "raag_swara_border"
                )
                val textColor = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else ext.ink

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPlaySingleToken(token) },
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(borderWidth, borderColor)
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
