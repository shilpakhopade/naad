package com.example.ui.student

import com.example.audio.NotationParser
import com.example.audio.SwaraToken

/**
 * Curated Pt. Bhatkhande Swaralipi compositions for the 16 additional ABGMV syllabus Raags.
 * Kept separate from BhatkhandeNotation.kt to stay modular and maintainable.
 */
internal object BhatkhandeCatalogExtra {

    private fun atom(raw: String): BhatkhandeSwara = when (val t = raw.trim()) {
        "," -> BhatkhandeSwara(",", ",", isRest = true)
        "-", "", "ऽ", "–" -> BhatkhandeSwara("–", "–", isSustain = true)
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

    private fun teentalSection(
        labelEn: String,
        labelMr: String,
        cells: List<BhatkhandeCell>
    ): BhatkhandeSection = BhatkhandeSection(
        labelEn = labelEn,
        labelMr = labelMr,
        avartans = listOf(BhatkhandeAvartan(cells.chunked(4)))
    )

    private fun simpleBandish(
        id: String,
        title: String,
        formEn: String,
        formMr: String,
        laya: BandishLaya,
        sthayi: List<BhatkhandeCell>,
        antara: List<BhatkhandeCell>?,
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
            sections = buildList {
                add(teentalSection("Sthayi", "स्थायी", sthayi))
                if (antara != null) add(teentalSection("Antara", "अंतरा", antara))
            },
            lyricsDevanagari = lyricsMr,
            lyricsRoman = lyricsEn,
            playTokens = fallbackPlay
        )
    )

    fun curatedForExtraRaag(raagId: String, fallbackPlay: List<SwaraToken>): List<BandishComposition> =
        when (raagId) {
            "raag_desh_l1" -> simpleBandish(
                id = "desh_b1",
                title = "Desh Gunijan Gaavat",
                titleMr = "देश गुनिजन गावत",
                formEn = "Lakshangeet",
                formMr = "लक्षणगीत",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "R", "दे", "De", "×"), c(2, "m", "श", "sh"), c(3, "P", "गु", "gu"), c(4, "P", "नि", "ni"),
                    c(5, "n", "ज", "ja", "२"), c(6, "D", "न", "na"), c(7, "P", "गा", "gaa"), c(8, "-", "व", "va"),
                    c(9, "m", "त", "ta", "०"), c(10, "G", "रे", "Re"), c(11, "R", "प", "Pa"), c(12, "S", "ऽ", "ऽ"),
                    c(13, "N.", "वा", "vaa", "३"), c(14, "S", "दी", "di"), c(15, "R", "सं", "sam"), c(16, "m", "वा", "vaa")
                ),
                antara = listOf(
                    c(1, "m", "ख", "Kha", "×"), c(2, "P", "मा", "maa"), c(3, "N", "ज", "ja"), c(4, "S'", "था", "thaa"),
                    c(5, "S'", "ट", "ta", "२"), c(6, "n", "से", "se"), c(7, "D", "उ", "u"), c(8, "P", "प", "pa"),
                    c(9, "m", "ज्यो", "jyo", "०"), c(10, "P", "को", "ko"), c(11, "n", "म", "ma"), c(12, "D", "ल", "la"),
                    c(13, "P", "नि", "Ni", "३"), c(14, "m", "सो", "so"), c(15, "G", "ह", "ha"), c(16, "R", "त", "ta")
                ),
                lyricsMr = "स्थायी: देश गुनिजन गावत, रे प वादी संवादी।\nअंतरा: खमाज थाट से उपज्यो, कोमल नि अवरोह सोहत।",
                lyricsEn = "Sthayi: Desh gunijan gaavat, Re Pa vadi samvadi.\nAntara: Khamaj thaat se upjyo, komal Ni avroh sohat.",
                fallbackPlay = fallbackPlay
            ) + BhatkhandeUserCatalog.deshCompositions(fallbackPlay)

            "raag_khamaj_l1" -> simpleBandish(
                id = "khamaj_b1",
                title = "Khamaj Gunijan Gaavat",
                titleMr = "खमाज गुनिजन गावत",
                formEn = "Lakshangeet",
                formMr = "लक्षणगीत",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "G", "ख", "Kha", "×"), c(2, "m", "मा", "maa"), c(3, "P", "ज", "ja"), c(4, "D", "गु", "gu"),
                    c(5, "n", "नि", "ni", "२"), c(6, "D", "ज", "ja"), c(7, "P", "न", "na"), c(8, "m", "गा", "gaa"),
                    c(9, "G", "व", "va", "०"), c(10, "m", "त", "ta"), c(11, "P", "ग", "Ga"), c(12, "D", "नि", "Ni"),
                    c(13, "N", "वा", "vaa", "३"), c(14, "S'", "दी", "di"), c(15, "n", "सो", "so"), c(16, "D", "ह", "ha")
                ),
                antara = listOf(
                    c(1, "G", "आ", "Aa", "×"), c(2, "m", "रो", "ro"), c(3, "P", "ह", "ha"), c(4, "N", "रे", "Re"),
                    c(5, "S'", "व", "va", "२"), c(6, "S'", "र्ज्य", "rjit"), c(7, "n", "जा", "jaa"), c(8, "D", "नो", "no"),
                    c(9, "P", "को", "ko", "०"), c(10, "D", "म", "ma"), c(11, "n", "ल", "la"), c(12, "D", "नि", "Ni"),
                    c(13, "P", "अ", "a", "३"), c(14, "m", "व", "va"), c(15, "G", "रो", "ro"), c(16, "R", "ह", "ha")
                ),
                lyricsMr = "स्थायी: खमाज गुनिजन गावत, ग नि वादी संवादी सोहत।\nअंतरा: आरोह में रे वर्ज्य जानो, कोमल नि अवरोह लावत।",
                lyricsEn = "Sthayi: Khamaj gunijan gaavat, Ga Ni vadi samvadi sohat.\nAntara: Aroh mein Re varjit jaano, komal Ni avroh laavat.",
                fallbackPlay = fallbackPlay
            ) + listOf(
                BandishComposition(
                    id = "khamaj_naa_daaro_ranga",
                    title = "Naa Daaro Ranga Mope Kanhaiyya",
                    titleMr = "ना डारो रंग मोपे कन्हैया",
                    formEn = "Drut Khayal",
                    formMr = "द्रुत ख्याल",
                    taal = "Teental (16 Matras)",
                    laya = "Drut",
                    layaTag = BandishLaya.DRUT,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: ना डारो रंग मोपे कन्हैया, भीग रहा मोरा सुंदर तनवा।\nअंतरा: बेदरदी नटखट साँवरिया, देख रही मोरी छोटी ननदिया, समझाऊँ तोहे कैसे मोहनिया।",
                    lyricsRoman = "Sthayi: Naa daaro ranga mope kanhaiyya, bheega rahaa moraa sundara tanavaa\nAntara: Bedaradi natakhata saavariya, dekh rahi mori chhoti nanadiya, samjhaau tohe kaise mohaniya",
                    playTokens = emptyList()
                )
            )

            "raag_kafi_l1" -> listOf(
                BandishComposition(
                    id = "kafi_b1",
                    title = "Aaj Khelo Shyam Sang Hori Re",
                    titleMr = "आज खेलो श्याम संग होरी रे",
                    formEn = "Chhota Khayal",
                    formMr = "छोटा ख्याल",
                    taal = "Teental (16 Matras)",
                    laya = BandishLaya.MADHYA.labelEn,
                    layaTag = BandishLaya.MADHYA,
                    startNoteEn = "Starts on Matra 7 (2 beats before Khaali 0)",
                    startNoteMr = "मात्रा ७ (खाली ० पूर्वी २ मात्रा) पासून सुरुवात",
                    sections = listOf(
                        BhatkhandeSection(
                            labelEn = "Sthayi",
                            labelMr = "स्थायी",
                            avartans = listOf(
                                BhatkhandeAvartan(
                                    listOf(
                                        listOf(
                                            c(7, "R", "आ", "Aa"),
                                            c(8, "m", "ज", "j")
                                        ),
                                        listOf(
                                            c(9, "P", "खे", "Khe", "०"),
                                            c(10, "D", "ऽ", "–"),
                                            c(11, "n+D", "लो", "lo"),
                                            c(12, "P", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(13, "m", "श्या", "Shya", "३"),
                                            c(14, "g+R", "म", "m"),
                                            c(15, "m", "सं", "san"),
                                            c(16, "m", "ग", "g")
                                        ),
                                        listOf(
                                            c(1, "P", "हो", "Ho", "×"),
                                            c(2, "-", "ऽ", "–"),
                                            c(3, "P", "री", "ri"),
                                            c(4, "-", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(5, "m", "रे", "Re", "२"),
                                            c(6, "g+R", "ऽ", "–")
                                        )
                                    )
                                ),
                                BhatkhandeAvartan(
                                    listOf(
                                        listOf(
                                            c(7, "D", "पि", "Pi"),
                                            c(8, "D", "च", "ch")
                                        ),
                                        listOf(
                                            c(9, "D", "का", "Ka", "०"),
                                            c(10, "-", "ऽ", "–"),
                                            c(11, "n", "री", "ri"),
                                            c(12, "D", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(13, "P", "रं", "Ran", "३"),
                                            c(14, "D", "ग", "g"),
                                            c(15, "m", "भ", "bha"),
                                            c(16, "P", "री", "ri")
                                        ),
                                        listOf(
                                            c(1, "D", "के", "Ke", "×"),
                                            c(2, "n", "ऽ", "–"),
                                            c(3, "S'", "स", "sa"),
                                            c(4, "n", "र", "r")
                                        ),
                                        listOf(
                                            c(5, "P+m", "की", "Ki", "२"),
                                            c(6, "g+R", "ऽ", "–")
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
                                            c(9, "P", "कुँ", "Kun", "०"),
                                            c(10, "P", "व", "wa"),
                                            c(11, "D", "र", "r"),
                                            c(12, "D", "क", "ka")
                                        ),
                                        listOf(
                                            c(13, "S'", "न्", "N", "३"),
                                            c(14, "D", "है", "hai"),
                                            c(15, "S'", "या", "ya"),
                                            c(16, "-", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(1, "R'", "सं", "San", "×"),
                                            c(2, "-", "ग", "g"),
                                            c(3, "g'+R'", "स", "sa"),
                                            c(4, "S'", "खी", "khi")
                                        ),
                                        listOf(
                                            c(5, "n", "रा", "Ra", "२"),
                                            c(6, "D", "धा", "dha")
                                        )
                                    )
                                ),
                                BhatkhandeAvartan(
                                    listOf(
                                        listOf(
                                            c(7, "S'", "रं", "Rang"),
                                            c(8, "S'", "भ", "bha")
                                        ),
                                        listOf(
                                            c(9, "S'", "री", "ri", "०"),
                                            c(10, "R'", "जो", "jo"),
                                            c(11, "n", "ऽ", "–"),
                                            c(12, "-", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(13, "D", "ड़ी", "di", "३"),
                                            c(14, "P", "ऽ", "–"),
                                            c(15, "P", "सो", "so"),
                                            c(16, "D+n", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(1, "D", "ह", "Ha", "×"),
                                            c(2, "P", "त", "t"),
                                            c(3, "m", "री", "ri"),
                                            c(4, "g+R", "ऽ", "–")
                                        ),
                                        listOf(
                                            c(5, "-", "ऽ", "–", "२"),
                                            c(6, "-", "ऽ", "–")
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    lyricsDevanagari = "स्थायी: आज खेलो श्याम संग होरी रे,\nपिचकारी रंग भरी केसर की।\nअंतरा: कुँवर कन्हैया संग सखी राधा,\nरंग भरी जोड़ी सोहत री।",
                    lyricsRoman = "Sthayi: Aaj khelo Shyam sang hori re,\npichkari rang bhari kesar ki.\nAntara: Kunwar Kanhaiya sang sakhi Radha,\nrang bhari jodi sohat ri.",
                    playTokens = NotationParser.parseSwaraTokens(
                        "रे|R|2|360;म|m|5|360;प|P|7|380;ध|D|9|380;नि॒|n|10|240;ध|D|9|240;प|P|7|420;म|m|5|360;ग॒|g|3|220;रे|R|2|220;म|m|5|360;म|m|5|360;प|P|7|520;प|P|7|520;म|m|5|380;ग॒|g|3|240;रे|R|2|460"
                    ).ifEmpty { fallbackPlay }
                )
            ) + simpleBandish(
                id = "kafi_b2",
                title = "Aaj Biraj Mein Hori Re",
                titleMr = "आज बिरज में होरी रे",
                formEn = "Hori / Khayal",
                formMr = "होरी / ख्याल",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "S", "आ", "Aa", "×"), c(2, "S", "ज", "ja"), c(3, "R", "बि", "bi"), c(4, "R", "र", "ra"),
                    c(5, "g", "ज", "ja", "२"), c(6, "m", "में", "mein"), c(7, "P", "हो", "ho"), c(8, "-", "ऽ", "ऽ"),
                    c(9, "m", "री", "ri", "०"), c(10, "g", "रे", "re"), c(11, "R", "र", "ra"), c(12, "S", "सि", "si"),
                    c(13, "P", "या", "ya", "३"), c(14, "m", "ऽ", "ऽ"), c(15, "g", "रे", "re"), c(16, "R", "ऽ", "ऽ")
                ),
                antara = listOf(
                    c(1, "P", "उ", "U", "×"), c(2, "P", "ड़", "da"), c(3, "D", "त", "ta"), c(4, "n", "गु", "gu"),
                    c(5, "S'", "ला", "laa", "२"), c(6, "S'", "ल", "la"), c(7, "R'", "ला", "laa"), c(8, "S'", "ल", "la"),
                    c(9, "n", "भ", "bha", "०"), c(10, "D", "ए", "e"), c(11, "P", "बा", "baa"), c(12, "m", "द", "da"),
                    c(13, "g", "र", "ra", "३"), c(14, "m", "हो", "ho"), c(15, "g", "री", "ri"), c(16, "R", "रे", "re")
                ),
                lyricsMr = "स्थायी: आज बिरज में होरी रे रसिया, होरी रे रसिया।\nअंतरा: उड़त गुलाल लाल भए बादर, मारत भर पिचकारी रे।",
                lyricsEn = "Sthayi: Aaj biraj mein hori re rasiya, hori re rasiya.\nAntara: Udat gulaal laal bhae baadar, maarat bhar pichkari re.",
                fallbackPlay = fallbackPlay
            )

            "raag_bhairavi_l3" -> listOf(
                BandishComposition(
                    id = "bhairavi_shyama_sundara",
                    title = "Shyama Sundara Madana Mohana",
                    titleMr = "श्याम सुंदर मदन मोहन",
                    formEn = "Khayal",
                    formMr = "ख्याल",
                    taal = "Dadra (6 Matras)",
                    laya = "Madhya",
                    layaTag = BandishLaya.MADHYA,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: श्याम सुंदर मदन मोहन, जागो मेरे लाला।\nअंतरा: प्रात भानु प्रगट भये, ग्वाल बाल मिलन आये, तुमरे दरस काज ठाड़े, मोहन मुरली वाला।",
                    lyricsRoman = "Sthayi: Shyama Sundara Madana Mohana Jaago Mere Lala\nAntara: Praata Bhaanu prakat bhaye, gwaala baala milana aaye, tumare darasa kaaja thaade, mohana murali wala",
                    playTokens = emptyList()
                )
            )

            "raag_asawari_l3" -> simpleBandish(
                id = "asawari_b1",
                title = "Asawari Gunijan Gaavat",
                titleMr = "आसावरी गुनिजन गावत",
                formEn = "Lakshangeet",
                formMr = "लक्षणगीत",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "R", "आ", "Aa", "×"), c(2, "m", "सा", "saa"), c(3, "P", "व", "va"), c(4, "d", "री", "ri"),
                    c(5, "P", "गु", "gu", "२"), c(6, "m", "नि", "ni"), c(7, "g", "ज", "ja"), c(8, "R", "न", "na"),
                    c(9, "S", "गा", "gaa", "०"), c(10, "R", "व", "va"), c(11, "m", "त", "ta"), c(12, "-", "ऽ", "ऽ"),
                    c(13, "P", "ध", "Dha", "३"), c(14, "d", "ग", "Ga"), c(15, "P", "वा", "vaa"), c(16, "m", "दी", "di")
                ),
                antara = listOf(
                    c(1, "m", "ग", "Ga", "×"), c(2, "P", "नि", "Ni"), c(3, "d", "व", "va"), c(4, "S'", "र्ज्य", "rjit"),
                    c(5, "S'", "आ", "aa", "२"), c(6, "n", "रो", "ro"), c(7, "d", "ह", "ha"), c(8, "P", "में", "mein"),
                    c(9, "m", "को", "ko", "०"), c(10, "P", "म", "ma"), c(11, "g", "ल", "la"), c(12, "R", "स्व", "swa"),
                    c(13, "S", "र", "ra", "३"), c(14, "R", "सो", "so"), c(15, "g", "ह", "ha"), c(16, "S", "त", "ta")
                ),
                lyricsMr = "स्थायी: आसावरी गुनिजन गावत, ध ग वादी संवादी मन भावत।\nअंतरा: ग नि वर्ज्य आरोह में राखो, कोमल ग ध नि अवरोह सोहत।",
                lyricsEn = "Sthayi: Asawari gunijan gaavat, Dha Ga vadi samvadi man bhavat.\nAntara: Ga Ni varjit aroh mein raakho, komal Ga Dha Ni avroh sohat.",
                fallbackPlay = fallbackPlay
            ) + listOf(
                BandishComposition(
                    id = "asawari_bhor_kai_milana",
                    title = "Bhor Kai Milana Bhailawa More",
                    titleMr = "भोर कै मिलन भैलवा मोरे",
                    formEn = "Drut Khayal",
                    formMr = "द्रुत ख्याल",
                    taal = "Teental (16 Matras)",
                    laya = "Drut",
                    layaTag = BandishLaya.DRUT,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: भोर कै मिलन भैलवा मोरे, वा प्रीतम ढिंगवा, रास मंदिलरा, बाजे मंदिलरा।\nअंतरा: आओ गाओ नाचो सब सखिया सहेली, सदारंग गले लागे रहिलवा।",
                    lyricsRoman = "Sthayi: Bhor kai milana bhailawa more, wa preetama dhingawa, raas mandilara, baaje mandilaraa\nAntara: Aao gaao naacho sab sakhiya saheli, sadaaranga gale laage rahilawa",
                    playTokens = emptyList()
                )
            )

            "raag_tilak_kamod_l3" -> listOf(
                BandishComposition(
                    id = "tilak_kamod_b1",
                    title = "Neer Bharan Kaise Jaoon Sakhi Ab",
                    titleMr = "नीर भरन कैसे जाऊँ सखी अब",
                    formEn = "Bandish",
                    formMr = "बंदिश",
                    taal = "Teental (16 Matras)",
                    laya = "Madhya",
                    layaTag = BandishLaya.MADHYA,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: नीर भरन कैसे जाऊँ सखी अब\n(राधा सखीला म्हणते: हे सखे, मी पाणी भरायला कशी जाऊ?)\nडगर चलत मोसे करत रार मैं\n(वाटेत चालताना तो कृष्ण माझी खोडी काढतो)\nअंतरा:\nऐसो चंचल चपल हठ नटखट मान,\n(तो खूप चंचल, खोडकर, नाटकी आणि हट्टी आहे);\nतन कहु की बात\n(तो कोणाचेही ऐकत नाही)\nविनती करत मैं गई रे हार अब\n(त्याला विनवणी करून मी आता थकले आहे)",
                    lyricsRoman = "Sthayi: Neer bharan kaise jaoon sakhi ab\n(Radha says: O my sakhi (female friend), How do I go to fill water)\nDagar chalat mo seh karat raar mein\n(On the way he (Krishna) teases me)\nAntara:\nEiso chanchal chapal hat nat khat maan,\n(He is clever & naughty, is dramatic and very stubborn);\nTana kahu ki baat\n(Doesn’t listen to anybody)\nVinati karat mein gayi re haar ab\n(I am tired of requesting him not to tease me)",
                    playTokens = emptyList()
                )
            )

            "raag_kedar_l3" -> listOf(
                BandishComposition(
                    id = "kedar_b1",
                    title = "Kanha Re Nand Nandan",
                    titleMr = "कान्हा रे नंद नंदन",
                    formEn = "Bandish",
                    formMr = "बंदिश",
                    taal = "Teental (16 Matras)",
                    laya = "Madhya",
                    layaTag = BandishLaya.MADHYA,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: कान्हा रे नंद नंदन, कान्हा रे नंद नंदन, परम निरंजन, हे दुख भंजन।\nअंतरा: कंठ बनी मोतियन की माला, कंठ बनी मोतियन की माला, पेहरत मुदित हरि बृजबाला रे।",
                    lyricsRoman = "Sthayi: Kanha re nand nandan, Kanha re nand nandan, Param niranjan, Hey dukh bhanjan\nAntara: Kanth bani motiyan ki maala, Kanth bani motiyan ki maala, Pehrat muddit hari brijbala re",
                    playTokens = emptyList()
                )
            )

            "raag_vrindavani_sarang_l3" -> simpleBandish(
                id = "vrindavani_sarang_b1",
                title = "Jaaun Main Tope Vaari",
                titleMr = "जाऊँ मैं तोपे वारी",
                formEn = "Chhota Khayal",
                formMr = "छोटा ख्याल",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "N.", "जा", "Jaa", "×"), c(2, "S", "ऊँ", "un"), c(3, "R", "मैं", "main"), c(4, "m", "तो", "to"),
                    c(5, "P", "पे", "pe", "२"), c(6, "n", "वा", "vaa"), c(7, "P", "री", "ri"), c(8, "m", "ऽ", "ऽ"),
                    c(9, "R", "श्या", "Shyaa", "०"), c(10, "m", "म", "ma"), c(11, "P", "सुं", "sun"), c(12, "m", "द", "da"),
                    c(13, "R", "र", "ra", "३"), c(14, "S", "ब", "ba"), c(15, "N.", "न", "na"), c(16, "S", "वा", "vaa")
                ),
                antara = listOf(
                    c(1, "m", "वृं", "Vrin", "×"), c(2, "P", "दा", "daa"), c(3, "N", "व", "va"), c(4, "S'", "न", "na"),
                    c(5, "S'", "की", "ki", "२"), c(6, "R'", "कुं", "kun"), c(7, "S'", "ज", "ja"), c(8, "n", "ग", "ga"),
                    c(9, "P", "लि", "li", "०"), c(10, "m", "य", "ya"), c(11, "R", "न", "na"), c(12, "S", "में", "mein"),
                    c(13, "N.", "बं", "ban", "३"), c(14, "S", "सी", "si"), c(15, "R", "प्या", "pyaa"), c(16, "S", "री", "ri")
                ),
                lyricsMr = "स्थायी: जाऊँ मैं तोपे वारी, श्याम सुंदर बनवारी।\nअंतरा: बृंदावन की कुंज गलियन में, बाजे बाँसुरी प्यारी।",
                lyricsEn = "Sthayi: Jaaun main tope vaari, Shyam sundar Banwari.\nAntara: Brindavan ki kunj galiyan mein, baaje baansuri pyaari.",
                fallbackPlay = fallbackPlay
            )

            "raag_bihag_l3" -> listOf(
                BandishComposition(
                    id = "bihag_jhanana_jhanana",
                    title = "Jhanana Jhanana Moree Baaje Paijaniya",
                    titleMr = "झनन झनन मोरी बाजे पैजनिया",
                    formEn = "Drut Khayal",
                    formMr = "द्रुत ख्याल",
                    taal = "Teental (16 Matras)",
                    laya = "Drut",
                    layaTag = BandishLaya.DRUT,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: झनन झनन मोरी बाजे पैजनिया, लटक लटक तोरी चाल मोहनिया।\nअंतरा: नैन बसे री साँवरी सूरत, लिपटत दधी माखन मुख बहिया।",
                    lyricsRoman = "Sthayi: Jhanana jhanana moree baaje paijaniya, lataka lataka toree chaala mohaniya\nAntara: Naina base ree saanvaree soorata, lipatata dadhee maakhana mukha bahiya",
                    playTokens = emptyList()
                )
            )

            "raag_alhaiyya_bilawal_l3" -> listOf(
                BandishComposition(
                    id = "alhaiyya_bilawal_sumiran",
                    title = "Sumiran Kar Bhajnaam Raam Ko",
                    titleMr = "सुमिरन कर भजनाम राम को",
                    formEn = "Drut Khayal",
                    formMr = "द्रुत ख्याल",
                    taal = "Teental (16 Matras)",
                    laya = "Drut",
                    layaTag = BandishLaya.DRUT,
                    sections = emptyList(),
                    lyricsDevanagari = "स्थायी: सुमिरन कर भजनाम राम को, जो कछु भला होवे तेरा बंदे।\nअंतरा: इक दिन पा घर जाना होगा, सोच समझ अपने नामा धाम को।",
                    lyricsRoman = "Sthayi: Sumiran kar bhajnaam raam ko, jo kachhu bhala hove tera bande\nAntara: Ik din pa ghar jaana hoga, soch samajh apane naama dhaam ko",
                    playTokens = emptyList()
                )
            )

            "raag_jaunpuri_l4" -> simpleBandish(
                id = "jaunpuri_b1",
                title = "Baje Re Muraliya",
                titleMr = "बाजे रे मुरलिया",
                formEn = "Chhota Khayal",
                formMr = "छोटा ख्याल",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "m", "बा", "Baa", "×"), c(2, "P", "जे", "je"), c(3, "d", "रे", "re"), c(4, "n", "मु", "mu"),
                    c(5, "d", "र", "ra", "२"), c(6, "P", "लि", "li"), c(7, "m", "या", "ya"), c(8, "P", "बा", "baa"),
                    c(9, "g", "जे", "je", "०"), c(10, "R", "म", "ma"), c(11, "S", "धु", "dhu"), c(12, "R", "ब", "ba"),
                    c(13, "m", "न", "na", "३"), c(14, "P", "में", "mein"), c(15, "d", "श्या", "Shyaa"), c(16, "P", "म", "ma")
                ),
                antara = listOf(
                    c(1, "m", "सु", "Su", "×"), c(2, "P", "न", "na"), c(3, "d", "त", "ta"), c(4, "n", "ही", "hi"),
                    c(5, "S'", "मो", "mo", "२"), c(6, "S'", "री", "ri"), c(7, "R'", "सु", "su"), c(8, "S'", "ध", "dha"),
                    c(9, "n", "बु", "bu", "०"), c(10, "d", "ध", "dha"), c(11, "P", "खो", "kho"), c(12, "m", "ई", "ee"),
                    c(13, "g", "प्या", "pyaa", "३"), c(14, "R", "री", "ri"), c(15, "S", "धु", "dhu"), c(16, "-", "न", "na")
                ),
                lyricsMr = "स्थायी: बाजे रे मुरलिया बाजे, मधुबन में श्याम की।\nअंतरा: सुनत ही मोरी सुध बुध खोई, धुन ऐसी प्यारी।",
                lyricsEn = "Sthayi: Baje re muraliya baje, Madhuban mein Shyam ki.\nAntara: Sunat hi mori sudh budh khoi, dhun aisi pyaari.",
                fallbackPlay = fallbackPlay
            )

            "raag_kalingada_l4" -> simpleBandish(
                id = "kalingada_b1",
                title = "Kalingada Man Bhavat",
                titleMr = "कलिंगडा मन भावत",
                formEn = "Lakshangeet",
                formMr = "लक्षणगीत",
                laya = BandishLaya.DRUT,
                sthayi = listOf(
                    c(1, "G", "क", "Ka", "×"), c(2, "m", "लिं", "lin"), c(3, "P", "ग", "ga"), c(4, "d", "ड़ा", "da"),
                    c(5, "P", "म", "ma", "२"), c(6, "m", "न", "na"), c(7, "G", "भा", "bhaa"), c(8, "r", "व", "va"),
                    c(9, "S", "त", "ta", "०"), c(10, "r", "प", "Pa"), c(11, "G", "सा", "Sa"), c(12, "m", "वा", "vaa"),
                    c(13, "P", "दी", "di", "३"), c(14, "m", "सं", "sam"), c(15, "G", "वा", "vaa"), c(16, "r", "दी", "di")
                ),
                antara = null,
                lyricsMr = "स्थायी: कलिंगड़ा मन भावत, प सा वादी संवादी गावत।",
                lyricsEn = "Sthayi: Kalingada man bhavat, Pa Sa vadi samvadi gaavat.",
                fallbackPlay = fallbackPlay
            )

            "raag_hameer_l4" -> simpleBandish(
                id = "hameer_b1",
                title = "Chameli Phuli Champa",
                titleMr = "चमेली फूली चंपा",
                formEn = "Chhota Khayal",
                formMr = "छोटा ख्याल",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "G", "च", "Cha", "×"), c(2, "m", "मे", "me"), c(3, "D", "ली", "li"), c(4, "N", "फू", "phu"),
                    c(5, "D", "ली", "li", "२"), c(6, "P", "चं", "cham"), c(7, "M'", "पा", "paa"), c(8, "P", "बे", "be"),
                    c(9, "G", "ला", "laa", "०"), c(10, "m", "म", "ma"), c(11, "R", "ह", "ha"), c(12, "S", "क", "ka"),
                    c(13, "G", "उ", "u", "३"), c(14, "m", "ठी", "thi"), c(15, "D", "बा", "baa"), c(16, "P", "ग", "ga")
                ),
                antara = listOf(
                    c(1, "m", "स", "Sa", "×"), c(2, "D", "खी", "khi"), c(3, "N", "स", "sa"), c(4, "S'", "ब", "ba"),
                    c(5, "S'", "मि", "mi", "२"), c(6, "R'", "ल", "la"), c(7, "S'", "गूं", "goon"), c(8, "N", "थे", "the"),
                    c(9, "D", "हा", "haa", "०"), c(10, "P", "र", "ra"), c(11, "M'", "श्या", "Shyaa"), c(12, "P", "म", "ma"),
                    c(13, "G", "ग", "ga", "३"), c(14, "m", "ले", "le"), c(15, "R", "को", "ko"), c(16, "S", "ऽ", "ऽ")
                ),
                lyricsMr = "स्थायी: चमेली फूली चंपा बेला, महक उठी फुलवारी।\nअंतरा: सखी सब मिल गूँथे हार, श्याम गले डारन को।",
                lyricsEn = "Sthayi: Chameli phuli champa bela, mahak uthi phulwaari.\nAntara: Sakhi sab mil goonthe haar, Shyam gale daaran ko.",
                fallbackPlay = fallbackPlay
            )

            "raag_patdeep_l4" -> simpleBandish(
                id = "patdeep_b1",
                title = "Manva Kaise Dheer Dharun",
                titleMr = "मनवा कैसे धीर धरूँ",
                formEn = "Chhota Khayal",
                formMr = "छोटा ख्याल",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "N.", "म", "Ma", "×"), c(2, "S", "न", "na"), c(3, "g", "वा", "vaa"), c(4, "m", "कै", "kai"),
                    c(5, "P", "से", "se", "२"), c(6, "N", "धी", "dhee"), c(7, "P", "र", "ra"), c(8, "m", "ध", "dha"),
                    c(9, "g", "रूँ", "run", "०"), c(10, "R", "बि", "bi"), c(11, "S", "न", "na"), c(12, "N.", "द", "da"),
                    c(13, "S", "र", "ra", "३"), c(14, "g", "श", "sha"), c(15, "m", "न", "na"), c(16, "P", "ऽ", "ऽ")
                ),
                antara = listOf(
                    c(1, "g", "सां", "Saan", "×"), c(2, "m", "झ", "jha"), c(3, "P", "भ", "bha"), c(4, "N", "ई", "ee"),
                    c(5, "S'", "अ", "a", "२"), c(6, "S'", "ब", "ba"), c(7, "N", "आ", "aa"), c(8, "D", "वो", "vo"),
                    c(9, "P", "प्या", "pyaa", "०"), c(10, "m", "रे", "re"), c(11, "g", "नै", "nai"), c(12, "R", "ना", "naa"),
                    c(13, "S", "नि", "ni", "३"), c(14, "R", "हा", "haa"), c(15, "g", "र", "ra"), c(16, "S", "त", "ta")
                ),
                lyricsMr = "स्थायी: मनवा कैसे धीर धरूँ, बिन दरशन चैन न पाऊँ।\nअंतरा: सांझ भई अब आवो प्यारे, बाट निहारत नैना।",
                lyricsEn = "Sthayi: Manva kaise dheer dharun, bin darshan chain na paaun.\nAntara: Saanjh bhai ab aavo pyaare, baat niharat naina.",
                fallbackPlay = fallbackPlay
            )

            "raag_tilang_l4" -> simpleBandish(
                id = "tilang_b1",
                title = "Kahe Karat Mose Barjori",
                titleMr = "काहे करत मोसे बरजोरी",
                formEn = "Chhota Khayal",
                formMr = "छोटा ख्याल",
                laya = BandishLaya.DRUT,
                sthayi = listOf(
                    c(1, "G", "का", "Kaa", "×"), c(2, "m", "हे", "he"), c(3, "P", "क", "ka"), c(4, "n", "र", "ra"),
                    c(5, "P", "त", "ta", "२"), c(6, "m", "मो", "mo"), c(7, "G", "से", "se"), c(8, "S", "ब", "ba"),
                    c(9, "N.", "र", "ra", "०"), c(10, "S", "जो", "jo"), c(11, "G", "री", "ri"), c(12, "m", "का", "Kaa"),
                    c(13, "P", "न्हा", "nhaa", "३"), c(14, "n", "ड", "da"), c(15, "P", "ग", "ga"), c(16, "G", "र", "ra")
                ),
                antara = null,
                lyricsMr = "स्थायी: काहे करत मोसे बरजोरी, छाँड़ो डगर मोरी कान्हा।",
                lyricsEn = "Sthayi: Kahe karat mose barjori, chhaando dagar mori Kanha.",
                fallbackPlay = fallbackPlay
            )

            "raag_deskar_l4" -> simpleBandish(
                id = "deskar_b1",
                title = "Hoon To Tore Gun Gaavat",
                titleMr = "हूँ तो तोरे गुन गावत",
                formEn = "Lakshangeet",
                formMr = "लक्षणगीत",
                laya = BandishLaya.MADHYA,
                sthayi = listOf(
                    c(1, "D", "हूँ", "Hoon", "×"), c(2, "D", "तो", "to"), c(3, "P", "तो", "to"), c(4, "G", "रे", "re"),
                    c(5, "P", "गु", "gu", "२"), c(6, "D", "न", "na"), c(7, "S'", "गा", "gaa"), c(8, "D", "व", "va"),
                    c(9, "P", "त", "ta", "०"), c(10, "D", "ध", "Dha"), c(11, "P", "ग", "Ga"), c(12, "G", "वा", "vaa"),
                    c(13, "R", "दी", "di", "३"), c(14, "S", "सं", "sam"), c(15, "R", "वा", "vaa"), c(16, "G", "दी", "di")
                ),
                antara = null,
                lyricsMr = "स्थायी: हूँ तो तोरे गुन गावत, ध ग वादी संवादी सोहत।",
                lyricsEn = "Sthayi: Hoon to tore gun gaavat, Dha Ga vadi samvadi sohat.",
                fallbackPlay = fallbackPlay
            )

            else -> BhatkhandeCatalogAdvanced.curatedForAdvancedRaag(raagId, fallbackPlay)
        }
}
