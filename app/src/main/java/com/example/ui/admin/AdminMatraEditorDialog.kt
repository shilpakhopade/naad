package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.student.BhatkhandeCell
import com.example.ui.student.BhatkhandeSwara
import com.example.ui.student.BhatkhandeSwaraGlyph
import com.example.ui.theme.NaadTheme

/**
 * Editable modal panel opened when Admin taps any single Matra cell inside a composition.
 * Lets Admin add/remove swara(s), set komal/teevra/octave/blank/pause, toggle meend,
 * edit Roman/Devanagari lyrics, choose taal sign, and update matra number.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun MatraEditorDialog(
    cell: BhatkhandeCell,
    notationSystem: NotationSystem,
    onDismiss: () -> Unit,
    onApply: (BhatkhandeCell) -> Unit,
    language: NaadLanguage = NaadLanguage.EN
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val notes = remember(cell) { mutableStateListOf(*cell.notes.toTypedArray()) }
    var matraText by remember(cell) { mutableStateOf(cell.matra.toString()) }
    var lyricRoman by remember(cell) { mutableStateOf(cell.lyricRoman) }
    var lyricDevanagari by remember(cell) { mutableStateOf(cell.lyricDevanagari) }
    var taalSign by remember(cell) { mutableStateOf(cell.taalSign) }
    var taalMenuExpanded by remember { mutableStateOf(false) }
    var isMeend by remember(cell) { mutableStateOf(cell.isMeend) }

    // Swara builder modifiers
    var selectedOctave by remember { mutableIntStateOf(0) } // -1 mandra, 0 madhya, +1 taar
    var modifierKind by remember { mutableIntStateOf(0) }   // 0 shuddha, 1 komal, 2 teevra

    val currentSignLabel = AdminRaagOptions.taalSignLabel(taalSign, language)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isMr) "मात्रा ${cell.matra} संपादित करा" else "Edit Matra ${cell.matra}",
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.ink
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = if (isMr) "बंद करा" else "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live preview of swara(s) inside this beat
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.tint,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMr) {
                                    "या मात्रेतील स्वर (${notes.size})"
                                } else {
                                    "Swara(s) in this beat (${notes.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.ink
                            )
                            TextButton(
                                onClick = { if (notes.isNotEmpty()) notes.removeAt(notes.lastIndex) },
                                enabled = notes.isNotEmpty()
                            ) {
                                Icon(Icons.Filled.Backspace, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "मागे" else "Undo")
                            }
                        }

                        if (notes.isEmpty()) {
                            Text(
                                text = if (isMr) {
                                    "कोणताही स्वर जोडलेला नाही (जतन करताना – मागील स्वर कायम ठेवला जाईल)."
                                } else {
                                    "No swara added (defaults to – repeat previous on apply)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                notes.forEachIndexed { idx, swara ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, ext.hairline),
                                        onClick = { notes.removeAt(idx) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            BhatkhandeSwaraGlyph(
                                                swara = swara,
                                                language = language,
                                                color = ext.ink,
                                                fontSize = 14.sp,
                                                notationSystem = notationSystem
                                            )
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = if (isMr) "स्वर काढा" else "Remove swara",
                                                tint = ext.secondaryInk,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Octave selector
                Text(if (isMr) "सप्तक" else "Octave", style = MaterialTheme.typography.labelLarge, color = ext.ink)
                val octaveOptions = if (isMr) {
                    listOf(-1 to "मंद्र (.)", 0 to "मध्य", 1 to "तार (')")
                } else {
                    listOf(-1 to "Mandra (.)", 0 to "Madhya", 1 to "Taar (')")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    octaveOptions.forEach { (oct, label) ->
                        FilterChip(
                            selected = selectedOctave == oct,
                            onClick = { selectedOctave = oct },
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }

                // Swara alteration selector
                Text(if (isMr) "स्वराचा प्रकार" else "Swara Form", style = MaterialTheme.typography.labelLarge, color = ext.ink)
                val alterationOptions = if (isMr) {
                    listOf(0 to "शुद्ध", 1 to "कोमल", 2 to "तीव्र म")
                } else {
                    listOf(0 to "Shuddha", 1 to "Komal", 2 to "Teevra Ma")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    alterationOptions.forEach { (kind, label) ->
                        FilterChip(
                            selected = modifierKind == kind,
                            onClick = { modifierKind = kind },
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }

                // Tap to add swara buttons
                Text(
                    if (isMr) "स्वर जोडा (जोडण्यासाठी टॅप करा)" else "Add Swara (tap to append)",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.ink
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminRaagOptions.baseSwaras.forEach { (en, mr) ->
                        val komalAllowed = en in setOf("Re", "Ga", "Dha", "Ni")
                        val teevraAllowed = en == "Ma"
                        val isKomal = modifierKind == 1 && komalAllowed
                        val isTeevra = modifierKind == 2 && teevraAllowed
                        OutlinedButton(
                            onClick = {
                                // Replace placeholder blank automatically when adding the first real note
                                if (notes.size == 1 && notes[0].isSustain) {
                                    notes.clear()
                                }
                                notes.add(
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
                            modifier = Modifier.testTag("matra_add_swara_${en.lowercase()}")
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

                    // Repeat previous / Blank (`–`)
                    OutlinedButton(
                        onClick = {
                            if (notes.size == 1 && notes[0].isRest) notes.clear()
                            notes.add(BhatkhandeSwara("–", "–", isSustain = true))
                        },
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.testTag("matra_add_blank")
                    ) {
                        Text(if (isMr) "– (लंबवणे)" else "– (Repeat)")
                    }

                    // Comma pause (`,`)
                    OutlinedButton(
                        onClick = {
                            notes.clear()
                            notes.add(BhatkhandeSwara(",", ",", isRest = true))
                        },
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.testTag("matra_add_pause")
                    ) {
                        Text(if (isMr) ", (विराम)" else ", (Pause)")
                    }
                }

                HorizontalDivider(color = ext.hairline)

                // Meend toggle (only meaningful when >1 note)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isMr) "मींड (कंस चिन्ह)" else "Meend (glide arc)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.ink
                        )
                        Text(
                            if (isMr) {
                                "या मात्रेतील अनेक स्वरांवर जोड कंस दाखवतो"
                            } else {
                                "Draws upper glide arc across multiple notes in this beat"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                    }
                    Switch(checked = isMeend, onCheckedChange = { isMeend = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = matraText,
                        onValueChange = { input -> matraText = input.filter { it.isDigit() }.take(2) },
                        label = { Text(if (isMr) "मात्रा क्र." else "Matra #") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.42f)
                    )
                    ExposedDropdownMenuBox(
                        expanded = taalMenuExpanded,
                        onExpandedChange = { taalMenuExpanded = it },
                        modifier = Modifier.weight(0.58f)
                    ) {
                        OutlinedTextField(
                            value = currentSignLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isMr) "ताल चिन्ह" else "Taal Sign") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = taalMenuExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = taalMenuExpanded,
                            onDismissRequest = { taalMenuExpanded = false }
                        ) {
                            AdminRaagOptions.taalSigns.forEach { (value, _) ->
                                DropdownMenuItem(
                                    text = { Text(AdminRaagOptions.taalSignLabel(value, language)) },
                                    onClick = {
                                        taalSign = value
                                        taalMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = lyricRoman,
                    onValueChange = { lyricRoman = it },
                    label = { Text(if (isMr) "बोल (इंग्रजी / रोमन)" else "Lyric (English / Roman)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("matra_lyric_en_input")
                )
                OutlinedTextField(
                    value = lyricDevanagari,
                    onValueChange = { lyricDevanagari = it },
                    label = { Text(if (isMr) "बोल (देवनागरी, ऐच्छिक)" else "Lyric (Devanagari, optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        notes.clear()
                        lyricRoman = ""
                        lyricDevanagari = ""
                        isMeend = false
                    }
                ) {
                    Text(if (isMr) "साफ करा" else "Clear")
                }
                TextButton(onClick = onDismiss) {
                    Text(if (isMr) "रद्द करा" else "Cancel")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeMatra = matraText.toIntOrNull()?.coerceIn(1, 64) ?: cell.matra
                    val safeNotes = notes.toList().ifEmpty {
                        listOf(BhatkhandeSwara("–", "–", isSustain = true))
                    }
                    onApply(
                        cell.copy(
                            matra = safeMatra,
                            notes = safeNotes,
                            lyricRoman = lyricRoman.trim(),
                            lyricDevanagari = lyricDevanagari.trim(),
                            taalSign = taalSign,
                            isMeend = isMeend && safeNotes.size > 1
                        )
                    )
                },
                modifier = Modifier.testTag("matra_apply_button")
            ) {
                Text(if (isMr) "लागू करा" else "Apply")
            }
        }
    )
}
