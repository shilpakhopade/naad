package com.example.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.ui.components.localizedName
import com.example.data.local.CurriculumTranslationsCodec
import com.example.ui.theme.NaadTheme

/**
 * Clean modal editor for THEORY, TAALS, and CHARTS items with a Level dropdown
 * and a confirmation step before saving.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminItemEditorDialog(
    existingItem: CurriculumItemEntity?,
    pillar: String,
    defaultLevelOrder: Int,
    levels: List<AbgmvLevelEntity>,
    language: NaadLanguage,
    isSignedIn: Boolean,
    onDismiss: () -> Unit,
    onConfirmSave: (CurriculumItemEntity) -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val pillarLabel = AdminRaagOptions.pillarSingularLabel(pillar, language)
    var levelOrder by remember(existingItem) { mutableIntStateOf(existingItem?.levelOrder ?: defaultLevelOrder) }
    var levelMenuExpanded by remember { mutableStateOf(false) }
    var titleEn by remember(existingItem) { mutableStateOf(existingItem?.titleEn.orEmpty()) }
    var titleMr by remember(existingItem) { mutableStateOf(existingItem?.titleMr.orEmpty()) }
    var bodyEn by remember(existingItem) { mutableStateOf(existingItem?.bodyEn.orEmpty()) }
    var bodyMr by remember(existingItem) { mutableStateOf(existingItem?.bodyMr.orEmpty()) }
    var taalBeats by remember(existingItem) {
        mutableStateOf(
            if ((existingItem?.taalBeatsPerCycle ?: 0) > 0) existingItem!!.taalBeatsPerCycle.toString() else ""
        )
    }
    var taalBolGrid by remember(existingItem) { mutableStateOf(existingItem?.taalBolGrid.orEmpty()) }
    var sourceId by remember(existingItem) {
        mutableStateOf(existingItem?.sourceId ?: "ABGMV-L$defaultLevelOrder-CUSTOM")
    }
    var showConfirm by remember { mutableStateOf(false) }

    val selectedLevelLabel = levels.firstOrNull { it.levelOrder == levelOrder }
        ?.let { "L${it.levelOrder}: ${it.localizedName(language).substringBefore(" (")}" }
        ?: if (isMr) "स्तर $levelOrder" else "Level $levelOrder"

    if (!showConfirm) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = if (existingItem != null) {
                        if (isMr) "$pillarLabel संपादित करा" else "Edit $pillarLabel"
                    } else {
                        if (isMr) "$pillarLabel जोडा" else "Add $pillarLabel"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = levelMenuExpanded,
                        onExpandedChange = { levelMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedLevelLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isMr) "स्तर" else "Level") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelMenuExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = levelMenuExpanded,
                            onDismissRequest = { levelMenuExpanded = false }
                        ) {
                            levels.forEach { lvl ->
                                DropdownMenuItem(
                                    text = {
                                        val prefix = if (isMr) "स्तर ${com.example.ui.student.toDevanagariDigits(lvl.levelOrder.toString())}" else "L${lvl.levelOrder}"
                                        Text("$prefix: ${lvl.localizedName(language).substringBefore(" (")}")
                                    },
                                    onClick = {
                                        levelOrder = lvl.levelOrder
                                        levelMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = { Text(if (isMr) "शीर्षक (इंग्रजी) *" else "Title (English) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = titleMr,
                        onValueChange = { titleMr = it },
                        label = { Text(if (isMr) "शीर्षक (मराठी, ऐच्छिक)" else "Title (Marathi, optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bodyEn,
                        onValueChange = { bodyEn = it },
                        label = { Text(if (isMr) "मजकूर (इंग्रजी) *" else "Content (English) *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bodyMr,
                        onValueChange = { bodyMr = it },
                        label = { Text(if (isMr) "मजकूर (मराठी, ऐच्छिक)" else "Content (Marathi, optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pillar == "TAALS") {
                        OutlinedTextField(
                            value = taalBeats,
                            onValueChange = { input -> taalBeats = input.filter { it.isDigit() } },
                            label = { Text(if (isMr) "प्रत्येक आवर्तनातील मात्रा" else "Beats per cycle") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = taalBolGrid,
                            onValueChange = { taalBolGrid = it },
                            label = { Text(if (isMr) "बोल तक्ता" else "Bol Grid") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = sourceId,
                        onValueChange = { sourceId = it },
                        label = { Text(if (isMr) "स्रोत आयडी" else "Source ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(if (isMr) "रद्द करा" else "Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = { showConfirm = true },
                    enabled = titleEn.isNotBlank() && bodyEn.isNotBlank(),
                    modifier = Modifier.testTag("admin_item_review_save_button")
                ) {
                    Text(if (isMr) "जतन करा" else "Save")
                }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text(if (isMr) "बदल निश्चित करा" else "Confirm Changes") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isSignedIn) {
                            if (isMr) {
                                "हे बदल थेट सामायिक ग्रंथालयात प्रकाशित करायचे का?"
                            } else {
                                "Publish these updates live to the shared library?"
                            }
                        } else {
                            if (isMr) {
                                "हे बदल या डिव्हाइसवर स्थानिक पातळीवर जतन करायचे का?"
                            } else {
                                "Save these updates locally on this device?"
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.ink
                    )
                    HorizontalDivider(color = ext.hairline)
                    Text(
                        if (isMr) "• शीर्षक: ${titleMr.ifBlank { titleEn }.trim()}" else "• Title: ${titleEn.trim()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        if (isMr) "• विभाग: $pillarLabel" else "• Pillar: $pillarLabel",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        if (isMr) "• स्तर: $selectedLevelLabel" else "• Level: $selectedLevelLabel",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text(if (isMr) "मागे" else "Back") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val computedSubType = when (pillar) {
                            "TAALS" -> "TAAL_BOL"
                            "CHARTS" -> "MEMORY_AID"
                            else -> "CONCEPT"
                        }
                        onConfirmSave(
                            CurriculumItemEntity(
                                id = existingItem?.id ?: "adm_${System.currentTimeMillis()}",
                                levelOrder = levelOrder,
                                pillar = pillar,
                                subType = existingItem?.subType ?: computedSubType,
                                raagOrTopic = titleEn.trim(),
                                thaatOrGroup = existingItem?.thaatOrGroup ?: "ABGMV Level $levelOrder",
                                sourceId = sourceId.trim().ifBlank { "ABGMV-L$levelOrder-ADM" },
                                sourceCitation = existingItem?.sourceCitation?.ifBlank { "Official ABGMV Admin Curriculum" }
                                    ?: "Official ABGMV Admin Curriculum",
                                titleEn = titleEn.trim(),
                                titleHi = titleMr.trim().ifBlank { titleEn.trim() },
                                titleMr = titleMr.trim().ifBlank { titleEn.trim() },
                                bodyEn = bodyEn.trim(),
                                bodyHi = bodyMr.trim().ifBlank { bodyEn.trim() },
                                bodyMr = bodyMr.trim().ifBlank { bodyEn.trim() },
                                translationsJson = CurriculumTranslationsCodec.encode(
                                    titleEn.trim(),
                                    titleMr.trim().ifBlank { titleEn.trim() },
                                    titleMr.trim().ifBlank { titleEn.trim() },
                                    bodyEn.trim(),
                                    bodyMr.trim().ifBlank { bodyEn.trim() },
                                    bodyMr.trim().ifBlank { bodyEn.trim() }
                                ),
                                taalBolGrid = if (pillar == "TAALS") taalBolGrid.trim() else "",
                                taalBeatsPerCycle = if (pillar == "TAALS") taalBeats.toIntOrNull()?.coerceIn(0, 64) ?: 0 else 0,
                                sharingTier = existingItem?.sharingTier ?: "OFFICIAL",
                                createdByRole = "ADMIN",
                                studentNote = existingItem?.studentNote.orEmpty(),
                                contentVersion = (existingItem?.contentVersion ?: 0) + 1,
                                contentStatus = existingItem?.contentStatus ?: "ACTIVE",
                                compositionsJson = existingItem?.compositionsJson.orEmpty()
                            )
                        )
                    },
                    modifier = Modifier.testTag("admin_item_confirm_save_button")
                ) {
                    Text(
                        if (isSignedIn) {
                            if (isMr) "निश्चित व प्रकाशित करा" else "Confirm & Publish"
                        } else {
                            if (isMr) "निश्चित व जतन करा" else "Confirm & Save"
                        }
                    )
                }
            }
        )
    }
}
