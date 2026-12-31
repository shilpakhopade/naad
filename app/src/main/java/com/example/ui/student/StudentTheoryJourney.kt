package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.NotationViewButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadScriptStyles
import com.example.ui.theme.NaadTheme

internal enum class TheoryCategory(
    val subType: String,
    val labelEn: String,
    val labelMr: String,
    val subtitleEn: String,
    val subtitleMr: String,
    val icon: ImageVector,
    val order: Int
) {
    THAAT(
        subType = "THAAT",
        labelEn = "Thaats",
        labelMr = "थाट",
        subtitleEn = "10 parent scales",
        subtitleMr = "१० मूळ थाट",
        icon = Icons.Filled.Piano,
        order = 1
    ),
    DEFINITION(
        subType = "DEFINITION",
        labelEn = "Definitions",
        labelMr = "व्याख्या",
        subtitleEn = "Terms & ornaments",
        subtitleMr = "प्रमुख व्याख्या व अलंकार",
        icon = Icons.Filled.MenuBook,
        order = 2
    ),
    CONCEPT(
        subType = "CONCEPT",
        labelEn = "Concepts",
        labelMr = "सिद्धांत",
        subtitleEn = "Swara, forms & time",
        subtitleMr = "स्वर, प्रकार व समय",
        icon = Icons.Filled.School,
        order = 3
    ),
    TAAL_INFO(
        subType = "TAAL_INFO",
        labelEn = "Rhythm",
        labelMr = "लय-ताल",
        subtitleEn = "Taal & layakari",
        subtitleMr = "ताल व लयकारी",
        icon = Icons.Filled.AvTimer,
        order = 4
    ),
    HISTORY(
        subType = "HISTORY",
        labelEn = "History",
        labelMr = "इतिहास",
        subtitleEn = "Pioneers, gharanas & texts",
        subtitleMr = "परंपरा, घराने व ग्रंथ",
        icon = Icons.Filled.HistoryEdu,
        order = 5
    ),
    FLASHCARDS(
        subType = "FLASHCARD",
        labelEn = "Flashcards",
        labelMr = "स्मरण कार्डे",
        subtitleEn = "Quick recall cards",
        subtitleMr = "झटपट उजळणी कार्डे",
        icon = Icons.Filled.Style,
        order = 6
    );

    fun label(language: NaadLanguage): String =
        if (language == NaadLanguage.MR) labelMr else labelEn

    fun subtitle(language: NaadLanguage): String =
        if (language == NaadLanguage.MR) subtitleMr else subtitleEn

    companion object {
        fun fromSubType(subType: String): TheoryCategory =
            entries.firstOrNull { it.subType == subType } ?: CONCEPT
    }
}

internal fun theoryLevelName(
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

internal fun theoryCleanTitle(item: CurriculumItemEntity, language: NaadLanguage): String {
    val base = item.localizedTitle(language).substringBefore(" — ").trim().ifBlank { item.localizedTitle(language) }
    return if (item.subType == "THAAT") {
        base.removeSuffix(" Thaat").removeSuffix(" थाट").trim()
    } else {
        base
    }
}

private fun theorySubtitle(item: CurriculumItemEntity, language: NaadLanguage): String {
    val full = item.localizedTitle(language)
    val afterDash = if (full.contains(" — ")) full.substringAfter(" — ").trim() else ""
    return afterDash.ifBlank { item.thaatOrGroup }
}

private data class ParsedThaatInfo(
    val name: String,
    val format: String,
    val swaras: List<BhatkhandeSwara>,
    val keyRaags: String
)

private fun parseScaleAtom(token: String): BhatkhandeSwara = when (token.trim()) {
    "Sa", "सा" -> BhatkhandeSwara("सा", "Sa")
    "re", "रे॒" -> BhatkhandeSwara("रे", "Re", isKomal = true)
    "Re", "रे" -> BhatkhandeSwara("रे", "Re")
    "ga", "ग॒" -> BhatkhandeSwara("ग", "Ga", isKomal = true)
    "Ga", "ग" -> BhatkhandeSwara("ग", "Ga")
    "Ma", "म" -> BhatkhandeSwara("म", "Ma")
    "Ma'", "म॑" -> BhatkhandeSwara("म", "Ma", isTeevra = true)
    "Pa", "प" -> BhatkhandeSwara("प", "Pa")
    "dha", "ध॒" -> BhatkhandeSwara("ध", "Dha", isKomal = true)
    "Dha", "ध" -> BhatkhandeSwara("ध", "Dha")
    "ni", "नि॒" -> BhatkhandeSwara("नि", "Ni", isKomal = true)
    "Ni", "नि" -> BhatkhandeSwara("नि", "Ni")
    "Sa'", "सां" -> BhatkhandeSwara("सा", "Sa", octave = 1)
    else -> BhatkhandeSwara(token, token)
}

private fun parseThaatInfo(item: CurriculumItemEntity, language: NaadLanguage): ParsedThaatInfo {
    val isMr = language == NaadLanguage.MR
    val name = theoryCleanTitle(item, language)
    val format = if (isMr) {
        val full = item.localizedTitle(language)
        if (full.contains(" — ")) full.substringAfter(" — ").trim() else item.thaatOrGroup
    } else {
        when {
            item.thaatOrGroup.contains("·") -> item.thaatOrGroup.substringAfter("·").trim()
            else -> theorySubtitle(item, language)
        }.let { raw ->
            // Expand shorthand like "Komal Ga, Ni" -> "Komal Ga, Komal Ni" for clarity
            raw.replace("Komal Ga, Ni", "Komal Ga, Komal Ni")
                .replace("Komal Re, Dha", "Komal Re, Komal Dha")
        }
    }

    val bodyLines = item.localizedBody(language).split("\n").map { it.trim() }
    val enLines = item.bodyEn.split("\n").map { it.trim() }

    val scaleLine = (if (isMr) {
        bodyLines.firstOrNull { it.startsWith("स्वर:") }?.substringAfter(":")
    } else {
        bodyLines.firstOrNull { it.startsWith("Scale:") }?.substringAfter(":")
    }) ?: enLines.firstOrNull { it.startsWith("Scale:") }?.substringAfter(":")

    val swaras = scaleLine.orEmpty()
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .map(::parseScaleAtom)

    val raagsLine = (if (isMr) {
        bodyLines.firstOrNull { it.startsWith("प्रमुख राग:") }?.substringAfter(":")
    } else {
        bodyLines.firstOrNull { it.startsWith("Key Raags:") }?.substringAfter(":")
    })?.trim()?.removeSuffix(".")?.removeSuffix("।").orEmpty()

    return ParsedThaatInfo(
        name = name,
        format = format,
        swaras = swaras,
        keyRaags = raagsLine.ifBlank { "—" }
    )
}

private fun definitionGroupOrder(group: String): Int = when (group) {
    "Sound & Pitch" -> 0
    "Raag Structure" -> 1
    "Vocal Ornaments" -> 2
    "Classical Terms" -> 3
    else -> 4
}

private fun definitionGroupLabel(group: String, language: NaadLanguage): String {
    if (language != NaadLanguage.MR) return group
    return when (group) {
        "Sound & Pitch" -> "नाद व स्वर"
        "Raag Structure" -> "राग रचना"
        "Vocal Ornaments" -> "गायन अलंकार"
        "Classical Terms" -> "शास्त्रीय संज्ञा"
        else -> group
    }
}

private fun conceptGroupOrder(group: String): Int = when (group) {
    "Swara & Laya" -> 0
    "Notation Systems" -> 1
    "Vocal Forms" -> 2
    "Raag Rules & Classification" -> 3
    "Shruti & Acoustics" -> 4
    "Time Theory" -> 5
    else -> 6
}

private fun conceptGroupLabel(group: String, language: NaadLanguage): String {
    if (language != NaadLanguage.MR) return group
    return when (group) {
        "Swara & Laya" -> "स्वर व लय"
        "Notation Systems" -> "स्वरलिपि पद्धति"
        "Vocal Forms" -> "गायन प्रकार"
        "Raag Rules & Classification" -> "राग नियम व वर्गीकरण"
        "Shruti & Acoustics" -> "श्रुति व ध्वनिशास्त्र"
        "Time Theory" -> "राग–समय सिद्धांत"
        else -> group
    }
}

private fun rhythmGroupOrder(group: String): Int = when (group) {
    "Taal Fundamentals" -> 0
    "Basic Layakari" -> 1
    "Advanced Layakari" -> 2
    else -> 3
}

private fun rhythmGroupLabel(group: String, language: NaadLanguage): String {
    if (language != NaadLanguage.MR) return group
    return when (group) {
        "Taal Fundamentals" -> "ताल मूलभूत तत्व"
        "Basic Layakari" -> "सामान्य लयकारी"
        "Advanced Layakari" -> "जटिल लयकारी"
        else -> group
    }
}

private fun historyGroupOrder(group: String): Int = when (group) {
    "ABGMV Pioneers & Heritage" -> 0
    "Khayal Gharanas" -> 1
    "Ancient Musicology" -> 2
    else -> 3
}

private fun historyGroupLabel(group: String, language: NaadLanguage): String {
    if (language != NaadLanguage.MR) return group
    return when (group) {
        "ABGMV Pioneers & Heritage" -> "ABGMV परंपरा व प्रणेता"
        "Khayal Gharanas" -> "ख्याल घराने"
        "Ancient Musicology" -> "प्राचीन संगीतशास्त्र"
        else -> group
    }
}

@Composable
fun StudentTheoryJourney(
    items: List<CurriculumItemEntity>,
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
    var selectedItemId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedLevel = if (isGuest) 1 else selectedLevelFilter
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }

    val activeCategory = remember(selectedCategoryName) {
        selectedCategoryName?.let { name ->
            TheoryCategory.entries.firstOrNull { it.name == name }
        }
    }

    val filteredItems = remember(items, selectedLevel, activeCategory) {
        if (activeCategory == null) emptyList()
        else items
            .filter { selectedLevel == null || it.levelOrder <= selectedLevel!! }
            .filter { it.subType == activeCategory.subType }
            .sortedWith(
                compareBy<CurriculumItemEntity> { it.levelOrder }
                    .thenBy { it.sourceId }
            )
    }

    val activeItem = remember(items, selectedItemId, isGuest) {
        selectedItemId?.let { id ->
            items.firstOrNull { it.id == id }?.takeIf { !isGuest || it.levelOrder <= 1 }
        }
    }

    val routeKey = when {
        activeItem != null -> "detail_${activeItem.id}"
        activeCategory != null -> "category_${activeCategory.name}"
        else -> "hub"
    }

    AnimatedContent(
        targetState = routeKey,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "theory_journey_transition",
        modifier = modifier.fillMaxSize()
    ) { key ->
        when {
            key.startsWith("detail_") && activeItem != null -> {
                val readableItems = filteredItems.filter {
                    it.subType != "THAAT" &&
                        it.subType != "DEFINITION" &&
                        it.subType != "CONCEPT" &&
                        it.subType != "TAAL_INFO" &&
                        it.subType != "HISTORY" &&
                        (!isGuest || it.levelOrder <= 1)
                }
                val currentIdx = readableItems.indexOfFirst { it.id == activeItem.id }
                val prevItem = if (currentIdx > 0) readableItems[currentIdx - 1] else null
                val nextItem = if (currentIdx in 0 until readableItems.lastIndex) readableItems[currentIdx + 1] else null
                TheoryDetailReaderScreen(
                    item = activeItem,
                    levels = levels,
                    language = language,
                    prevItem = prevItem,
                    nextItem = nextItem,
                    onBack = { selectedItemId = null },
                    onSelectItem = { selectedItemId = it.id }
                )
            }
            key.startsWith("category_") && activeCategory == TheoryCategory.FLASHCARDS -> {
                TheoryFlashcardsScreen(
                    allItems = items,
                    levels = levels,
                    selectedLevel = selectedLevel,
                    language = language,
                    strings = strings,
                    isGuest = isGuest,
                    onPromptSignIn = onPromptSignIn,
                    onBackToHub = { selectedCategoryName = null },
                    onSelectLevel = onSelectLevelFilter
                )
            }
            key.startsWith("category_") && activeCategory != null -> {
                TheoryDirectoryScreen(
                    allItems = items,
                    filteredItems = filteredItems,
                    levels = levels,
                    selectedLevel = selectedLevel,
                    activeCategory = activeCategory,
                    language = language,
                    notationSystem = notationSystem,
                    onSelectNotation = onSelectNotation,
                    strings = strings,
                    isGuest = isGuest,
                    onPromptSignIn = onPromptSignIn,
                    onBackToHub = { selectedCategoryName = null },
                    onSelectLevel = onSelectLevelFilter,
                    onOpenItem = { item ->
                        if (isGuest && item.levelOrder > 1) {
                            onPromptSignIn(theoryCleanTitle(item, language))
                        } else {
                            selectedItemId = item.id
                        }
                    }
                )
            }
            else -> {
                TheoryCategoryHubScreen(
                    allItems = items,
                    levels = levels,
                    selectedLevel = selectedLevel,
                    language = language,
                    strings = strings,
                    isGuest = isGuest,
                    onPromptSignIn = onPromptSignIn,
                    onBackToHome = onBackToHome,
                    onSelectLevel = onSelectLevelFilter,
                    onOpenCategory = { selectedCategoryName = it.name }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TheoryHeaderBar(
    title: String,
    backContentDescription: String,
    backTestTag: String,
    pickerLabel: String,
    hasLevelFilter: Boolean,
    onBack: () -> Unit,
    onOpenLevelPicker: () -> Unit,
    levelPickerEnabled: Boolean = true
) {
    val ext = NaadTheme.colors
    Surface(color = ext.card, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag(backTestTag)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = backContentDescription,
                            tint = ext.ink
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val activeFilterHighlight = levelPickerEnabled && hasLevelFilter
                Surface(
                    onClick = onOpenLevelPicker,
                    enabled = levelPickerEnabled,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("theory_level_picker_button"),
                    shape = RoundedCornerShape(50),
                    color = if (activeFilterHighlight) MaterialTheme.colorScheme.primaryContainer else ext.tint,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (activeFilterHighlight) MaterialTheme.colorScheme.primary else ext.hairline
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
                                !levelPickerEnabled -> ext.secondaryInk
                                activeFilterHighlight -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> ext.ink
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = if (levelPickerEnabled) Icons.Filled.KeyboardArrowDown else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (activeFilterHighlight) MaterialTheme.colorScheme.onPrimaryContainer else ext.secondaryInk,
                            modifier = Modifier.size(if (levelPickerEnabled) 18.dp else 14.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = ext.hairline)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TheoryLevelBottomSheet(
    allItems: List<CurriculumItemEntity>,
    orderedLevels: List<AbgmvLevelEntity>,
    selectedLevel: Int?,
    language: NaadLanguage,
    isGuest: Boolean = false,
    onSelectLevel: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            TheoryLevelOptionRow(
                title = if (isMr) "सर्व स्तर" else "All Levels",
                count = allItems.size,
                selected = selectedLevel == null,
                isLocked = false,
                isMr = isMr,
                testTag = "theory_level_option_all",
                onClick = {
                    onSelectLevel(null)
                    onDismiss()
                }
            )
            orderedLevels.forEach { lvl ->
                val cumulativeCount = allItems.count { it.levelOrder <= lvl.levelOrder }
                if (cumulativeCount > 0) {
                    TheoryLevelOptionRow(
                        title = theoryLevelName(lvl.levelOrder, orderedLevels, language),
                        count = cumulativeCount,
                        selected = selectedLevel == lvl.levelOrder,
                        isLocked = isGuest && lvl.levelOrder > 1,
                        isMr = isMr,
                        testTag = "theory_level_option_${lvl.levelOrder}",
                        onClick = {
                            onSelectLevel(lvl.levelOrder)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TheoryCategoryHubScreen(
    allItems: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    selectedLevel: Int?,
    language: NaadLanguage,
    strings: NaadStrings,
    isGuest: Boolean,
    onPromptSignIn: (String?) -> Unit,
    onBackToHome: () -> Unit,
    onSelectLevel: (Int?) -> Unit,
    onOpenCategory: (TheoryCategory) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    var showLevelSheet by remember { mutableStateOf(false) }

    val orderedLevels = remember(levels, allItems) {
        if (levels.isNotEmpty()) levels.sortedBy { it.levelOrder }
        else allItems.map { it.levelOrder }.distinct().sorted().map { lvl ->
            AbgmvLevelEntity(lvl, "L$lvl", "Level $lvl", "स्तर $lvl", "स्तर $lvl", "", "", "")
        }
    }

    val pickerLabel = selectedLevel?.let { theoryLevelName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    val levelItems = remember(allItems, selectedLevel) {
        allItems.filter { selectedLevel == null || it.levelOrder <= selectedLevel }
    }

    val countsByCategory = remember(levelItems) {
        TheoryCategory.entries.associateWith { cat ->
            if (cat == TheoryCategory.FLASHCARDS) levelItems.size
            else levelItems.count { it.subType == cat.subType }
        }
    }

    val openCountsByCategory = remember(levelItems) {
        TheoryCategory.entries.associateWith { cat ->
            if (cat == TheoryCategory.FLASHCARDS) levelItems.count { it.levelOrder <= 1 }
            else levelItems.count { it.subType == cat.subType && it.levelOrder <= 1 }
        }
    }

    val rows = remember { TheoryCategory.entries.chunked(2) }

    Column(modifier = Modifier.fillMaxSize()) {
        TheoryHeaderBar(
            title = strings.pillarTheory,
            backContentDescription = strings.navHome,
            backTestTag = "theory_back_home",
            pickerLabel = pickerLabel,
            hasLevelFilter = selectedLevel != null,
            onBack = onBackToHome,
            onOpenLevelPicker = { showLevelSheet = true },
            levelPickerEnabled = !isGuest
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isGuest) {
                item(key = "theory_hub_guest_banner") {
                    GuestDisclaimerBanner(
                        language = language,
                        compact = true,
                        onSignUpClick = { onPromptSignIn(null) }
                    )
                }
            }
            item {
                val summaryText = if (isMr) {
                    if (selectedLevel != null) "${levelItems.size} विषय · $pickerLabel पर्यंत"
                    else "${levelItems.size} विषय · ६ विभाग"
                } else {
                    if (selectedLevel != null) "${levelItems.size} topics · Up to $pickerLabel"
                    else "${levelItems.size} topics · 6 sections"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.onCanvasMuted,
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                )
            }

            rows.forEachIndexed { rowIdx, pair ->
                item(key = "hub_row_$rowIdx") {
                    if (pair.size == 2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { category ->
                                val totalCount = countsByCategory[category] ?: 0
                                val openCount = openCountsByCategory[category] ?: 0
                                TheoryCategoryCard(
                                    category = category,
                                    count = totalCount,
                                    badgeLabel = if (isGuest) "$openCount/$totalCount" else "$totalCount",
                                    isGuestLocked = isGuest && openCount == 0 && totalCount > 0,
                                    language = language,
                                    onClick = { onOpenCategory(category) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    } else {
                        val category = pair.first()
                        val totalCount = countsByCategory[category] ?: 0
                        val openCount = openCountsByCategory[category] ?: 0
                        TheoryCategoryWideCard(
                            category = category,
                            count = totalCount,
                            badgeLabel = if (isGuest) "$openCount/$totalCount" else "$totalCount",
                            isGuestLocked = isGuest && openCount == 0 && totalCount > 0,
                            language = language,
                            onClick = { onOpenCategory(category) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showLevelSheet && !isGuest) {
        TheoryLevelBottomSheet(
            allItems = allItems,
            orderedLevels = orderedLevels,
            selectedLevel = selectedLevel,
            language = language,
            isGuest = isGuest,
            onSelectLevel = onSelectLevel,
            onDismiss = { showLevelSheet = false }
        )
    }
}

@Composable
private fun TheoryCategoryCard(
    category: TheoryCategory,
    count: Int,
    badgeLabel: String,
    isGuestLocked: Boolean,
    language: NaadLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val hasItems = count > 0
    ManuscriptCard(
        modifier = modifier
            .heightIn(min = 148.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .alpha(if (isGuestLocked) 0.72f else 1f)
            .testTag("theory_category_${category.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isGuestLocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = if (language == NaadLanguage.MR) "कुलूपबंद" else "Locked",
                    tint = ext.secondaryInk,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = if (hasItems && !isGuestLocked) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = category.label(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasItems) ext.ink else ext.secondaryInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                StatusBadge(
                    label = badgeLabel,
                    containerColor = if (hasItems) ext.tint else ext.tint.copy(alpha = 0.6f),
                    contentColor = if (hasItems && !isGuestLocked) ext.ink else ext.secondaryInk
                )
            }
        }
    }
}

@Composable
private fun TheoryCategoryWideCard(
    category: TheoryCategory,
    count: Int,
    badgeLabel: String,
    isGuestLocked: Boolean,
    language: NaadLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val hasItems = count > 0
    ManuscriptCard(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .alpha(if (isGuestLocked) 0.65f else 1f)
            .testTag("theory_category_${category.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = if (hasItems && !isGuestLocked) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                modifier = Modifier.size(26.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = category.label(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasItems) ext.ink else ext.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.subtitle(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isGuestLocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = if (language == NaadLanguage.MR) "कुलूपबंद" else "Locked",
                    tint = ext.secondaryInk,
                    modifier = Modifier.size(16.dp)
                )
            }
            StatusBadge(
                label = badgeLabel,
                containerColor = if (hasItems) ext.tint else ext.tint.copy(alpha = 0.6f),
                contentColor = if (hasItems && !isGuestLocked) ext.ink else ext.secondaryInk
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = ext.secondaryInk,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TheoryDirectoryScreen(
    allItems: List<CurriculumItemEntity>,
    filteredItems: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    selectedLevel: Int?,
    activeCategory: TheoryCategory,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: (NotationSystem) -> Unit = {},
    strings: NaadStrings,
    isGuest: Boolean,
    onPromptSignIn: (String?) -> Unit,
    onBackToHub: () -> Unit,
    onSelectLevel: (Int?) -> Unit,
    onOpenItem: (CurriculumItemEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    var showLevelSheet by remember { mutableStateOf(false) }
    var expandedThaatIds by remember { mutableStateOf(setOf<String>()) }

    BackHandler(onBack = onBackToHub)

    val orderedLevels = remember(levels, allItems) {
        if (levels.isNotEmpty()) levels.sortedBy { it.levelOrder }
        else allItems.map { it.levelOrder }.distinct().sorted().map { lvl ->
            AbgmvLevelEntity(lvl, "L$lvl", "Level $lvl", "स्तर $lvl", "स्तर $lvl", "", "", "")
        }
    }

    val pickerLabel = selectedLevel?.let { theoryLevelName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    val grouped = remember(filteredItems, activeCategory, language) {
        when (activeCategory) {
            TheoryCategory.DEFINITION -> {
                filteredItems.groupBy { it.thaatOrGroup.ifBlank { "General" } }
                    .toList()
                    .sortedBy { definitionGroupOrder(it.first) }
                    .map { (groupKey, groupItems) ->
                        Triple(
                            "def_$groupKey",
                            definitionGroupLabel(groupKey, language),
                            groupItems
                        )
                    }
            }
            TheoryCategory.CONCEPT -> {
                filteredItems.groupBy { it.thaatOrGroup.ifBlank { "General" } }
                    .toList()
                    .sortedBy { conceptGroupOrder(it.first) }
                    .map { (groupKey, groupItems) ->
                        Triple(
                            "concept_$groupKey",
                            conceptGroupLabel(groupKey, language),
                            groupItems
                        )
                    }
            }
            TheoryCategory.TAAL_INFO -> {
                filteredItems.groupBy { it.thaatOrGroup.ifBlank { "General" } }
                    .toList()
                    .sortedBy { rhythmGroupOrder(it.first) }
                    .map { (groupKey, groupItems) ->
                        Triple(
                            "rhythm_$groupKey",
                            rhythmGroupLabel(groupKey, language),
                            groupItems
                        )
                    }
            }
            TheoryCategory.HISTORY -> {
                filteredItems.groupBy { it.thaatOrGroup.ifBlank { "General" } }
                    .toList()
                    .sortedBy { historyGroupOrder(it.first) }
                    .map { (groupKey, groupItems) ->
                        Triple(
                            "history_$groupKey",
                            historyGroupLabel(groupKey, language),
                            groupItems
                        )
                    }
            }
            else -> {
                listOf(
                    Triple(
                        "section_${activeCategory.name}",
                        activeCategory.label(language),
                        filteredItems
                    )
                ).filter { it.third.isNotEmpty() }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TheoryHeaderBar(
            title = activeCategory.label(language),
            backContentDescription = strings.pillarTheory,
            backTestTag = "theory_back_hub",
            pickerLabel = pickerLabel,
            hasLevelFilter = selectedLevel != null,
            onBack = onBackToHub,
            onOpenLevelPicker = { showLevelSheet = true },
            levelPickerEnabled = !isGuest
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isGuest) {
                item(key = "theory_dir_guest_banner") {
                    GuestDisclaimerBanner(
                        language = language,
                        compact = true,
                        onSignUpClick = { onPromptSignIn(null) }
                    )
                }
            }
            item {
                val summaryText = if (isMr) {
                    if (selectedLevel != null) "${filteredItems.size} विषय · $pickerLabel पर्यंत"
                    else "${filteredItems.size} विषय"
                } else {
                    if (selectedLevel != null) "${filteredItems.size} topics · Up to $pickerLabel"
                    else "${filteredItems.size} topics"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.onCanvasMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            if (grouped.isEmpty()) {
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
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = null,
                                tint = ext.secondaryInk,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = if (isMr) "या स्तरासाठी विषय उपलब्ध नाहीत." else "No topics match this level.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk
                            )
                        }
                    }
                }
            } else {
                grouped.forEach { (sectionKey, sectionTitle, sectionItems) ->
                    item(key = sectionKey) {
                        Column(
                            modifier = Modifier.widthIn(max = 720.dp),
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
                                    text = sectionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.onCanvas
                                )
                                StatusBadge(
                                    label = "${sectionItems.size}",
                                    containerColor = ext.canvasChipContainer,
                                    contentColor = ext.canvasChipLabel
                                )
                            }

                            ManuscriptCard {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    sectionItems.forEachIndexed { idx, item ->
                                        if (idx > 0) {
                                            HorizontalDivider(
                                                color = ext.hairline,
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            )
                                        }
                                        val isLocked = isGuest && item.levelOrder > 1
                                        when (item.subType) {
                                            "THAAT" -> {
                                                val isExpanded = !isLocked && (item.id in expandedThaatIds)
                                                CollapsibleThaatRow(
                                                    item = item,
                                                    levelName = theoryLevelName(item.levelOrder, orderedLevels, language),
                                                    language = language,
                                                    notationSystem = notationSystem,
                                                    expanded = isExpanded,
                                                    isLocked = isLocked,
                                                    onToggle = {
                                                        if (isLocked) {
                                                            onPromptSignIn(theoryCleanTitle(item, language))
                                                        } else {
                                                            expandedThaatIds = if (isExpanded) {
                                                                expandedThaatIds - item.id
                                                            } else {
                                                                expandedThaatIds + item.id
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                            "DEFINITION", "CONCEPT", "TAAL_INFO", "HISTORY" -> {
                                                val isExpanded = !isLocked && (item.id in expandedThaatIds)
                                                val prefix = when (item.subType) {
                                                    "CONCEPT" -> "concept"
                                                    "TAAL_INFO" -> "rhythm"
                                                    "HISTORY" -> "history"
                                                    else -> "definition"
                                                }
                                                CollapsibleDefinitionRow(
                                                    item = item,
                                                    levelName = theoryLevelName(item.levelOrder, orderedLevels, language),
                                                    language = language,
                                                    expanded = isExpanded,
                                                    isLocked = isLocked,
                                                    testTagPrefix = prefix,
                                                    onToggle = {
                                                        if (isLocked) {
                                                            onPromptSignIn(theoryCleanTitle(item, language))
                                                        } else {
                                                            expandedThaatIds = if (isExpanded) {
                                                                expandedThaatIds - item.id
                                                            } else {
                                                                expandedThaatIds + item.id
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                            else -> {
                                                TheoryTopicRow(
                                                    item = item,
                                                    levelName = theoryLevelName(item.levelOrder, orderedLevels, language),
                                                    language = language,
                                                    isLocked = isLocked,
                                                    onClick = { onOpenItem(item) }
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

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showLevelSheet && !isGuest) {
        TheoryLevelBottomSheet(
            allItems = allItems,
            orderedLevels = orderedLevels,
            selectedLevel = selectedLevel,
            language = language,
            isGuest = isGuest,
            onSelectLevel = onSelectLevel,
            onDismiss = { showLevelSheet = false }
        )
    }
}

@Composable
private fun TheoryTopicRow(
    item: CurriculumItemEntity,
    levelName: String,
    language: NaadLanguage,
    isLocked: Boolean = false,
    onClick: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val cleanTitle = theoryCleanTitle(item, language)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .then(if (isLocked) Modifier.background(ext.tint.copy(alpha = 0.5f)) else Modifier)
            .alpha(if (isLocked) 0.58f else 1f)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("theory_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = cleanTitle,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = ext.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = if (isLocked) {
                if (isMr) "साइन अप करा" else "Sign up to unlock"
            } else {
                theorySubtitle(item, language)
            }
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        StatusBadge(
            label = levelName,
            containerColor = ext.tint,
            contentColor = ext.secondaryInk
        )
        Icon(
            imageVector = if (isLocked) Icons.Filled.Lock else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = if (isLocked) "$cleanTitle locked. Sign up to unlock" else null,
            tint = ext.secondaryInk,
            modifier = Modifier.size(if (isLocked) 18.dp else 20.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollapsibleThaatRow(
    item: CurriculumItemEntity,
    levelName: String,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    expanded: Boolean,
    isLocked: Boolean = false,
    onToggle: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val info = remember(item, language) { parseThaatInfo(item, language) }
    var previewNotation by remember(item.id, notationSystem) { mutableStateOf(notationSystem) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle)
                .then(if (isLocked) Modifier.background(ext.tint.copy(alpha = 0.5f)) else Modifier)
                .alpha(if (isLocked) 0.58f else 1f)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("thaat_row_${item.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = info.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (expanded) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (expanded) MaterialTheme.colorScheme.primary else ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = if (isLocked) {
                    if (isMr) "साइन अप करा · ${info.format}" else "Sign up to unlock · ${info.format}"
                } else {
                    info.format
                }
                if (sub.isNotBlank()) {
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                    isLocked -> "${info.name} locked. Sign up to unlock"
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
            val accentColor = MaterialTheme.colorScheme.primary
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ext.hairline)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.tint.copy(alpha = 0.7f))
                        .drawBehind {
                            drawRect(
                                color = accentColor,
                                size = Size(width = 3.dp.toPx(), height = size.height)
                            )
                        }
                        .padding(start = 19.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMr) "स्वर" else "Swaras",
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        info.swaras.forEachIndexed { idx, swara ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BhatkhandeSwaraGlyph(
                                    swara = swara,
                                    language = language,
                                    color = ext.ink,
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                    notationSystem = previewNotation
                                )
                                if (idx < info.swaras.lastIndex) {
                                    Text(
                                        text = ",",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = ext.secondaryInk
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = ext.hairline)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isMr) "प्रमुख राग" else "Key Raags",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = info.keyRaags,
                            style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyMedium,
                            color = ext.ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsibleDefinitionRow(
    item: CurriculumItemEntity,
    levelName: String,
    language: NaadLanguage,
    expanded: Boolean,
    isLocked: Boolean = false,
    testTagPrefix: String = "definition",
    onToggle: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val termName = theoryCleanTitle(item, language)
    val shortHint = if (isLocked) {
        if (isMr) "साइन अप करा" else "Sign up to unlock"
    } else {
        theorySubtitle(item, language).takeIf { it.isNotBlank() && it != item.thaatOrGroup }.orEmpty()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle)
                .then(if (isLocked) Modifier.background(ext.tint.copy(alpha = 0.5f)) else Modifier)
                .alpha(if (isLocked) 0.58f else 1f)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("${testTagPrefix}_row_${item.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = termName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (expanded) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (expanded) MaterialTheme.colorScheme.primary else ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (shortHint.isNotBlank()) {
                    Text(
                        text = shortHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                    isLocked -> "$termName locked. Sign up to unlock"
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
            val accentColor = MaterialTheme.colorScheme.primary
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ext.hairline)
                Text(
                    text = item.localizedBody(language),
                    style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyMedium,
                    color = ext.ink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.tint.copy(alpha = 0.7f))
                        .drawBehind {
                            drawRect(
                                color = accentColor,
                                size = Size(width = 3.dp.toPx(), height = size.height)
                            )
                        }
                        .padding(start = 19.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
                )
            }
        }
    }
}


@Composable
private fun TheoryLevelOptionRow(
    title: String,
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
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else ext.card,
        shape = RoundedCornerShape(14.dp)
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
                    text = title,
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

@Composable
private fun TheoryDetailReaderScreen(
    item: CurriculumItemEntity,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    prevItem: CurriculumItemEntity?,
    nextItem: CurriculumItemEntity?,
    onBack: () -> Unit,
    onSelectItem: (CurriculumItemEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val category = TheoryCategory.fromSubType(item.subType)
    val levelName = theoryLevelName(item.levelOrder, levels, language)

    BackHandler(onBack = onBack)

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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("theory_detail_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isMr) "मागे" else "Back",
                                tint = ext.ink
                            )
                        }
                        Text(
                            text = category.label(language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    StatusBadge(
                        label = levelName,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
            item {
                ManuscriptCard(modifier = Modifier.widthIn(max = 720.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = item.localizedTitle(language),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink
                            )
                            Text(
                                text = listOfNotNull(
                                    item.thaatOrGroup.takeIf { it.isNotBlank() },
                                    item.sourceId.takeIf { it.isNotBlank() }
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.secondaryInk
                            )
                        }

                        HorizontalDivider(color = ext.hairline)

                        // Render paragraphs and bullet points with generous breathing room
                        val lines = remember(item, language) {
                            item.localizedBody(language)
                                .split("\n")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            lines.forEach { line ->
                                if (line.startsWith("• ")) {
                                    val bulletText = line.removePrefix("• ").trim()
                                    val colonIdx = bulletText.indexOf(':')
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (colonIdx in 1..40) {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = bulletText.substring(0, colonIdx).trim(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ext.ink
                                                )
                                                Text(
                                                    text = bulletText.substring(colonIdx + 1).trim(),
                                                    style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                                    color = ext.ink
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = bulletText,
                                                style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                                color = ext.ink
                                            )
                                        }
                                    }
                                } else {
                                    val colonIdx = line.indexOf(':')
                                    if (colonIdx in 1..28 && !line.endsWith(":") && !line.startsWith("1.") && !line.startsWith("2.") && !line.startsWith("3.")) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = line.substring(0, colonIdx).trim(),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.width(110.dp)
                                            )
                                            Text(
                                                text = line.substring(colonIdx + 1).trim(),
                                                style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                                color = ext.ink,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = line,
                                            style = if (isMr) NaadScriptStyles.devanagariBody else MaterialTheme.typography.bodyLarge,
                                            color = ext.ink
                                        )
                                    }
                                }
                            }
                        }

                        if (item.sourceCitation.isNotBlank()) {
                            HorizontalDivider(color = ext.hairline)
                            Text(
                                text = item.sourceCitation,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }
                }
            }

            if (prevItem != null || nextItem != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (prevItem != null) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectItem(prevItem) }
                                    .testTag("theory_prev_button"),
                                color = ext.card,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.hairline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isMr) "मागील" else "Previous",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryInk
                                        )
                                        Text(
                                            text = theoryCleanTitle(prevItem, language),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }

                        if (nextItem != null) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectItem(nextItem) }
                                    .testTag("theory_next_button"),
                                color = ext.card,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.hairline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = if (isMr) "पुढील" else "Next",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryInk
                                        )
                                        Text(
                                            text = theoryCleanTitle(nextItem, language),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = ext.secondaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
