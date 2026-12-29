package com.example.ui.student

import com.example.audio.SwaraToken

/**
 * User-supplied Sargam Geet & Bandish compositions for Bhupali, Durga, Bhimpalasi, and Desh.
 * Kept in a dedicated file to keep BhatkhandeNotation.kt modular and readable.
 */
internal object BhatkhandeUserCatalog {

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
        "m." -> BhatkhandeSwara("म", "Ma", octave = -1)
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
        mr: String = "",
        en: String = "",
        sign: String = ""
    ) = BhatkhandeCell(
        matra = matra,
        notes = swara.split("+").map(::atom),
        lyricDevanagari = mr,
        lyricRoman = en,
        taalSign = sign
    )

    /** 6-beat Dadra cycle (2 vibhags × 3 matras) starting on Sam (matra 1). */
    private fun dadraLine(
        v1: List<String>,
        v2: List<String>
    ) = BhatkhandeAvartan(
        listOf(
            listOf(c(1, v1[0], sign = "×"), c(2, v1[1]), c(3, v1[2])),
            listOf(c(4, v2[0], sign = "०"), c(5, v2[1]), c(6, v2[2]))
        )
    )

    /** 12-beat cycle (4 vibhags × 3 matras) starting on Sam (matra 1). */
    private fun cycle12Line(
        v1: List<String>,
        v2: List<String>,
        v3: List<String>,
        v4: List<String>
    ) = BhatkhandeAvartan(
        listOf(
            listOf(c(1, v1[0], sign = "×"), c(2, v1[1]), c(3, v1[2])),
            listOf(c(4, v2[0], sign = "२"), c(5, v2[1]), c(6, v2[2])),
            listOf(c(7, v3[0], sign = "०"), c(8, v3[1]), c(9, v3[2])),
            listOf(c(10, v4[0], sign = "३"), c(11, v4[1]), c(12, v4[2]))
        )
    )

    private fun sargamTeentalLine(
        v1: List<String>,
        v2: List<String>,
        v3: List<String>,
        v4: List<String>
    ) = BhatkhandeAvartan(
        listOf(
            listOf(c(9, v1[0], sign = "०"), c(10, v1[1]), c(11, v1[2]), c(12, v1[3])),
            listOf(c(13, v2[0], sign = "३"), c(14, v2[1]), c(15, v2[2]), c(16, v2[3])),
            listOf(c(1, v3[0], sign = "×"), c(2, v3[1]), c(3, v3[2]), c(4, v3[3])),
            listOf(c(5, v4[0], sign = "२"), c(6, v4[1]), c(7, v4[2]), c(8, v4[3]))
        )
    )

    private fun teentalPairLine(
        s: List<String>,
        mr: List<String>,
        en: List<String>
    ) = BhatkhandeAvartan(
        listOf(
            listOf(
                c(9, s[0], mr[0], en[0], "०"),
                c(10, s[1], mr[1], en[1]),
                c(11, s[2], mr[2], en[2]),
                c(12, s[3], mr[3], en[3])
            ),
            listOf(
                c(13, s[4], mr[4], en[4], "३"),
                c(14, s[5], mr[5], en[5]),
                c(15, s[6], mr[6], en[6]),
                c(16, s[7], mr[7], en[7])
            ),
            listOf(
                c(1, s[8], mr[8], en[8], "×"),
                c(2, s[9], mr[9], en[9]),
                c(3, s[10], mr[10], en[10]),
                c(4, s[11], mr[11], en[11])
            ),
            listOf(
                c(5, s[12], mr[12], en[12], "२"),
                c(6, s[13], mr[13], en[13]),
                c(7, s[14], mr[14], en[14]),
                c(8, s[15], mr[15], en[15])
            )
        )
    )

    // -------------------------------------------------------------------------
    // RAAG BHUP (Bhupali) — Sargam Geet & Bandish
    // -------------------------------------------------------------------------
    fun bhupaliCompositions(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bhupali_sargam_1",
            title = "Bhup Sargam Geet",
            titleMr = "भूप सरगमगीत",
            formEn = "Sargamgeet",
            formMr = "सरगमगीत",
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
                        sargamTeentalLine(
                            listOf("G", "R", "S", "R"),
                            listOf("G", "P", "D", "P"),
                            listOf("G", "-", "D", "P"),
                            listOf("G", "R", "S", "-")
                        ),
                        sargamTeentalLine(
                            listOf("S", "R", "G", "P"),
                            listOf("D", "S'", "D", "P"),
                            listOf("G", "P", "D", "P"),
                            listOf("G", "P", "G", "-")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        sargamTeentalLine(
                            listOf("G", "G", "P", "P"),
                            listOf("D", "D", "P", "D"),
                            listOf("S'", "-", "S'", "-"),
                            listOf("R'", "S'", "D", "S'")
                        ),
                        sargamTeentalLine(
                            listOf("S'", "R'", "G'", "R'"),
                            listOf("S'", "R'", "D", "S'"),
                            listOf("S'", "S'", "D", "P"),
                            listOf("G", "R", "S", "-")
                        )
                    )
                )
            ),
            playTokens = fallbackPlay
        ),
        BandishComposition(
            id = "bhupali_b3",
            title = "Mangala Maya Jaya",
            titleMr = "मंगल मय जय",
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
                        teentalPairLine(
                            s = listOf("P+D", "S'", "D", "P", "G", "R", "S", "R", "G", "-", "G", "R", "G", "P", "D", "-"),
                            mr = listOf("म", "ं", "ग", "ल", "म", "य", "ज", "य", "वा", "-", "नि", "ग", "ज", "-", "न", "न"),
                            en = listOf("Ma", "n", "ga", "la", "Ma", "ya", "Ja", "ya", "Vaa", "-", "ni", "ga", "jaa", "-", "na", "na")
                        ),
                        teentalPairLine(
                            s = listOf("G", "G", "G", "R", "G", "P", "D", "P", "D", "S'", "D", "P", "G", "R", "S", "S"),
                            mr = listOf("वि", "च", "र", "हु", "नि", "त", "भ", "-", "क", "त", "न", "हृ", "दा", "-", "न", "न"),
                            en = listOf("Vi", "cha", "ra", "hu", "Ni", "ta", "bha", "-", "K+ta", "na", "hru", "d", "kaa", "-", "na", "na")
                        ),
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        teentalPairLine(
                            s = listOf("G", "G", "G", "G", "P", "P", "D", "D", "S'", "-", "S'", "-", "D", "R'", "S'", "-"),
                            mr = listOf("वि", "-", "ना", "-", "धा", "-", "रि", "नि", "गा", "-", "व", "त", "रा", "-", "गि", "नि"),
                            en = listOf("Vi", "-", "naa", "-", "dhaa", "-", "ri", "ni", "gaa", "-", "va", "ta", "raa", "-", "gi", "ni")
                        ),
                        teentalPairLine(
                            s = listOf("D", "D", "D", "D", "S'", "S'", "R'", "R'", "S'", "R'", "G'", "R'", "S'", "-", "D", "P"),
                            mr = listOf("भू", "-", "पा", "-", "ली", "-", "र", "स", "शां", "-", "त", "वा", "-", "हि", "नि", "-"),
                            en = listOf("Bhoo", "-", "paa", "-", "li", "-", "ra", "sa", "Shaa", "-", "nta", "vaa", "-", "hi", "ni", "-")
                        ),
                        teentalPairLine(
                            s = listOf("G", "G", "G", "R", "G", "P", "D", "P", "S'", "S'", "D", "P", "G", "R", "S", "S"),
                            mr = listOf("क", "र", "हु", "सु", "ल", "भ", "स", "न", "गी", "-", "त", "क", "ल", "-", "ख", "नि"),
                            en = listOf("Ka", "ra", "hu", "su", "la", "bha", "san", "-", "gee", "-", "t", "ka", "laa", "-", "kha", "ni")
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: मंगल मय जय वापी ग जानन। विचरहु नित भक्तन हृदका नन।\nअंतरा: विनाधरि नि गवत रागिणी। भूपाली रस शांत वाहिनी। करहु सुलभ स न गीत कलाखनी।",
            lyricsRoman = "Sthayi: Mangala maya jaya vapi ga janana. Vicharahu nit bhaktan hru-daka nan.\nAntara: Vinaa dha ri ni ga vata ragini. Bhoopali ra sa shaanta vahini. Karahu sulabha san geet kalakhani.",
            playTokens = fallbackPlay
        )
    )

    // -------------------------------------------------------------------------
    // RAAG DURGA — Sargam Geet & Bandish
    // -------------------------------------------------------------------------
    fun durgaCompositions(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "durga_sargam_1",
            title = "Durga Sargam Geet",
            titleMr = "दुर्गा सरगमगीत",
            formEn = "Sargamgeet",
            formMr = "सरगमगीत",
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
                        sargamTeentalLine(
                            listOf("S", "R", "R", "P"),
                            listOf("P", "m", "P", "D"),
                            listOf("D", "-", "m", "P"),
                            listOf("m", "R", "S'", "-")
                        ),
                        sargamTeentalLine(
                            listOf("S", "R", "S", "R"),
                            listOf("S", "D", "S", "-"),
                            listOf("D", "S'", "D", "P"),
                            listOf("m", "R", "S", "-")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        sargamTeentalLine(
                            listOf("m'", "m", "P", "D"),
                            listOf("S'", "D", "S'", "-"),
                            listOf("D", "S'", "R'", "S'"),
                            listOf("D", "P", "m", "P")
                        ),
                        sargamTeentalLine(
                            listOf("m'", "-", "R'", "S'"),
                            listOf("D", "P", "m", "P"),
                            listOf("D", "S'", "D", "P"),
                            listOf("m", "R", "S", "-")
                        )
                    )
                )
            ),
            playTokens = fallbackPlay
        ),
        BandishComposition(
            id = "durga_b2",
            title = "Mana Mohana Muraliwala",
            titleMr = "मन मोहन मुरलीवाला",
            formEn = "Drut Khayal",
            formMr = "द्रुत ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Drut",
            layaTag = BandishLaya.DRUT,
            sections = emptyList(),
            lyricsDevanagari = "स्थायी: मन मोहन मुरलीवाला, मुरली वाला सखी है काला।\nअंतरा: निसदिन जाको ध्यान धरत है, मुनि निगमागम गुण गावत है, जित जइये उत हम देखत है, सीस मुकुट गले बनमाला।",
            lyricsRoman = "Sthayi: Mana mohana muraliwala, murali wala sakhi hai kaala\nAntara: Nisadina jaako dhyaan dharat hai, muni nigamaagam guna gaavata hai, jita jaiyye uta hum dekhata hai, seesa mukuta gale banamaalaa",
            playTokens = emptyList()
        )
    )

    // -------------------------------------------------------------------------
    // RAAG BHIMPLAS (Bhimpalasi) — Sargam Geet & Bandish
    // -------------------------------------------------------------------------
    fun bhimpalasiCompositions(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bhimpalasi_sargam_1",
            title = "Bhimpalasi Sargam Geet",
            titleMr = "भीमपलासी सरगमगीत",
            formEn = "Sargamgeet",
            formMr = "सरगमगीत",
            taal = "Ektaal (12 Matras)",
            laya = "Madhya",
            layaTag = BandishLaya.MADHYA,
            startNoteEn = "Starts on Sam (×)",
            startNoteMr = "सम (×) पासून सुरुवात",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        cycle12Line(
                            listOf("P", "n.", "S'"),
                            listOf("n.", "D", "P"),
                            listOf("g", "m", "g"),
                            listOf("R", "n.", "S")
                        ),
                        cycle12Line(
                            listOf("n.", "S", "g"),
                            listOf("m", "P", "n."),
                            listOf("P", "n.+S'", "n.+D"),
                            listOf("P", "g", "m")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        cycle12Line(
                            listOf("P", "P", "m"),
                            listOf("P", "g", "m"),
                            listOf("P", "n.", "n."),
                            listOf("S'", "S'", "S'")
                        ),
                        cycle12Line(
                            listOf("P", "n.", "S'"),
                            listOf("g", "R'", "S'"),
                            listOf("n.", "D", "P"),
                            listOf("m", "g", "m")
                        )
                    )
                )
            ),
            playTokens = fallbackPlay
        )
    )

    // -------------------------------------------------------------------------
    // RAAG DES (Desh) — Sargam Geet & Bandish
    // -------------------------------------------------------------------------
    fun deshCompositions(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "desh_sargam_1",
            title = "Desh Sargam Geet",
            titleMr = "देश सरगमगीत",
            formEn = "Sargamgeet",
            formMr = "सरगमगीत",
            taal = "Dadra (6 Matras)",
            laya = "Madhya",
            layaTag = BandishLaya.MADHYA,
            startNoteEn = "Starts on Sam (×)",
            startNoteMr = "सम (×) पासून सुरुवात",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Sthayi",
                    labelMr = "स्थायी",
                    avartans = listOf(
                        dadraLine(listOf("R", "m", "P"), listOf("n", "D", "P")),
                        dadraLine(listOf("P", "P", "D"), listOf("m", "G", "R")),
                        dadraLine(listOf("P", "m", "G"), listOf("R", "G", "S")),
                        dadraLine(listOf("N.", "S", "R"), listOf("m", "G", "R"))
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        dadraLine(listOf("N", "S'", "R"), listOf("n", "D", "P")),
                        dadraLine(listOf("R", "m", "P"), listOf("N", "N", "S'")),
                        dadraLine(listOf("P", "R'", "S'"), listOf("R'", "n", "S'")),
                        dadraLine(listOf("P", "S'", "n"), listOf("D", "m", "P")),
                        dadraLine(listOf("n", "D", "P"), listOf("m", "G", "R")),
                        dadraLine(listOf("P", "m", "G"), listOf("R", "N.", "S"))
                    )
                )
            ),
            playTokens = fallbackPlay
        ),
        BandishComposition(
            id = "desh_b2",
            title = "Paniya Bharana Kaise Jaaun",
            titleMr = "पनिया भरन कैसे जाऊँ",
            formEn = "Drut Khayal",
            formMr = "द्रुत ख्याल",
            taal = "Teental (16 Matras)",
            laya = "Drut",
            layaTag = BandishLaya.DRUT,
            sections = emptyList(),
            lyricsDevanagari = "स्थायी: पनिया भरन कैसे जाऊँ सखी री, लागत डर मोहे नंद कुँवर की।\nअंतरा: कंकरिया मारे चोरी चोरी, मानत नाहीं गगरिया फोरी, भीग गई चुनरिया सब मोरी।",
            lyricsRoman = "Sthayi: Paniya bharana kaise jaaun sakhi ri, laagata dara mohe nanda kuwar ki\nAntara: Kaakariya maare chori chori, maanat naahi gagariya phori, bheega gayi chunariya sab mori",
            playTokens = emptyList()
        )
    )
}
