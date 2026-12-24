package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.NotationParser
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedName
import com.example.ui.student.BandishComposition
import com.example.ui.student.BandishJsonCodec
import com.example.ui.student.BhatkhandeBandishCatalog
import com.example.ui.student.BhatkhandeCell
import com.example.ui.student.BhatkhandeSection
import com.example.ui.student.BhatkhandeSwaraGlyph
import com.example.ui.student.CompositionCategory
import com.example.ui.student.compositionCategory
import com.example.ui.student.formatTaalSign
import com.example.ui.student.inferBandishLaya
import com.example.ui.theme.NaadTheme

private data class MatraEditTarget(
    val compIndex: Int,
    val sectionIndex: Int,
    val avartanIndex: Int,
    val vibhagIndex: Int,
    val cellIndex: Int,
    val cell: BhatkhandeCell
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminRaagEditorDialog(
    raag: CurriculumItemEntity,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    notationSystem: NotationSystem,
    isSignedIn: Boolean,
    onDismiss: () -> Unit,
    onConfirmSave: (CurriculumItemEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val parsedMeta = remember(raag.id, raag.bodyEn, raag.thaatOrGroup) {
        parseRaagMetadata(raag.bodyEn, raag.thaatOrGroup)
    }

    var selectedTab by remember(raag.id) { mutableIntStateOf(0) } // 0: Raag Info, 1: Swaras, 2: Compositions

    var raagTitle by remember(raag.id) { mutableStateOf(raag.raagOrTopic.ifBlank { raag.titleEn }) }
    var selectedLevelOrder by remember(raag.id) { mutableIntStateOf(raag.levelOrder) }
    var selectedThaat by remember(raag.id) { mutableStateOf(parsedMeta.thaat) }
    var selectedVadi by remember(raag.id) { mutableStateOf(parsedMeta.vadi) }
    var selectedSamvadi by remember(raag.id) { mutableStateOf(parsedMeta.samvadi) }
    var selectedJaati by remember(raag.id) { mutableStateOf(parsedMeta.jaati) }
    var selectedTime by remember(raag.id) { mutableStateOf(parsedMeta.time) }
    var extraNotes by remember(raag.id) { mutableStateOf(parsedMeta.extraNotes) }

    var arohSwaras by remember(raag.id) { mutableStateOf(decodeSwaraPhrase(raag.arohTokens)) }
    var avrohSwaras by remember(raag.id) { mutableStateOf(decodeSwaraPhrase(raag.avrohTokens)) }
    var pakadSwaras by remember(raag.id) { mutableStateOf(decodeSwaraPhrase(raag.pakadTokens)) }
    var palteSwaras by remember(raag.id) { mutableStateOf(decodeSwaraPhrase(raag.palteTokens)) }

    // Load saved compositionsJson if present; otherwise seed from curated catalog so zero compositions are lost
    val initialCompositions = remember(raag.id, raag.compositionsJson) {
        val fromJson = if (raag.compositionsJson.isNotBlank()) {
            BandishJsonCodec.decode(raag.compositionsJson)
        } else {
            emptyList()
        }
        if (fromJson.isNotEmpty()) {
            fromJson
        } else {
            val fallbackPlay = NotationParser.parseSwaraTokens(raag.arohTokens)
            BhatkhandeBandishCatalog.curatedForRaag(raag.id, fallbackPlay)
        }
    }
    val compositions = remember(raag.id) { mutableStateListOf(*initialCompositions.toTypedArray()) }

    val expandedCategories = remember(raag.id) { mutableStateMapOf<CompositionCategory, Boolean>() }
    var expandedCompIndex by remember(raag.id) { mutableIntStateOf(-1) }
    var editingMatraTarget by remember { mutableStateOf<MatraEditTarget?>(null) }
    var showConfirmSave by remember { mutableStateOf(false) }

    val selectedLevelLabel = levels.firstOrNull { it.levelOrder == selectedLevelOrder }
        ?.let { "L${it.levelOrder}: ${it.localizedName(language).substringBefore(" (")}" }
        ?: "Level $selectedLevelOrder"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Edit Raag",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1
                                )
                                Text(
                                    text = raagTitle.ifBlank { raag.id },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, contentDescription = "Close editor")
                            }
                        },
                        actions = {
                            Button(
                                onClick = { showConfirmSave = true },
                                enabled = raagTitle.isNotBlank(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .testTag("admin_raag_save_button")
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Raag Info", maxLines = 1) },
                            modifier = Modifier.testTag("admin_raag_tab_info")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Swaras", maxLines = 1) },
                            modifier = Modifier.testTag("admin_raag_tab_swaras")
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Compositions", maxLines = 1) },
                            modifier = Modifier.testTag("admin_raag_tab_compositions")
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    // TAB 0: Raag Info (clean metadata dropdowns only)
                    0 -> {
                        item {
                            ManuscriptCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = raagTitle,
                                        onValueChange = { raagTitle = it },
                                        label = { Text("Raag Name *") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    RaagDropdownField(
                                        label = "Level",
                                        selectedLabel = selectedLevelLabel,
                                        options = levels.map {
                                            "L${it.levelOrder}: ${it.localizedName(language).substringBefore(" (")}"
                                        },
                                        onSelect = { chosen ->
                                            levels.firstOrNull {
                                                "L${it.levelOrder}: ${it.localizedName(language).substringBefore(" (")}" == chosen
                                            }?.let { selectedLevelOrder = it.levelOrder }
                                        },
                                        testTag = "admin_raag_level_dropdown"
                                    )
                                    RaagDropdownField(
                                        label = "Thaat",
                                        selectedLabel = selectedThaat,
                                        options = AdminRaagOptions.thaats,
                                        onSelect = { selectedThaat = it },
                                        testTag = "admin_raag_thaat_dropdown"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        RaagDropdownField(
                                            label = "Vadi",
                                            selectedLabel = selectedVadi,
                                            options = AdminRaagOptions.vadiSamvadiSwaras,
                                            onSelect = { selectedVadi = it },
                                            modifier = Modifier.weight(1f),
                                            testTag = "admin_raag_vadi_dropdown"
                                        )
                                        RaagDropdownField(
                                            label = "Samvadi",
                                            selectedLabel = selectedSamvadi,
                                            options = AdminRaagOptions.vadiSamvadiSwaras,
                                            onSelect = { selectedSamvadi = it },
                                            modifier = Modifier.weight(1f),
                                            testTag = "admin_raag_samvadi_dropdown"
                                        )
                                    }
                                    RaagDropdownField(
                                        label = "Jaati",
                                        selectedLabel = selectedJaati,
                                        options = AdminRaagOptions.jaatis,
                                        onSelect = { selectedJaati = it },
                                        testTag = "admin_raag_jaati_dropdown"
                                    )
                                    RaagDropdownField(
                                        label = "Time (Prahar)",
                                        selectedLabel = selectedTime,
                                        options = AdminRaagOptions.times,
                                        onSelect = { selectedTime = it },
                                        testTag = "admin_raag_time_dropdown"
                                    )
                                    OutlinedTextField(
                                        value = extraNotes,
                                        onValueChange = { extraNotes = it },
                                        label = { Text("Notes (optional)") },
                                        minLines = 1,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // TAB 1: Visual Swara Phrase Builders
                    1 -> {
                        item {
                            Text(
                                text = "Tap Edit on any phrase to add notes, komal/teevra forms, mandra/taar octaves, or comma pauses.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                        item {
                            AdminSwaraPhraseCard(
                                title = "Aroh (Ascent)",
                                subtitle = "Ascending scale notes",
                                swaras = arohSwaras,
                                notationSystem = notationSystem,
                                onChange = { arohSwaras = it },
                                testTagPrefix = "admin_aroh"
                            )
                        }
                        item {
                            AdminSwaraPhraseCard(
                                title = "Avroh (Descent)",
                                subtitle = "Descending scale notes",
                                swaras = avrohSwaras,
                                notationSystem = notationSystem,
                                onChange = { avrohSwaras = it },
                                testTagPrefix = "admin_avroh"
                            )
                        }
                        item {
                            AdminSwaraPhraseCard(
                                title = "Pakad (Signature Phrase)",
                                subtitle = "Use , Pause between phrases",
                                swaras = pakadSwaras,
                                notationSystem = notationSystem,
                                onChange = { pakadSwaras = it },
                                testTagPrefix = "admin_pakad"
                            )
                        }
                        item {
                            AdminSwaraPhraseCard(
                                title = "Palte / Alankar",
                                subtitle = "Practice note pattern",
                                swaras = palteSwaras,
                                notationSystem = notationSystem,
                                onChange = { palteSwaras = it },
                                testTagPrefix = "admin_palte"
                            )
                        }
                    }

                    // TAB 2: Compositions grouped in collapsible categories just like Student dashboard
                    2 -> {
                        item {
                            val indexedByCategory = compositions
                                .mapIndexed { idx, comp -> idx to comp }
                                .groupBy { (_, comp) -> comp.compositionCategory() }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                CompositionCategory.entries.forEach { category ->
                                    val entriesForCat = indexedByCategory[category].orEmpty()
                                    val isCatExpanded = expandedCategories[category] == true
                                    val catChevronRotation by animateFloatAsState(
                                        targetValue = if (isCatExpanded) 180f else 0f,
                                        label = "admin_cat_chevron_${category.name}"
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                val nextExpanded = !isCatExpanded
                                                expandedCategories[category] = nextExpanded
                                                if (!nextExpanded && entriesForCat.any { it.first == expandedCompIndex }) {
                                                    expandedCompIndex = -1
                                                }
                                            }
                                            .padding(horizontal = 4.dp, vertical = 10.dp)
                                            .testTag("admin_comp_cat_${category.name.lowercase()}"),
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
                                                color = if (entriesForCat.isNotEmpty() || isCatExpanded) {
                                                    ext.ink
                                                } else {
                                                    ext.secondaryInk
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            StatusBadge(
                                                label = "${entriesForCat.size}",
                                                containerColor = if (entriesForCat.isNotEmpty()) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    ext.tint
                                                },
                                                contentColor = if (entriesForCat.isNotEmpty()) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    ext.secondaryInk
                                                }
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = if (isCatExpanded) "Collapse" else "Expand",
                                            tint = if (entriesForCat.isNotEmpty() || isCatExpanded) {
                                                ext.ink
                                            } else {
                                                ext.secondaryInk
                                            },
                                            modifier = Modifier
                                                .size(22.dp)
                                                .rotate(catChevronRotation)
                                        )
                                    }

                                    AnimatedVisibility(
                                        visible = isCatExpanded,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp, bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            if (entriesForCat.isEmpty()) {
                                                ManuscriptCard {
                                                    Text(
                                                        text = "No ${category.labelEn} added for $raagTitle yet.",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = ext.secondaryInk,
                                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                                    )
                                                }
                                            } else {
                                                entriesForCat.forEach { (compIdx, comp) ->
                                                    AdminCollapsibleCompositionCard(
                                                        comp = comp,
                                                        compIdx = compIdx,
                                                        isExpanded = expandedCompIndex == compIdx,
                                                        notationSystem = notationSystem,
                                                        onToggleExpand = {
                                                            expandedCompIndex = if (expandedCompIndex == compIdx) -1 else compIdx
                                                        },
                                                        onUpdate = { updated -> compositions[compIdx] = updated },
                                                        onDelete = {
                                                            compositions.removeAt(compIdx)
                                                            if (expandedCompIndex == compIdx) expandedCompIndex = -1
                                                            else if (expandedCompIndex > compIdx) expandedCompIndex -= 1
                                                        },
                                                        onEditMatra = { target -> editingMatraTarget = target }
                                                    )
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    val next = createBlankComposition(
                                                        raagId = raag.id,
                                                        index = entriesForCat.size + 1,
                                                        category = category
                                                    )
                                                    compositions.add(next)
                                                    expandedCategories[category] = true
                                                    expandedCompIndex = compositions.lastIndex
                                                },
                                                border = BorderStroke(1.dp, ext.hairline),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("admin_add_${category.name.lowercase()}")
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Add ${category.labelEn}")
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = ext.hairline)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Per-Matra editor panel
    editingMatraTarget?.let { target ->
        MatraEditorDialog(
            cell = target.cell,
            notationSystem = notationSystem,
            onDismiss = { editingMatraTarget = null },
            onApply = { updatedCell ->
                val comp = compositions[target.compIndex]
                val updatedSections = comp.sections.toMutableList()
                val sec = updatedSections[target.sectionIndex]
                val updatedAvartans = sec.avartans.toMutableList()
                val av = updatedAvartans[target.avartanIndex]
                val updatedVibhags = av.vibhags.toMutableList()
                val vib = updatedVibhags[target.vibhagIndex].toMutableList()
                vib[target.cellIndex] = updatedCell
                updatedVibhags[target.vibhagIndex] = vib
                updatedAvartans[target.avartanIndex] = av.copy(vibhags = updatedVibhags)
                updatedSections[target.sectionIndex] = sec.copy(avartans = updatedAvartans)
                compositions[target.compIndex] = comp.copy(sections = updatedSections)
                editingMatraTarget = null
            }
        )
    }

    // Confirm before saving dialog
    if (showConfirmSave) {
        AlertDialog(
            onDismissRequest = { showConfirmSave = false },
            title = { Text("Confirm Raag Changes") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isSignedIn) {
                            "Publish these updates live to the shared library?"
                        } else {
                            "Save these updates locally on this device?"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.ink
                    )
                    HorizontalDivider(color = ext.hairline, modifier = Modifier.padding(vertical = 4.dp))
                    Text("• Raag: ${raagTitle.trim()}", style = MaterialTheme.typography.bodySmall)
                    Text("• Level: $selectedLevelLabel", style = MaterialTheme.typography.bodySmall)
                    Text("• Thaat: $selectedThaat", style = MaterialTheme.typography.bodySmall)
                    Text("• Vadi / Samvadi: $selectedVadi / $selectedSamvadi", style = MaterialTheme.typography.bodySmall)
                    Text("• Jaati: $selectedJaati", style = MaterialTheme.typography.bodySmall)
                    Text("• Time: $selectedTime", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "• Aroh / Avroh / Pakad / Palte: ${arohSwaras.size} / ${avrohSwaras.size} / ${pakadSwaras.count { !it.isRest }} / ${palteSwaras.size} notes",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("• Compositions saved: ${compositions.size}", style = MaterialTheme.typography.bodySmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSave = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanTitle = raagTitle.trim()
                        val updatedBodyEn = buildRaagBodyEn(
                            thaat = selectedThaat,
                            vadi = selectedVadi,
                            samvadi = selectedSamvadi,
                            jaati = selectedJaati,
                            time = selectedTime,
                            extraNotes = extraNotes
                        )
                        val encodedComps = BandishJsonCodec.encode(compositions.toList())
                        val updatedItem = raag.copy(
                            levelOrder = selectedLevelOrder,
                            raagOrTopic = cleanTitle,
                            thaatOrGroup = selectedThaat,
                            titleEn = "$cleanTitle — Aroh, Avroh, Pakad & Compositions",
                            bodyEn = updatedBodyEn,
                            arohTokens = encodeSwaraPhrase(arohSwaras, defaultDurationMs = 420),
                            avrohTokens = encodeSwaraPhrase(avrohSwaras, defaultDurationMs = 420),
                            pakadTokens = encodeSwaraPhrase(pakadSwaras, defaultDurationMs = 400),
                            palteTokens = encodeSwaraPhrase(palteSwaras, defaultDurationMs = 350),
                            compositionsJson = encodedComps,
                            contentVersion = raag.contentVersion + 1
                        )
                        showConfirmSave = false
                        onConfirmSave(updatedItem)
                    },
                    modifier = Modifier.testTag("admin_raag_confirm_save_button")
                ) {
                    Text(if (isSignedIn) "Confirm & Publish" else "Confirm & Save")
                }
            }
        )
    }
}

@Composable
private fun AdminCollapsibleCompositionCard(
    comp: BandishComposition,
    compIdx: Int,
    isExpanded: Boolean,
    notationSystem: NotationSystem,
    onToggleExpand: () -> Unit,
    onUpdate: (BandishComposition) -> Unit,
    onDelete: () -> Unit,
    onEditMatra: (MatraEditTarget) -> Unit
) {
    val ext = NaadTheme.colors
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "admin_comp_chevron_$compIdx"
    )

    ManuscriptCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleExpand)
                    .testTag("admin_comp_toggle_$compIdx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = comp.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${comp.formEn} · ${comp.taal} · ${comp.laya}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Delete composition",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = comp.title,
                        onValueChange = { onUpdate(comp.copy(title = it)) },
                        label = { Text("Composition Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RaagDropdownField(
                            label = "Form",
                            selectedLabel = comp.formEn,
                            options = AdminRaagOptions.forms.map { it.first },
                            onSelect = { formEn ->
                                val mr = AdminRaagOptions.forms.firstOrNull { it.first == formEn }?.second ?: formEn
                                onUpdate(comp.copy(formEn = formEn, formMr = mr))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        RaagDropdownField(
                            label = "Laya",
                            selectedLabel = comp.laya,
                            options = AdminRaagOptions.layas,
                            onSelect = { laya ->
                                onUpdate(comp.copy(laya = laya, layaTag = inferBandishLaya(laya)))
                            },
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    RaagDropdownField(
                        label = "Taal",
                        selectedLabel = comp.taal,
                        options = AdminRaagOptions.taalOptions.map { it.first },
                        onSelect = { taal -> onUpdate(comp.copy(taal = taal)) }
                    )

                    HorizontalDivider(color = ext.hairline)

                    Text(
                        text = "Tap any Matra cell to edit swara(s), notation, lyric, or taal sign:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )

                    comp.sections.forEachIndexed { secIdx, section ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    label = "${section.labelEn} (${section.avartans.size} line${if (section.avartans.size == 1) "" else "s"})",
                                    containerColor = ext.tint,
                                    contentColor = ext.ink
                                )
                                TextButton(
                                    onClick = {
                                        val newAv = createBlankAvartan(comp.taal, startMatra = 1)
                                        val updatedSec = section.copy(avartans = section.avartans + newAv)
                                        val updatedSections = comp.sections.toMutableList().apply { set(secIdx, updatedSec) }
                                        onUpdate(comp.copy(sections = updatedSections))
                                    }
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Line")
                                }
                            }

                            section.avartans.forEachIndexed { avIdx, avartan ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Line ${avIdx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryInk
                                    )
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
                                                                    onEditMatra(
                                                                        MatraEditTarget(
                                                                            compIndex = compIdx,
                                                                            sectionIndex = secIdx,
                                                                            avartanIndex = avIdx,
                                                                            vibhagIndex = vibIdx,
                                                                            cellIndex = cellIdx,
                                                                            cell = cell
                                                                        )
                                                                    )
                                                                }
                                                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                                                .testTag("admin_matra_${compIdx}_${secIdx}_${avIdx}_${vibIdx}_$cellIdx")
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
                                                                            language = NaadLanguage.EN,
                                                                            color = ext.ink,
                                                                            fontSize = 11.sp,
                                                                            notationSystem = notationSystem
                                                                        )
                                                                    }
                                                                }
                                                                Text(
                                                                    text = cell.lyricRoman.ifBlank { cell.lyricDevanagari },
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
                                                                    language = NaadLanguage.EN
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
                        }
                    }

                    if (comp.sections.none { it.labelEn.equals("Antara", ignoreCase = true) }) {
                        OutlinedButton(
                            onClick = {
                                val antara = BhatkhandeSection(
                                    labelEn = "Antara",
                                    labelMr = "अंतरा",
                                    avartans = listOf(createBlankAvartan(comp.taal, startMatra = 1))
                                )
                                onUpdate(comp.copy(sections = comp.sections + antara))
                            },
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Antara")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaagDropdownField(
    label: String,
    selectedLabel: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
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
                .let { base -> if (testTag != null) base.testTag(testTag) else base }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
