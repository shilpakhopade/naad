package com.example.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.NotationParser
import com.example.audio.SwaraToken
import com.example.audio.TaalAccent
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.NotationSystem
import com.example.ui.theme.NaadTheme
import com.example.ui.theme.NotoSansDevanagariFamily

/**
 * Traditional Hindustani Laya (tempo) presets for Bandish playback.
 */
enum class BandishLaya(
    val labelEn: String,
    val labelMr: String,
    val bpm: Int,
    val beatMs: Int
) {
    VILAMBIT("Vilambit", "विलंबित", 60, 1000),
    MADHYA("Madhya", "मध्य", 100, 600),
    DRUT("Drut", "द्रुत", 145, 415);

    fun localizedLabel(language: NaadLanguage): String =
        if (language == NaadLanguage.MR) labelMr else labelEn
}

/**
 * Authentic Bhatkhande swara representation supporting both full English
 * syllables (Sa, Re, Ga, Ma, Pa, Dha, Ni) and Devanagari (सा, रे, ग, म, प, ध, नि).
 */
data class BhatkhandeSwara(
    val glyphMr: String,
    val glyphEn: String,
    val isKomal: Boolean = false,
    val isTeevra: Boolean = false,
    val octave: Int = 0, // -1 mandra (dot below), 0 madhya, +1 taar (dot above)
    val isSustain: Boolean = false,
    val isRest: Boolean = false
)

data class BhatkhandeCell(
    val matra: Int,
    val notes: List<BhatkhandeSwara>,
    val lyricDevanagari: String,
    val lyricRoman: String,
    val taalSign: String, // "×", "२", "०", "३", "४", or ""
    val isMeend: Boolean = false // Upper arc (glide) across notes in this beat
)

data class BhatkhandeAvartan(
    val vibhags: List<List<BhatkhandeCell>>
)

data class BhatkhandeSection(
    val labelEn: String,
    val labelMr: String,
    val avartans: List<BhatkhandeAvartan>
)

data class BandishComposition(
    val id: String,
    val title: String,
    val formEn: String,
    val formMr: String,
    val taal: String,
    val laya: String,
    val layaTag: BandishLaya = inferBandishLaya(laya),
    val startNoteEn: String = "",
    val startNoteMr: String = "",
    val sections: List<BhatkhandeSection> = emptyList(),
    val lyricsDevanagari: String = "",
    val lyricsRoman: String = "",
    val playTokens: List<SwaraToken> = emptyList(),
    val notationSystem: NotationSystem = NotationSystem.BHATKHANDE
)

fun inferBandishLaya(layaText: String): BandishLaya {
    val lower = layaText.lowercase()
    return when {
        lower.contains("vilambit") || lower.contains("विलंबित") -> BandishLaya.VILAMBIT
        lower.contains("drut") && !lower.contains("madhya") -> BandishLaya.DRUT
        lower.contains("dhrut") && !lower.contains("madhya") -> BandishLaya.DRUT
        lower.contains("द्रुत") && !lower.contains("मध्य") -> BandishLaya.DRUT
        else -> BandishLaya.MADHYA
    }
}

/**
 * Standard Hindustani classical vocal composition forms displayed on the Raag page.
 */
enum class CompositionCategory(
    val labelEn: String,
    val labelMr: String,
    val defaultBpm: Int
) {
    SARGAMGEET("Sargamgeet", "सरगमगीत", 120),
    LAKSHANGEET("Lakshangeet", "लक्षणगीत", 120),
    VILAMBIT_KHYAL("Vilambit Khyal", "विलंबित ख्याल", 20),
    DHRUT_KHYAL("Dhrut Khyal", "द्रुत ख्याल", 120),
    DHRUPAD("Dhrupad", "ध्रुपद", 60),
    DHAMAR("Dhamar", "धमार", 60),
    TARANA("Tarana", "तराणा", 175);

    fun localizedLabel(language: NaadLanguage): String =
        if (language == NaadLanguage.MR) labelMr else labelEn
}

fun beatMsForBpm(bpm: Int): Int =
    (60_000 / bpm.coerceIn(15, 240)).coerceAtLeast(200)

fun BandishComposition.compositionCategory(): CompositionCategory {
    val form = formEn.lowercase()
    return when {
        form.contains("sargam") -> CompositionCategory.SARGAMGEET
        form.contains("lakshan") -> CompositionCategory.LAKSHANGEET
        form.contains("dhrupad") -> CompositionCategory.DHRUPAD
        form.contains("dhamar") || form.contains("dhamaar") -> CompositionCategory.DHAMAR
        form.contains("tarana") -> CompositionCategory.TARANA
        form.contains("vilambit") || form.contains("bada") || layaTag == BandishLaya.VILAMBIT ->
            CompositionCategory.VILAMBIT_KHYAL
        else -> CompositionCategory.DHRUT_KHYAL
    }
}

private fun inferCompositionCategoryFromText(text: String, taalText: String): CompositionCategory {
    val combined = "$text $taalText".lowercase()
    return when {
        combined.contains("sargam") -> CompositionCategory.SARGAMGEET
        combined.contains("lakshan") -> CompositionCategory.LAKSHANGEET
        combined.contains("dhrupad") -> CompositionCategory.DHRUPAD
        combined.contains("dhamar") || combined.contains("dhamaar") -> CompositionCategory.DHAMAR
        combined.contains("tarana") -> CompositionCategory.TARANA
        combined.contains("vilambit") || combined.contains("bada kh") -> CompositionCategory.VILAMBIT_KHYAL
        else -> CompositionCategory.DHRUT_KHYAL
    }
}

/**
 * Exact semitone offset relative to Madhya Sa = 0 (null for sustain `–`).
 */
fun BhatkhandeSwara.toSemitoneOffset(): Int? {
    if (isSustain || isRest) return null
    val base = when (glyphEn) {
        "Sa" -> 0
        "Re" -> if (isKomal) 1 else 2
        "Ga" -> if (isKomal) 3 else 4
        "Ma" -> if (isTeevra) 6 else 5
        "Pa" -> 7
        "Dha" -> if (isKomal) 8 else 9
        "Ni" -> if (isKomal) 10 else 11
        else -> return null
    }
    return base + (octave * 12)
}

fun countSectionCells(section: BhatkhandeSection): Int =
    section.avartans.sumOf { av -> av.vibhags.sumOf { it.size } }

private fun taalAccentForSign(sign: String): TaalAccent = when (sign.trim()) {
    "×", "X", "x" -> TaalAccent.SAM
    "0", "०" -> TaalAccent.KHAALI
    "2", "3", "4", "२", "३", "४" -> TaalAccent.TAALI
    else -> TaalAccent.BEAT
}

/**
 * Converts a single Bhatkhande cell (beat) into playable SwaraTokens,
 * evenly dividing the beat across multi-note arcs and sustaining `–` notes.
 * When [includeTablaCue] is true, attaches the beat's Tabla accent to the first note.
 */
fun buildTokensForCell(
    cell: BhatkhandeCell,
    previousSemitone: Int,
    beatMs: Int,
    beatIndex: Int,
    includeTablaCue: Boolean = false
): Pair<List<SwaraToken>, Int> {
    val out = mutableListOf<SwaraToken>()
    val count = cell.notes.size.coerceAtLeast(1)
    val subDuration = (beatMs / count).coerceAtLeast(45)
    var lastSemi = previousSemitone

    cell.notes.forEachIndexed { idx, swara ->
        val dur = if (idx == count - 1) (beatMs - (subDuration * (count - 1))).coerceAtLeast(45) else subDuration
        val semi = swara.toSemitoneOffset()
        val accent = if (includeTablaCue && idx == 0) taalAccentForSign(cell.taalSign) else null
        if (swara.isRest) {
            out.add(
                SwaraToken(
                    devanagari = ",",
                    roman = ",",
                    semitoneOffset = lastSemi,
                    durationMs = dur,
                    beatIndex = beatIndex,
                    sustainFromPrevious = false,
                    taalAccent = accent,
                    isRest = true
                )
            )
        } else if (semi == null) {
            out.add(
                SwaraToken(
                    devanagari = "–",
                    roman = "–",
                    semitoneOffset = lastSemi,
                    durationMs = dur,
                    beatIndex = beatIndex,
                    sustainFromPrevious = false,
                    taalAccent = accent
                )
            )
        } else {
            lastSemi = semi
            out.add(
                SwaraToken(
                    devanagari = swara.glyphMr,
                    roman = swara.glyphEn,
                    semitoneOffset = semi,
                    durationMs = dur,
                    beatIndex = beatIndex,
                    sustainFromPrevious = false,
                    taalAccent = accent
                )
            )
        }
    }
    return out to lastSemi
}

/**
 * Converts a Bhatkhande section (Sthayi or Antara) into playable keyboard tokens
 * tagged with each matra's global cell index for live follow-along highlighting.
 */
fun buildPlaybackTokensForSection(
    section: BhatkhandeSection,
    bpm: Int,
    startCellIndex: Int = 0,
    includeTablaCue: Boolean = true
): List<SwaraToken> {
    val beatMs = beatMsForBpm(bpm)
    val out = mutableListOf<SwaraToken>()
    var cellIdx = startCellIndex
    var lastSemi = 0
    section.avartans.forEach { avartan ->
        avartan.vibhags.forEach { vibhag ->
            vibhag.forEach { cell ->
                val (cellTokens, nextSemi) = buildTokensForCell(
                    cell = cell,
                    previousSemitone = lastSemi,
                    beatMs = beatMs,
                    beatIndex = cellIdx,
                    includeTablaCue = includeTablaCue
                )
                out.addAll(cellTokens)
                lastSemi = nextSemi
                cellIdx++
            }
        }
    }
    return out
}

/**
 * Converts the entire Bandish (all sections) into a playable sequence at [bpm],
 * inserting a 2-second pause between Sthayi and Antara (each subsequent section).
 */
fun buildPlaybackTokensForBandish(
    bandish: BandishComposition,
    bpm: Int,
    includeTablaCue: Boolean = true
): List<SwaraToken> {
    if (bandish.sections.isEmpty()) return bandish.playTokens
    val beatMs = beatMsForBpm(bpm)
    val out = mutableListOf<SwaraToken>()
    var cellOffset = 0
    var lastSemi = 0
    bandish.sections.forEachIndexed { secIdx, section ->
        if (secIdx > 0) {
            out.add(
                SwaraToken(
                    devanagari = "",
                    roman = "",
                    semitoneOffset = 0,
                    durationMs = 2000,
                    beatIndex = -1,
                    sustainFromPrevious = false,
                    taalAccent = null,
                    isRest = true
                )
            )
        }
        section.avartans.forEach { avartan ->
            avartan.vibhags.forEach { vibhag ->
                vibhag.forEach { cell ->
                    val (cellTokens, nextSemi) = buildTokensForCell(
                        cell = cell,
                        previousSemitone = lastSemi,
                        beatMs = beatMs,
                        beatIndex = cellOffset,
                        includeTablaCue = includeTablaCue
                    )
                    out.addAll(cellTokens)
                    lastSemi = nextSemi
                    cellOffset++
                }
            }
        }
    }
    return out
}

/**
 * Finds the sounding semitone just before a target cell so tapping a sustain `–` cell
 * plays the held pitch accurately.
 */
fun previousSemitoneBeforeCell(bandish: BandishComposition, targetCellIndex: Int): Int {
    var cellIdx = 0
    var lastSemi = 0
    bandish.sections.forEach { section ->
        section.avartans.forEach { avartan ->
            avartan.vibhags.forEach { vibhag ->
                vibhag.forEach { cell ->
                    if (cellIdx >= targetCellIndex) return lastSemi
                    cell.notes.forEach { note ->
                        note.toSemitoneOffset()?.let { lastSemi = it }
                    }
                    cellIdx++
                }
            }
        }
    }
    return lastSemi
}

/**
 * Converts a stored SwaraToken (e.g. "M'", "g", "N.", "S'") into a
 * structured BhatkhandeSwara displaying full Sa/Re/Ga/Ma/Pa/Dha/Ni
 * in English and सा/रे/ग/म/प/ध/नि in Marathi with authentic notation signs.
 */
fun swaraFromToken(token: SwaraToken): BhatkhandeSwara {
    if (token.isRest) return BhatkhandeSwara(",", ",", isRest = true)
    val raw = token.roman.trim()
    val parsed = parseSwaraAtom(raw)
    if (parsed.glyphEn != raw || raw == "-") return parsed

    // Fallback using Devanagari token / semitone offset if roman format differs
    return when (token.semitoneOffset) {
        -12 -> BhatkhandeSwara("सा", "Sa", octave = -1)
        -11 -> BhatkhandeSwara("रे", "Re", isKomal = true, octave = -1)
        -10 -> BhatkhandeSwara("रे", "Re", octave = -1)
        -9 -> BhatkhandeSwara("ग", "Ga", isKomal = true, octave = -1)
        -8 -> BhatkhandeSwara("ग", "Ga", octave = -1)
        -7 -> BhatkhandeSwara("म", "Ma", octave = -1)
        -6 -> BhatkhandeSwara("म", "Ma", isTeevra = true, octave = -1)
        -5 -> BhatkhandeSwara("प", "Pa", octave = -1)
        -4 -> BhatkhandeSwara("ध", "Dha", isKomal = true, octave = -1)
        -3 -> BhatkhandeSwara("ध", "Dha", octave = -1)
        -2 -> BhatkhandeSwara("नि", "Ni", isKomal = true, octave = -1)
        -1 -> BhatkhandeSwara("नि", "Ni", octave = -1)
        0 -> BhatkhandeSwara("सा", "Sa")
        1 -> BhatkhandeSwara("रे", "Re", isKomal = true)
        2 -> BhatkhandeSwara("रे", "Re")
        3 -> BhatkhandeSwara("ग", "Ga", isKomal = true)
        4 -> BhatkhandeSwara("ग", "Ga")
        5 -> BhatkhandeSwara("म", "Ma")
        6 -> BhatkhandeSwara("म", "Ma", isTeevra = true)
        7 -> BhatkhandeSwara("प", "Pa")
        8 -> BhatkhandeSwara("ध", "Dha", isKomal = true)
        9 -> BhatkhandeSwara("ध", "Dha")
        10 -> BhatkhandeSwara("नि", "Ni", isKomal = true)
        11 -> BhatkhandeSwara("नि", "Ni")
        12 -> BhatkhandeSwara("सा", "Sa", octave = 1)
        13 -> BhatkhandeSwara("रे", "Re", isKomal = true, octave = 1)
        14 -> BhatkhandeSwara("रे", "Re", octave = 1)
        15 -> BhatkhandeSwara("ग", "Ga", isKomal = true, octave = 1)
        16 -> BhatkhandeSwara("ग", "Ga", octave = 1)
        17 -> BhatkhandeSwara("म", "Ma", octave = 1)
        else -> BhatkhandeSwara(token.devanagari, raw)
    }
}

private fun parseSwaraAtom(raw: String): BhatkhandeSwara {
    val t = raw.trim()
    if (t == ",") {
        return BhatkhandeSwara(glyphMr = ",", glyphEn = ",", isRest = true)
    }
    if (t == "-" || t.isEmpty() || t == "ऽ" || t == "–") {
        return BhatkhandeSwara(glyphMr = "–", glyphEn = "–", isSustain = true)
    }
    return when (t) {
        // Madhya saptak (middle octave)
        "S" -> BhatkhandeSwara("सा", "Sa")
        "r" -> BhatkhandeSwara("रे", "Re", isKomal = true)
        "R" -> BhatkhandeSwara("रे", "Re")
        "g" -> BhatkhandeSwara("ग", "Ga", isKomal = true)
        "G" -> BhatkhandeSwara("ग", "Ga")
        "m" -> BhatkhandeSwara("म", "Ma")
        "M'" -> BhatkhandeSwara("म", "Ma", isTeevra = true)
        "P" -> BhatkhandeSwara("प", "Pa")
        "d" -> BhatkhandeSwara("ध", "Dha", isKomal = true)
        "D" -> BhatkhandeSwara("ध", "Dha")
        "n" -> BhatkhandeSwara("नि", "Ni", isKomal = true)
        "N" -> BhatkhandeSwara("नि", "Ni")
        // Mandra saptak (lower octave — dot below)
        "P." -> BhatkhandeSwara("प", "Pa", octave = -1)
        "d." -> BhatkhandeSwara("ध", "Dha", isKomal = true, octave = -1)
        "D." -> BhatkhandeSwara("ध", "Dha", octave = -1)
        "n." -> BhatkhandeSwara("नि", "Ni", isKomal = true, octave = -1)
        "N." -> BhatkhandeSwara("नि", "Ni", octave = -1)
        "m." -> BhatkhandeSwara("म", "Ma", octave = -1)
        "M'." -> BhatkhandeSwara("म", "Ma", isTeevra = true, octave = -1)
        // Taar saptak (upper octave — dot above)
        "S'" -> BhatkhandeSwara("सा", "Sa", octave = 1)
        "r'" -> BhatkhandeSwara("रे", "Re", isKomal = true, octave = 1)
        "R'" -> BhatkhandeSwara("रे", "Re", octave = 1)
        "g'" -> BhatkhandeSwara("ग", "Ga", isKomal = true, octave = 1)
        "G'" -> BhatkhandeSwara("ग", "Ga", octave = 1)
        "m'" -> BhatkhandeSwara("म", "Ma", octave = 1)
        else -> BhatkhandeSwara(t, t)
    }
}

private fun cell(
    matra: Int,
    swaraSpec: String,
    lyricMr: String,
    lyricEn: String,
    taalSign: String = "",
    isMeend: Boolean = false
): BhatkhandeCell = BhatkhandeCell(
    matra = matra,
    notes = swaraSpec.split("+").map(::parseSwaraAtom),
    lyricDevanagari = lyricMr,
    lyricRoman = lyricEn,
    taalSign = taalSign,
    isMeend = isMeend
)

private fun toDevanagariDigits(value: String): String =
    value
        .replace('0', '०')
        .replace('1', '१')
        .replace('2', '२')
        .replace('3', '३')
        .replace('4', '४')
        .replace('5', '५')
        .replace('6', '६')
        .replace('7', '७')
        .replace('8', '८')
        .replace('9', '९')

private fun toWesternDigits(value: String): String =
    value
        .replace('०', '0')
        .replace('१', '1')
        .replace('२', '2')
        .replace('३', '3')
        .replace('४', '4')
        .replace('५', '5')
        .replace('६', '6')
        .replace('७', '7')
        .replace('८', '8')
        .replace('९', '9')

/**
 * Formats a Taal structural marker according to the active notation system:
 * - Bhatkhande: Sam = ×, Khaali = 0/०, Taali = sequential clap count (2, 3, 4 / २, ३, ४)
 * - Paluskar: Sam = 1/१, Khaali = +, Taali = exact matra beat number (e.g., 5, 13 / ५, १३)
 */
fun formatTaalSign(
    bhatkhandeSign: String,
    matraNumber: Int,
    notationSystem: NotationSystem,
    language: NaadLanguage
): String {
    val clean = bhatkhandeSign.trim()
    if (clean.isEmpty()) return ""
    val normalized = toWesternDigits(clean).uppercase()
    val rawOut = when (notationSystem) {
        NotationSystem.BHATKHANDE -> when (normalized) {
            "X", "×" -> "×"
            else -> normalized
        }
        NotationSystem.PALUSKAR -> when (normalized) {
            "X", "×" -> "1"
            "0" -> "+"
            "2", "3", "4", "5" -> "$matraNumber"
            else -> normalized
        }
    }
    return if (language == NaadLanguage.MR) toDevanagariDigits(rawOut) else rawOut
}

/**
 * Adapts Bandish starting-cue text (e.g. "Sam (×)" / "Khaali 0") to match the active notation system.
 */
fun formatNotationStartCue(
    cue: String,
    notationSystem: NotationSystem
): String {
    if (notationSystem == NotationSystem.BHATKHANDE || cue.isBlank()) return cue
    return cue
        .replace("×", "1")
        .replace("X", "1")
        .replace("Khaali 0", "Khaali +")
        .replace("खाली ०", "खाली +")
        .replace("(0)", "(+)")
        .replace("(०)", "(+)")
}

private fun localizeTaalSign(sign: String, language: NaadLanguage): String {
    if (language == NaadLanguage.MR) return sign
    return toWesternDigits(sign)
}

/**
 * Curated Bhatkhande notation compositions for the preloaded ABGMV Raags.
 * Supports multiple compositions per Raag.
 */
object BhatkhandeBandishCatalog {

    private fun yamanBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "yaman_b1",
            title = "Eri Aali Piya Bin",
            formEn = "Chhota Khayal",
            formMr = "छोटा ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Madhya",
            layaTag = BandishLaya.MADHYA,
            startNoteEn = "Starts on Matra 9 (Khaali 0)",
            startNoteMr = "मात्रा ९ (खाली ०) पासून सुरुवात",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(9, "P", "ए", "E", "०"),
                                    cell(10, "P", "री", "ri"),
                                    cell(11, "M'+G", "आ", "aa"),
                                    cell(12, "G", "ली", "li")
                                ),
                                listOf(
                                    cell(13, "R", "पि", "pi", "३"),
                                    cell(14, "G", "या", "ya"),
                                    cell(15, "R", "बि", "bi"),
                                    cell(16, "S", "न", "na")
                                ),
                                listOf(
                                    cell(1, "N.", "स", "sa", "×"),
                                    cell(2, "R", "खी", "khi"),
                                    cell(3, "G", "क", "ka"),
                                    cell(4, "M'", "ल", "la")
                                ),
                                listOf(
                                    cell(5, "P", "ना", "na", "२"),
                                    cell(6, "M'", "प", "pa"),
                                    cell(7, "G", "र", "ra"),
                                    cell(8, "R", "त", "ta")
                                )
                            )
                        ),
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(9, "G", "मो", "mo", "०"),
                                    cell(10, "M'", "हे", "he"),
                                    cell(11, "P", "घ", "gha"),
                                    cell(12, "D", "री", "ri")
                                ),
                                listOf(
                                    cell(13, "P", "प", "pa", "३"),
                                    cell(14, "M'", "ल", "la"),
                                    cell(15, "G", "छि", "chhi"),
                                    cell(16, "R", "न", "na")
                                ),
                                listOf(
                                    cell(1, "S", "ए", "e", "×"),
                                    cell(2, "-", "ऽ", "ऽ"),
                                    cell(3, "R", "री", "ri"),
                                    cell(4, "G", "आ", "aa")
                                ),
                                listOf(
                                    cell(5, "R", "ली", "li", "२"),
                                    cell(6, "S", "पि", "pi"),
                                    cell(7, "N.", "या", "ya"),
                                    cell(8, "S", "बि", "bin")
                                )
                            )
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(9, "G", "ज", "ja", "०"),
                                    cell(10, "G", "ब", "ba"),
                                    cell(11, "M'", "से", "se"),
                                    cell(12, "D", "पि", "pi")
                                ),
                                listOf(
                                    cell(13, "D", "या", "ya", "३"),
                                    cell(14, "P", "प", "pa"),
                                    cell(15, "S'", "र", "ra"),
                                    cell(16, "S'", "दे", "de")
                                ),
                                listOf(
                                    cell(1, "S'", "स", "sa", "×"),
                                    cell(2, "N", "ग", "ga"),
                                    cell(3, "D", "म", "ma"),
                                    cell(4, "P", "न", "na")
                                ),
                                listOf(
                                    cell(5, "P", "कि", "ki", "२"),
                                    cell(6, "M'", "न्हो", "nho"),
                                    cell(7, "G", "ऽ", "ऽ"),
                                    cell(8, "R", "ऽ", "ऽ")
                                )
                            )
                        ),
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(9, "P", "र", "ra", "०"),
                                    cell(10, "D", "ति", "ti"),
                                    cell(11, "N", "याँ", "yan"),
                                    cell(12, "S'", "क", "ka")
                                ),
                                listOf(
                                    cell(13, "N", "ट", "ta", "३"),
                                    cell(14, "D", "त", "ta"),
                                    cell(15, "P", "मो", "mo"),
                                    cell(16, "M'", "री", "ri")
                                ),
                                listOf(
                                    cell(1, "G", "ता", "taa", "×"),
                                    cell(2, "M'", "रे", "re"),
                                    cell(3, "P", "गि", "gi"),
                                    cell(4, "G", "न", "na")
                                ),
                                listOf(
                                    cell(5, "R", "गि", "gi", "२"),
                                    cell(6, "S", "न", "na"),
                                    cell(7, "-", "ऽ", "ऽ"),
                                    cell(8, "-", "ऽ", "ऽ")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: ए री आली पिया बिन, सखी कल ना परत मोहे घरी पल छिन।\nअंतरा: जबसे पिया परदेस गमन किन्हो, रतियाँ कटत मोरी तारे गिन गिन।",
            lyricsRoman = "Sthayi: E ri aali piya bin, sakhi kal na parat mohe ghari pal chhin.\nAntara: Jabse piya pardes gaman kinho, ratiyan katat mori taare gin gin.",
            playTokens = NotationParser.parseSwaraTokens(
                "प|P|7|380;प|P|7|360;म॑|M'|6|220;ग|G|4|240;ग|G|4|380;रे|R|2|360;ग|G|4|360;रे|R|2|360;सा|S|0|540"
            ).ifEmpty { fallbackPlay }
        ),
        BandishComposition(
            id = "yaman_b2",
            title = "Yaman Gunijan Gaavat",
            formEn = "Lakshangeet",
            formMr = "लक्षणगीत",
            taal = "Teental (16 Matras)",
            laya = "Madhya",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "N.", "य", "Ya", "×"),
                                    cell(2, "R", "म", "ma"),
                                    cell(3, "G", "न", "na"),
                                    cell(4, "M'", "गु", "gu")
                                ),
                                listOf(
                                    cell(5, "P", "णि", "ni", "२"),
                                    cell(6, "M'", "ज", "ja"),
                                    cell(7, "G", "न", "na"),
                                    cell(8, "R", "गा", "gaa")
                                ),
                                listOf(
                                    cell(9, "N.", "व", "va", "०"),
                                    cell(10, "R", "त", "ta"),
                                    cell(11, "S", "ऽ", "ऽ"),
                                    cell(12, "-", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(13, "P", "ती", "tee", "३"),
                                    cell(14, "M'", "व्र", "vra"),
                                    cell(15, "G", "म", "ma"),
                                    cell(16, "R", "ध", "dha")
                                )
                            )
                        ),
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "G", "शु", "shu", "×"),
                                    cell(2, "D", "द्ध", "ddha"),
                                    cell(3, "N", "स्व", "swa"),
                                    cell(4, "S'", "र", "ra")
                                ),
                                listOf(
                                    cell(5, "N", "ला", "laa", "२"),
                                    cell(6, "D", "व", "va"),
                                    cell(7, "P", "त", "ta"),
                                    cell(8, "M'", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(9, "G", "प्र", "pra", "०"),
                                    cell(10, "M'", "थ", "tha"),
                                    cell(11, "P", "म", "ma"),
                                    cell(12, "G", "प्र", "pra")
                                ),
                                listOf(
                                    cell(13, "R", "ह", "ha", "३"),
                                    cell(14, "S", "र", "ra"),
                                    cell(15, "-", "ऽ", "ऽ"),
                                    cell(16, "-", "ऽ", "ऽ")
                                )
                            )
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "G", "ग", "Ga", "×"),
                                    cell(2, "G", "नि", "Ni"),
                                    cell(3, "M'", "वा", "vaa"),
                                    cell(4, "D", "दी", "di")
                                ),
                                listOf(
                                    cell(5, "N", "सं", "sam", "२"),
                                    cell(6, "S'", "वा", "vaa"),
                                    cell(7, "S'", "दी", "di"),
                                    cell(8, "-", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(9, "S'", "क", "Ka", "०"),
                                    cell(10, "N", "ल्या", "lyaa"),
                                    cell(11, "D", "ण", "na"),
                                    cell(12, "P", "था", "thaa")
                                ),
                                listOf(
                                    cell(13, "M'", "ट", "ta", "३"),
                                    cell(14, "G", "सु", "su"),
                                    cell(15, "R", "हा", "haa"),
                                    cell(16, "S", "त", "ta")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: यमन गुनिजन गावत, तीव्र मध्यम शुद्ध स्वर लावत।\nअंतरा: ग नि वादी संवादी, कल्याण थाट सुहात।",
            lyricsRoman = "Sthayi: Yaman gunijan gaavat, teevra madhyam shuddha swar laavat.\nAntara: Ga Ni vadi samvadi, Kalyan thaat suhaat.",
            playTokens = NotationParser.parseSwaraTokens(
                "नि़|N.|-1|380;रे|R|2|380;ग|G|4|380;म॑|M'|6|380;प|P|7|420;म॑|M'|6|360;ग|G|4|360;रे|R|2|360;सा|S|0|560"
            ).ifEmpty { fallbackPlay }
        )
    )

    private fun bhupaliBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bhupali_b1",
            title = "Bhupali Gunijan Gaavat",
            formEn = "Lakshangeet",
            formMr = "लक्षणगीत",
            taal = "Teental (16 Matras)",
            laya = "Madhya",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "G", "भू", "Bhu", "×"),
                                    cell(2, "G", "पा", "paa"),
                                    cell(3, "R", "ली", "li"),
                                    cell(4, "S", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(5, "D.", "गु", "gu", "२"),
                                    cell(6, "S", "नि", "ni"),
                                    cell(7, "R", "ज", "ja"),
                                    cell(8, "G", "न", "na")
                                ),
                                listOf(
                                    cell(9, "P", "गा", "gaa", "०"),
                                    cell(10, "G", "व", "va"),
                                    cell(11, "R", "त", "ta"),
                                    cell(12, "S", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(13, "R", "व", "va", "३"),
                                    cell(14, "G", "र्जि", "rji"),
                                    cell(15, "P", "त", "ta"),
                                    cell(16, "D", "म", "Ma")
                                )
                            )
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "G", "ग", "Ga", "×"),
                                    cell(2, "P", "ध", "Dha"),
                                    cell(3, "D", "वा", "vaa"),
                                    cell(4, "S'", "दी", "di")
                                ),
                                listOf(
                                    cell(5, "S'", "सं", "sam", "२"),
                                    cell(6, "D", "वा", "vaa"),
                                    cell(7, "P", "दी", "di"),
                                    cell(8, "-", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(9, "G", "क", "Ka", "०"),
                                    cell(10, "P", "ल्या", "lyaa"),
                                    cell(11, "G", "ण", "na"),
                                    cell(12, "R", "था", "thaa")
                                ),
                                listOf(
                                    cell(13, "S", "ट", "ta", "३"),
                                    cell(14, "D.", "आ", "aa"),
                                    cell(15, "S", "व", "va"),
                                    cell(16, "R", "त", "ta")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: भूपाली गुनिजन गावत, वर्जित म नि सुहावत।\nअंतरा: ग ध वादी संवादी, कल्याण थाट से आवत।",
            lyricsRoman = "Sthayi: Bhupali gunijan gaavat, varjit Ma Ni suhavat.\nAntara: Ga Dha vadi samvadi, Kalyan thaat se aavat.",
            playTokens = NotationParser.parseSwaraTokens(
                "ग|G|4|380;ग|G|4|360;रे|R|2|360;सा|S|0|420;ध़|D.|-3|380;सा|S|0|380;रे|R|2|380;ग|G|4|420;प|P|7|420;ग|G|4|380;रे|R|2|380;सा|S|0|560"
            ).ifEmpty { fallbackPlay }
        ),
        BandishComposition(
            id = "bhupali_b2",
            title = "Jab Se Tero Naam",
            formEn = "Chhota Khayal",
            formMr = "छोटा ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Drut",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "G", "ज", "Ja", "×"),
                                    cell(2, "R", "ब", "ba"),
                                    cell(3, "S", "से", "se"),
                                    cell(4, "D.", "ते", "te")
                                ),
                                listOf(
                                    cell(5, "S", "रो", "ro", "२"),
                                    cell(6, "R", "ना", "naa"),
                                    cell(7, "G", "म", "ma"),
                                    cell(8, "-", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(9, "P", "सु", "su", "०"),
                                    cell(10, "G", "मि", "mi"),
                                    cell(11, "P", "र", "ra"),
                                    cell(12, "D", "न", "na")
                                ),
                                listOf(
                                    cell(13, "P", "की", "kee", "३"),
                                    cell(14, "G", "नो", "no"),
                                    cell(15, "R", "ऽ", "ऽ"),
                                    cell(16, "S", "ऽ", "ऽ")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: जब से तेरो नाम सुमिरन कीनो, मन पायो विश्राम।",
            lyricsRoman = "Sthayi: Jab se tero naam sumiran keeno, man paayo vishraam.",
            playTokens = NotationParser.parseSwaraTokens(
                "ग|G|4|320;रे|R|2|320;सा|S|0|340;ध़|D.|-3|340;सा|S|0|320;रे|R|2|320;ग|G|4|420;प|P|7|340;ग|G|4|320;रे|R|2|320;सा|S|0|540"
            ).ifEmpty { fallbackPlay }
        )
    ) + BhatkhandeUserCatalog.bhupaliCompositions(fallbackPlay)

    private fun durgaBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "durga_b1",
            title = "Durga Gunijan Gaavat",
            formEn = "Lakshangeet",
            formMr = "लक्षणगीत",
            taal = "Teental (16 Matras)",
            laya = "Madhya",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "R", "दु", "Du", "×"),
                                    cell(2, "m", "र्गा", "rgaa"),
                                    cell(3, "P", "गु", "gu"),
                                    cell(4, "D", "नि", "ni")
                                ),
                                listOf(
                                    cell(5, "m", "ज", "ja", "२"),
                                    cell(6, "P", "न", "na"),
                                    cell(7, "D", "गा", "gaa"),
                                    cell(8, "S'", "व", "va")
                                ),
                                listOf(
                                    cell(9, "S'", "ग", "Ga", "०"),
                                    cell(10, "D", "नि", "Ni"),
                                    cell(11, "P", "व", "va"),
                                    cell(12, "m", "र्जि", "rji")
                                ),
                                listOf(
                                    cell(13, "R", "त", "ta", "३"),
                                    cell(14, "S", "सु", "su"),
                                    cell(15, "D.", "हा", "haa"),
                                    cell(16, "S", "त", "ta")
                                )
                            )
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "m", "म", "Ma", "×"),
                                    cell(2, "P", "सा", "Sa"),
                                    cell(3, "D", "वा", "vaa"),
                                    cell(4, "S'", "दी", "di")
                                ),
                                listOf(
                                    cell(5, "S'", "सं", "sam", "२"),
                                    cell(6, "D", "वा", "vaa"),
                                    cell(7, "P", "दी", "di"),
                                    cell(8, "-", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(9, "m", "बि", "Bi", "०"),
                                    cell(10, "P", "ला", "laa"),
                                    cell(11, "D", "व", "va"),
                                    cell(12, "P", "ल", "la")
                                ),
                                listOf(
                                    cell(13, "m", "आ", "aa", "३"),
                                    cell(14, "R", "व", "va"),
                                    cell(15, "S", "त", "ta"),
                                    cell(16, "-", "ऽ", "ऽ")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: दुर्गा गुनिजन गावत, ग नि वर्जित सुहावत।\nअंतरा: म सा वादी संवादी, बिलावल थाट से आवत।",
            lyricsRoman = "Sthayi: Durga gunijan gaavat, Ga Ni varjit suhavat.\nAntara: Ma Sa vadi samvadi, Bilawal thaat se aavat.",
            playTokens = fallbackPlay
        )
    ) + BhatkhandeUserCatalog.durgaCompositions(fallbackPlay)

    private fun bhimpalasiBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bhimpalasi_b1",
            title = "Ja Ja Re Apne Mandirva",
            formEn = "Chhota Khayal",
            formMr = "छोटा ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Madhya–Drut",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "g", "जा", "Jaa", "×"),
                                    cell(2, "m", "ऽ", "ऽ"),
                                    cell(3, "P", "जा", "jaa"),
                                    cell(4, "m", "रे", "re")
                                ),
                                listOf(
                                    cell(5, "g", "अ", "a", "२"),
                                    cell(6, "m", "प", "pa"),
                                    cell(7, "g", "ने", "ne"),
                                    cell(8, "R", "मं", "man")
                                ),
                                listOf(
                                    cell(9, "S", "दि", "di", "०"),
                                    cell(10, "n.", "र", "ra"),
                                    cell(11, "S", "वा", "vaa"),
                                    cell(12, "-", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(13, "n.", "सु", "su", "३"),
                                    cell(14, "S", "न", "na"),
                                    cell(15, "g", "पा", "paa"),
                                    cell(16, "m", "वे", "ve")
                                )
                            )
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "m", "अ", "A", "×"),
                                    cell(2, "P", "ब", "ba"),
                                    cell(3, "n", "के", "ke"),
                                    cell(4, "S'", "बि", "bi")
                                ),
                                listOf(
                                    cell(5, "S'", "छु", "chhu", "२"),
                                    cell(6, "n", "रे", "re"),
                                    cell(7, "D", "ना", "naa"),
                                    cell(8, "P", "मि", "mi")
                                ),
                                listOf(
                                    cell(9, "m", "लो", "lo", "०"),
                                    cell(10, "P", "क", "ka"),
                                    cell(11, "g", "ब", "ba"),
                                    cell(12, "m", "हूँ", "hun")
                                ),
                                listOf(
                                    cell(13, "g", "बा", "baa", "३"),
                                    cell(14, "R", "व", "va"),
                                    cell(15, "S", "रि", "ri"),
                                    cell(16, "-", "या", "ya")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: जा जा रे अपने मंदिरवा, सुन पावेगी मोरी ननदिया।\nअंतरा: अबके बिछुरे ना मिलो कबहूँ, मैं तो भई बावरिया।",
            lyricsRoman = "Sthayi: Ja ja re apne mandirva, sun paavegi mori nanadiya.\nAntara: Abke bichhure na milo kabahun, main to bhai baavariya.",
            playTokens = fallbackPlay
        )
    ) + BhatkhandeUserCatalog.bhimpalasiCompositions(fallbackPlay)

    private fun bhairavBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bhairav_b1",
            title = "Jago Mohan Pyare",
            formEn = "Khayal",
            formMr = "ख्याल",
            taal = "Ektal (12 Matras)",
            laya = "Madhya",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "G", "जा", "Jaa", "×"),
                                    cell(2, "m", "गो", "go")
                                ),
                                listOf(
                                    cell(3, "d", "मो", "Mo", "०"),
                                    cell(4, "P", "ह", "ha")
                                ),
                                listOf(
                                    cell(5, "G", "न", "na", "२"),
                                    cell(6, "m", "प्या", "pyaa")
                                ),
                                listOf(
                                    cell(7, "r", "रे", "re", "०"),
                                    cell(8, "S", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(9, "S", "भो", "bho", "३"),
                                    cell(10, "r", "र", "ra")
                                ),
                                listOf(
                                    cell(11, "G", "भ", "bha", "४"),
                                    cell(12, "m", "ई", "ee")
                                )
                            )
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "m", "स", "Sa", "×"),
                                    cell(2, "P", "खा", "khaa")
                                ),
                                listOf(
                                    cell(3, "d", "स", "sa", "०"),
                                    cell(4, "N", "ब", "ba")
                                ),
                                listOf(
                                    cell(5, "S'", "द्वा", "dwaa", "२"),
                                    cell(6, "N", "र", "ra")
                                ),
                                listOf(
                                    cell(7, "d", "ख", "kha", "०"),
                                    cell(8, "P", "ड़े", "de")
                                ),
                                listOf(
                                    cell(9, "G", "नैं", "nain", "३"),
                                    cell(10, "m", "न", "na")
                                ),
                                listOf(
                                    cell(11, "r", "खो", "kho", "४"),
                                    cell(12, "S", "लो", "lo")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: जागो मोहन प्यारे, भोर भई अब रैण कहाँ।\nअंतरा: सखा सब द्वार खड़े तुम्हरे, नैन खोलो नंदलाल।",
            lyricsRoman = "Sthayi: Jago Mohan pyare, bhor bhai ab rain kahan.\nAntara: Sakha sab dwaar khade tumhare, nain kholo Nandlal.",
            playTokens = fallbackPlay
        )
    )

    private fun bageshriBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bageshri_b1",
            title = "Kaun Gat Bhai Mori",
            formEn = "Khayal",
            formMr = "ख्याल",
            taal = "Ektal (12 Matras)",
            laya = "Madhya",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "D.", "कौ", "Kau", "×"),
                                    cell(2, "n.", "न", "na")
                                ),
                                listOf(
                                    cell(3, "S", "ग", "ga", "०"),
                                    cell(4, "m", "त", "ta")
                                ),
                                listOf(
                                    cell(5, "m", "भ", "bha", "२"),
                                    cell(6, "g", "ई", "ee")
                                ),
                                listOf(
                                    cell(7, "R", "मो", "mo", "०"),
                                    cell(8, "S", "री", "ri")
                                ),
                                listOf(
                                    cell(9, "g", "पि", "pi", "३"),
                                    cell(10, "m", "या", "ya")
                                ),
                                listOf(
                                    cell(11, "D", "बि", "bi", "४"),
                                    cell(12, "n", "न", "na")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: कौन गत भई मोरी, पिया बिन जिया ना माने।",
            lyricsRoman = "Sthayi: Kaun gat bhai mori, piya bin jiya na maane.",
            playTokens = fallbackPlay
        )
    )

    private fun malkaunsBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "malkauns_b1",
            title = "Tadare Dani Dim",
            formEn = "Tarana",
            formMr = "तराणा",
            taal = "Teental (16 Matras)",
            laya = "Drut",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "g", "त", "Ta", "×"),
                                    cell(2, "m", "द", "da"),
                                    cell(3, "d", "रे", "re"),
                                    cell(4, "n", "दा", "daa")
                                ),
                                listOf(
                                    cell(5, "S'", "नि", "ni", "२"),
                                    cell(6, "n", "तू", "toom"),
                                    cell(7, "d", "म", "ta"),
                                    cell(8, "m", "न", "na")
                                ),
                                listOf(
                                    cell(9, "g", "दे", "de", "०"),
                                    cell(10, "m", "रे", "re"),
                                    cell(11, "g", "ना", "naa"),
                                    cell(12, "S", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(13, "d.", "य", "ya", "३"),
                                    cell(14, "n.", "ल", "la"),
                                    cell(15, "S", "ली", "lee"),
                                    cell(16, "g", "ऽ", "ऽ")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "तराना: तदरे दानि तूम तन देरे ना, यलली यललूम तन देरे ना।",
            lyricsRoman = "Tarana: Tadare daani toom tana dere na, yalali yalaloom tana dere na.",
            playTokens = fallbackPlay
        )
    )

    private fun puriyaDhanashreeBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "puriya_b1",
            title = "Payaliya Jhankar Mori",
            formEn = "Chhota Khayal",
            formMr = "छोटा ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Madhya–Drut",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "N.", "पा", "Paa", "×"),
                                    cell(2, "r", "य", "ya"),
                                    cell(3, "G", "लि", "li"),
                                    cell(4, "M'", "या", "ya")
                                ),
                                listOf(
                                    cell(5, "P", "झ", "jha", "२"),
                                    cell(6, "d", "न", "na"),
                                    cell(7, "P", "का", "kaa"),
                                    cell(8, "M'", "र", "ra")
                                ),
                                listOf(
                                    cell(9, "G", "मो", "mo", "०"),
                                    cell(10, "M'", "री", "ri"),
                                    cell(11, "G", "झ", "jha"),
                                    cell(12, "r", "न", "na")
                                ),
                                listOf(
                                    cell(13, "S", "बा", "baa", "३"),
                                    cell(14, "r", "जे", "je"),
                                    cell(15, "S", "ऽ", "ऽ"),
                                    cell(16, "-", "ऽ", "ऽ")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: पायलिया झनकार मोरी, झन बाजे पिय द्वारे।",
            lyricsRoman = "Sthayi: Payaliya jhankar mori, jhan baaje piy dwaare.",
            playTokens = fallbackPlay
        )
    )

    private fun miyanTodiBandishes(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "todi_b1",
            title = "Garva Main Sanga Laagi",
            formEn = "Chhota Khayal",
            formMr = "छोटा ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Madhya",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    cell(1, "d.", "ग", "Ga", "×"),
                                    cell(2, "N.", "र", "ra"),
                                    cell(3, "S", "वा", "vaa"),
                                    cell(4, "r", "मैं", "main")
                                ),
                                listOf(
                                    cell(5, "g", "सं", "sam", "२"),
                                    cell(6, "M'", "ग", "ga"),
                                    cell(7, "d", "ला", "laa"),
                                    cell(8, "P", "गी", "gi")
                                ),
                                listOf(
                                    cell(9, "M'", "र", "ra", "०"),
                                    cell(10, "g", "सी", "see"),
                                    cell(11, "r", "ले", "le"),
                                    cell(12, "S", "ऽ", "ऽ")
                                ),
                                listOf(
                                    cell(13, "r", "प", "pa", "३"),
                                    cell(14, "g", "ल", "la"),
                                    cell(15, "r", "सु", "su"),
                                    cell(16, "S", "हा", "haa")
                                )
                            )
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: गरवा मैं संग लागी, रसीले पल सुहावन।",
            lyricsRoman = "Sthayi: Garva main sanga laagi, raseele pal suhavan.",
            playTokens = fallbackPlay
        )
    )

    fun curatedForRaag(raagId: String, fallbackPlay: List<SwaraToken>): List<BandishComposition> =
        when (raagId) {
            "raag_yaman_l1" -> yamanBandishes(fallbackPlay)
            "raag_bhupali_l2" -> bhupaliBandishes(fallbackPlay)
            "raag_durga_l2" -> durgaBandishes(fallbackPlay)
            "raag_bhimpalasi_l3" -> bhimpalasiBandishes(fallbackPlay)
            "raag_bhairav_l3" -> bhairavBandishes(fallbackPlay)
            "raag_bageshri_l4" -> bageshriBandishes(fallbackPlay)
            "raag_malkauns_l5" -> malkaunsBandishes(fallbackPlay)
            "raag_puriya_dhanashree_l6" -> puriyaDhanashreeBandishes(fallbackPlay)
            "raag_miyan_todi_l7" -> miyanTodiBandishes(fallbackPlay)
            else -> BhatkhandeCatalogExtra.curatedForExtraRaag(raagId, fallbackPlay)
        }
}

/**
 * Combines curated Bhatkhande Bandishes with any admin/cloud overrides and
 * standalone `subType == "BANDISH"` curriculum items linked to this Raag.
 */
fun buildBandishesForRaag(
    raag: CurriculumItemEntity,
    extraBandishItems: List<CurriculumItemEntity>,
    fallbackPlay: List<SwaraToken>
): List<BandishComposition> {
    val result = mutableListOf<BandishComposition>()
    val savedFromJson = if (raag.compositionsJson.isNotBlank()) {
        BandishJsonCodec.decode(raag.compositionsJson)
    } else {
        emptyList()
    }
    val curated = BhatkhandeBandishCatalog.curatedForRaag(raag.id, fallbackPlay)

    if (savedFromJson.isNotEmpty() &&
        (extraBandishItems.isEmpty() || raag.sharingTier == "PUBLIC_APPROVED")
    ) {
        result.addAll(savedFromJson)
    } else if (extraBandishItems.isEmpty() &&
        curated.isNotEmpty() &&
        raag.contentSource == "SEED"
    ) {
        result.addAll(curated)
    } else if (raag.bandishTitle.isNotBlank() &&
        (extraBandishItems.isEmpty() || raag.sharingTier == "PUBLIC_APPROVED")
    ) {
        val cleanTitle = raag.bandishTitle
            .substringAfter("Bandish:")
            .substringAfter("Sargamgeet:")
            .substringAfter("Lakshangeet:")
            .substringAfter("Vilambit Khyal:")
            .substringAfter("Dhrut Khyal:")
            .substringAfter("Dhrupad:")
            .substringAfter("Dhamar:")
            .substringAfter("Dhamaar:")
            .substringAfter("Tarana:")
            .trim()
            .ifBlank { raag.bandishTitle }
        val category = inferCompositionCategoryFromText(raag.bandishTitle, raag.bandishTaal)
        result.add(
            BandishComposition(
                id = "${raag.id}_primary",
                title = cleanTitle,
                formEn = category.labelEn,
                formMr = category.labelMr,
                taal = raag.bandishTaal,
                laya = if (category == CompositionCategory.VILAMBIT_KHYAL) "Vilambit" else "Madhya",
                layaTag = if (category == CompositionCategory.VILAMBIT_KHYAL) BandishLaya.VILAMBIT else BandishLaya.MADHYA,
                lyricsDevanagari = raag.bandishLyricsDevanagari,
                lyricsRoman = raag.bandishLyricsRoman,
                playTokens = fallbackPlay
            )
        )
    }

    extraBandishItems.forEach { item ->
        val extraPlay = NotationParser.parseSwaraTokens(item.arohTokens).ifEmpty { fallbackPlay }
        val rawTitle = item.bandishTitle.ifBlank { item.titleEn }
        val category = inferCompositionCategoryFromText("${item.bandishTitle} ${item.titleEn}", item.bandishTaal)
        result.add(
            BandishComposition(
                id = item.id,
                title = rawTitle,
                formEn = category.labelEn,
                formMr = category.labelMr,
                taal = item.bandishTaal,
                laya = if (category == CompositionCategory.VILAMBIT_KHYAL) "Vilambit" else "Madhya",
                layaTag = if (category == CompositionCategory.VILAMBIT_KHYAL) BandishLaya.VILAMBIT else BandishLaya.MADHYA,
                lyricsDevanagari = item.bandishLyricsDevanagari.ifBlank { item.bodyMr },
                lyricsRoman = item.bandishLyricsRoman.ifBlank { item.bodyEn },
                playTokens = extraPlay
            )
        )
    }

    return result
}

/**
 * Renders a single swara glyph in either Pt. Bhatkhande or Pt. V. D. Paluskar notation:
 *
 * Bhatkhande (default):
 * - Komal: crisp horizontal underline directly beneath the glyph
 * - Teevra Ma: crisp vertical tick above the glyph
 * - Mandra (octave -1): dot BELOW the glyph (and below the komal line when komal)
 * - Taar (octave +1): dot ABOVE the glyph
 *
 * Paluskar:
 * - Komal: slanted halant stroke (\) beneath the glyph
 * - Teevra Ma: inverted/reverse slanting stroke (/) beneath the glyph
 * - Mandra (octave -1): dot ABOVE the glyph
 * - Taar (octave +1): vertical stroke (|) ABOVE the glyph
 */
@Composable
fun BhatkhandeSwaraGlyph(
    swara: BhatkhandeSwara,
    language: NaadLanguage,
    color: Color,
    fontSize: TextUnit = 14.sp,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    modifier: Modifier = Modifier
) {
    val isMr = language == NaadLanguage.MR
    val isPaluskar = notationSystem == NotationSystem.PALUSKAR
    if (swara.isRest) {
        Text(
            text = ",",
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = color.copy(alpha = 0.65f),
            textAlign = TextAlign.Center,
            modifier = modifier
        )
        return
    }
    if (swara.isSustain) {
        Text(
            text = "–",
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = color.copy(alpha = 0.55f),
            textAlign = TextAlign.Center,
            modifier = modifier
        )
        return
    }

    val glyphText = if (isMr) swara.glyphMr else swara.glyphEn
    val dotSize = if (fontSize.value >= 15f) 3.8.dp else 3.2.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Upper sign slot
        Box(
            modifier = Modifier.height(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isPaluskar) {
                when {
                    swara.octave > 0 -> {
                        // Paluskar Taar saptak: vertical stroke above
                        Box(
                            modifier = Modifier
                                .width(1.6.dp)
                                .height(5.5.dp)
                                .background(color, RoundedCornerShape(1.dp))
                        )
                    }
                    swara.octave < 0 -> {
                        // Paluskar Mandra saptak: dot above
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .background(color, CircleShape)
                        )
                    }
                }
            } else {
                when {
                    swara.isTeevra -> {
                        Box(
                            modifier = Modifier
                                .width(1.6.dp)
                                .height(5.5.dp)
                                .background(color, RoundedCornerShape(1.dp))
                        )
                    }
                    swara.octave > 0 -> {
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .background(color, CircleShape)
                        )
                    }
                }
            }
        }

        // Swara text + Bhatkhande komal underline OR Paluskar halant / reverse-halant
        Text(
            text = glyphText,
            fontFamily = if (isMr) NotoSansDevanagariFamily else MaterialTheme.typography.titleSmall.fontFamily,
            fontSize = fontSize,
            lineHeight = (fontSize.value + 3f).sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = when {
                !isPaluskar && swara.isKomal -> {
                    Modifier
                        .padding(bottom = 1.dp)
                        .drawBehind {
                            val y = size.height - 0.5.dp.toPx()
                            drawLine(
                                color = color,
                                start = Offset(0.dp.toPx(), y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.4.dp.toPx()
                            )
                        }
                }
                else -> Modifier
            }
        )

        // Lower sign slot
        Box(
            modifier = Modifier.height(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isPaluskar) {
                when {
                    swara.isKomal -> {
                        // Paluskar Komal: slanted halant stroke (\) below swara
                        Canvas(modifier = Modifier.size(width = 7.dp, height = 6.dp)) {
                            drawLine(
                                color = color,
                                start = Offset(size.width * 0.2f, 0.5.dp.toPx()),
                                end = Offset(size.width * 0.8f, size.height - 0.5.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    swara.isTeevra -> {
                        // Paluskar Teevra Ma: inverted/reverse slant stroke (/) below swara
                        Canvas(modifier = Modifier.size(width = 7.dp, height = 6.dp)) {
                            drawLine(
                                color = color,
                                start = Offset(size.width * 0.8f, 0.5.dp.toPx()),
                                end = Offset(size.width * 0.2f, size.height - 0.5.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            } else {
                if (swara.octave < 0) {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .background(color, CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * Curved Bhatkhande slur arc:
 * - isLower = true: Chandra / lower arc grouping multiple swaras into 1 single matra
 * - isLower = false: Upper arc indicating a Meend (glide)
 */
@Composable
private fun BhatkhandeArc(
    color: Color,
    isLower: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.height(5.dp)) {
        val path = Path().apply {
            if (isLower) {
                moveTo(2f, 0.5f)
                quadraticTo(size.width / 2f, size.height + 2.5f, size.width - 2f, 0.5f)
            } else {
                moveTo(2f, size.height - 0.5f)
                quadraticTo(size.width / 2f, -2.5f, size.width - 2f, size.height - 0.5f)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BhatkhandeSectionGrid(
    section: BhatkhandeSection,
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    startCellIndex: Int = 0,
    activeCellIndex: Int = -1,
    isSectionPlaying: Boolean = false,
    onPlaySection: (() -> Unit)? = null,
    onCellTap: ((BhatkhandeCell, Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val isPaluskar = notationSystem == NotationSystem.PALUSKAR

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isMr) section.labelMr else section.labelEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (onPlaySection != null) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onPlaySection),
                    shape = RoundedCornerShape(50),
                    color = if (isSectionPlaying) ext.ink else ext.tint,
                    border = BorderStroke(1.dp, if (isSectionPlaying) ext.ink else ext.hairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSectionPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (isMr) {
                                if (isSectionPlaying) "थांबवा" else "${section.labelMr} ऐका"
                            } else {
                                if (isSectionPlaying) "Stop" else "Play ${section.labelEn}"
                            },
                            tint = if (isSectionPlaying) {
                                if (ext.isDarkCardTheme) ext.canvas else Color.White
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isSectionPlaying) {
                                if (isMr) "थांबवा" else "Stop"
                            } else {
                                if (isMr) "ऐका" else "Play"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSectionPlaying) {
                                if (ext.isDarkCardTheme) ext.canvas else Color.White
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }
        }

        var runningCellIndex = startCellIndex
        section.avartans.forEachIndexed { avIdx, avartan ->
            if (avIdx > 0) {
                HorizontalDivider(color = ext.hairline.copy(alpha = 0.6f))
            }
            val startIndexForAvartan = runningCellIndex
            runningCellIndex += avartan.vibhags.sumOf { it.size }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val containerWidthDp = maxWidth.value
                val cellWidthDp: (BhatkhandeCell) -> Float = { cell ->
                    val isMulti = cell.notes.size > 1
                    when {
                        isMulti && !isMr -> 50f
                        isMulti -> 44f
                        !isMr -> 34f
                        else -> 32f
                    }
                }
                val vibhagMinWidthDp: (List<BhatkhandeCell>) -> Float = { vibhag ->
                    val cellsSum = vibhag.sumOf { cellWidthDp(it).toDouble() }.toFloat()
                    val gaps = ((vibhag.size - 1).coerceAtLeast(0)) * 2f
                    cellsSum + gaps + 10f
                }
                val fullWidthRequiredDp = avartan.vibhags.sumOf { vibhagMinWidthDp(it).toDouble() }.toFloat() +
                    ((avartan.vibhags.size - 1).coerceAtLeast(0)) * 6f

                val avartanRows: List<List<List<BhatkhandeCell>>> = if (
                    containerWidthDp >= fullWidthRequiredDp || avartan.vibhags.size <= 1
                ) {
                    listOf(avartan.vibhags)
                } else {
                    val splitAt = (avartan.vibhags.size + 1) / 2
                    listOf(
                        avartan.vibhags.take(splitAt),
                        avartan.vibhags.drop(splitAt)
                    ).filter { it.isNotEmpty() }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var rowCellIndex = startIndexForAvartan
                    avartanRows.forEach { rowVibhags ->
                        val rowStartCellIndex = rowCellIndex
                        rowCellIndex += rowVibhags.sumOf { it.size }

                        val rowMinWidthDp = rowVibhags.sumOf { vibhagMinWidthDp(it).toDouble() }.toFloat() +
                            ((rowVibhags.size - 1).coerceAtLeast(0)) * 6f
                        val fitsRowWidth = containerWidthDp >= rowMinWidthDp

                        val rowModifier = if (fitsRowWidth) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        }

                        Row(
                            modifier = rowModifier,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            var vibhagCellIndex = rowStartCellIndex
                            rowVibhags.forEach { vibhag ->
                                val currentVibhagStart = vibhagCellIndex
                                vibhagCellIndex += vibhag.size
                                val vibhagWeight = vibhag.sumOf {
                                    if (it.notes.size > 1) 1.35 else 1.0
                                }.toFloat().coerceAtLeast(1f)

                                Surface(
                                    modifier = if (fitsRowWidth) {
                                        Modifier.weight(vibhagWeight)
                                    } else {
                                        Modifier.widthIn(min = vibhagMinWidthDp(vibhag).dp)
                                    },
                                    shape = RoundedCornerShape(if (isPaluskar) 4.dp else 10.dp),
                                    color = ext.tint,
                                    border = if (isPaluskar) null else BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 3.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        vibhag.forEachIndexed { idx, cell ->
                                            val thisCellIndex = currentVibhagStart + idx
                                            val isActive = activeCellIndex == thisCellIndex
                                            if (idx > 0) {
                                                Spacer(Modifier.width(2.dp))
                                            }
                                            val isMultiNote = cell.notes.size > 1
                                            val cellWeight = if (isMultiNote) 1.35f else 1f
                                            val cellFg = if (isActive) MaterialTheme.colorScheme.onPrimary else ext.ink
                                            val cellSubFg = if (isActive) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else ext.secondaryInk

                                            Column(
                                                modifier = (if (fitsRowWidth) {
                                                    Modifier.weight(cellWeight)
                                                } else {
                                                    Modifier.widthIn(min = cellWidthDp(cell).dp)
                                                })
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isActive) ext.activeNoteFill else Color.Transparent)
                                                    .let { base ->
                                                        if (onCellTap != null) {
                                                            base.clickable { onCellTap(cell, thisCellIndex) }
                                                        } else {
                                                            base
                                                        }
                                                    }
                                                    .padding(horizontal = 2.dp, vertical = 3.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                            ) {
                                                Text(
                                                    text = "${cell.matra}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    color = if (isActive) cellSubFg else ext.secondaryInk.copy(alpha = 0.65f),
                                                    maxLines = 1
                                                )

                                                if (cell.isMeend && isMultiNote) {
                                                    BhatkhandeArc(
                                                        color = if (isActive) cellFg else MaterialTheme.colorScheme.primary,
                                                        isLower = false,
                                                        modifier = Modifier.width(if (isMr) 30.dp else 38.dp)
                                                    )
                                                } else {
                                                    Spacer(Modifier.height(2.dp))
                                                }

                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.height(31.dp)
                                                ) {
                                                    cell.notes.forEach { swara ->
                                                        BhatkhandeSwaraGlyph(
                                                            swara = swara,
                                                            language = language,
                                                            color = cellFg,
                                                            fontSize = if (isMultiNote && !isMr) 12.sp else if (isMr) 14.sp else 13.sp,
                                                            notationSystem = notationSystem
                                                        )
                                                    }
                                                }

                                                if (isMultiNote) {
                                                    BhatkhandeArc(
                                                        color = cellFg.copy(alpha = 0.85f),
                                                        isLower = true,
                                                        modifier = Modifier.width(if (isMr) 30.dp else 38.dp)
                                                    )
                                                } else {
                                                    Spacer(Modifier.height(3.dp))
                                                }

                                                Text(
                                                    text = if (isMr) cell.lyricDevanagari else cell.lyricRoman,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = if (isMr) NotoSansDevanagariFamily else MaterialTheme.typography.labelSmall.fontFamily,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = cellSubFg,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )

                                                Box(
                                                    modifier = Modifier.height(15.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    val displaySign = formatTaalSign(
                                                        bhatkhandeSign = cell.taalSign,
                                                        matraNumber = cell.matra,
                                                        notationSystem = notationSystem,
                                                        language = language
                                                    )
                                                    if (displaySign.isNotBlank()) {
                                                        Text(
                                                            text = displaySign,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = when {
                                                                isActive -> cellFg
                                                                cell.taalSign.trim() in setOf("×", "X", "x") -> MaterialTheme.colorScheme.primary
                                                                else -> ext.saffronToday
                                                            }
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
    }
}

/**
 * Clean visual reference sheet for Pt. Bhatkhande or Pt. V. D. Paluskar Swaralipi signs.
 */
@Composable
fun BhatkhandeLegendDialog(
    language: NaadLanguage,
    notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    onDismiss: () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val isPaluskar = notationSystem == NotationSystem.PALUSKAR

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = when {
                    isPaluskar && isMr -> "पलुस्कर स्वरलिपी चिन्हे"
                    isPaluskar -> "Paluskar Notation Signs"
                    isMr -> "भातखंडे स्वरलिपी चिन्हे"
                    else -> "Bhatkhande Notation Signs"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = ext.ink
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LegendGlyphRow(
                    example = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("सा", "Sa"), language, ext.ink, notationSystem = notationSystem)
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("रे", "Re"), language, ext.ink, notationSystem = notationSystem)
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("ग", "Ga"), language, ext.ink, notationSystem = notationSystem)
                        }
                    },
                    label = if (isMr) "शुद्ध स्वर" else "Shuddha (natural note)",
                    desc = if (isMr) "कोणतेही चिन्ह नाही" else "No sign"
                )
                LegendGlyphRow(
                    example = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("रे", "Re", isKomal = true), language, ext.ink, notationSystem = notationSystem)
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("ग", "Ga", isKomal = true), language, ext.ink, notationSystem = notationSystem)
                        }
                    },
                    label = if (isMr) "कोमल स्वर" else "Komal (flat note)",
                    desc = when {
                        isPaluskar && isMr -> "स्वराखाली तिरपी हलंत रेघ"
                        isPaluskar -> "Slanted halant stroke below"
                        isMr -> "स्वराखाली आडवी रेघ"
                        else -> "Horizontal line underneath"
                    }
                )
                LegendGlyphRow(
                    example = {
                        BhatkhandeSwaraGlyph(BhatkhandeSwara("म", "Ma", isTeevra = true), language, ext.ink, notationSystem = notationSystem)
                    },
                    label = if (isMr) "तीव्र मध्यम" else "Teevra Ma (sharp)",
                    desc = when {
                        isPaluskar && isMr -> "म खाली उलटी तिरपी रेघ"
                        isPaluskar -> "Reverse slant stroke below Ma"
                        isMr -> "म वर उभी रेघ"
                        else -> "Vertical tick above Ma"
                    }
                )
                LegendGlyphRow(
                    example = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("नि", "Ni", octave = -1), language, ext.ink, notationSystem = notationSystem)
                            BhatkhandeSwaraGlyph(BhatkhandeSwara("ध", "Dha", isKomal = true, octave = -1), language, ext.ink, notationSystem = notationSystem)
                        }
                    },
                    label = if (isMr) "मंद्र सप्तक" else "Mandra (lower octave)",
                    desc = when {
                        isPaluskar && isMr -> "स्वरावर टिंब"
                        isPaluskar -> "Dot above the swara"
                        isMr -> "स्वराखाली टिंब"
                        else -> "Dot below (under komal line)"
                    }
                )
                LegendGlyphRow(
                    example = {
                        BhatkhandeSwaraGlyph(BhatkhandeSwara("सा", "Sa", octave = 1), language, ext.ink, notationSystem = notationSystem)
                    },
                    label = if (isMr) "तार सप्तक" else "Taar (upper octave)",
                    desc = when {
                        isPaluskar && isMr -> "स्वरावर उभी रेघ"
                        isPaluskar -> "Vertical stroke above"
                        isMr -> "स्वरावर टिंब"
                        else -> "Dot above"
                    }
                )
                LegendGlyphRow(
                    example = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                BhatkhandeSwaraGlyph(BhatkhandeSwara("म", "Ma", isTeevra = true), language, ext.ink, fontSize = 12.sp, notationSystem = notationSystem)
                                BhatkhandeSwaraGlyph(BhatkhandeSwara("ग", "Ga"), language, ext.ink, fontSize = 12.sp, notationSystem = notationSystem)
                            }
                            BhatkhandeArc(color = ext.ink, isLower = true, modifier = Modifier.width(38.dp))
                        }
                    },
                    label = if (isMr) "एका मात्रेत अनेक स्वर" else "Multi-note beat",
                    desc = if (isMr) "खालील कंसाने जोडलेले" else "Lower curved arc (1 matra)"
                )
                LegendTextRow(
                    symbol = "–  /  ऽ",
                    label = if (isMr) "अवग्रह (वाढवणे)" else "Avagraha (sustain)",
                    desc = if (isMr) "स्वर (–) व शब्द (ऽ) पुढील मात्रेत वाढवणे" else "Extend previous note (–) or syllable (ऽ)"
                )
                LegendTextRow(
                    symbol = when {
                        isPaluskar && isMr -> "१  ५  +"
                        isPaluskar -> "1  5  +"
                        isMr -> "×  २  ०  ३"
                        else -> "×  2  0  3"
                    },
                    label = if (isMr) "सम, ताली, खाली" else "Sam, Taali, Khaali",
                    desc = when {
                        isPaluskar && isMr -> "१ सम · मात्रा क्र. ताली · + खाली"
                        isPaluskar -> "1 Sam · Beat # Clap · + Wave"
                        isMr -> "× सम · २/३/४ ताली · ० खाली"
                        else -> "× Sam · 2/3/4 Clap · 0 Wave"
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isMr) "ठीक आहे" else "Close")
            }
        }
    )
}

@Composable
private fun LegendGlyphRow(
    example: @Composable () -> Unit,
    label: String,
    desc: String
) {
    val ext = NaadTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ext.tint,
            border = BorderStroke(1.dp, ext.hairline),
            modifier = Modifier.width(68.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
            ) {
                example()
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = ext.ink)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
        }
    }
}

@Composable
private fun LegendTextRow(
    symbol: String,
    label: String,
    desc: String
) {
    val ext = NaadTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ext.tint,
            border = BorderStroke(1.dp, ext.hairline),
            modifier = Modifier.width(68.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
            ) {
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = ext.ink)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
        }
    }
}
