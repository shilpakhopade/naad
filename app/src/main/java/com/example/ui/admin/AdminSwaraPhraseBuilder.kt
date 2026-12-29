package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.NotationParser
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.student.BhatkhandeSwara
import com.example.ui.student.BhatkhandeSwaraGlyph
import com.example.ui.theme.NaadTheme

/**
 * Decodes pipe-delimited audio tokens (e.g. "सा|S|0|420;ग॒|g|3|420;,|,|0|260")
 * into editable visual [BhatkhandeSwara] chips.
 */
internal fun decodeSwaraPhrase(encoded: String): List<BhatkhandeSwara> {
    if (encoded.isBlank()) return emptyList()
    return NotationParser.parseSwaraTokens(encoded).map { token ->
        val rom = token.roman.trim()
        val dev = token.devanagari.trim()
        if (token.isRest || rom == "," || dev == ",") {
            return@map BhatkhandeSwara(",", ",", isRest = true)
        }
        val octave = when {
            token.semitoneOffset < 0 || rom.contains(".") || dev.contains("़") -> -1
            token.semitoneOffset >= 12 || (rom.contains("'") && !rom.equals("M'", ignoreCase = false)) || dev.contains("ं") -> 1
            else -> 0
        }
        val cleanRom = rom.replace(".", "").replace("'", "")
        val isTeevra = cleanRom == "M" || dev.contains("॑") || (token.semitoneOffset.mod(12) == 6)
        val isKomal = !isTeevra && (
            cleanRom in setOf("r", "g", "d", "n") ||
                dev.contains("॒") ||
                token.semitoneOffset.mod(12) in setOf(1, 3, 8, 10)
            )
        val (enName, mrName) = when (cleanRom.lowercase()) {
            "s" -> "Sa" to "सा"
            "r" -> "Re" to "रे"
            "g" -> "Ga" to "ग"
            "m" -> "Ma" to "म"
            "p" -> "Pa" to "प"
            "d" -> "Dha" to "ध"
            "n" -> "Ni" to "नि"
            else -> when (token.semitoneOffset.mod(12)) {
                0 -> "Sa" to "सा"
                1, 2 -> "Re" to "रे"
                3, 4 -> "Ga" to "ग"
                5, 6 -> "Ma" to "म"
                7 -> "Pa" to "प"
                8, 9 -> "Dha" to "ध"
                10, 11 -> "Ni" to "नि"
                else -> "Sa" to "सा"
            }
        }
        BhatkhandeSwara(
            glyphMr = mrName,
            glyphEn = enName,
            isKomal = isKomal,
            isTeevra = isTeevra,
            octave = octave
        )
    }
}

/**
 * Encodes visual [BhatkhandeSwara] chips back into exact pipe-delimited audio tokens
 * compatible with [NotationParser.parseSwaraTokens].
 */
internal fun encodeSwaraPhrase(
    swaras: List<BhatkhandeSwara>,
    defaultDurationMs: Int = 420
): String {
    if (swaras.isEmpty()) return ""
    return swaras.mapIndexed { idx, sw ->
        if (sw.isRest || sw.glyphEn == ",") {
            ",|,|0|260"
        } else {
            val baseSemi = when (sw.glyphEn) {
                "Sa" -> 0
                "Re" -> if (sw.isKomal) 1 else 2
                "Ga" -> if (sw.isKomal) 3 else 4
                "Ma" -> if (sw.isTeevra) 6 else 5
                "Pa" -> 7
                "Dha" -> if (sw.isKomal) 8 else 9
                "Ni" -> if (sw.isKomal) 10 else 11
                else -> 0
            }
            val semi = baseSemi + (sw.octave * 12)
            val baseDev = when (sw.glyphEn) {
                "Sa" -> "सा"
                "Re" -> "रे"
                "Ga" -> "ग"
                "Ma" -> "म"
                "Pa" -> "प"
                "Dha" -> "ध"
                "Ni" -> "नि"
                else -> "सा"
            }
            val dev = buildString {
                if (sw.octave > 0 && sw.glyphEn == "Sa") {
                    append("सां")
                } else if (sw.octave > 0 && sw.glyphEn == "Re") {
                    append("रें")
                } else if (sw.octave > 0 && sw.glyphEn == "Ga") {
                    append("गें")
                } else if (sw.octave > 0 && sw.glyphEn == "Ma") {
                    append("में")
                } else if (sw.octave > 0 && sw.glyphEn == "Pa") {
                    append("पें")
                } else {
                    append(baseDev)
                }
                if (sw.octave < 0) append("़")
                if (sw.isKomal) append("॒")
                if (sw.isTeevra) append("॑")
            }
            val baseRom = when (sw.glyphEn) {
                "Sa" -> "S"
                "Re" -> if (sw.isKomal) "r" else "R"
                "Ga" -> if (sw.isKomal) "g" else "G"
                "Ma" -> if (sw.isTeevra) "M'" else "m"
                "Pa" -> "P"
                "Dha" -> if (sw.isKomal) "d" else "D"
                "Ni" -> if (sw.isKomal) "n" else "N"
                else -> "S"
            }
            val rom = buildString {
                append(baseRom)
                if (sw.octave < 0) append(".")
                if (sw.octave > 0 && !sw.isTeevra) append("'")
            }
            val isLast = idx == swaras.lastIndex
            val dur = if (isLast && defaultDurationMs >= 350) 650 else defaultDurationMs
            "$dev|$rom|$semi|$dur"
        }
    }.joinToString(";")
}

/**
 * Visual, tap-to-edit swara phrase builder card that completely replaces raw
 * pipe-delimited token text boxes for Aroh, Avroh, Pakad, and Palte/Alankars.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AdminSwaraPhraseCard(
    title: String,
    subtitle: String,
    swaras: List<BhatkhandeSwara>,
    notationSystem: NotationSystem,
    onChange: (List<BhatkhandeSwara>) -> Unit,
    testTagPrefix: String,
    language: NaadLanguage = NaadLanguage.EN
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    var isEditing by remember { mutableStateOf(false) }
    var selectedOctave by remember { mutableIntStateOf(0) } // -1 Mandra, 0 Madhya, +1 Taar
    var modifierKind by remember { mutableIntStateOf(0) }   // 0 Shuddha, 1 Komal, 2 Teevra Ma

    val noteCount = remember(swaras) { swaras.count { !it.isRest } }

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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.ink
                        )
                        StatusBadge(
                            label = if (isMr) {
                                "$noteCount स्वर"
                            } else {
                                "$noteCount note${if (noteCount == 1) "" else "s"}"
                            },
                            containerColor = ext.tint,
                            contentColor = ext.ink
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
                TextButton(
                    onClick = { isEditing = !isEditing },
                    modifier = Modifier.testTag("${testTagPrefix}_edit_toggle")
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Filled.Check else Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (isEditing) {
                            if (isMr) "पूर्ण" else "Done"
                        } else {
                            if (isMr) "संपादित करा" else "Edit"
                        }
                    )
                }
            }

            // Visual swara sequence display (tap any chip while editing to remove it)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.tint.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (swaras.isEmpty()) {
                    Text(
                        text = if (isMr) {
                            "अद्याप स्वर जोडलेले नाहीत. स्वर जोडण्यासाठी 'संपादित करा' वर टॅप करा."
                        } else {
                            "No notes added yet. Tap Edit to add swaras."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        swaras.forEachIndexed { idx, sw ->
                            if (sw.isRest) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, ext.hairline),
                                    enabled = isEditing,
                                    onClick = {
                                        if (isEditing) {
                                            onChange(swaras.toMutableList().apply { removeAt(idx) })
                                        }
                                    },
                                    modifier = if (isEditing) Modifier.minimumInteractiveComponentSize() else Modifier
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = ",",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        if (isEditing) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = if (isMr) "विराम काढा" else "Remove pause",
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isEditing) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.hairline
                                    ),
                                    enabled = isEditing,
                                    onClick = {
                                        if (isEditing) {
                                            onChange(swaras.toMutableList().apply { removeAt(idx) })
                                        }
                                    },
                                    modifier = if (isEditing) Modifier.minimumInteractiveComponentSize() else Modifier
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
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
                                        if (isEditing) {
                                            Icon(
                                                Icons.Filled.Close,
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
                }
            }

            // Expandable 1-tap visual Swara Keypad
            AnimatedVisibility(
                visible = isEditing,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = ext.hairline)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isMr) {
                                "जोडण्यासाठी स्वर दाबा · काढण्यासाठी वरील चिप दाबा"
                            } else {
                                "Tap a note to append · Tap chip above to remove"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryInk,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            TextButton(
                                onClick = { if (swaras.isNotEmpty()) onChange(swaras.dropLast(1)) },
                                enabled = swaras.isNotEmpty()
                            ) {
                                Icon(Icons.Filled.Backspace, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "मागे" else "Undo")
                            }
                            TextButton(
                                onClick = { onChange(emptyList()) },
                                enabled = swaras.isNotEmpty()
                            ) {
                                Text(if (isMr) "साफ करा" else "Clear", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    // Octave chips
                    val octaveOptions = if (isMr) {
                        listOf(-1 to "मंद्र (.)", 0 to "मध्य", 1 to "तार (')")
                    } else {
                        listOf(-1 to "Mandra (.)", 0 to "Madhya", 1 to "Taar (')")
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        octaveOptions.forEach { (oct, label) ->
                            FilterChip(
                                selected = selectedOctave == oct,
                                onClick = { selectedOctave = oct },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }

                    // Alteration chips
                    val alterationOptions = if (isMr) {
                        listOf(0 to "शुद्ध", 1 to "कोमल", 2 to "तीव्र म")
                    } else {
                        listOf(0 to "Shuddha", 1 to "Komal", 2 to "Teevra Ma")
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        alterationOptions.forEach { (kind, label) ->
                            FilterChip(
                                selected = modifierKind == kind,
                                onClick = { modifierKind = kind },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }

                    // Sa..Ni + Pause keypad
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdminRaagOptions.baseSwaras.forEach { (en, mr) ->
                            val komalAllowed = en in setOf("Re", "Ga", "Dha", "Ni")
                            val teevraAllowed = en == "Ma"
                            val isKomal = modifierKind == 1 && komalAllowed
                            val isTeevra = modifierKind == 2 && teevraAllowed
                            OutlinedButton(
                                onClick = {
                                    onChange(
                                        swaras + BhatkhandeSwara(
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
                                modifier = Modifier.testTag("${testTagPrefix}_add_${en.lowercase()}")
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
                            onClick = { onChange(swaras + BhatkhandeSwara(",", ",", isRest = true)) },
                            border = BorderStroke(1.dp, ext.hairline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("${testTagPrefix}_add_pause")
                        ) {
                            Text(if (isMr) ", विराम" else ", Pause")
                        }
                    }
                }
            }
        }
    }
}
