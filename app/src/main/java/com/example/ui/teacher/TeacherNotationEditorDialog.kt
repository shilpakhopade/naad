package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.PlaybackState
import com.example.audio.SwaraToken
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.admin.AdminRaagOptions
import com.example.ui.admin.MatraEditorDialog
import com.example.ui.admin.createBlankAvartan
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.student.BandishComposition
import com.example.ui.student.BhatkhandeAvartan
import com.example.ui.student.BhatkhandeCell
import com.example.ui.student.BhatkhandeSection
import com.example.ui.student.BhatkhandeSwara
import com.example.ui.student.BhatkhandeSwaraGlyph
import com.example.ui.student.buildPlaybackTokensForBandish
import com.example.ui.student.buildTokensForCell
import com.example.ui.student.compositionCategory
import com.example.ui.student.formatTaalSign
import com.example.ui.student.inferBandishLaya
import com.example.ui.theme.NaadTheme

private data class TeacherMatraTarget(
    val sectionIndex: Int,
    val avartanIndex: Int,
    val vibhagIndex: Int,
    val cellIndex: Int,
    val cell: BhatkhandeCell
)

/**
 * Converts a fast list of entered [BhatkhandeSwara] notes into taal-aligned [BhatkhandeAvartan] lines.
 */
internal fun swaraSequenceToAvartans(
    swaras: List<BhatkhandeSwara>,
    taalLabel: String
): List<BhatkhandeAvartan> {
    if (swaras.isEmpty()) return listOf(createBlankAvartan(taalLabel, 1))
    val totalBeats = when {
        taalLabel.contains("16") -> 16
        taalLabel.contains("14") -> 14
        taalLabel.contains("12") -> 12
        taalLabel.contains("10") -> 10
        taalLabel.contains("8") -> 8
        taalLabel.contains("7") -> 7
        taalLabel.contains("6") -> 6
        else -> 16
    }
    val vibhagChunks = when (totalBeats) {
        16 -> listOf(4, 4, 4, 4)
        14 -> listOf(5, 2, 3, 4)
        12 -> listOf(3, 3, 3, 3)
        10 -> listOf(2, 3, 2, 3)
        8 -> listOf(4, 4)
        7 -> listOf(3, 2, 2)
        6 -> listOf(3, 3)
        else -> listOf(4, 4, 4, 4)
    }
    val defaultSigns = when (totalBeats) {
        16 -> mapOf(1 to "×", 5 to "2", 9 to "0", 13 to "3")
        14 -> mapOf(1 to "×", 6 to "2", 8 to "0", 11 to "3")
        12 -> mapOf(1 to "×", 4 to "2", 7 to "0", 10 to "3")
        10 -> mapOf(1 to "×", 3 to "2", 6 to "0", 8 to "3")
        8 -> mapOf(1 to "×", 5 to "0")
        7 -> mapOf(1 to "3", 4 to "×", 6 to "2")
        6 -> mapOf(1 to "×", 4 to "0")
        else -> mapOf(1 to "×")
    }

    return swaras.chunked(totalBeats).map { chunk ->
        val padded = chunk + List((totalBeats - chunk.size).coerceAtLeast(0)) {
            BhatkhandeSwara("–", "–", isSustain = true)
        }
        val cells = padded.mapIndexed { idx, sw ->
            val m = idx + 1
            BhatkhandeCell(
                matra = m,
                notes = listOf(sw),
                lyricDevanagari = "",
                lyricRoman = "",
                taalSign = defaultSigns[m].orEmpty()
            )
        }
        val vibhags = mutableListOf<List<BhatkhandeCell>>()
        var offset = 0
        vibhagChunks.forEach { size ->
            if (offset < cells.size) {
                vibhags.add(cells.subList(offset, minOf(offset + size, cells.size)))
                offset += size
            }
        }
        BhatkhandeAvartan(vibhags)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TeacherCompositionEditorDialog(
    initialComposition: BandishComposition,
    raagTitle: String,
    language: NaadLanguage,
    notationSystem: NotationSystem,
    playbackState: PlaybackState,
    showSharingSelector: Boolean,
    initialSharingTier: String = "GROUP",
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (composition: BandishComposition, sharingTier: String) -> Unit,
    onShareWhatsApp: ((composition: BandishComposition) -> Unit)? = null
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR

    var comp by remember(initialComposition.id) { mutableStateOf(initialComposition) }
    var sharingTier by remember(initialComposition.id) { mutableStateOf(initialSharingTier) }
    var editingMatra by remember { mutableStateOf<TeacherMatraTarget?>(null) }
    var quickPhraseSectionIdx by remember { mutableStateOf<Int?>(null) }

    val previewStreamId = "teacher_preview_${comp.id}"
    val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == previewStreamId

    Dialog(
        onDismissRequest = {
            onStopAudio()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = if (isMr) "स्वरलिपी व रचना संपादक" else "Composition & Notation Editor",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = raagTitle.ifBlank { comp.localizedTitle(language) },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            onStopAudio()
                            onDismiss()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isMr) "बंद करा" else "Close editor"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (isPlaying) {
                                    onStopAudio()
                                } else {
                                    val tokens = buildPlaybackTokensForBandish(
                                        bandish = comp,
                                        bpm = comp.compositionCategory().defaultBpm,
                                        includeTablaCue = true
                                    )
                                    if (tokens.isNotEmpty()) {
                                        onPlaySwaraTokens(previewStreamId, tokens, true)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("teacher_editor_preview_audio_btn")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (isMr) "स्वरलिपी ऐका" else "Preview notation audio",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (onShareWhatsApp != null) {
                            WhatsAppShareIconButton(
                                contentDescription = if (isMr) "WhatsApp वर पाठवा" else "Share on WhatsApp",
                                onClick = {
                                    onStopAudio()
                                    onShareWhatsApp(comp)
                                },
                                modifier = Modifier.testTag("teacher_editor_whatsapp_btn")
                            )
                        }
                        Button(
                            onClick = {
                                onStopAudio()
                                onSave(comp, sharingTier)
                            },
                            enabled = comp.title.trim().isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .heightIn(min = 48.dp)
                                .testTag("teacher_comp_save_btn")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isMr) "जतन करा" else "Save")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Metadata card
                item {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = if (isMr) comp.titleMr.ifBlank { comp.title } else comp.title,
                                onValueChange = { updated ->
                                    comp = if (isMr) {
                                        comp.copy(titleMr = updated, title = comp.title.ifBlank { updated })
                                    } else {
                                        comp.copy(title = updated)
                                    }
                                },
                                label = { Text(if (isMr) "रचनेचे / आलाप-तानाचे शीर्षक *" else "Title *") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("teacher_comp_title_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TeacherDropdownField(
                                    label = if (isMr) "प्रकार" else "Form",
                                    selectedLabel = AdminRaagOptions.formLabel(comp.formEn, comp.formMr, language),
                                    options = AdminRaagOptions.forms.map { it.first },
                                    optionLabel = { en -> AdminRaagOptions.formLabel(en, "", language) },
                                    onSelect = { formEn ->
                                        val mr = AdminRaagOptions.forms.firstOrNull { it.first == formEn }?.second ?: formEn
                                        comp = comp.copy(formEn = formEn, formMr = mr)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                TeacherDropdownField(
                                    label = if (isMr) "लय" else "Laya",
                                    selectedLabel = AdminRaagOptions.layaLabel(comp.laya, language),
                                    options = AdminRaagOptions.layas,
                                    optionLabel = { AdminRaagOptions.layaLabel(it, language) },
                                    onSelect = { laya ->
                                        comp = comp.copy(laya = laya, layaTag = inferBandishLaya(laya))
                                    },
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            TeacherDropdownField(
                                label = if (isMr) "ताल" else "Taal",
                                selectedLabel = AdminRaagOptions.taalLabel(comp.taal, language),
                                options = AdminRaagOptions.taalOptions.map { it.first },
                                optionLabel = { AdminRaagOptions.taalLabel(it, language) },
                                onSelect = { taal -> comp = comp.copy(taal = taal) }
                            )

                            OutlinedTextField(
                                value = if (isMr) comp.lyricsDevanagari.ifBlank { comp.lyricsRoman } else comp.lyricsRoman,
                                onValueChange = { txt ->
                                    comp = if (isMr) comp.copy(lyricsDevanagari = txt) else comp.copy(lyricsRoman = txt)
                                },
                                label = { Text(if (isMr) "बोल / साहित्य (ऐच्छिक)" else "Bandish Lyrics (optional)") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )

                            ContentPhotoPickerCard(
                                photoUri = comp.photoUri,
                                isMr = isMr,
                                onPhotoSelected = { path -> comp = comp.copy(photoUri = path) },
                                onRemovePhoto = { comp = comp.copy(photoUri = "") },
                                testTagPrefix = "teacher_comp_photo"
                            )

                            if (showSharingSelector) {
                                HorizontalDivider(color = ext.hairline)
                                Text(
                                    text = if (isMr) "कोणासाठी प्रकाशित करायचे" else "Visibility",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.secondaryInk
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val tiers = if (isMr) {
                                        listOf("GROUP" to "माझे विद्यार्थी", "ONLY_ME" to "फक्त मी", "PUBLIC_PENDING" to "सार्वजनिक ग्रंथालय")
                                    } else {
                                        listOf("GROUP" to "My Students", "ONLY_ME" to "Only Me", "PUBLIC_PENDING" to "Public Library Review")
                                    }
                                    tiers.forEach { (tier, label) ->
                                        FilterChip(
                                            selected = sharingTier == tier,
                                            onClick = { sharingTier = tier },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Section Add Bar (Sthayi, Antara, Alaap, Taan)
                item {
                    ManuscriptCard(useParchmentTint = true) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isMr) "विभाग जोडा (आलाप / तान / बंदिश)" else "Add Section (Alaap / Taan / Bandish)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink
                            )
                            Text(
                                text = if (isMr) {
                                    "प्रत्येक मात्रेवर टॅप करून स्वर संपादित करा किंवा 'जलद स्वर ओळ जोडा' वापरा."
                                } else {
                                    "Tap any Matra cell to edit swaras, or use Quick Swara Line inside a section."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val quickSections = listOf(
                                    "Alaap" to "आलाप",
                                    "Taan" to "तान",
                                    "Sthayi" to "स्थायी",
                                    "Antara" to "अंतरा",
                                    "Sanchari" to "संचारी"
                                )
                                quickSections.forEach { (en, mr) ->
                                    OutlinedButton(
                                        onClick = {
                                            val newSec = BhatkhandeSection(
                                                labelEn = en,
                                                labelMr = mr,
                                                avartans = listOf(createBlankAvartan(comp.taal, startMatra = 1))
                                            )
                                            comp = comp.copy(sections = comp.sections + newSec)
                                        },
                                        border = BorderStroke(1.dp, ext.hairline),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("teacher_add_sec_${en.lowercase()}")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isMr) mr else en)
                                    }
                                }
                            }
                        }
                    }
                }

                // Editable Notation Sections
                comp.sections.forEachIndexed { secIdx, section ->
                    item(key = "sec_${secIdx}_${section.labelEn}") {
                        ManuscriptCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        label = if (isMr) {
                                            "${section.labelMr.ifBlank { section.labelEn }} (${section.avartans.size})"
                                        } else {
                                            "${section.labelEn} (${section.avartans.size})"
                                        },
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = { quickPhraseSectionIdx = secIdx },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("teacher_quick_swara_sec_$secIdx")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isMr) "जलद स्वर ओळ" else "Quick Swara Line")
                                        }
                                        if (comp.sections.size > 1) {
                                            IconButton(
                                                onClick = {
                                                    val updated = comp.sections.toMutableList().apply { removeAt(secIdx) }
                                                    comp = comp.copy(sections = updated)
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = if (isMr) "विभाग हटवा" else "Remove section",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                section.avartans.forEachIndexed { avIdx, avartan ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isMr) "ओळ ${avIdx + 1}" else "Line ${avIdx + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.secondaryInk
                                            )
                                            if (section.avartans.size > 1) {
                                                TextButton(
                                                    onClick = {
                                                        val updatedAvs = section.avartans.toMutableList().apply { removeAt(avIdx) }
                                                        val updatedSecs = comp.sections.toMutableList().apply {
                                                            set(secIdx, section.copy(avartans = updatedAvs))
                                                        }
                                                        comp = comp.copy(sections = updatedSecs)
                                                    },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Text(
                                                        if (isMr) "ओळ काढा" else "Remove Line",
                                                        color = MaterialTheme.colorScheme.error,
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            avartan.vibhags.forEachIndexed { vibIdx, vibhag ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, ext.hairline)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(4.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        vibhag.forEachIndexed { cellIdx, cell ->
                                                            Surface(
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = ext.tint.copy(alpha = 0.55f),
                                                                modifier = Modifier
                                                                    .minimumInteractiveComponentSize()
                                                                    .widthIn(min = 48.dp)
                                                                    .heightIn(min = 66.dp)
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .clickable {
                                                                        editingMatra = TeacherMatraTarget(
                                                                            sectionIndex = secIdx,
                                                                            avartanIndex = avIdx,
                                                                            vibhagIndex = vibIdx,
                                                                            cellIndex = cellIdx,
                                                                            cell = cell
                                                                        )
                                                                    }
                                                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                                                    .testTag("teacher_matra_${secIdx}_${avIdx}_${vibIdx}_$cellIdx")
                                                            ) {
                                                                Column(
                                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                                                ) {
                                                                    Text(
                                                                        text = "${cell.matra}",
                                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                                        color = ext.secondaryInk
                                                                    )
                                                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                                        cell.notes.forEach { sw ->
                                                                            BhatkhandeSwaraGlyph(
                                                                                swara = sw,
                                                                                language = language,
                                                                                color = ext.ink,
                                                                                fontSize = 11.sp,
                                                                                notationSystem = notationSystem
                                                                            )
                                                                        }
                                                                    }
                                                                    Text(
                                                                        text = if (isMr) {
                                                                            cell.lyricDevanagari.ifBlank { cell.lyricRoman }
                                                                        } else {
                                                                            cell.lyricRoman.ifBlank { cell.lyricDevanagari }
                                                                        },
                                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                                        color = ext.secondaryInk,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        textAlign = TextAlign.Center
                                                                    )
                                                                    val sign = formatTaalSign(
                                                                        bhatkhandeSign = cell.taalSign,
                                                                        matraNumber = cell.matra,
                                                                        notationSystem = notationSystem,
                                                                        language = language
                                                                    )
                                                                    if (sign.isNotBlank()) {
                                                                        Text(
                                                                            text = sign,
                                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                                fontSize = 10.sp,
                                                                                fontWeight = FontWeight.Bold
                                                                            ),
                                                                            color = MaterialTheme.colorScheme.primary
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
                                }

                                OutlinedButton(
                                    onClick = {
                                        val newAv = createBlankAvartan(comp.taal, startMatra = 1)
                                        val updatedSec = section.copy(avartans = section.avartans + newAv)
                                        val updatedSecs = comp.sections.toMutableList().apply { set(secIdx, updatedSec) }
                                        comp = comp.copy(sections = updatedSecs)
                                    },
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isMr) "रिकामी ओळ जोडा" else "Add Blank Line")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingMatra?.let { target ->
        MatraEditorDialog(
            cell = target.cell,
            notationSystem = notationSystem,
            language = language,
            onDismiss = { editingMatra = null },
            onApply = { updatedCell ->
                val updatedSecs = comp.sections.toMutableList()
                val sec = updatedSecs[target.sectionIndex]
                val updatedAvs = sec.avartans.toMutableList()
                val av = updatedAvs[target.avartanIndex]
                val updatedVibs = av.vibhags.toMutableList()
                val vib = updatedVibs[target.vibhagIndex].toMutableList()
                vib[target.cellIndex] = updatedCell
                updatedVibs[target.vibhagIndex] = vib
                updatedAvs[target.avartanIndex] = av.copy(vibhags = updatedVibs)
                updatedSecs[target.sectionIndex] = sec.copy(avartans = updatedAvs)
                comp = comp.copy(sections = updatedSecs)
                editingMatra = null
            }
        )
    }

    quickPhraseSectionIdx?.let { secIdx ->
        val section = comp.sections.getOrNull(secIdx)
        if (section != null) {
            QuickSwaraLineDialog(
                sectionLabel = if (isMr) section.labelMr.ifBlank { section.labelEn } else section.labelEn,
                language = language,
                notationSystem = notationSystem,
                playbackState = playbackState,
                onPlaySwaraTokens = onPlaySwaraTokens,
                onStopAudio = onStopAudio,
                onDismiss = {
                    onStopAudio()
                    quickPhraseSectionIdx = null
                },
                onAppendSwaras = { swaras ->
                    onStopAudio()
                    val generatedAvartans = swaraSequenceToAvartans(swaras, comp.taal)
                    val updatedSecs = comp.sections.toMutableList()
                    updatedSecs[secIdx] = section.copy(avartans = section.avartans + generatedAvartans)
                    comp = comp.copy(sections = updatedSecs)
                    quickPhraseSectionIdx = null
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickSwaraLineDialog(
    sectionLabel: String,
    language: NaadLanguage,
    notationSystem: NotationSystem,
    playbackState: PlaybackState,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onDismiss: () -> Unit,
    onAppendSwaras: (List<BhatkhandeSwara>) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val swaras = remember { mutableStateListOf<BhatkhandeSwara>() }
    var selectedOctave by remember { mutableIntStateOf(0) }
    var modifierKind by remember { mutableIntStateOf(0) }
    val previewId = "teacher_quick_phrase_preview"
    val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == previewId

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = if (isMr) "$sectionLabel — जलद स्वर ओळ जोडा" else "$sectionLabel — Quick Swara Line",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ext.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.tint,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (swaras.isEmpty()) {
                        Text(
                            text = if (isMr) "स्वरलिपी तयार करण्यासाठी खालील स्वर टॅप करा." else "Tap swaras below to compose your Alaap, Taan, or Bandish phrase.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk,
                            modifier = Modifier.padding(12.dp)
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            swaras.forEachIndexed { idx, sw ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.hairline),
                                    onClick = { swaras.removeAt(idx) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        BhatkhandeSwaraGlyph(
                                            swara = sw,
                                            language = language,
                                            color = ext.ink,
                                            fontSize = 14.sp,
                                            notationSystem = notationSystem
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = if (isMr) "स्वर काढा" else "Remove swara",
                                            tint = ext.secondaryInk,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isPlaying) {
                                onStopAudio()
                            } else {
                                var prevSemi = 0
                                val tokens = swaras.flatMapIndexed { idx, sw ->
                                    val cell = BhatkhandeCell(matra = idx + 1, notes = listOf(sw), lyricDevanagari = "", lyricRoman = "", taalSign = "")
                                    val (cellTokens, nextSemi) = buildTokensForCell(cell, prevSemi, 360, idx, false)
                                    prevSemi = nextSemi
                                    cellTokens
                                }
                                if (tokens.isNotEmpty()) {
                                    onPlaySwaraTokens(previewId, tokens, false)
                                }
                            }
                        },
                        enabled = swaras.isNotEmpty(),
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPlaying) (if (isMr) "थांबवा" else "Stop") else (if (isMr) "ऐका" else "Listen"))
                    }
                    Row {
                        TextButton(
                            onClick = { if (swaras.isNotEmpty()) swaras.removeAt(swaras.lastIndex) },
                            enabled = swaras.isNotEmpty(),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isMr) "मागे" else "Undo")
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val octaveOptions = if (isMr) {
                        listOf(-1 to "मंद्र (.)", 0 to "मध्य", 1 to "तार (')")
                    } else {
                        listOf(-1 to "Mandra (.)", 0 to "Madhya", 1 to "Taar (')")
                    }
                    octaveOptions.forEach { (oct, label) ->
                        FilterChip(
                            selected = selectedOctave == oct,
                            onClick = { selectedOctave = oct },
                            label = { Text(label) }
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val altOptions = if (isMr) {
                        listOf(0 to "शुद्ध", 1 to "कोमल", 2 to "तीव्र म")
                    } else {
                        listOf(0 to "Shuddha", 1 to "Komal", 2 to "Teevra Ma")
                    }
                    altOptions.forEach { (kind, label) ->
                        FilterChip(
                            selected = modifierKind == kind,
                            onClick = { modifierKind = kind },
                            label = { Text(label) }
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminRaagOptions.baseSwaras.forEach { (en, mr) ->
                        val isKomal = modifierKind == 1 && en in setOf("Re", "Ga", "Dha", "Ni")
                        val isTeevra = modifierKind == 2 && en == "Ma"
                        OutlinedButton(
                            onClick = {
                                swaras.add(
                                    BhatkhandeSwara(
                                        glyphMr = mr,
                                        glyphEn = en,
                                        isKomal = isKomal,
                                        isTeevra = isTeevra,
                                        octave = selectedOctave
                                    )
                                )
                            },
                            border = BorderStroke(1.dp, ext.hairline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quick_phrase_${en.lowercase()}")
                        ) {
                            Text(
                                text = if (isMr) {
                                    when {
                                        isKomal -> "$mr॒"
                                        isTeevra -> "$mr॑"
                                        else -> mr
                                    }
                                } else {
                                    when {
                                        isKomal -> en.lowercase()
                                        isTeevra -> "Ma'"
                                        else -> en
                                    }
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { swaras.add(BhatkhandeSwara("–", "–", isSustain = true)) },
                        border = BorderStroke(1.dp, ext.hairline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(if (isMr) "– लंबवा" else "– Sustain")
                    }

                    OutlinedButton(
                        onClick = { swaras.add(BhatkhandeSwara(",", ",", isRest = true)) },
                        border = BorderStroke(1.dp, ext.hairline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(if (isMr) ", विराम" else ", Pause")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = { onAppendSwaras(swaras.toList()) },
                enabled = swaras.isNotEmpty(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("quick_phrase_append_btn")
            ) {
                Text(if (isMr) "ओळ जोडा" else "Append Line")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TeacherDropdownField(
    label: String,
    selectedLabel: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (String) -> String = { it }
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(optionLabel(opt)) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}
