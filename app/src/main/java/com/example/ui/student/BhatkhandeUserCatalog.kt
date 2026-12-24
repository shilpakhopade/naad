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
            title = "Mangala Maya Jaya (Vapi Ga Jana Na)",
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
                            s = listOf("P", "D", "S'+D", "P", "G", "R", "S", "R", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("म", "ं", "ग", "ल", "म", "य", "ज", "य", "वा", "-", "पी", "ग", "जा", "-", "न", "न"),
                            en = listOf("Ma", "n", "ga", "la", "Ma", "ya", "Ja", "ya", "Va", "-", "pi", "ga", "Ja", "-", "na", "na")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "G", "-", "G", "R", "G", "P", "D", "-"),
                            mr = listOf("वि", "च", "र", "हु", "नि", "त", "भ", "-", "ग", "-", "ग", "रे", "ग", "प", "ध", "-"),
                            en = listOf("Vi", "cha", "ra", "hu", "Ni", "ta", "bha", "-", "Ga", "-", "Ga", "Re", "Ga", "Pa", "Dha", "-")
                        ),
                        teentalPairLine(
                            s = listOf("G", "G", "G", "R", "G", "P", "D", "P", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("ग", "ग", "ग", "रे", "ग", "प", "ध", "प", "क", "न", "ह", "द", "का", "-", "न", "न"),
                            en = listOf("Ga", "Ga", "Ga", "Re", "Ga", "Pa", "Dha", "Pa", "Ka", "na", "ha", "da", "Ka", "-", "na", "na")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "D", "S'", "D", "P", "G", "R", "S", "S"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "ध", "सां", "ध", "प", "ग", "रे", "सा", "सा"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "Dha", "Sa'", "Dha", "Pa", "Ga", "Re", "Sa", "Sa")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        teentalPairLine(
                            s = listOf("G", "G", "G", "G", "P", "P", "D", "D", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("ग", "ग", "ग", "ग", "प", "प", "ध", "ध", "गा", "-", "व", "त", "रा", "-", "गि", "णी"),
                            en = listOf("Ga", "Ga", "Ga", "Ga", "Pa", "Pa", "Dha", "Dha", "Ga", "-", "va", "ta", "Ra", "-", "gi", "ni")
                        ),
                        teentalPairLine(
                            s = listOf("D", "D", "D", "D", "S'", "S'", "R'", "R'", "S'", "-", "S'", "S'", "D", "R'", "S'", "-"),
                            mr = listOf("ध", "ध", "ध", "ध", "सां", "सां", "रें", "रें", "सां", "-", "सां", "सां", "ध", "रें", "सां", "-"),
                            en = listOf("Dha", "Dha", "Dha", "Dha", "Sa'", "Sa'", "Re'", "Re'", "Sa'", "-", "Sa'", "Sa'", "Dha", "Re'", "Sa'", "-")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("क", "र", "हु", "सु", "ल", "भ", "स", "-", "शा", "-", "त", "वा", "-", "हि", "नी", "-"),
                            en = listOf("Ka", "ra", "hu", "su", "La", "bha", "sa", "-", "Sha", "-", "ta", "va", "-", "hi", "ni", "-")
                        ),
                        teentalPairLine(
                            s = listOf("G", "G", "G", "R", "G", "P", "D", "P", "S'", "R'", "G'", "R'", "S'", "-", "D", "P"),
                            mr = listOf("ग", "ग", "ग", "रे", "ग", "प", "ध", "प", "सां", "रें", "गें", "रें", "सां", "-", "ध", "प"),
                            en = listOf("Ga", "Ga", "Ga", "Re", "Ga", "Pa", "Dha", "Pa", "Sa'", "Re'", "Ga'", "Re'", "Sa'", "-", "Dha", "Pa")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "गी", "-", "त", "क", "ला", "-", "ख", "नी"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "Gi", "-", "ta", "ka", "La", "-", "kha", "ni")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "D", "S'", "D", "P", "G", "R", "S", "S"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "ध", "सां", "ध", "प", "ग", "रे", "सा", "सा"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "Dha", "Sa'", "Dha", "Pa", "Ga", "Re", "Sa", "Sa")
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: मंगल मय जय वापी ग जानन, विचरहु नित भजन कनहद कानन।\nअंतरा: गावत रागिणी करहु सुलभ सशात वाहिनी, गीत कलाखनी।",
            lyricsRoman = "Sthayi: Mangala maya jaya vapi ga janana, vicharahu nita bhajana kanahada kanana.\nAntara: Gaavata ragini karahu sulabha sashata vahini, geeta kalakhani.",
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
            title = "Mana Mohana Murali Vala",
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
                            s = listOf("P", "P", "-", "-", "m+P", "D+S'", "D", "D", "m", "m", "R", "-", "-", "-", "-", "-"),
                            mr = listOf("प", "प", "-", "-", "मप", "धसां", "ध", "ध", "म", "म", "रे", "-", "वा", "-", "ला", "-"),
                            en = listOf("Pa", "Pa", "-", "-", "MaPa", "DhaSa'", "Dha", "Dha", "Ma", "Ma", "Re", "-", "Va", "-", "la", "-")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "S'", "D", "S'", "-", "-", "-", "-", "-"),
                            mr = listOf("मु", "र", "ली", "-", "वा", "-", "ला", "-", "सां", "ध", "सां", "-", "-", "-", "-", "-"),
                            en = listOf("Mu", "ra", "li", "-", "Va", "-", "la", "-", "Sa'", "Dha", "Sa'", "-", "-", "-", "-", "-")
                        ),
                        teentalPairLine(
                            s = listOf("S'", "S'", "m", "R", "P", "-", "P", "-", "D", "S'", "D+S'", "R'+S'", "D+S'", "D+P", "m", "P"),
                            mr = listOf("सां", "सां", "म", "रे", "प", "-", "प", "-", "ध", "सां", "धसां", "रेंसां", "धसां", "धप", "म", "प"),
                            en = listOf("Sa'", "Sa'", "Ma", "Re", "Pa", "-", "Pa", "-", "Dha", "Sa'", "DhaSa'", "Re'Sa'", "DhaSa'", "DhaPa", "Ma", "Pa")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        teentalPairLine(
                            s = listOf("m", "m", "m", "m", "P", "-", "D", "-", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("म", "म", "म", "म", "प", "-", "ध", "-", "ध्या", "-", "न", "ध", "र", "ता", "है", "-"),
                            en = listOf("Ma", "Ma", "Ma", "Ma", "Pa", "-", "Dha", "-", "Dhya", "-", "na", "Dha", "Ra", "ta", "hai", "-")
                        ),
                        teentalPairLine(
                            s = listOf("D", "D", "D", "D", "S'", "S'", "R'", "R'", "S'", "-", "S'", "S'", "D", "R'", "S'", "-"),
                            mr = listOf("ध", "ध", "ध", "ध", "सां", "सां", "रें", "रें", "सां", "-", "सां", "सां", "ध", "रें", "सां", "-"),
                            en = listOf("Dha", "Dha", "Dha", "Dha", "Sa'", "Sa'", "Re'", "Re'", "Sa'", "-", "Sa'", "Sa'", "Dha", "Re'", "Sa'", "-")
                        ),
                        teentalPairLine(
                            s = listOf("P", "P", "P", "-", "P", "m", "P", "D", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("प", "प", "प", "-", "प", "म", "प", "ध", "गु", "ण", "गा", "-", "व", "त", "है", "-"),
                            en = listOf("Pa", "Pa", "Pa", "-", "Pa", "Ma", "Pa", "Dha", "Gu", "na", "ga", "-", "Va", "ta", "hai", "-")
                        ),
                        teentalPairLine(
                            s = listOf("S'", "-", "m", "R'", "P", "P", "m", "P", "S'", "R'", "S'", "-", "D", "D", "m", "-"),
                            mr = listOf("सां", "-", "म", "रें", "प", "प", "म", "प", "सां", "रें", "सां", "-", "ध", "ध", "म", "-"),
                            en = listOf("Sa'", "-", "Ma", "Re'", "Pa", "Pa", "Ma", "Pa", "Sa'", "Re'", "Sa'", "-", "Dha", "Dha", "Ma", "-")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "ह", "म", "दे", "-", "ख", "त", "है", "-"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "Ha", "ma", "de", "-", "Kha", "ta", "hai", "-")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "m", "m", "R", "-", "S'", "D", "S'", "-"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "म", "म", "रे", "-", "सां", "ध", "सां", "-"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "Ma", "Ma", "Re", "-", "Sa'", "Dha", "Sa'", "-")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "ब", "न", "मा", "-", "ला", "-", "-", "-"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "Ba", "na", "ma", "-", "La", "-", "-", "-")
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: मन मोहन मुरली वाला।\nअंतरा: ध्यान धरता है, गुण गावत है, हम देखत है वनमाला।",
            lyricsRoman = "Sthayi: Mana mohana murali vala.\nAntara: Dhyana dharata hai, guna gaavata hai, hama dekhata hai banamala.",
            playTokens = fallbackPlay
        )
    )

    // -------------------------------------------------------------------------
    // RAAG BHIMPLAS (Bhimpalasi) — Sargam Geet & Bandish
    // -------------------------------------------------------------------------
    fun bhimpalasiCompositions(fallbackPlay: List<SwaraToken>): List<BandishComposition> = listOf(
        BandishComposition(
            id = "bhimpalasi_sargam_1",
            title = "Bhimpalasi Sargam Geet",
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
        ),
        BandishComposition(
            id = "bhimpalasi_b2",
            title = "Ja Ja Na Re Apa (Mandirava)",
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
                            s = listOf("P", "P", "m", "g+-", "R", "S", "R", "n.", "S", "-", "m", "-", "m+P", "n.+P", "g", "m"),
                            mr = listOf("प", "प", "म", "ग-", "रे", "सा", "रे", "नी", "सा", "-", "म", "-", "मप", "नीप", "ग", "म"),
                            en = listOf("Pa", "Pa", "Ma", "Ga-", "Re", "Sa", "Re", "Ni", "Sa", "-", "Ma", "-", "MaPa", "NiPa", "Ga", "Ma")
                        ),
                        teentalPairLine(
                            s = listOf("g", "m", "P", "n.", "S'", "S'", "R'", "S'", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("ग", "म", "प", "नी", "सां", "सां", "रें", "सां", "ने", "-", "मं", "-", "दि", "र", "वा", "-"),
                            en = listOf("Ga", "Ma", "Pa", "Ni", "Sa'", "Sa'", "Re'", "Sa'", "Ne", "-", "Ma", "-", "Di", "ra", "va", "-")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "P+n.", "S'", "n.", "P", "m", "P", "g", "m"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "पनी", "सां", "नी", "प", "म", "प", "ग", "म"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "PaNi", "Sa'", "Ni", "Pa", "Ma", "Pa", "Ga", "Ma")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        teentalPairLine(
                            s = listOf("P", "P", "n.", "P", "P", "m+P", "g", "m", "P", "P", "n.", "P", "n.", "S'", "S'", "-"),
                            mr = listOf("प", "प", "नी", "प", "प", "मप", "ग", "म", "प", "प", "नी", "प", "नी", "सां", "सां", "-"),
                            en = listOf("Pa", "Pa", "Ni", "Pa", "Pa", "MaPa", "Ga", "Ma", "Pa", "Pa", "Ni", "Pa", "Ni", "Sa'", "Sa'", "-")
                        ),
                        teentalPairLine(
                            s = listOf("P", "n.", "S'", "g", "R'", "R'", "S'", "-", "P+n.", "S'", "n.", "-", "D", "P", "g", "m"),
                            mr = listOf("प", "नी", "सां", "ग", "रें", "रें", "सां", "-", "पनी", "सां", "नी", "-", "ध", "प", "ग", "म"),
                            en = listOf("Pa", "Ni", "Sa'", "Ga", "Re'", "Re'", "Sa'", "-", "PaNi", "Sa'", "Ni", "-", "Dha", "Pa", "Ga", "Ma")
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: जा जा न रे अपने मंदिरवा।\nअंतरा: अब के बिछुड़े ना मिलो।",
            lyricsRoman = "Sthayi: Ja ja na re apne mandirava.",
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
                            listOf("R", "m", "P"),
                            listOf("n.", "D", "P"),
                            listOf("P", "P", "D"),
                            listOf("m", "G", "R")
                        ),
                        cycle12Line(
                            listOf("P", "m", "G"),
                            listOf("R", "G", "S"),
                            listOf("N.", "S", "R"),
                            listOf("m", "G", "R")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        cycle12Line(
                            listOf("N.", "S'", "R"),
                            listOf("n.", "D", "P"),
                            listOf("R", "m", "P"),
                            listOf("N.", "N.", "S'")
                        ),
                        cycle12Line(
                            listOf("P", "R'", "S'"),
                            listOf("R'", "n.", "S'"),
                            listOf("P", "S'", "n."),
                            listOf("D", "m", "P")
                        ),
                        cycle12Line(
                            listOf("n.", "D", "P"),
                            listOf("m", "G", "R"),
                            listOf("P", "m", "G"),
                            listOf("R", "N.", "S")
                        )
                    )
                )
            ),
            playTokens = fallbackPlay
        ),
        BandishComposition(
            id = "desh_b2",
            title = "Pa Ni Ya Bharana Kaise",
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
                            s = listOf("P", "D", "m", "G", "R", "G", "N.", "S", "R", "-", "m", "P", "R+m", "P+n.", "D", "P"),
                            mr = listOf("प", "ध", "म", "ग", "रे", "ग", "नी", "सा", "रे", "-", "म", "प", "रेम", "पनी", "ध", "प"),
                            en = listOf("Pa", "Dha", "Ma", "Ga", "Re", "Ga", "Ni", "Sa", "Re", "-", "Ma", "Pa", "ReMa", "PaNi", "Dha", "Pa")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("प", "नी", "या", "भ", "र", "न", "कैसे", "-", "जा", "-", "ऊ", "स", "खी", "-", "री", "-"),
                            en = listOf("Pa", "Ni", "Ya", "Bha", "Ra", "na", "Kai", "se", "Ja", "-", "u", "sa", "Khi", "-", "ri", "-")
                        ),
                        teentalPairLine(
                            s = listOf("P", "-", "S'", "-", "R", "n.", "D+P", "D", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("प", "-", "सां", "-", "रे", "नी", "धप", "ध", "ला", "-", "ग", "त", "ड", "र", "मो", "हे"),
                            en = listOf("Pa", "-", "Sa'", "-", "Re", "Ni", "DhaPa", "Dha", "La", "-", "ga", "ta", "Da", "ra", "Mo", "he")
                        ),
                        teentalPairLine(
                            s = listOf("-", "-", "-", "-", "-", "-", "-", "-", "P+D", "m+D", "m", "G", "R+G", "R+G", "N.", "S"),
                            mr = listOf("-", "-", "-", "-", "-", "-", "-", "-", "पध", "मध", "म", "ग", "रेग", "रेग", "नी", "सा"),
                            en = listOf("-", "-", "-", "-", "-", "-", "-", "-", "PaDha", "MaDha", "Ma", "Ga", "ReGa", "ReGa", "Ni", "Sa")
                        )
                    )
                ),
                BhatkhandeSection(
                    labelEn = "Antara",
                    labelMr = "अंतरा",
                    avartans = listOf(
                        teentalPairLine(
                            s = listOf("m", "-", "m", "-", "P", "-", "N.", "-", "S'", "-", "S'", "-", "R'", "n.", "S'", "-"),
                            mr = listOf("म", "-", "म", "-", "प", "-", "नी", "-", "सां", "-", "सां", "-", "रें", "नी", "सां", "-"),
                            en = listOf("Ma", "-", "Ma", "-", "Pa", "-", "Ni", "-", "Sa'", "-", "Sa'", "-", "Re'", "Ni", "Sa'", "-")
                        ),
                        teentalPairLine(
                            s = listOf("N.", "-", "S'", "R'", "S'", "S'", "R+m", "G+R", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("नी", "-", "सां", "रें", "सां", "सां", "रेम", "गरे", "चो", "-", "री", "-", "चो", "-", "री", "-"),
                            en = listOf("Ni", "-", "Sa'", "Re'", "Sa'", "Sa'", "ReMa", "GaRe", "Co", "-", "ri", "-", "Co", "-", "ri", "-")
                        ),
                        teentalPairLine(
                            s = listOf("P", "R'", "S'", "R'", "n.", "S", "n.+D", "P", "S'", "S'", "R'", "S'", "n.", "D", "m", "P"),
                            mr = listOf("प", "रें", "सां", "रें", "नी", "सा", "नीध", "प", "सां", "सां", "रें", "सां", "नी", "ध", "म", "प"),
                            en = listOf("Pa", "Re'", "Sa'", "Re'", "Ni", "Sa", "NiDha", "Pa", "Sa'", "Sa'", "Re'", "Sa'", "Ni", "Dha", "Ma", "Pa")
                        ),
                        teentalPairLine(
                            s = listOf("P+D", "P+D", "m", "G", "R+G", "R+G", "N.", "S", "-", "-", "-", "-", "-", "-", "-", "-"),
                            mr = listOf("पध", "पध", "म", "ग", "रेग", "रेग", "नी", "सा", "ग", "री", "या", "-", "को", "-", "री", "-"),
                            en = listOf("PaDha", "PaDha", "Ma", "Ga", "ReGa", "ReGa", "Ni", "Sa", "Ga", "ri", "ya", "-", "Ko", "-", "ri", "-")
                        )
                    )
                )
            ),
            lyricsDevanagari = "स्थायी: पनिया भरन कैसे जाऊँ सखी री, लागत डर मोहे।\nअंतरा: चोरी चोरी गगरिया कोरी।",
            lyricsRoman = "Sthayi: Paniya bharana kaise jau sakhi ri, lagata dara mohe.\nAntara: Chori chori gagariya kori.",
            playTokens = fallbackPlay
        )
    )
}
