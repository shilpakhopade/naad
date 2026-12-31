package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.ui.components.GuestDisclaimerBanner
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadScriptStyles
import com.example.ui.theme.NaadTheme

@Composable
internal fun TheoryFlashcardsScreen(
    allItems: List<CurriculumItemEntity>,
    levels: List<AbgmvLevelEntity>,
    selectedLevel: Int?,
    language: NaadLanguage,
    strings: NaadStrings,
    isGuest: Boolean,
    onPromptSignIn: (String?) -> Unit,
    onBackToHub: () -> Unit,
    onSelectLevel: (Int?) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    var showLevelSheet by remember { mutableStateOf(false) }
    var filterSubType by rememberSaveable { mutableStateOf<String?>(null) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var isFlipped by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = onBackToHub)

    val orderedLevels = remember(levels, allItems) {
        if (levels.isNotEmpty()) levels.sortedBy { it.levelOrder }
        else allItems.map { it.levelOrder }.distinct().sorted().map { lvl ->
            AbgmvLevelEntity(lvl, "L$lvl", "Level $lvl", "स्तर $lvl", "स्तर $lvl", "", "", "")
        }
    }

    val pickerLabel = selectedLevel?.let { theoryLevelName(it, orderedLevels, language) }
        ?: if (isMr) "सर्व स्तर" else "All Levels"

    val sourceCategories = remember {
        TheoryCategory.entries.filter { it != TheoryCategory.FLASHCARDS }
    }

    val deckItems = remember(allItems, selectedLevel, filterSubType, shuffleSeed, isGuest) {
        val base = allItems
            .filter { selectedLevel == null || it.levelOrder <= selectedLevel }
            .filter { filterSubType == null || it.subType == filterSubType }
            .filter { !isGuest || it.levelOrder <= 1 }
        if (shuffleSeed > 0) base.shuffled(kotlin.random.Random(shuffleSeed))
        else base.sortedWith(compareBy<CurriculumItemEntity> { it.levelOrder }.thenBy { it.subType }.thenBy { it.sourceId })
    }

    LaunchedEffect(deckItems.size, filterSubType, selectedLevel, shuffleSeed) {
        currentIndex = 0
        isFlipped = false
    }

    val safeIndex = if (deckItems.isEmpty()) 0 else currentIndex.coerceIn(0, deckItems.lastIndex)
    val currentCard = deckItems.getOrNull(safeIndex)

    Column(modifier = Modifier.fillMaxSize()) {
        TheoryHeaderBar(
            title = TheoryCategory.FLASHCARDS.label(language),
            backContentDescription = strings.pillarTheory,
            backTestTag = "flashcards_back_hub",
            pickerLabel = pickerLabel,
            hasLevelFilter = selectedLevel != null,
            onBack = onBackToHub,
            onOpenLevelPicker = { showLevelSheet = true },
            levelPickerEnabled = !isGuest
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isGuest) {
                GuestDisclaimerBanner(
                    language = language,
                    compact = true,
                    onSignUpClick = { onPromptSignIn(null) }
                )
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = filterSubType == null,
                    onClick = { filterSubType = null },
                    label = { Text(if (isMr) "सर्व" else "All", maxLines = 1) },
                    colors = naadCanvasFilterChipColors(),
                    border = naadCanvasFilterChipBorder(filterSubType == null),
                    modifier = Modifier.testTag("flashcards_filter_all")
                )
                sourceCategories.forEach { cat ->
                    val selected = filterSubType == cat.subType
                    FilterChip(
                        selected = selected,
                        onClick = { filterSubType = cat.subType },
                        label = { Text(cat.label(language), maxLines = 1) },
                        colors = naadCanvasFilterChipColors(),
                        border = naadCanvasFilterChipBorder(selected),
                        modifier = Modifier.testTag("flashcards_filter_${cat.name.lowercase()}")
                    )
                }
            }

            if (currentCard == null) {
                ManuscriptCard(modifier = Modifier.widthIn(max = 720.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = null,
                            tint = ext.secondaryInk,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = if (isMr) "या निवडीसाठी कार्ड उपलब्ध नाहीत." else "No cards match this filter yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val cardCategory = remember(currentCard.subType) {
                    TheoryCategory.fromSubType(currentCard.subType)
                }

                // Counter + Shuffle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isMr) {
                            "कार्ड ${safeIndex + 1} / ${deckItems.size}"
                        } else {
                            "Card ${safeIndex + 1} of ${deckItems.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.onCanvasMuted
                    )
                    TextButton(
                        onClick = { shuffleSeed += 1 },
                        modifier = Modifier.testTag("flashcards_shuffle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = null,
                            tint = ext.onCanvas,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isMr) "क्रम बदला" else "Shuffle",
                            color = ext.onCanvas,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Flip Card
                ManuscriptCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .heightIn(min = 290.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { isFlipped = !isFlipped }
                        .testTag("flashcard_surface")
                ) {
                    AnimatedContent(
                        targetState = Triple(currentCard.id, isFlipped, language),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "flashcard_flip"
                    ) { (_, flipped, lang) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 290.dp)
                                .padding(22.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    label = cardCategory.label(lang),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                StatusBadge(
                                    label = theoryLevelName(currentCard.levelOrder, orderedLevels, lang),
                                    containerColor = ext.tint,
                                    contentColor = ext.secondaryInk
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!flipped) {
                                    Text(
                                        text = theoryCleanTitle(currentCard, lang),
                                        style = if (lang == NaadLanguage.MR) {
                                            NaadScriptStyles.devanagariHeading
                                        } else {
                                            MaterialTheme.typography.headlineMedium
                                        },
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.ink,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    Text(
                                        text = theoryCleanTitle(currentCard, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                    HorizontalDivider(color = ext.hairline)
                                    Text(
                                        text = currentCard.localizedBody(lang).trim(),
                                        style = if (lang == NaadLanguage.MR) {
                                            NaadScriptStyles.devanagariBody
                                        } else {
                                            MaterialTheme.typography.bodyLarge
                                        },
                                        color = ext.ink,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TouchApp,
                                    contentDescription = null,
                                    tint = ext.secondaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        flipped && isMr -> "पुन्हा विषय पाहण्यासाठी टॅप करा"
                                        flipped -> "Tap to see prompt"
                                        isMr -> "उत्तर पाहण्यासाठी टॅप करा"
                                        else -> "Tap to reveal answer"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.secondaryInk
                                )
                            }
                        }
                    }
                }

                // Prev / Next Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isFlipped = false
                            currentIndex = if (safeIndex > 0) safeIndex - 1 else deckItems.lastIndex
                        },
                        enabled = deckItems.size > 1,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ext.onCanvas.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ext.onCanvas,
                            disabledContentColor = ext.onCanvas.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("flashcard_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isMr) "मागील" else "Previous",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            isFlipped = false
                            currentIndex = if (safeIndex < deckItems.lastIndex) safeIndex + 1 else 0
                        },
                        enabled = deckItems.size > 1,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.canvasChipSelectedContainer,
                            contentColor = ext.canvasChipSelectedLabel,
                            disabledContainerColor = ext.canvasChipContainer,
                            disabledContentColor = ext.canvasChipLabel.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("flashcard_next_button")
                    ) {
                        Text(
                            text = if (isMr) "पुढील" else "Next",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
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
