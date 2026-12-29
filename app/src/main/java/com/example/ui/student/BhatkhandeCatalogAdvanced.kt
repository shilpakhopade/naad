package com.example.ui.student

import com.example.audio.SwaraToken

/**
 * Curated Pt. Bhatkhande Swaralipi compositions for the 20 advanced ABGMV Raags
 * across Madhyama Poorna (L5), Visharad Pratham (L6), and Visharad Poorna (L7).
 */
internal object BhatkhandeCatalogAdvanced {

    private fun atom(raw: String): BhatkhandeSwara = when (val t = raw.trim()) {
        "-", "", "ऽ" -> BhatkhandeSwara("–", "–", isSustain = true)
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
        "P." -> BhatkhandeSwara("प", "Pa", octave = -1)
        "d." -> BhatkhandeSwara("ध", "Dha", isKomal = true, octave = -1)
        "D." -> BhatkhandeSwara("ध", "Dha", octave = -1)
        "n." -> BhatkhandeSwara("नि", "Ni", isKomal = true, octave = -1)
        "N." -> BhatkhandeSwara("नि", "Ni", octave = -1)
        "S'" -> BhatkhandeSwara("सा", "Sa", octave = 1)
        "r'" -> BhatkhandeSwara("रे", "Re", isKomal = true, octave = 1)
        "R'" -> BhatkhandeSwara("रे", "Re", octave = 1)
        "g'" -> BhatkhandeSwara("ग", "Ga", isKomal = true, octave = 1)
        "G'" -> BhatkhandeSwara("ग", "Ga", octave = 1)
        "m'" -> BhatkhandeSwara("म", "Ma", octave = 1)
        else -> BhatkhandeSwara(t, t)
    }

    private fun c(
        matra: Int,
        swara: String,
        mr: String,
        en: String,
        sign: String = ""
    ) = BhatkhandeCell(
        matra = matra,
        notes = swara.split("+").map(::atom),
        lyricDevanagari = mr,
        lyricRoman = en,
        taalSign = sign
    )

    private fun single(
        id: String,
        title: String,
        formEn: String,
        formMr: String,
        laya: BandishLaya,
        cells: List<BhatkhandeCell>,
        lyricsMr: String,
        lyricsEn: String,
        fallbackPlay: List<SwaraToken>,
        titleMr: String = ""
    ): List<BandishComposition> = listOf(
        BandishComposition(
            id = id,
            title = title,
            titleMr = titleMr,
            formEn = formEn,
            formMr = formMr,
            taal = "Teental (16 Matras)",
            laya = laya.labelEn,
            layaTag = laya,
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(BhatkhandeAvartan(cells.chunked(4)))
                )
            ),
            lyricsDevanagari = lyricsMr,
            lyricsRoman = lyricsEn,
            playTokens = fallbackPlay
        )
    )

    fun curatedForAdvancedRaag(raagId: String, fallbackPlay: List<SwaraToken>): List<BandishComposition> =
        when (raagId) {
            "raag_maru_bihag_l5" -> single(
                "maru_bihag_b1", "Rasiya Ho Na Jaa", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "G", "र", "Ra", "×"), c(2, "M'", "सि", "si"), c(3, "P", "या", "ya"), c(4, "-", "ऽ", "ऽ"),
                    c(5, "N", "हो", "ho", "२"), c(6, "S'", "ना", "na"), c(7, "N", "जा", "jaa"), c(8, "D", "ऽ", "ऽ"),
                    c(9, "P", "अ", "ab", "०"), c(10, "M'", "ब", "ऽ"), c(11, "G", "घ", "gha"), c(12, "m", "र", "ra"),
                    c(13, "G", "आ", "aa", "३"), c(14, "R", "ओ", "o"), c(15, "S", "प्या", "pyaa"), c(16, "N.", "रे", "re")
                ),
                "स्थायी: रसिया हो ना जा, अब घर आओ प्यारे।",
                "Sthayi: Rasiya ho na jaa, ab ghar aao pyaare.",
                fallbackPlay,
                titleMr = "रसिया हो ना जा"
            )
            "raag_chhayanat_l5" -> single(
                "chhayanat_b1", "Jhanan Jhanan Baaje", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "P", "झ", "Jha", "×"), c(2, "R", "न", "na"), c(3, "G", "न", "na"), c(4, "m", "झ", "jha"),
                    c(5, "P", "न", "na", "२"), c(6, "M'", "न", "na"), c(7, "D", "बा", "baa"), c(8, "P", "जे", "je"),
                    c(9, "S'", "पा", "paa", "०"), c(10, "N", "य", "ya"), c(11, "D", "लि", "li"), c(12, "P", "या", "ya"),
                    c(13, "G", "सु", "su", "३"), c(14, "m", "र", "ra"), c(15, "R", "म", "ma"), c(16, "S", "धुर", "dhur")
                ),
                "स्थायी: झनन झनन बाजे पायलिया, छायानट सुर मधुर सुहावे।",
                "Sthayi: Jhanan jhanan baaje paayaliya, Chhayanat sur madhur suhaave.",
                fallbackPlay,
                titleMr = "झनन झनन बाजे"
            )
            "raag_bibhas_l5" -> single(
                "bibhas_b1", "Bhor Bhai Jago", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "d", "भो", "Bho", "×"), c(2, "P", "र", "ra"), c(3, "G", "भ", "bha"), c(4, "P", "ई", "i"),
                    c(5, "d", "जा", "jaa", "२"), c(6, "S'", "गो", "go"), c(7, "d", "म", "ma"), c(8, "P", "न", "na"),
                    c(9, "G", "वा", "wa", "०"), c(10, "r", "वि", "bi"), c(11, "G", "भा", "bha"), c(12, "P", "स", "sa"),
                    c(13, "d", "प्र", "pra", "३"), c(14, "P", "भा", "bha"), c(15, "r", "त", "ta"), c(16, "S", "ऽ", "ऽ")
                ),
                "स्थायी: भोर भई जागो मनवा, विभास राग प्रभात सुहावन।",
                "Sthayi: Bhor bhai jaago manwa, Bibhas raag prabhat suhaavan.",
                fallbackPlay,
                titleMr = "भोर भई जागो"
            )
            "raag_ahir_bhairav_l6" -> single(
                "ahir_bhairav_b1", "Albela Sajan Aayo Re", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "m", "अ", "Al", "×"), c(2, "G", "ल", "la"), c(3, "r", "बे", "be"), c(4, "S", "ला", "la"),
                    c(5, "n.", "स", "sa", "२"), c(6, "D.", "ज", "ja"), c(7, "S", "न", "na"), c(8, "-", "ऽ", "ऽ"),
                    c(9, "r", "आ", "aa", "०"), c(10, "G", "यो", "yo"), c(11, "m", "री", "ri"), c(12, "P", "ऽ", "ऽ"),
                    c(13, "D", "मो", "mo", "३"), c(14, "n", "रा", "ra"), c(15, "D", "म", "ma"), c(16, "m", "न", "na")
                ),
                "स्थायी: अलबेला सजन आयो री, मोरा मन हरषायो री।",
                "Sthayi: Albela sajan aayo re, mora man harshaayo re.",
                fallbackPlay,
                titleMr = "अलबेला सजन आयो री"
            )
            "raag_multani_l6" -> single(
                "multani_b1", "Gokul Gaon Ka Chhora", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "N.", "गो", "Go", "×"), c(2, "S", "कु", "ku"), c(3, "g", "ल", "la"), c(4, "M'", "गाँ", "gaa"),
                    c(5, "P", "व", "va", "२"), c(6, "M'", "का", "ka"), c(7, "g", "छो", "chho"), c(8, "r", "रा", "ra"),
                    c(9, "S", "मो", "mo", "०"), c(10, "N.", "री", "ri"), c(11, "S", "ग", "ga"), c(12, "g", "ग", "ga"),
                    c(13, "M'", "रि", "ri", "३"), c(14, "P", "या", "ya"), c(15, "d", "फो", "pho"), c(16, "P", "रे", "re")
                ),
                "स्थायी: गोकुल गाँव का छोरा, मोरी गगरिया फोरे।",
                "Sthayi: Gokul gaon ka chhora, mori gagariya phore.",
                fallbackPlay,
                titleMr = "गोकुल गाँव का छोरा"
            )
            "raag_miyan_malhar_l6" -> single(
                "miyan_malhar_b1", "Bijuri Chamake Barse", "Khayal", "ख्याल", BandishLaya.VILAMBIT,
                listOf(
                    c(1, "m", "बि", "Bi", "×"), c(2, "R", "जु", "ju"), c(3, "P", "री", "ri"), c(4, "-", "ऽ", "ऽ"),
                    c(5, "n", "च", "cha", "२"), c(6, "D", "म", "ma"), c(7, "N", "के", "ke"), c(8, "S'", "ऽ", "ऽ"),
                    c(9, "n", "ब", "ba", "०"), c(10, "P", "र", "ra"), c(11, "m", "से", "se"), c(12, "P", "मे", "me"),
                    c(13, "g", "ह", "ha", "३"), c(14, "m", "रा", "ra"), c(15, "R", "ग", "ga"), c(16, "S", "गन", "gan")
                ),
                "स्थायी: बिजुरी चमके बरसे मेहरा, मियाँ मल्हार गरजे गगन।",
                "Sthayi: Bijuri chamake barse mehra, Miyan Malhar garaje gagan.",
                fallbackPlay,
                titleMr = "बिजुरी चमके बरसे"
            )
            "raag_kamod_l6" -> single(
                "kamod_b1", "Eri Jaane Na Doongi", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "m", "ए", "E", "×"), c(2, "R", "री", "ri"), c(3, "P", "जा", "jaa"), c(4, "P", "ने", "ne"),
                    c(5, "M'", "ना", "na", "२"), c(6, "P", "दूँ", "doon"), c(7, "D", "गी", "gi"), c(8, "P", "ऽ", "ऽ"),
                    c(9, "G", "का", "Ka", "०"), c(10, "m", "मो", "mo"), c(11, "R", "द", "da"), c(12, "S", "रा", "raa"),
                    c(13, "R", "ग", "ga", "३"), c(14, "P", "म", "ma"), c(15, "m", "न", "na"), c(16, "R", "मोहा", "moha")
                ),
                "स्थायी: एरी जाने ना दूँगी, कामोद राग में मन मोहा।",
                "Sthayi: Eri jaane na doongi, Kamod raag mein man moha.",
                fallbackPlay,
                titleMr = "एरी जाने ना दूँगी"
            )
            "raag_jaijaiwanti_l6" -> single(
                "jaijaiwanti_b1", "Man Ki Baat Kaun", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "R", "म", "Ma", "×"), c(2, "g", "न", "na"), c(3, "R", "की", "ki"), c(4, "S", "बा", "baa"),
                    c(5, "n.", "त", "ta", "२"), c(6, "D.", "कौ", "kau"), c(7, "R", "न", "na"), c(8, "-", "ऽ", "ऽ"),
                    c(9, "m", "से", "se", "०"), c(10, "P", "क", "ka"), c(11, "n", "हूँ", "hoon"), c(12, "D", "ऽ", "ऽ"),
                    c(13, "P", "सु", "su", "३"), c(14, "m", "र", "ra"), c(15, "G", "प्या", "pyaa"), c(16, "R", "रा", "ra")
                ),
                "स्थायी: मन की बात कौन से कहूँ, जयजयवंती सुर प्यारा।",
                "Sthayi: Man ki baat kaun se kahoon, Jaijaiwanti sur pyaara.",
                fallbackPlay,
                titleMr = "मन की बात कौन"
            )
            "raag_bhupal_todi_l6" -> single(
                "bhupal_todi_b1", "Jag Utho Pratham", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "d.", "ज", "Ja", "×"), c(2, "S", "ग", "ga"), c(3, "r", "उ", "u"), c(4, "g", "ठो", "tho"),
                    c(5, "P", "प्र", "pra", "२"), c(6, "d", "थ", "tha"), c(7, "S'", "म", "ma"), c(8, "-", "ऽ", "ऽ"),
                    c(9, "d", "प्रा", "praa", "०"), c(10, "P", "त", "ta"), c(11, "g", "मं", "man"), c(12, "r", "ग", "ga"),
                    c(13, "S", "ल", "la", "३"), c(14, "d.", "धु", "dhu"), c(15, "S", "न", "na"), c(16, "-", "ऽ", "ऽ")
                ),
                "स्थायी: जग उठो प्रथम प्रात, भूपाल तोड़ी मंगल धुन।",
                "Sthayi: Jag utho pratham praat, Bhupal Todi mangal dhun.",
                fallbackPlay,
                titleMr = "जग उठो प्रथम"
            )
            "raag_pilu_l6" -> single(
                "pilu_b1", "Mora Saiyan Bulave", "Thumri Ang", "ठुमरी अंग", BandishLaya.MADHYA,
                listOf(
                    c(1, "N.", "मो", "Mo", "×"), c(2, "S", "रा", "ra"), c(3, "g", "सैं", "sai"), c(4, "m", "याँ", "yaan"),
                    c(5, "P", "बु", "bu", "२"), c(6, "N", "ला", "laa"), c(7, "S'", "वे", "ve"), c(8, "-", "ऽ", "ऽ"),
                    c(9, "n", "आ", "aa", "०"), c(10, "D", "धी", "dhi"), c(11, "P", "रा", "raa"), c(12, "m", "त", "ta"),
                    c(13, "g", "म", "ma", "३"), c(14, "R", "धु", "dhu"), c(15, "S", "र", "ra"), c(16, "-", "ऽ", "ऽ")
                ),
                "स्थायी: मोरा सैयाँ बुलावे आधी रात, पीलू बंसी बजे मधुर।",
                "Sthayi: Mora saiyaan bulaave aadhi raat, Pilu bansi baje madhur.",
                fallbackPlay,
                titleMr = "मोरा सैयाँ बुलावे"
            )
            "raag_madhuvanti_l7" -> single(
                "madhuvanti_b1", "Shyam Shyam Murali", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "N.", "श्या", "Shya", "×"), c(2, "S", "म", "ma"), c(3, "g", "श्या", "shya"), c(4, "M'", "म", "ma"),
                    c(5, "P", "मु", "mu", "२"), c(6, "N", "र", "ra"), c(7, "S'", "ली", "li"), c(8, "-", "ऽ", "ऽ"),
                    c(9, "N", "ब", "ba", "०"), c(10, "D", "जा", "jaa"), c(11, "P", "वे", "ve"), c(12, "M'", "ऽ", "ऽ"),
                    c(13, "g", "म", "ma", "३"), c(14, "R", "न", "na"), c(15, "S", "ह", "ha"), c(16, "N.", "रे", "re")
                ),
                "स्थायी: श्याम श्याम मुरली बजावे, मधुवंती मन हर लेवे।",
                "Sthayi: Shyam Shyam murali bajaave, Madhuvanti man har leve.",
                fallbackPlay,
                titleMr = "श्याम श्याम मुरली"
            )
            "raag_lalit_l7" -> single(
                "lalit_b1", "Rain Bhayi Ab", "Khayal", "ख्याल", BandishLaya.VILAMBIT,
                listOf(
                    c(1, "N.", "रै", "Rai", "×"), c(2, "r", "न", "na"), c(3, "G", "भ", "bha"), c(4, "m", "ई", "i"),
                    c(5, "M'", "अ", "ab", "२"), c(6, "m", "ब", "ऽ"), c(7, "d", "भो", "bho"), c(8, "N", "र", "ra"),
                    c(9, "S'", "भ", "bha", "०"), c(10, "N", "यो", "yo"), c(11, "d", "ल", "la"), c(12, "M'", "लि", "li"),
                    c(13, "m", "त", "ta", "३"), c(14, "G", "सु", "su"), c(15, "r", "म", "ma"), c(16, "S", "न", "na")
                ),
                "स्थायी: रैन भई अब भोर भयो, ललित सुमन खिले उपवन।",
                "Sthayi: Rain bhayi ab bhor bhayo, Lalit suman khile upvan.",
                fallbackPlay,
                titleMr = "रैन भई अब"
            )
            "raag_rageshri_l7" -> single(
                "rageshri_b1", "Man Tarpat Aaj", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "D.", "म", "Ma", "×"), c(2, "n.", "न", "na"), c(3, "S", "त", "ta"), c(4, "G", "र", "ra"),
                    c(5, "m", "प", "pa", "२"), c(6, "D", "त", "ta"), c(7, "n", "आ", "aa"), c(8, "S'", "ज", "ja"),
                    c(9, "n", "पि", "pi", "०"), c(10, "D", "या", "ya"), c(11, "m", "द", "da"), c(12, "G", "र", "ra"),
                    c(13, "R", "स", "sa", "३"), c(14, "S", "बि", "bi"), c(15, "n.", "न", "na"), c(16, "-", "ऽ", "ऽ")
                ),
                "स्थायी: मन तरपत आज पिया दरस बिन, रागेश्री सुर गाए।",
                "Sthayi: Man tarpat aaj piya daras bin, Rageshri sur gaaye.",
                fallbackPlay,
                titleMr = "मन तरपत आज"
            )
            "raag_basant_l7" -> single(
                "basant_b1", "Aayo Re Ritu Basant", "Khayal", "ख्याल", BandishLaya.DRUT,
                listOf(
                    c(1, "S", "आ", "Aa", "×"), c(2, "G", "यो", "yo"), c(3, "M'", "री", "ri"), c(4, "d", "ऋ", "ri"),
                    c(5, "r'", "तु", "tu", "२"), c(6, "S'", "ब", "Ba"), c(7, "N", "सं", "san"), c(8, "d", "त", "ta"),
                    c(9, "P", "फू", "phoo", "०"), c(10, "M'", "ल", "la"), c(11, "G", "खि", "khi"), c(12, "r", "ले", "le"),
                    c(13, "S", "च", "cha", "३"), c(14, "G", "हुँ", "hun"), c(15, "M'", "ओ", "o"), c(16, "d", "र", "ra")
                ),
                "स्थायी: आयो री ऋतु बसंत, फूल खिले चहुँ ओर।",
                "Sthayi: Aayo re ritu Basant, phool khile chahun or.",
                fallbackPlay,
                titleMr = "आयो री ऋतु बसंत"
            )
            "raag_bahar_l7" -> single(
                "bahar_b1", "Kaliyan Sang Karat Rang", "Khayal", "ख्याल", BandishLaya.DRUT,
                listOf(
                    c(1, "m", "क", "Ka", "×"), c(2, "P", "लि", "li"), c(3, "g", "य", "ya"), c(4, "m", "न", "na"),
                    c(5, "n", "सं", "san", "२"), c(6, "D", "ग", "ga"), c(7, "N", "क", "ka"), c(8, "S'", "र", "ra"),
                    c(9, "n", "त", "ta", "०"), c(10, "P", "रं", "ran"), c(11, "m", "ग", "ga"), c(12, "g", "ब", "Ba"),
                    c(13, "m", "हा", "haa", "३"), c(14, "R", "र", "ra"), c(15, "S", "आ", "aa"), c(16, "-", "यी", "yi")
                ),
                "स्थायी: कलियन संग करत रंगरलियाँ, बहार आई उपवन में।",
                "Sthayi: Kaliyan sang karat rangraliyaan, Bahar aayi upvan mein.",
                fallbackPlay,
                titleMr = "कलियन संग करत रंग"
            )
            "raag_sohoni_l7" -> single(
                "sohoni_b1", "Kaun Mat Jaane Re", "Khayal", "ख्याल", BandishLaya.DRUT,
                listOf(
                    c(1, "M'", "कौ", "Kau", "×"), c(2, "D", "न", "na"), c(3, "N", "म", "ma"), c(4, "S'", "त", "ta"),
                    c(5, "r'", "जा", "jaa", "२"), c(6, "S'", "ने", "ne"), c(7, "N", "रे", "re"), c(8, "D", "ऽ", "ऽ"),
                    c(9, "M'", "सो", "So", "०"), c(10, "G", "ह", "ha"), c(11, "r", "नी", "ni"), c(12, "S", "सु", "su"),
                    c(13, "G", "र", "ra", "३"), c(14, "M'", "म", "ma"), c(15, "D", "धु", "dhu"), c(16, "S'", "र", "ra")
                ),
                "स्थायी: कौन मत जाने रे, सोहनी सुर तार मधुर।",
                "Sthayi: Kaun mat jaane re, Sohoni sur taar madhur.",
                fallbackPlay,
                titleMr = "कौन मत जाने रे"
            )
            "raag_chandrakauns_l7" -> single(
                "chandrakauns_b1", "Chandni Raat Suhaani", "Khayal", "ख्याल", BandishLaya.MADHYA,
                listOf(
                    c(1, "N.", "चाँ", "Chaa", "×"), c(2, "S", "द", "da"), c(3, "g", "नी", "ni"), c(4, "m", "रा", "raa"),
                    c(5, "d", "त", "ta", "२"), c(6, "N", "सु", "su"), c(7, "S'", "हा", "haa"), c(8, "-", "नी", "ni"),
                    c(9, "N", "ला", "laa", "०"), c(10, "d", "गे", "ge"), c(11, "m", "चं", "chan"), c(12, "g", "द्र", "dra"),
                    c(13, "S", "कौं", "kaun", "३"), c(14, "N.", "स", "sa"), c(15, "S", "ऽ", "ऽ"), c(16, "-", "ऽ", "ऽ")
                ),
                "स्थायी: चाँदनी रात सुहानी लागे, चंद्रकौंस मन मोहे।",
                "Sthayi: Chandni raat suhaani laage, Chandrakauns man mohe.",
                fallbackPlay,
                titleMr = "चाँदनी रात सुहानी"
            )
            "raag_darbari_kanada_l7" -> single(
                "darbari_b1", "Kin Bairaniyan Kaan", "Khayal", "ख्याल", BandishLaya.VILAMBIT,
                listOf(
                    c(1, "g", "कि", "Ki", "×"), c(2, "m", "न", "na"), c(3, "R", "बै", "bai"), c(4, "S", "र", "ra"),
                    c(5, "d.", "नि", "ni", "२"), c(6, "n.", "य", "ya"), c(7, "R", "न", "na"), c(8, "S", "का", "kaa"),
                    c(9, "P", "न", "na", "०"), c(10, "d", "भ", "bha"), c(11, "n", "री", "ri"), c(12, "P", "ऽ", "ऽ"),
                    c(13, "m", "गं", "gam", "३"), c(14, "g", "भी", "bhi"), c(15, "R", "र", "ra"), c(16, "S", "ऽ", "ऽ")
                ),
                "स्थायी: किन बैरनियन कान भरी, दरबारी गंभीर सुहावे।",
                "Sthayi: Kin bairaniyan kaan bhari, Darbari gambhir suhaave.",
                fallbackPlay,
                titleMr = "किन बैरनियन कान"
            )
            "raag_marwa_l7" -> single(
                "marwa_b1", "Guru Bin Gyaan Na", "Khayal", "ख्याल", BandishLaya.VILAMBIT,
                listOf(
                    c(1, "D.", "गु", "Gu", "×"), c(2, "N.", "रु", "ru"), c(3, "r", "बि", "bi"), c(4, "G", "न", "na"),
                    c(5, "M'", "ज्ञा", "gyaa", "२"), c(6, "D", "न", "na"), c(7, "N", "ना", "na"), c(8, "S'", "पा", "paa"),
                    c(9, "N", "वे", "ve", "०"), c(10, "D", "मा", "Mar"), c(11, "M'", "र", "wa"), c(12, "G", "वा", "ऽ"),
                    c(13, "r", "साँ", "saa", "३"), c(14, "D.", "झ", "njh"), c(15, "N.", "सु", "su"), c(16, "r", "हावन", "haavan")
                ),
                "स्थायी: गुरु बिन ज्ञान ना पावे, मारवा साँझ सुहावन।",
                "Sthayi: Guru bin gyaan na paave, Marwa saanjh suhaavan.",
                fallbackPlay,
                titleMr = "गुरु बिन ज्ञान ना"
            )
            else -> emptyList()
        }
}
