package com.example.ui.admin

import com.example.model.NaadLanguage
import com.example.ui.student.BandishComposition
import com.example.ui.student.BandishLaya
import com.example.ui.student.BhatkhandeAvartan
import com.example.ui.student.BhatkhandeCell
import com.example.ui.student.BhatkhandeSection
import com.example.ui.student.BhatkhandeSwara
import com.example.ui.student.CompositionCategory
import com.example.ui.student.localizeLayaLabel
import com.example.ui.student.localizeTaalLabel

/**
 * Standard dropdown catalogs and structured metadata parser/formatter
 * for the Admin Raag Editor.
 */
internal object AdminRaagOptions {
    val thaats = listOf(
        "Bilawal Thaat",
        "Kalyan Thaat",
        "Khamaj Thaat",
        "Bhairav Thaat",
        "Poorvi Thaat",
        "Marwa Thaat",
        "Kafi Thaat",
        "Asavari Thaat",
        "Bhairavi Thaat",
        "Todi Thaat",
        "Other / Mixed"
    )

    private val thaatMrMap = mapOf(
        "Bilawal Thaat" to "बिलावल थाट",
        "Kalyan Thaat" to "कल्याण थाट",
        "Khamaj Thaat" to "खमाज थाट",
        "Bhairav Thaat" to "भैरव थाट",
        "Poorvi Thaat" to "पूर्वी थाट",
        "Marwa Thaat" to "मारवा थाट",
        "Kafi Thaat" to "काफी थाट",
        "Asavari Thaat" to "आसावरी थाट",
        "Bhairavi Thaat" to "भैरवी थाट",
        "Todi Thaat" to "तोडी थाट",
        "Other / Mixed" to "इतर / मिश्र"
    )

    val vadiSamvadiSwaras = listOf(
        "Sa",
        "Re",
        "re (Komal)",
        "Ga",
        "ga (Komal)",
        "Ma",
        "Ma' (Teevra)",
        "Pa",
        "Dha",
        "dha (Komal)",
        "Ni",
        "ni (Komal)"
    )

    private val vadiMrMap = mapOf(
        "Sa" to "सा",
        "Re" to "रे",
        "re (Komal)" to "रे॒ (कोमल)",
        "Ga" to "ग",
        "ga (Komal)" to "ग॒ (कोमल)",
        "Ma" to "म",
        "Ma' (Teevra)" to "म॑ (तीव्र)",
        "Pa" to "प",
        "Dha" to "ध",
        "dha (Komal)" to "ध॒ (कोमल)",
        "Ni" to "नि",
        "ni (Komal)" to "नि॒ (कोमल)"
    )

    val jaatis = listOf(
        "Audav–Audav",
        "Audav–Shadav",
        "Audav–Sampoorna",
        "Shadav–Audav",
        "Shadav–Shadav",
        "Shadav–Sampoorna",
        "Sampoorna–Audav",
        "Sampoorna–Shadav",
        "Sampoorna–Sampoorna"
    )

    private val jaatiMrMap = mapOf(
        "Audav–Audav" to "औडव–औडव",
        "Audav–Shadav" to "औडव–षाडव",
        "Audav–Sampoorna" to "औडव–संपूर्ण",
        "Shadav–Audav" to "षाडव–औडव",
        "Shadav–Shadav" to "षाडव–षाडव",
        "Shadav–Sampoorna" to "षाडव–संपूर्ण",
        "Sampoorna–Audav" to "संपूर्ण–औडव",
        "Sampoorna–Shadav" to "संपूर्ण–षाडव",
        "Sampoorna–Sampoorna" to "संपूर्ण–संपूर्ण"
    )

    val times = listOf(
        "Early Morning (Sandhi Prakash)",
        "Morning (1st Prahar)",
        "Late Morning (2nd Prahar)",
        "Afternoon (3rd Prahar)",
        "Late Afternoon (4th Prahar)",
        "Evening 1st Prahar",
        "Evening (Sandhi Prakash)",
        "Night (1st Prahar)",
        "Night (2nd Prahar)",
        "Midnight (3rd Prahar)",
        "Late Night (4th Prahar)",
        "All Times (Sarvakalik)"
    )

    private val timeMrMap = mapOf(
        "Early Morning (Sandhi Prakash)" to "पहाट (संधीप्रकाश)",
        "Morning (1st Prahar)" to "सकाळ (प्रथम प्रहर)",
        "Late Morning (2nd Prahar)" to "सकाळचा उत्तरार्ध (दुसरा प्रहर)",
        "Afternoon (3rd Prahar)" to "दुपार (तिसरा प्रहर)",
        "Late Afternoon (4th Prahar)" to "तिन्हीसांजा (चौथा प्रहर)",
        "Evening 1st Prahar" to "संध्याकाळ (प्रथम प्रहर)",
        "Evening (Sandhi Prakash)" to "सायंकाळ (संधीप्रकाश)",
        "Night (1st Prahar)" to "रात्रीचा प्रथम प्रहर",
        "Night (2nd Prahar)" to "रात्रीचा दुसरा प्रहर",
        "Midnight (3rd Prahar)" to "मध्यरात्र (तिसरा प्रहर)",
        "Late Night (4th Prahar)" to "उत्तररात्र (चौथा प्रहर)",
        "All Times (Sarvakalik)" to "सर्वकालीन"
    )

    val forms = listOf(
        "Sargamgeet" to "सरगमगीत",
        "Lakshangeet" to "लक्षणगीत",
        "Chhota Khayal" to "छोटा ख्याल",
        "Vilambit Khyal" to "विलंबित ख्याल",
        "Dhrupad" to "ध्रुपद",
        "Dhamar" to "धमार",
        "Tarana" to "तराणा",
        "Alaap" to "आलाप",
        "Taan" to "तान",
        "Hori / Khayal" to "होरी / ख्याल"
    )

    val layas = listOf("Vilambit", "Madhya", "Drut")

    val taalOptions = listOf(
        "Teental (16 Matras)" to 16,
        "Ektaal (12 Matras)" to 12,
        "Jhaptal (10 Matras)" to 10,
        "Dadra (6 Matras)" to 6,
        "Rupak (7 Matras)" to 7,
        "Keherwa (8 Matras)" to 8,
        "Dhamar (14 Matras)" to 14
    )

    val taalSigns = listOf(
        "" to "None",
        "×" to "× (Sam)",
        "0" to "0 (Khali)",
        "2" to "2 (Tali)",
        "3" to "3 (Tali)",
        "4" to "4 (Tali)"
    )

    private val taalSignMrMap = mapOf(
        "" to "काही नाही",
        "×" to "× (सम)",
        "0" to "० (खाली)",
        "2" to "२ (टाळी)",
        "3" to "३ (टाळी)",
        "4" to "४ (टाळी)"
    )

    val baseSwaras = listOf(
        "Sa" to "सा",
        "Re" to "रे",
        "Ga" to "ग",
        "Ma" to "म",
        "Pa" to "प",
        "Dha" to "ध",
        "Ni" to "नि"
    )

    fun thaatLabel(value: String, language: NaadLanguage): String =
        if (language == NaadLanguage.MR) thaatMrMap[value] ?: value else value

    fun vadiLabel(value: String, language: NaadLanguage): String =
        if (language == NaadLanguage.MR) vadiMrMap[value] ?: value else value

    fun jaatiLabel(value: String, language: NaadLanguage): String =
        if (language == NaadLanguage.MR) jaatiMrMap[value] ?: value else value

    fun timeLabel(value: String, language: NaadLanguage): String =
        if (language == NaadLanguage.MR) timeMrMap[value] ?: value else value

    fun formLabel(formEn: String, formMr: String, language: NaadLanguage): String =
        if (language == NaadLanguage.MR) {
            formMr.ifBlank { forms.firstOrNull { it.first == formEn }?.second ?: formEn }
        } else {
            formEn
        }

    fun layaLabel(value: String, language: NaadLanguage): String =
        localizeLayaLabel(value, language)

    fun taalLabel(value: String, language: NaadLanguage): String =
        localizeTaalLabel(value, language)

    fun taalSignLabel(value: String, language: NaadLanguage): String =
        if (language == NaadLanguage.MR) {
            taalSignMrMap[value] ?: value.ifBlank { "काही नाही" }
        } else {
            taalSigns.firstOrNull { it.first == value }?.second ?: value.ifBlank { "None" }
        }

    fun pillarLabel(pillar: String, language: NaadLanguage): String = when (pillar) {
        "RAAG" -> if (language == NaadLanguage.MR) "राग" else "Raags"
        "TAALS" -> if (language == NaadLanguage.MR) "ताल" else "Taals"
        "THEORY" -> if (language == NaadLanguage.MR) "शास्त्र" else "Theory"
        "CHARTS" -> if (language == NaadLanguage.MR) "तक्ते" else "Charts"
        else -> pillar
    }

    fun pillarSingularLabel(pillar: String, language: NaadLanguage): String = when (pillar) {
        "RAAG" -> if (language == NaadLanguage.MR) "राग" else "Raag"
        "TAALS" -> if (language == NaadLanguage.MR) "ताल" else "Taal"
        "THEORY" -> if (language == NaadLanguage.MR) "शास्त्र पाठ" else "Theory"
        "CHARTS" -> if (language == NaadLanguage.MR) "तक्ता" else "Chart"
        else -> pillar
    }
}

internal data class ParsedRaagMetadata(
    val thaat: String,
    val vadi: String,
    val samvadi: String,
    val jaati: String,
    val time: String,
    val extraNotes: String
)

internal fun parseRaagMetadata(bodyEn: String, thaatOrGroup: String): ParsedRaagMetadata {
    val parts = bodyEn.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    var thaat = thaatOrGroup.trim()
    var vadi = ""
    var samvadi = ""
    var jaati = ""
    var time = ""
    val extras = mutableListOf<String>()

    parts.forEach { part ->
        val lower = part.lowercase()
        when {
            lower.startsWith("thaat:") -> thaat = part.substringAfter(":").trim()
            lower.startsWith("vadi:") -> vadi = part.substringAfter(":").trim()
            lower.startsWith("samvadi:") -> samvadi = part.substringAfter(":").trim()
            lower.startsWith("jaati:") -> jaati = part.substringAfter(":").trim()
            lower.startsWith("time:") -> time = part.substringAfter(":").trim().removeSuffix(".")
            else -> extras.add(part)
        }
    }

    val matchedThaat = AdminRaagOptions.thaats.firstOrNull {
        it.equals(thaat, ignoreCase = true) ||
            it.substringBefore(" Thaat").equals(thaat.substringBefore(" Thaat"), ignoreCase = true)
    } ?: thaat.ifBlank { AdminRaagOptions.thaats.first() }

    val matchedVadi = AdminRaagOptions.vadiSamvadiSwaras.firstOrNull {
        it.equals(vadi, ignoreCase = true) || it.substringBefore(" ").equals(vadi, ignoreCase = true)
    } ?: vadi.ifBlank { "Sa" }

    val matchedSamvadi = AdminRaagOptions.vadiSamvadiSwaras.firstOrNull {
        it.equals(samvadi, ignoreCase = true) || it.substringBefore(" ").equals(samvadi, ignoreCase = true)
    } ?: samvadi.ifBlank { "Pa" }

    val normalizedJaati = jaati.substringBefore("(").trim().replace("-", "–")
    val matchedJaati = AdminRaagOptions.jaatis.firstOrNull {
        it.equals(normalizedJaati, ignoreCase = true)
    } ?: jaati.ifBlank { AdminRaagOptions.jaatis.first() }

    val matchedTime = AdminRaagOptions.times.firstOrNull {
        it.equals(time, ignoreCase = true) ||
            it.contains(time.substringBefore("(").trim(), ignoreCase = true) && time.isNotBlank()
    } ?: time.ifBlank { AdminRaagOptions.times[6] }

    val jaatiSuffix = jaati.substringAfter("(", "").takeIf { it.isNotBlank() }?.let { "($it" }
    val finalExtras = buildList {
        if (jaatiSuffix != null && extras.none { it.contains(jaatiSuffix.removeSuffix(")")) }) {
            add("Notes: ${jaatiSuffix.removePrefix("(").removeSuffix(")")}")
        }
        addAll(extras)
    }.joinToString(" | ")

    return ParsedRaagMetadata(
        thaat = matchedThaat,
        vadi = matchedVadi,
        samvadi = matchedSamvadi,
        jaati = matchedJaati,
        time = matchedTime,
        extraNotes = finalExtras
    )
}

internal fun buildRaagBodyEn(
    thaat: String,
    vadi: String,
    samvadi: String,
    jaati: String,
    time: String,
    extraNotes: String
): String {
    val cleanThaat = thaat.substringBefore(" Thaat").trim()
    return buildList {
        add("Thaat: $cleanThaat")
        add("Vadi: $vadi")
        add("Samvadi: $samvadi")
        add("Jaati: $jaati")
        add("Time: $time.")
        if (extraNotes.isNotBlank()) add(extraNotes.trim())
    }.joinToString(" | ")
}

internal fun buildRaagBodyMr(
    thaat: String,
    vadi: String,
    samvadi: String,
    jaati: String,
    time: String,
    extraNotes: String
): String {
    val cleanThaatMr = AdminRaagOptions.thaatLabel(thaat, NaadLanguage.MR)
        .removeSuffix(" थाट").trim()
    val vadiMr = AdminRaagOptions.vadiLabel(vadi, NaadLanguage.MR)
    val samvadiMr = AdminRaagOptions.vadiLabel(samvadi, NaadLanguage.MR)
    val jaatiMr = AdminRaagOptions.jaatiLabel(jaati, NaadLanguage.MR)
    val timeMr = AdminRaagOptions.timeLabel(time, NaadLanguage.MR)
    return buildList {
        add("थाट: $cleanThaatMr")
        add("वादी: $vadiMr")
        add("संवादी: $samvadiMr")
        add("जाती: $jaatiMr")
        add("समय: $timeMr.")
        if (extraNotes.isNotBlank()) add(extraNotes.trim())
    }.joinToString(" | ")
}

fun createBlankAvartan(taalLabel: String, startMatra: Int = 1): BhatkhandeAvartan {
    val vibhagSize = when {
        taalLabel.contains("12") -> 3
        taalLabel.contains("10") -> 5
        taalLabel.contains("6") -> 3
        else -> 4
    }
    val totalBeats = when {
        taalLabel.contains("12") -> 12
        taalLabel.contains("10") -> 10
        taalLabel.contains("6") -> 6
        taalLabel.contains("8") -> 8
        else -> 16
    }
    val defaultSigns = when (totalBeats) {
        16 -> mapOf(1 to "×", 5 to "2", 9 to "0", 13 to "3")
        12 -> mapOf(1 to "×", 4 to "2", 7 to "0", 10 to "3")
        10 -> mapOf(1 to "×", 6 to "0")
        8 -> mapOf(1 to "×", 5 to "0")
        else -> mapOf(1 to "×", 4 to "0")
    }
    val matras = (0 until totalBeats).map { offset ->
        ((startMatra - 1 + offset) % totalBeats) + 1
    }
    val cells = matras.map { m ->
        BhatkhandeCell(
            matra = m,
            notes = listOf(BhatkhandeSwara("–", "–", isSustain = true)),
            lyricDevanagari = "",
            lyricRoman = "",
            taalSign = defaultSigns[m].orEmpty()
        )
    }
    return BhatkhandeAvartan(cells.chunked(vibhagSize))
}

fun createBlankComposition(
    raagId: String,
    index: Int,
    category: CompositionCategory = CompositionCategory.DHRUT_KHYAL
): BandishComposition {
    val (formEn, formMr, laya, layaTag) = when (category) {
        CompositionCategory.SARGAMGEET -> Quad("Sargamgeet", "सरगमगीत", "Madhya", BandishLaya.MADHYA)
        CompositionCategory.LAKSHANGEET -> Quad("Lakshangeet", "लक्षणगीत", "Madhya", BandishLaya.MADHYA)
        CompositionCategory.VILAMBIT_KHYAL -> Quad("Vilambit Khyal", "विलंबित ख्याल", "Vilambit", BandishLaya.VILAMBIT)
        CompositionCategory.DHRUT_KHYAL -> Quad("Chhota Khayal", "छोटा ख्याल", "Drut", BandishLaya.DRUT)
        CompositionCategory.DHRUPAD -> Quad("Dhrupad", "ध्रुपद", "Vilambit", BandishLaya.VILAMBIT)
        CompositionCategory.DHAMAR -> Quad("Dhamar", "धमार", "Madhya", BandishLaya.MADHYA)
        CompositionCategory.TARANA -> Quad("Tarana", "तराणा", "Drut", BandishLaya.DRUT)
        CompositionCategory.ALAAP -> Quad("Alaap", "आलाप", "Vilambit", BandishLaya.VILAMBIT)
        CompositionCategory.TAAN -> Quad("Taan", "तान", "Drut", BandishLaya.DRUT)
    }
    val defaultSections = if (category == CompositionCategory.ALAAP || category == CompositionCategory.TAAN) {
        listOf(
            BhatkhandeSection(
                labelEn = category.labelEn,
                labelMr = category.labelMr,
                avartans = listOf(createBlankAvartan("Teental (16 Matras)", startMatra = 1))
            )
        )
    } else {
        listOf(
            BhatkhandeSection(
                labelEn = "Sthayi",
                labelMr = "स्थायी",
                avartans = listOf(createBlankAvartan("Teental (16 Matras)", startMatra = 1))
            ),
            BhatkhandeSection(
                labelEn = "Antara",
                labelMr = "अंतरा",
                avartans = listOf(createBlankAvartan("Teental (16 Matras)", startMatra = 1))
            )
        )
    }
    return BandishComposition(
        id = "${raagId}_adm_${System.currentTimeMillis()}_$index",
        title = "New ${category.labelEn} $index",
        titleMr = "नवीन ${category.labelMr} $index",
        formEn = formEn,
        formMr = formMr,
        taal = "Teental (16 Matras)",
        laya = laya,
        layaTag = layaTag,
        startNoteEn = if (category == CompositionCategory.ALAAP || category == CompositionCategory.TAAN) "" else "Starts on Sam (×)",
        startNoteMr = if (category == CompositionCategory.ALAAP || category == CompositionCategory.TAAN) "" else "सम (×) पासून सुरुवात",
        sections = defaultSections
    )
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
