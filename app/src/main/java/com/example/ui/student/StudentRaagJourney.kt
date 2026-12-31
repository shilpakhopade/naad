package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import com.example.model.NotationSystem
import com.example.model.SaTonic
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.NotationViewButton
import com.example.ui.components.SaTonicSelectorChip
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
import com.example.ui.localization.NaadStrings
import com.example.ui.teacher.ContentPhotoPreviewBanner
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
        if (swara.isSustain || swara.octave != 0 || !swara.glyphEn.equals(baseNameEn, ignoreCase = true)) {
            return false
        }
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
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {},
    isGuest: Boolean = false,
    showNotation: Boolean = false,
    onPromptSignIn: (String?) -> Unit = {},
    selectedLevelFilter: Int? = null,
    onSelectLevelFilter: (Int?) -> Unit = {}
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
                selectedLevel = if (isGuest) 1 else selectedLevelFilter,
                onSelectLevel = onSelectLevelFilter,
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
                onSelectTonic = onSelectTonic,
                notationSystem = notationSystem,
                onSelectNotation = onSelectNotation,
                showNotation = showNotation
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
    selectedLevel: Int?,
    onSelectLevel: (Int?) -> Unit,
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
                    val isFiltered = !isGuest && selectedLevel != null
                    Surface(
                        onClick = { showLevelSheet = true },
                        enabled = !isGuest,
                        modifier = Modifier
                            .widthIn(max = 126.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("raag_level_picker_button"),
                        shape = RoundedCornerShape(50),
                        color = if (isFiltered) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            ext.tint
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isFiltered) {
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
                                tint = if (isFiltered) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    ext.secondaryInk
                                },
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

    if (showLevelSheet && !isGuest) {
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
                    text = if (isMr) "स्तर" else "Level",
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
                    isMr = isMr,
                    testTag = "raag_level_option_all",
                    onClick = {
                        onSelectLevel(null)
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
                        isMr = isMr,
                        testTag = "raag_level_option_${lvl.levelOrder}",
                        onClick = {
                            onSelectLevel(lvl.levelOrder)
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
                        contentDescription = if (isMr) "स्तर उघडण्यासाठी साइन अप करा" else "Sign up to unlock level",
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
    onSelectTonic: (SaTonic) -> Unit,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {},
    showNotation: Boolean = false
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
    var selectedDetailTab by rememberSaveable(raag.id) { mutableIntStateOf(0) }
    val expandedCategories = remember(raag.id) {
        mutableStateMapOf<CompositionCategory, Boolean>()
    }
    var showLegendDialog by remember { mutableStateOf(false) }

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
                    IconButton(
                        onClick = { showLegendDialog = true },
                        modifier = Modifier.testTag("notation_legend_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = if (isMr) "स्वरलिपी चिन्हे" else "Notation legend",
                            tint = ext.secondaryInk
                        )
                    }
                    SaTonicSelectorChip(
                        selectedTonic = saTonic,
                        label = strings.saTonicLabel,
                        language = language,
                        onSelectTonic = onSelectTonic
                    )
                }

                PrimaryTabRow(
                    selectedTabIndex = selectedDetailTab,
                    containerColor = ext.card,
                    contentColor = ext.ink,
                    divider = { HorizontalDivider(color = ext.hairline) }
                ) {
                    Tab(
                        selected = selectedDetailTab == 0,
                        onClick = {
                            if (selectedDetailTab != 0) {
                                onStopAudio()
                                selectedDetailTab = 0
                            }
                        },
                        text = {
                            Text(
                                text = if (isMr) "राग माहिती" else "Raag Info",
                                fontWeight = if (selectedDetailTab == 0) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("raag_tab_info")
                    )
                    Tab(
                        selected = selectedDetailTab == 1,
                        onClick = {
                            if (selectedDetailTab != 1) {
                                onStopAudio()
                                selectedDetailTab = 1
                            }
                        },
                        text = {
                            Text(
                                text = if (isMr) "रचना" else "Compositions",
                                fontWeight = if (selectedDetailTab == 1) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("raag_tab_compositions")
                    )
                }
            }
        }

        if (showLegendDialog) {
            BhatkhandeLegendDialog(
                language = language,
                notationSystem = notationSystem,
                onDismiss = { showLegendDialog = false }
            )
        }

        if (selectedDetailTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "raag_facts_open") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            RaagCanvasFact(
                                label = if (isMr) "थाट" else "Thaat",
                                value = facts.thaat,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("raag_fact_thaat")
                            )
                            RaagCanvasFact(
                                label = if (isMr) "जाती" else "Jaati",
                                value = facts.jaati,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("raag_fact_jaati")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            RaagCanvasFact(
                                label = if (isMr) "वादी" else "Vaadi",
                                value = facts.vadi,
                                accentDotColor = ext.saffronToday,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("raag_fact_vaadi")
                            )
                            RaagCanvasFact(
                                label = if (isMr) "संवादी" else "Samvadi",
                                value = facts.samvadi,
                                accentDotColor = ext.slateInfo,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("raag_fact_samvadi")
                            )
                        }
                        RaagCanvasFact(
                            label = if (isMr) "गायन समय" else "Singing time",
                            value = facts.singingTime,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("raag_fact_singing_time")
                        )
                        if (facts.extraNote.isNotBlank()) {
                            Text(
                                text = facts.extraNote,
                                style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodySmall,
                                color = ext.onCanvasMuted
                            )
                        }
                        HorizontalDivider(color = ext.onCanvas.copy(alpha = 0.14f))
                    }
                }
                item(key = "aaroh") {
                    RaagPhraseCard(
                        streamId = "aroh_${raag.id}",
                        title = strings.arohTitle,
                        tokens = aroh,
                        language = language,
                        notationSystem = notationSystem,
                        playbackState = playbackState,
                        strings = strings,
                        vadiMatcher = vadiMatcher,
                        samvadiMatcher = samvadiMatcher,
                        onPlaySequence = { onPlaySwaraTokens("aroh_${raag.id}", aroh, true) },
                        onStop = onStopAudio,
                        onPlaySingleToken = { onPlaySingleSwara(it, "aroh_${raag.id}") }
                    )
                }
                item(key = "avroh") {
                    RaagPhraseCard(
                        streamId = "avroh_${raag.id}",
                        title = strings.avrohTitle,
                        tokens = avroh,
                        language = language,
                        notationSystem = notationSystem,
                        playbackState = playbackState,
                        strings = strings,
                        vadiMatcher = vadiMatcher,
                        samvadiMatcher = samvadiMatcher,
                        onPlaySequence = { onPlaySwaraTokens("avroh_${raag.id}", avroh, true) },
                        onStop = onStopAudio,
                        onPlaySingleToken = { onPlaySingleSwara(it, "avroh_${raag.id}") }
                    )
                }
                item(key = "pakad") {
                    RaagPhraseCard(
                        streamId = "pakad_${raag.id}",
                        title = strings.pakadTitle,
                        tokens = pakad,
                        language = language,
                        notationSystem = notationSystem,
                        playbackState = playbackState,
                        strings = strings,
                        vadiMatcher = vadiMatcher,
                        samvadiMatcher = samvadiMatcher,
                        onPlaySequence = { onPlaySwaraTokens("pakad_${raag.id}", pakad, true) },
                        onStop = onStopAudio,
                        onPlaySingleToken = { onPlaySingleSwara(it, "pakad_${raag.id}") }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = CompositionCategory.entries,
                    key = { it.name }
                ) { category ->
                    val itemsForCategory = bandishesByCategory[category].orEmpty()
                    val isExpanded = expandedCategories[category] == true
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (isExpanded) 180f else 0f,
                        label = "comp_cat_chevron"
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val nextExpanded = !isExpanded
                                    if (!nextExpanded) {
                                        val activeId = playbackState.activeStreamId
                                        if (activeId != null && itemsForCategory.any { b ->
                                                activeId == "bandish_${b.id}" ||
                                                    activeId.startsWith("bandish_sec_${b.id}_") ||
                                                    activeId.startsWith("bandish_cell_${b.id}_")
                                            }
                                        ) {
                                            onStopAudio()
                                        }
                                    }
                                    expandedCategories[category] = nextExpanded
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("raag_comp_cat_${category.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = category.localizedLabel(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.onCanvas,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusBadge(
                                    label = "${itemsForCategory.size}",
                                    containerColor = if (itemsForCategory.isNotEmpty()) {
                                        ext.canvasChipSelectedContainer
                                    } else {
                                        ext.canvasChipContainer
                                    },
                                    contentColor = if (itemsForCategory.isNotEmpty()) {
                                        ext.canvasChipSelectedLabel
                                    } else {
                                        ext.onCanvasMuted
                                    }
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (isExpanded) {
                                    if (isMr) "बंद करा" else "Collapse"
                                } else {
                                    if (isMr) "उघडा" else "Expand"
                                },
                                tint = if (itemsForCategory.isNotEmpty() || isExpanded) {
                                    ext.onCanvas
                                } else {
                                    ext.onCanvasMuted
                                },
                                modifier = Modifier
                                    .size(22.dp)
                                    .rotate(chevronRotation)
                            )
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (itemsForCategory.isEmpty()) {
                                    ManuscriptCard {
                                        Text(
                                            text = if (isMr) {
                                                "${raagCleanName(raag, language)} साठी ${category.labelMr} अद्याप जोडलेले नाही."
                                            } else {
                                                "No ${category.labelEn} added for ${raagCleanName(raag, language)} yet."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ext.secondaryInk,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                                        )
                                    }
                                } else {
                                    itemsForCategory.forEach { bandish ->
                                        ManuscriptCard {
                                            RaagCompositionItemContent(
                                                bandish = bandish,
                                                language = language,
                                                notationSystem = notationSystem,
                                                playbackState = playbackState,
                                                strings = strings,
                                                showNotation = showNotation,
                                                onPlaySwaraTokens = onPlaySwaraTokens,
                                                onStopAudio = onStopAudio
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = ext.onCanvas.copy(alpha = 0.14f))
                    }
                }
            }
        }
    }
}

@Composable
private fun RaagCanvasFact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentDotColor: Color? = null
) {
    val ext = NaadTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ext.onCanvasMuted
            )
            if (accentDotColor != null) {
                Surface(
                    shape = CircleShape,
                    color = accentDotColor,
                    modifier = Modifier.size(7.dp)
                ) {}
            }
        }
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = ext.onCanvas
        )
    }
}

@Composable
private fun RaagPhraseCard(
    streamId: String,
    title: String,
    tokens: List<SwaraToken>,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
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
    var previewNotation by remember(streamId, notationSystem) { mutableStateOf(notationSystem) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = ext.onCanvas,
                modifier = Modifier.weight(1f)
            )
            if (tokens.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { if (isThisPlaying) onStop() else onPlaySequence() }
                        .testTag("play_notation_$streamId"),
                    shape = RoundedCornerShape(50),
                    color = if (isThisPlaying) ext.ink else ext.canvasChipContainer,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isThisPlaying) ext.ink else ext.canvasChipBorder
                    )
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
                                ext.canvasChipLabel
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
                                ext.canvasChipLabel
                            }
                        )
                    }
                }
            }
        }

        ManuscriptCard {
            if (tokens.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    RaagPhraseRow(
                        streamId = streamId,
                        tokens = tokens,
                        language = language,
                        notationSystem = previewNotation,
                        playbackState = playbackState,
                        vadiMatcher = vadiMatcher,
                        samvadiMatcher = samvadiMatcher,
                        onPlaySingleToken = onPlaySingleToken
                    )
                    HorizontalDivider(
                        color = ext.hairline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                }
            }
        }
    }
}

@Composable
private fun RaagCompositionItemContent(
    bandish: BandishComposition,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    playbackState: PlaybackState,
    strings: NaadStrings,
    showNotation: Boolean = false,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onStopAudio: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val compStreamId = "bandish_${bandish.id}"
    val category = remember(bandish) { bandish.compositionCategory() }
    var selectedBpm by remember(bandish.id) { mutableIntStateOf(category.defaultBpm) }
    var speedMenuExpanded by remember { mutableStateOf(false) }
    var previewNotation by remember(bandish.id, notationSystem) { mutableStateOf(notationSystem) }
    var isExpanded by remember(bandish.id) { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "bandish_item_chevron_${bandish.id}"
    )

    val isAnyBandishStreamActive = playbackState.isPlaying &&
        (playbackState.activeStreamId == compStreamId ||
            playbackState.activeStreamId?.startsWith("bandish_sec_${bandish.id}_") == true ||
            playbackState.activeStreamId?.startsWith("bandish_cell_${bandish.id}_") == true)
    val isFullPlaying = playbackState.isPlaying && playbackState.activeStreamId == compStreamId
    val activeCellIdx = if (isAnyBandishStreamActive) playbackState.activeMatraIndex else -1
    val hasNotation = bandish.sections.isNotEmpty() &&
        (showNotation ||
            category == CompositionCategory.SARGAMGEET ||
            category == CompositionCategory.ALAAP ||
            category == CompositionCategory.TAAN)
    val fullTokens = remember(bandish, selectedBpm) {
        buildPlaybackTokensForBandish(bandish, bpm = selectedBpm, includeTablaCue = true)
    }
    val metaLine = remember(bandish, selectedBpm, language) {
        val bpmText = if (isMr) "${toDevanagariDigits(selectedBpm.toString())} BPM" else "$selectedBpm BPM"
        listOfNotNull(
            bandish.localizedTaal(language).takeIf { it.isNotBlank() },
            bpmText
        ).joinToString(" · ")
    }

    val applySpeed: (Int) -> Unit = { newBpm ->
        val clamped = newBpm.coerceIn(15, 240)
        selectedBpm = clamped
        val activeId = playbackState.activeStreamId
        if (playbackState.isPlaying && activeId == compStreamId) {
            val updatedTokens = buildPlaybackTokensForBandish(
                bandish = bandish,
                bpm = clamped,
                includeTablaCue = true
            )
            onPlaySwaraTokens(compStreamId, updatedTokens, true)
        } else if (playbackState.isPlaying && activeId?.startsWith("bandish_sec_${bandish.id}_") == true) {
            val secIdx = activeId.substringAfterLast("_").toIntOrNull()
            if (secIdx != null && secIdx in bandish.sections.indices) {
                val secStart = bandish.sections.take(secIdx).sumOf(::countSectionCells)
                val secTokens = buildPlaybackTokensForSection(
                    section = bandish.sections[secIdx],
                    bpm = clamped,
                    startCellIndex = secStart,
                    includeTablaCue = true
                )
                onPlaySwaraTokens(activeId, secTokens, true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Collapsible composition header band spanning the top of the card
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { isExpanded = !isExpanded }
                .testTag("toggle_bandish_${bandish.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = bandish.localizedTitle(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (metaLine.isNotBlank()) {
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (fullTokens.isNotEmpty()) {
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
                                modifier = Modifier.size(38.dp)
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
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (isExpanded) {
                            if (isMr) "बंद करा" else "Collapse"
                        } else {
                            if (isMr) "उघडा" else "Expand"
                        },
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronRotation)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ext.hairline)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
            if (bandish.photoUri.isNotBlank()) {
                ContentPhotoPreviewBanner(
                    photoUri = bandish.photoUri,
                    isMr = isMr
                )
            }
            if (hasNotation) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = null,
                            tint = ext.secondaryInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isMr) "गती" else "Speed",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = ext.secondaryInk
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val step = if (selectedBpm <= 40) 5 else 10
                                applySpeed(selectedBpm - step)
                            },
                            enabled = selectedBpm > 15,
                            modifier = Modifier.testTag("bandish_speed_down_${bandish.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = if (isMr) "गती कमी करा" else "Decrease speed",
                                tint = if (selectedBpm > 15) ext.ink else ext.secondaryInk.copy(alpha = 0.4f)
                            )
                        }

                        Box {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { speedMenuExpanded = true }
                                    .testTag("bandish_speed_pill_${bandish.id}"),
                                shape = RoundedCornerShape(50),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isMr) "${toDevanagariDigits(selectedBpm.toString())} BPM" else "$selectedBpm BPM",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.ink,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = if (isMr) "गती निवडा" else "Select speed preset",
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = speedMenuExpanded,
                                onDismissRequest = { speedMenuExpanded = false }
                            ) {
                                val presets = listOf(
                                    20 to if (isMr) "२० BPM · विलंबित" else "20 BPM · Vilambit",
                                    60 to if (isMr) "६० BPM · ध्रुपद / धमार" else "60 BPM · Dhrupad / Dhamar",
                                    120 to if (isMr) "१२० BPM · द्रुत / सरगम / लक्षण" else "120 BPM · Dhrut / Sargam / Lakshan",
                                    175 to if (isMr) "१७५ BPM · तराणा" else "175 BPM · Tarana"
                                )
                                presets.forEach { (presetBpm, label) ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = label,
                                                fontWeight = if (selectedBpm == presetBpm) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            speedMenuExpanded = false
                                            applySpeed(presetBpm)
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                val step = if (selectedBpm < 40) 5 else 10
                                applySpeed(selectedBpm + step)
                            },
                            enabled = selectedBpm < 240,
                            modifier = Modifier.testTag("bandish_speed_up_${bandish.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = if (isMr) "गती वाढवा" else "Increase speed",
                                tint = if (selectedBpm < 240) ext.ink else ext.secondaryInk.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }

            val rawStartCue = if (isMr) bandish.startNoteMr else bandish.startNoteEn
            val startCue = remember(rawStartCue, previewNotation) {
                formatNotationStartCue(rawStartCue, previewNotation)
            }
            if (hasNotation || startCue.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (startCue.isNotBlank()) {
                        Text(
                            text = startCue,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (hasNotation) {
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
                }
                HorizontalDivider(color = ext.hairline)
            }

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
                        notationSystem = previewNotation,
                        startCellIndex = currentStart,
                        activeCellIndex = activeCellIdx,
                        isSectionPlaying = isSecPlaying,
                        onPlaySection = {
                            if (isSecPlaying) {
                                onStopAudio()
                            } else {
                                val secTokens = buildPlaybackTokensForSection(
                                    section = section,
                                    bpm = selectedBpm,
                                    startCellIndex = currentStart,
                                    includeTablaCue = true
                                )
                                onPlaySwaraTokens(secStreamId, secTokens, true)
                            }
                        },
                        onCellTap = { cell, cellIdx ->
                            val prevSemi = previousSemitoneBeforeCell(bandish, cellIdx)
                            val (cellTokens, _) = buildTokensForCell(
                                cell = cell,
                                previousSemitone = prevSemi,
                                beatMs = beatMsForBpm(selectedBpm),
                                beatIndex = cellIdx,
                                includeTablaCue = true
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
                    bandish.lyricsDevanagari.ifBlank { bandish.lyricsRoman }
                } else {
                    bandish.lyricsRoman.ifBlank { bandish.lyricsDevanagari }
                }
                FormattedLyricsSections(
                    lyricsText = lyricsText,
                    isMr = isMr
                )
                }
            }
            }
        }
    }
}

private data class ParsedLyricSection(
    val title: String?,
    val body: String
)

private val lyricSectionHeaderRegex = Regex(
    """^(Sthayi|Sthai|Antara|Sanchari|Abhog|स्थायी|स्थाई|अंतरा|अन्तरा|संचारी|आभोग)\s*[:\-–—]\s*(.*)$""",
    setOf(RegexOption.IGNORE_CASE)
)

private fun localizeLyricSectionTitle(raw: String, isMr: Boolean): String = when (raw.lowercase()) {
    "sthayi", "sthai", "स्थायी", "स्थाई" -> if (isMr) "स्थायी" else "Sthayi"
    "antara", "अंतरा", "अन्तरा" -> if (isMr) "अंतरा" else "Antara"
    "sanchari", "संचारी" -> if (isMr) "संचारी" else "Sanchari"
    "abhog", "आभोग" -> if (isMr) "आभोग" else "Abhog"
    else -> raw
}

private fun parseLyricSections(rawLyrics: String): List<ParsedLyricSection> {
    val lines = rawLyrics.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) return emptyList()

    val sections = mutableListOf<ParsedLyricSection>()
    var currentTitle: String? = null
    val currentLines = mutableListOf<String>()

    fun flush() {
        if (currentTitle != null || currentLines.isNotEmpty()) {
            sections.add(
                ParsedLyricSection(
                    title = currentTitle,
                    body = currentLines.joinToString("\n")
                )
            )
            currentTitle = null
            currentLines.clear()
        }
    }

    lines.forEach { line ->
        val match = lyricSectionHeaderRegex.matchEntire(line)
        if (match != null) {
            flush()
            currentTitle = match.groupValues[1].trim()
            val remainder = match.groupValues[2].trim()
            if (remainder.isNotEmpty()) currentLines.add(remainder)
        } else {
            currentLines.add(line)
        }
    }
    flush()
    return sections
}

@Composable
private fun FormattedLyricsSections(
    lyricsText: String,
    isMr: Boolean
) {
    val ext = NaadTheme.colors
    val sections = remember(lyricsText) { parseLyricSections(lyricsText) }

    if (sections.isEmpty()) {
        Text(
            text = if (isMr) "या रचनेचे बोल अद्याप उपलब्ध नाहीत." else "Lyrics are not available for this composition yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = ext.secondaryInk
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        sections.forEachIndexed { idx, section ->
            if (idx > 0) {
                HorizontalDivider(color = ext.hairline)
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!section.title.isNullOrBlank()) {
                    Text(
                        text = localizeLyricSectionTitle(section.title, isMr),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (section.body.isNotBlank()) {
                    Text(
                        text = section.body,
                        style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                        color = ext.ink
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RaagPhraseRow(
    streamId: String,
    tokens: List<SwaraToken>,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    playbackState: PlaybackState,
    vadiMatcher: SwaraMatcher? = null,
    samvadiMatcher: SwaraMatcher? = null,
    onPlaySingleToken: (SwaraToken) -> Unit
) {
    val ext = NaadTheme.colors
    val isThisPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tokens.forEachIndexed { index, token ->
                if (token.isRest) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ",",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ext.secondaryInk
                        )
                    }
                    return@forEachIndexed
                }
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
                            fontSize = if (language == NaadLanguage.MR) 16.sp else 15.sp,
                            notationSystem = notationSystem
                        )
                    }
                }
            }
        }
    }
}
