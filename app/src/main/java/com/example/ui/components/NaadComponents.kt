package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.audio.SwaraToken
import com.example.audio.TaalAccent
import com.example.audio.TaalMatra
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.CurriculumTranslationsCodec
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.model.SaTonic
import com.example.ui.localization.NaadStrings
import com.example.ui.student.BhatkhandeSwaraGlyph
import com.example.ui.student.formatTaalSign
import com.example.ui.student.swaraFromToken
import com.example.ui.theme.NaadScriptStyles
import com.example.ui.theme.NaadTheme

@Composable
fun ManuscriptCard(
    modifier: Modifier = Modifier,
    useParchmentTint: Boolean = false,
    content: @Composable () -> Unit
) {
    val ext = NaadTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (useParchmentTint) ext.tint else ext.card
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (ext.isDarkCanvas && !useParchmentTint) ext.cardBorder else ext.hairline
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = when {
                ext.isDarkCardTheme -> if (useParchmentTint) 1.dp else 3.dp
                ext.isDarkCanvas && useParchmentTint -> 2.dp
                ext.isDarkCanvas -> 4.dp
                useParchmentTint -> 0.dp
                else -> 1.5.dp
            }
        )
    ) {
        content()
    }
}

@Composable
fun naadCanvasFilterChipColors(): SelectableChipColors {
    val ext = NaadTheme.colors
    return if (ext.isDarkCanvas) {
        FilterChipDefaults.filterChipColors(
            containerColor = ext.canvasChipContainer,
            labelColor = ext.canvasChipLabel,
            iconColor = ext.canvasChipLabel,
            selectedContainerColor = ext.canvasChipSelectedContainer,
            selectedLabelColor = ext.canvasChipSelectedLabel,
            selectedLeadingIconColor = ext.canvasChipSelectedLabel
        )
    } else {
        FilterChipDefaults.filterChipColors()
    }
}

@Composable
fun naadCanvasFilterChipBorder(selected: Boolean): BorderStroke? {
    val ext = NaadTheme.colors
    return if (ext.isDarkCanvas) {
        BorderStroke(
            width = 1.dp,
            color = if (selected) ext.canvasChipSelectedBorder else ext.canvasChipBorder
        )
    } else {
        FilterChipDefaults.filterChipBorder(enabled = true, selected = selected)
    }
}

@Composable
fun ExpandableSectionCard(
    title: String,
    summary: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val ext = NaadTheme.colors
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accordion_chevron"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) ext.card else ext.tint
        ),
        border = BorderStroke(
            width = if (expanded) 1.2.dp else 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.hairline
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (expanded) 2.dp else 0.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggle)
                    .let { base -> if (testTag != null) base.testTag(testTag) else base }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (leadingIcon != null) {
                        Surface(
                            shape = CircleShape,
                            color = if (expanded) MaterialTheme.colorScheme.primaryContainer else ext.card,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = leadingIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (summary.isNotBlank()) {
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = if (expanded) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                    expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                    shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Column {
                    HorizontalDivider(color = ext.hairline)
                    Box(modifier = Modifier.padding(18.dp)) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun LanguagePillToggle(
    language: NaadLanguage,
    onSelectLanguage: (NaadLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = ext.langToggleContainer,
        border = BorderStroke(
            width = 1.dp,
            color = ext.langToggleBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NaadLanguage.entries.forEach { option ->
                val selected = option == language
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectLanguage(option) }
                        .testTag("top_lang_${option.code.lowercase()}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) ext.langToggleSelectedContainer else Color.Transparent,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Text(
                        text = option.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) ext.langToggleSelectedLabel else ext.langToggleUnselectedLabel,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact action button allowing temporary local switching between Bhatkhande and Paluskar
 * lipi for the current music content without overriding the saved Settings preference.
 */
@Composable
fun NotationViewButton(
    notationSystem: NotationSystem,
    language: NaadLanguage,
    onToggle: () -> Unit,
    onCanvasStyle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val targetSystem = if (notationSystem == NotationSystem.BHATKHANDE) {
        NotationSystem.PALUSKAR
    } else {
        NotationSystem.BHATKHANDE
    }
    val label = when {
        targetSystem == NotationSystem.PALUSKAR && language == NaadLanguage.MR -> "पलुस्कर लिपीत पहा"
        targetSystem == NotationSystem.PALUSKAR -> "View in Paluskar Lipi"
        language == NaadLanguage.MR -> "भातखंडे लिपीत पहा"
        else -> "View in Bhatkhande Lipi"
    }
    val containerColor = if (onCanvasStyle) ext.card else ext.tint
    val borderColor = if (onCanvasStyle) {
        if (ext.isDarkCanvas) ext.accent.copy(alpha = 0.72f)
        else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
    }
    val contentColor = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggle)
            .testTag("notation_view_switch_button"),
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (onCanvasStyle) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SwapHoriz,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SaTonicSelectorChip(
    selectedTonic: SaTonic,
    label: String,
    language: NaadLanguage,
    onSelectTonic: (SaTonic) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val ext = NaadTheme.colors
    val activeTonicText = if (language == NaadLanguage.MR) selectedTonic.labelMr else selectedTonic.label

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable { expanded = true }
                .testTag("sa_tonic_selector"),
            shape = RoundedCornerShape(50),
            color = ext.tint,
            border = BorderStroke(1.dp, ext.hairline)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "$label: $activeTonicText",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.ink
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            SaTonic.entries.forEach { tonic ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (language == NaadLanguage.MR) tonic.labelMr else tonic.label,
                            fontWeight = if (tonic == selectedTonic) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelectTonic(tonic)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwaraNotationPlayerCard(
    streamId: String,
    sectionTitle: String,
    tokens: List<SwaraToken>,
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onPlaySequence: () -> Unit,
    onStop: () -> Unit,
    onPlaySingleToken: (SwaraToken) -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    modifier: Modifier = Modifier,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: ((NotationSystem) -> Unit)? = null
) {
    val ext = NaadTheme.colors
    val isThisPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId

    ManuscriptCard(modifier = modifier) {
        SwaraNotationPlayerBody(
            streamId = streamId,
            sectionTitle = sectionTitle,
            tokens = tokens,
            language = language,
            saTonic = saTonic,
            playbackState = playbackState,
            strings = strings,
            onPlaySequence = onPlaySequence,
            onStop = onStop,
            onPlaySingleToken = onPlaySingleToken,
            onSelectTonic = onSelectTonic,
            notationSystem = notationSystem,
            onSelectNotation = onSelectNotation,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwaraNotationPlayerBody(
    streamId: String,
    sectionTitle: String?,
    tokens: List<SwaraToken>,
    language: NaadLanguage,
    saTonic: SaTonic,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onPlaySequence: () -> Unit,
    onStop: () -> Unit,
    onPlaySingleToken: (SwaraToken) -> Unit,
    onSelectTonic: (SaTonic) -> Unit,
    modifier: Modifier = Modifier,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: ((NotationSystem) -> Unit)? = null
) {
    val ext = NaadTheme.colors
    val isThisPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
    var previewNotation by remember(streamId, notationSystem) { mutableStateOf(notationSystem) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!sectionTitle.isNullOrBlank()) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.ink,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
            }
            SaTonicSelectorChip(
                selectedTonic = saTonic,
                label = strings.saTonicLabel,
                language = language,
                onSelectTonic = onSelectTonic
            )
            if (sectionTitle.isNullOrBlank()) {
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Button(
                onClick = { if (isThisPlaying) onStop() else onPlaySequence() },
                modifier = Modifier.testTag("play_notation_$streamId"),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isThisPlaying) ext.ink else MaterialTheme.colorScheme.primary,
                    contentColor = if (isThisPlaying) {
                        if (ext.isDarkCardTheme) ext.canvas else Color.White
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                )
            ) {
                Icon(
                    imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = if (isThisPlaying) strings.stopPreview else strings.playPreview,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isThisPlaying) strings.stopPreview else strings.playPreview,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

            if (tokens.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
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

            Spacer(Modifier.height(14.dp))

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
                        label = "swara_bg"
                    )
                    val borderWidth by animateDpAsState(
                        targetValue = if (isHighlighted) 1.5.dp else 1.dp,
                        label = "swara_border"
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
                                fontSize = if (language == NaadLanguage.MR) 16.sp else 15.sp,
                                notationSystem = previewNotation
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // AC-3: Honest Provenance Labeling (clean single line)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = ext.secondaryInk,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.pianoProvenanceNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
            }
    }
}

@Composable
fun TaalBolGridCard(
    streamId: String,
    title: String,
    subtitle: String,
    matras: List<TaalMatra>,
    language: NaadLanguage,
    playbackState: PlaybackState,
    strings: NaadStrings,
    onPlayTaal: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onSelectNotation: ((NotationSystem) -> Unit)? = null
) {
    val ext = NaadTheme.colors
    val isThisPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
    var previewNotation by remember(streamId, notationSystem) { mutableStateOf(notationSystem) }

    ManuscriptCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = { if (isThisPlaying) onStop() else onPlayTaal() },
                    modifier = Modifier.testTag("play_taal_$streamId"),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isThisPlaying) ext.ink else MaterialTheme.colorScheme.primary,
                        contentColor = if (isThisPlaying) {
                            if (ext.isDarkCardTheme) ext.canvas else Color.White
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isThisPlaying) strings.stopPreview else strings.playPreview,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isThisPlaying) strings.stopPreview else strings.playPreview)
                }
            }

            if (matras.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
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

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matras.forEachIndexed { idx, matra ->
                    val isActive = isThisPlaying && playbackState.activeMatraIndex == idx
                    val cellBg = when {
                        isActive -> ext.activeNoteFill
                        matra.accentType == TaalAccent.SAM -> MaterialTheme.colorScheme.primaryContainer
                        matra.accentType == TaalAccent.KHAALI -> ext.slateContainer
                        else -> ext.tint
                    }
                    val cellText = if (isActive) MaterialTheme.colorScheme.onPrimary else ext.ink
                    val bolText = if (language == NaadLanguage.MR) matra.bolDevanagari else matra.bolRoman
                    val marker = formatTaalSign(
                        bhatkhandeSign = matra.vibhagMarker,
                        matraNumber = matra.matraNumber,
                        notationSystem = previewNotation,
                        language = language
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cellBg,
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) ext.activeNoteBorder else ext.hairline
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .width(64.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${matra.matraNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActive) cellText else ext.secondaryInk
                                )
                                Text(
                                    text = marker.ifBlank { "·" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) cellText else MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = bolText,
                                style = if (language == NaadLanguage.MR) {
                                    NaadScriptStyles.swaraPillDevanagari
                                } else {
                                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                },
                                color = cellText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.verifiedTaalAudioLabel,
                style = MaterialTheme.typography.bodySmall,
                color = ext.secondaryInk
            )
        }
    }
}

@Composable
fun MicRecorderControls(
    recordingState: RecordingState,
    strings: NaadStrings,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onAttachAudioUri: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = NaadTheme.colors
    val isMr = strings == com.example.ui.localization.stringsFor(NaadLanguage.MR)
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onStartRecording()
        } else {
            permissionDeniedNote = true
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && onAttachAudioUri != null) {
            val title = uri.lastPathSegment?.substringAfterLast('/') ?: "Audio_Attachment"
            onAttachAudioUri(uri.toString(), title)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (recordingState.isRecording) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        val secs = recordingState.elapsedMs / 1000
                        val timerText = String.format("%02d:%02d", secs / 60, secs % 60)
                        Text(
                            text = if (isMr) "रेकॉर्डिंग $timerText" else "Recording $timerText",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(ext.card)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(recordingState.amplitude.coerceIn(0.1f, 1f))
                                .height(8.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (recordingState.isRecording) {
                        onStopRecording()
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            onStartRecording()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mic_record_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (recordingState.isRecording) ext.ink else MaterialTheme.colorScheme.primary,
                    contentColor = if (recordingState.isRecording) {
                        if (ext.isDarkCardTheme) ext.canvas else Color.White
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                )
            ) {
                Icon(
                    imageVector = if (recordingState.isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = if (recordingState.isRecording) strings.stopRecording else strings.recordAudio,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (recordingState.isRecording) strings.stopRecording else strings.recordAudio)
            }

            if (onAttachAudioUri != null) {
                OutlinedButton(
                    onClick = { filePickerLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("attach_audio_file_button"),
                    border = BorderStroke(1.dp, ext.hairline)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = strings.importAudio,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.importAudio, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (permissionDeniedNote) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isMr) {
                    "तुमचा गायन रियाझ रेकॉर्ड करण्यासाठी मायक्रोफोन परवानगी आवश्यक आहे. तुम्ही अजूनही ऑडिओ फाइल जोडू शकता किंवा सेटिंग्जमध्ये परवानगी देऊ शकता."
                } else {
                    "Microphone permission is needed to record your vocal Riyaaz. You can still attach an audio file or grant permission in Settings."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        recordingState.errorMessage?.let { err ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

fun AbgmvLevelEntity.localizedName(language: NaadLanguage): String = when (language) {
    NaadLanguage.EN -> nameEn
    NaadLanguage.MR -> nameMr
}

fun CurriculumItemEntity.localizedTitle(language: NaadLanguage): String {
    val key = when (language) {
        NaadLanguage.EN -> "en"
        NaadLanguage.MR -> "mr"
    }
    val translated = CurriculumTranslationsCodec.decode(translationsJson)?.title?.get(key)
    return translated ?: when (language) {
        NaadLanguage.EN -> titleEn
        NaadLanguage.MR -> titleMr
    }
}

fun CurriculumItemEntity.localizedBody(language: NaadLanguage): String {
    val key = when (language) {
        NaadLanguage.EN -> "en"
        NaadLanguage.MR -> "mr"
    }
    val translated = CurriculumTranslationsCodec.decode(translationsJson)?.body?.get(key)
    return translated ?: when (language) {
        NaadLanguage.EN -> bodyEn
        NaadLanguage.MR -> bodyMr
    }
}
