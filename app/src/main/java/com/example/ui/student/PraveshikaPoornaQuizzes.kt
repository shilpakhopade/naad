package com.example.ui.student

/**
 * Curated bilingual (EN/MR) quiz sets for ABGMV Praveshika Poorna (Level 3).
 *
 * Covers:
 * - All 8 Praveshika Poorna Raags (Bhairav, Vrindavani Sarang, Bhairavi, Bihag,
 *   Kedar, Alhaiyya Bilawal, Asawari, Tilak Kamod) under Raag Information
 * - Praveshika Poorna Vocal Forms (Dhrupad, Dhamaar, Khayal, Tarana, Lakshangeet)
 *   & Ornaments (Meend, Gamak, Murki, Khatka, Sparsha/Kan) under Concepts
 * - Praveshika Poorna Raag Rules, 10-Thaat System (Bhairav, Bhairavi, Asavari) &
 *   Basic Layakari (Tigun, Chaugun) under Concepts
 * - Bharata's Natya Shastra & Classical Heritage under History
 */
object PraveshikaPoornaQuizzes {

    private fun q(
        id: String,
        category: PreloadedQuizCategory,
        isMr: Boolean,
        promptEn: String,
        promptMr: String,
        optionsEn: List<String>,
        optionsMr: List<String>,
        correctIndex: Int,
        explanationEn: String,
        explanationMr: String
    ): PreloadedQuizQuestion = PreloadedQuizQuestion(
        id = id,
        category = category,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        prompt = if (isMr) promptMr else promptEn,
        options = if (isMr) optionsMr else optionsEn,
        correctIndex = correctIndex,
        explanation = if (isMr) explanationMr else explanationEn
    )

    fun buildQuizzes(isMr: Boolean): List<PreloadedQuiz> = listOf(
        raagThaatSwarasQuiz(isMr),
        raagVadiSamvadiQuiz(isMr),
        raagJaatiTimeQuiz(isMr),
        raagPatternsPakadQuiz(isMr),
        vocalFormsOrnamentsQuiz(isMr),
        raagRulesThaatsLayakariQuiz(isMr),
        classicalHistoryTreatisesQuiz(isMr)
    )

    // -------------------------------------------------------------------------
    // RAAG INFORMATION — Q1: Thaat & Swaras
    // -------------------------------------------------------------------------
    private fun raagThaatSwarasQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_raag_thaat_swaras",
        title = "Thaat & Swaras",
        titleMr = "थाट व स्वर",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_ts_1",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which Komal swaras are used in Raag Bhairav?",
                promptMr = "राग भैरवमध्ये कोणते कोमल स्वर वापरले जातात?",
                optionsEn = listOf(
                    "Komal Re and Komal Dha",
                    "Komal Ga and Komal Ni",
                    "Komal Re, Ga, Dha, and Ni",
                    "Komal Ga, Dha, and Ni"
                ),
                optionsMr = listOf(
                    "कोमल रे आणि कोमल ध",
                    "कोमल ग आणि कोमल नि",
                    "कोमल रे, ग, ध आणि नि",
                    "कोमल ग, ध आणि नि"
                ),
                correctIndex = 0,
                explanationEn = "Raag Bhairav (Bhairav Thaat) uses Komal Re (r) and Komal Dha (d), with Shuddha Ga, Ma, and Ni.",
                explanationMr = "भैरव थाटातील राग भैरवमध्ये कोमल रे (रे॒) व कोमल ध (ध॒) असून ग, म, नि शुद्ध असतात."
            ),
            q(
                id = "pp3_ts_2",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which Praveshika Poorna raag uses ALL four Komal swaras (Re, Ga, Dha, Ni)?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणत्या रागात चारही कोमल स्वर (रे, ग, ध, नि) लागतात?",
                optionsEn = listOf("Raag Bhairav", "Raag Asawari", "Raag Bhairavi", "Raag Vrindavani Sarang"),
                optionsMr = listOf("राग भैरव", "राग आसावरी", "राग भैरवी", "राग वृंदावनी सारंग"),
                correctIndex = 2,
                explanationEn = "Raag Bhairavi (Bhairavi Thaat) uses Komal Re, Ga, Dha, and Ni — with only Sa, Ma, and Pa in Shuddha form.",
                explanationMr = "राग भैरवीमध्ये रे, ग, ध आणि नि हे चारही स्वर कोमल लागतात."
            ),
            q(
                id = "pp3_ts_3",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which three swaras are Komal in Raag Asawari?",
                promptMr = "राग आसावरीमध्ये कोणते तीन स्वर कोमल असतात?",
                optionsEn = listOf(
                    "Komal Re, Ga, and Dha",
                    "Komal Ga, Dha, and Ni",
                    "Komal Re, Dha, and Ni",
                    "Komal Re, Ga, and Ni"
                ),
                optionsMr = listOf(
                    "कोमल रे, ग आणि ध",
                    "कोमल ग, ध आणि नि",
                    "कोमल रे, ध आणि नि",
                    "कोमल रे, ग आणि नि"
                ),
                correctIndex = 1,
                explanationEn = "Asawari Thaat (and Raag Asawari) uses Komal Ga (g), Komal Dha (d), and Komal Ni (n), with Shuddha Re and Ma.",
                explanationMr = "राग आसावरीत कोमल ग (ग॒), कोमल ध (ध॒) व कोमल नि (नि॒) हे तीन कोमल स्वर वापरले जातात."
            ),
            q(
                id = "pp3_ts_4",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which two Praveshika Poorna raags belong to Bilawal Thaat?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणते दोन राग बिलावल थाटाचे आहेत?",
                optionsEn = listOf(
                    "Bihag and Alhaiyya Bilawal",
                    "Kedar and Bihag",
                    "Tilak Kamod and Alhaiyya Bilawal",
                    "Vrindavani Sarang and Asawari"
                ),
                optionsMr = listOf(
                    "बिहाग आणि अल्हैया बिलावल",
                    "केदार आणि बिहाग",
                    "तिलक कामोद आणि अल्हैया बिलावल",
                    "वृंदावनी सारंग आणि आसावरी"
                ),
                correctIndex = 0,
                explanationEn = "Both Raag Bihag and Raag Alhaiyya Bilawal belong to Bilawal Thaat (with Bihag taking brief Teevra Ma and Alhaiyya taking brief Komal Ni).",
                explanationMr = "राग बिहाग आणि राग अल्हैया बिलावल हे दोन्ही बिलावल थाटाचे राग आहेत."
            ),
            q(
                id = "pp3_ts_5",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag uses BOTH Shuddha Ma and Teevra Ma as prominent structural swaras in Kalyan Thaat?",
                promptMr = "कल्याण थाटातील कोणत्या रागात शुद्ध म आणि तीव्र म॑ हे दोन्ही मध्यम ठळकपणे वापरले जातात?",
                optionsEn = listOf("Raag Tilak Kamod", "Raag Kedar", "Raag Alhaiyya Bilawal", "Raag Bhairav"),
                optionsMr = listOf("राग तिलक कामोद", "राग केदार", "राग अल्हैया बिलावल", "राग भैरव"),
                correctIndex = 1,
                explanationEn = "Raag Kedar (Kalyan Thaat) centers on Shuddha Ma (its Vadi) while weaving Teevra Ma' smoothly around Pa.",
                explanationMr = "राग केदार (कल्याण थाट) मध्ये शुद्ध म वादी असून प भोवती तीव्र म॑ चा सुंदर वापर होतो."
            ),
            q(
                id = "pp3_ts_6",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "How is Ni used in Raag Vrindavani Sarang?",
                promptMr = "राग वृंदावनी सारंगमध्ये निषाद (नि) कसा वापरला जातो?",
                optionsEn = listOf(
                    "Komal Ni in Aroh, Shuddha Ni in Avroh",
                    "Only Komal Ni in both Aroh and Avroh",
                    "Shuddha Ni in Aroh, Komal Ni in Avroh",
                    "Ni is completely omitted"
                ),
                optionsMr = listOf(
                    "आरोहात कोमल नि, अवरोहात शुद्ध नि",
                    "आरोह व अवरोहात फक्त कोमल नि",
                    "आरोहात शुद्ध नि, अवरोहात कोमल नि",
                    "नि स्वर पूर्णपणे वर्ज्य असतो"
                ),
                correctIndex = 2,
                explanationEn = "Vrindavani Sarang (Kafi Thaat) omits Ga and Dha, using Shuddha Ni in Aroh and Komal Ni in Avroh.",
                explanationMr = "वृंदावनी सारंगमध्ये ग व ध वर्ज्य असून आरोहात शुद्ध नि आणि अवरोहात कोमल नि लागतो."
            ),
            q(
                id = "pp3_ts_7",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which Thaat does Raag Tilak Kamod belong to?",
                promptMr = "राग तिलक कामोद कोणत्या थाटातला आहे?",
                optionsEn = listOf("Bilawal Thaat", "Khamaj Thaat", "Kalyan Thaat", "Kafi Thaat"),
                optionsMr = listOf("बिलावल थाट", "खमाज थाट", "कल्याण थाट", "काफी थाट"),
                correctIndex = 1,
                explanationEn = "Raag Tilak Kamod belongs to Khamaj Thaat (like Desh and Khamaj), famous for its playful Sa–Re–Ga–Sa turns.",
                explanationMr = "राग तिलक कामोद हा खमाज थाटाचा राग असून सा–रे–ग–सा ही त्याची खास चलन आहे."
            ),
            q(
                id = "pp3_ts_8",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which accidental (vivadi/alpa) swara appears delicately in the Avroh of Raag Alhaiyya Bilawal?",
                promptMr = "राग अल्हैया बिलावलच्या अवरोहात कोणता अल्प (विवादी/सहायक) स्वर वापरला जातो?",
                optionsEn = listOf("Komal Ni", "Teevra Ma", "Komal Ga", "Komal Re"),
                optionsMr = listOf("कोमल नि", "तीव्र म", "कोमल ग", "कोमल रे"),
                correctIndex = 0,
                explanationEn = "In Alhaiyya Bilawal (Bilawal Thaat), Komal Ni appears gently in the Avroh phrase 'D n D P'.",
                explanationMr = "राग अल्हैया बिलावलच्या अवरोहात 'ध नि॒ ध प' मध्ये अल्प कोमल नि येतो."
            )
        )
    )

    // -------------------------------------------------------------------------
    // RAAG INFORMATION — Q2: Vadi & Samvadi
    // -------------------------------------------------------------------------
    private fun raagVadiSamvadiQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_raag_vadi_samvadi",
        title = "Vadi & Samvadi",
        titleMr = "वादी व संवादी",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_vs_1",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Bhairav?",
                promptMr = "राग भैरवचे वादी व संवादी स्वर कोणते आहेत?",
                optionsEn = listOf(
                    "Vadi: Komal Dha, Samvadi: Komal Re",
                    "Vadi: Komal Re, Samvadi: Komal Dha",
                    "Vadi: Komal Dha, Samvadi: Komal Ga",
                    "Vadi: Ma, Samvadi: Sa"
                ),
                optionsMr = listOf(
                    "वादी: कोमल ध, संवादी: कोमल रे",
                    "वादी: कोमल रे, संवादी: कोमल ध",
                    "वादी: कोमल ध, संवादी: कोमल ग",
                    "वादी: म, संवादी: सा"
                ),
                correctIndex = 0,
                explanationEn = "Raag Bhairav has Komal Dha as Vadi and Komal Re as Samvadi, both performed with a solemn Andolan.",
                explanationMr = "राग भैरवचा वादी कोमल ध आणि संवादी कोमल रे असून दोन्ही स्वरांवर आंदोलन केले जाते."
            ),
            q(
                id = "pp3_vs_2",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which two Praveshika Poorna raags share Ma as Vadi and Sa as Samvadi?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणत्या दोन रागांचा वादी 'म' व संवादी 'सा' आहे?",
                optionsEn = listOf(
                    "Bhairav and Bhairavi",
                    "Bhairavi and Kedar",
                    "Kedar and Bihag",
                    "Alhaiyya Bilawal and Kedar"
                ),
                optionsMr = listOf(
                    "भैरव आणि भैरवी",
                    "भैरवी आणि केदार",
                    "केदार आणि बिहाग",
                    "अल्हैया बिलावल आणि केदार"
                ),
                correctIndex = 1,
                explanationEn = "Both Raag Bhairavi and Raag Kedar have Shuddha Ma as Vadi and Sa as Samvadi.",
                explanationMr = "राग भैरवी आणि राग केदार या दोन्ही रागांचा वादी शुद्ध म आणि संवादी सा आहे."
            ),
            q(
                id = "pp3_vs_3",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi of Raag Asawari?",
                promptMr = "राग आसावरीचे वादी व संवादी स्वर कोणते?",
                optionsEn = listOf(
                    "Vadi: Komal Ga, Samvadi: Komal Dha",
                    "Vadi: Komal Dha, Samvadi: Komal Re",
                    "Vadi: Komal Dha, Samvadi: Komal Ga",
                    "Vadi: Re, Samvadi: Pa"
                ),
                optionsMr = listOf(
                    "वादी: कोमल ग, संवादी: कोमल ध",
                    "वादी: कोमल ध, संवादी: कोमल रे",
                    "वादी: कोमल ध, संवादी: कोमल ग",
                    "वादी: रे, संवादी: प"
                ),
                correctIndex = 2,
                explanationEn = "Raag Asawari has Komal Dha as Vadi and Komal Ga as Samvadi (matching Bhairav's Dha, but paired with Ga instead of Re).",
                explanationMr = "राग आसावरीचा वादी कोमल ध आणि संवादी कोमल ग आहे."
            ),
            q(
                id = "pp3_vs_4",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi of Raag Bihag?",
                promptMr = "राग बिहागचे वादी व संवादी स्वर कोणते आहेत?",
                optionsEn = listOf(
                    "Vadi: Ga, Samvadi: Ni",
                    "Vadi: Ni, Samvadi: Ga",
                    "Vadi: Dha, Samvadi: Ga",
                    "Vadi: Ma, Samvadi: Sa"
                ),
                optionsMr = listOf(
                    "वादी: ग, संवादी: नि",
                    "वादी: नि, संवादी: ग",
                    "वादी: ध, संवादी: ग",
                    "वादी: म, संवादी: सा"
                ),
                correctIndex = 0,
                explanationEn = "Raag Bihag has Shuddha Ga as Vadi and Shuddha Ni as Samvadi (just like Raag Yaman).",
                explanationMr = "राग बिहागचा वादी शुद्ध ग आणि संवादी शुद्ध नि आहे."
            ),
            q(
                id = "pp3_vs_5",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which two Praveshika Poorna raags BOTH have Re as Vadi and Pa as Samvadi?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणत्या दोन रागांचा वादी 'रे' व संवादी 'प' आहे?",
                optionsEn = listOf(
                    "Vrindavani Sarang and Tilak Kamod",
                    "Bihag and Tilak Kamod",
                    "Alhaiyya Bilawal and Vrindavani Sarang",
                    "Asawari and Kedar"
                ),
                optionsMr = listOf(
                    "वृंदावनी सारंग आणि तिलक कामोद",
                    "बिहाग आणि तिलक कामोद",
                    "अल्हैया बिलावल आणि वृंदावनी सारंग",
                    "आसावरी आणि केदार"
                ),
                correctIndex = 0,
                explanationEn = "Both Vrindavani Sarang (midday) and Tilak Kamod (night) have Shuddha Re as Vadi and Pa as Samvadi.",
                explanationMr = "वृंदावनी सारंग आणि तिलक कामोद या दोन्ही रागांचा वादी रे आणि संवादी प आहे."
            ),
            q(
                id = "pp3_vs_6",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi of Raag Alhaiyya Bilawal?",
                promptMr = "राग अल्हैया बिलावलचे वादी व संवादी स्वर कोणते आहेत?",
                optionsEn = listOf(
                    "Vadi: Ga, Samvadi: Dha",
                    "Vadi: Dha, Samvadi: Ga",
                    "Vadi: Komal Dha, Samvadi: Komal Ga",
                    "Vadi: Sa, Samvadi: Pa"
                ),
                optionsMr = listOf(
                    "वादी: ग, संवादी: ध",
                    "वादी: ध, संवादी: ग",
                    "वादी: कोमल ध, संवादी: कोमल ग",
                    "वादी: सा, संवादी: प"
                ),
                correctIndex = 1,
                explanationEn = "Raag Alhaiyya Bilawal has Shuddha Dha as Vadi and Shuddha Ga as Samvadi (Uttarang-pradhan morning raag).",
                explanationMr = "राग अल्हैया बिलावलचा वादी शुद्ध ध आणि संवादी शुद्ध ग आहे."
            ),
            q(
                id = "pp3_vs_7",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "How do Bhairav and Asawari differ in their Vadi–Samvadi pairs?",
                promptMr = "राग भैरव आणि राग आसावरी यांच्या वादी–संवादी जोडीत काय फरक आहे?",
                optionsEn = listOf(
                    "Bhairav has Komal Dha–Komal Re; Asawari has Komal Dha–Komal Ga",
                    "Bhairav has Ma–Sa; Asawari has Pa–Sa",
                    "Bhairav has Shuddha Dha–Ga; Asawari has Komal Dha–Re",
                    "They have identical Vadi–Samvadi pairs"
                ),
                optionsMr = listOf(
                    "भैरव: कोमल ध–कोमल रे; आसावरी: कोमल ध–कोमल ग",
                    "भैरव: म–सा; आसावरी: प–सा",
                    "भैरव: शुद्ध ध–ग; आसावरी: कोमल ध–रे",
                    "दोघांचे वादी–संवादी एकच आहेत"
                ),
                correctIndex = 0,
                explanationEn = "Both have Komal Dha as Vadi, but Bhairav pairs it with Komal Re while Asawari pairs it with Komal Ga.",
                explanationMr = "दोघांचाही वादी कोमल ध असला तरी भैरवचा संवादी कोमल रे व आसावरीचा संवादी कोमल ग आहे."
            ),
            q(
                id = "pp3_vs_8",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which Praveshika Poorna raag shares the same Vadi–Samvadi (Ga–Ni) as Level 2's Raag Yaman?",
                promptMr = "स्तर २ मधील राग यमनसारखीच वादी–संवादी जोडी (ग–नि) प्रवेशिका पूर्णमधील कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Kedar", "Raag Alhaiyya Bilawal", "Raag Bihag", "Raag Bhairavi"),
                optionsMr = listOf("राग केदार", "राग अल्हैया बिलावल", "राग बिहाग", "राग भैरवी"),
                correctIndex = 2,
                explanationEn = "Both Yaman and Bihag have Shuddha Ga as Vadi and Shuddha Ni as Samvadi.",
                explanationMr = "यमन आणि बिहाग या दोन्ही रागांचा वादी ग आणि संवादी नि आहे."
            )
        )
    )

    // -------------------------------------------------------------------------
    // RAAG INFORMATION — Q3: Jaati & Singing Time
    // -------------------------------------------------------------------------
    private fun raagJaatiTimeQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_raag_jaati_time",
        title = "Jaati & Time",
        titleMr = "जाती व गायन समय",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_jt_1",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Vrindavani Sarang?",
                promptMr = "राग वृंदावनी सारंगची जाती कोणती आहे?",
                optionsEn = listOf("Audav–Audav", "Audav–Sampoorna", "Shadav–Sampoorna", "Sampoorna–Sampoorna"),
                optionsMr = listOf("औडव–औडव", "औडव–संपूर्ण", "षाडव–संपूर्ण", "संपूर्ण–संपूर्ण"),
                correctIndex = 0,
                explanationEn = "Vrindavani Sarang omits Ga and Dha completely in both Aroh and Avroh, making it Audav–Audav.",
                explanationMr = "वृंदावनी सारंगच्या आरोह व अवरोहात ग व ध वर्ज्य असल्याने त्याची जाती औडव–औडव आहे."
            ),
            q(
                id = "pp3_jt_2",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which two Praveshika Poorna raags have Audav–Sampoorna Jaati?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणत्या दोन रागांची जाती औडव–संपूर्ण आहे?",
                optionsEn = listOf(
                    "Bihag and Asawari",
                    "Kedar and Alhaiyya Bilawal",
                    "Bhairav and Bhairavi",
                    "Vrindavani Sarang and Tilak Kamod"
                ),
                optionsMr = listOf(
                    "बिहाग आणि आसावरी",
                    "केदार आणि अल्हैया बिलावल",
                    "भैरव आणि भैरवी",
                    "वृंदावनी सारंग आणि तिलक कामोद"
                ),
                correctIndex = 0,
                explanationEn = "Bihag (Re, Dha omitted in Aroh) and Asawari (Ga, Ni omitted in Aroh) both use 5 swaras in Aroh and all 7 in Avroh.",
                explanationMr = "बिहाग (आरोहात रे, ध वर्ज्य) व आसावरी (आरोहात ग, नि वर्ज्य) हे दोन्ही औडव–संपूर्ण जातीचे राग आहेत."
            ),
            q(
                id = "pp3_jt_3",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Alhaiyya Bilawal (omitting Ma in Aroh)?",
                promptMr = "आरोहात म वर्ज्य असलेल्या राग अल्हैया बिलावलची जाती कोणती?",
                optionsEn = listOf("Audav–Sampoorna", "Shadav–Sampoorna", "Audav–Shadav", "Sampoorna–Sampoorna"),
                optionsMr = listOf("औडव–संपूर्ण", "षाडव–संपूर्ण", "औडव–षाडव", "संपूर्ण–संपूर्ण"),
                correctIndex = 1,
                explanationEn = "Alhaiyya Bilawal omits Ma in Aroh (6 swaras) and takes all 7 in Avroh, so its Jaati is Shadav–Sampoorna.",
                explanationMr = "अल्हैया बिलावलच्या आरोहात म वर्ज्य (६ स्वर) व अवरोहात ७ स्वर असल्याने त्याची जाती षाडव–संपूर्ण आहे."
            ),
            q(
                id = "pp3_jt_4",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Kedar?",
                promptMr = "राग केदारची जाती कोणती आहे?",
                optionsEn = listOf("Audav–Audav", "Shadav–Sampoorna", "Audav–Shadav", "Vakra Sampoorna"),
                optionsMr = listOf("औडव–औडव", "षाडव–संपूर्ण", "औडव–षाडव", "वक्र संपूर्ण"),
                correctIndex = 2,
                explanationEn = "Raag Kedar has Audav–Shadav Jaati with characteristic leaps and uses of both Shuddha Ma and Teevra Ma'.",
                explanationMr = "राग केदारची जाती औडव–षाडव मानली जाते."
            ),
            q(
                id = "pp3_jt_5",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which Praveshika Poorna raag is uniquely sung at Midday (2nd Prahar of Day)?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणता राग मध्यान्ही (दिवसाचा दुसरा प्रहर) गायला जातो?",
                optionsEn = listOf("Raag Bhairav", "Raag Vrindavani Sarang", "Raag Bihag", "Raag Kedar"),
                optionsMr = listOf("राग भैरव", "राग वृंदावनी सारंग", "राग बिहाग", "राग केदार"),
                correctIndex = 1,
                explanationEn = "Raag Vrindavani Sarang is a vibrant midday raag (2nd Prahar of Day), unlike Bhairav/Bhairavi/Alhaiyya (morning) or Bihag/Kedar/Tilak Kamod (night).",
                explanationMr = "राग वृंदावनी सारंग हा दुपारचा (दिवसाचा दुसरा प्रहर) राग आहे."
            ),
            q(
                id = "pp3_jt_6",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which group of Praveshika Poorna raags are ALL performed during Morning/Dawn hours?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणता रागसमूह सकाळ / पहाटेच्या वेळी गायला जातो?",
                optionsEn = listOf(
                    "Bhairav, Bhairavi, Alhaiyya Bilawal, Asawari",
                    "Bihag, Kedar, Tilak Kamod, Bhairav",
                    "Vrindavani Sarang, Bihag, Kedar, Asawari",
                    "Bhairavi, Tilak Kamod, Bihag, Alhaiyya Bilawal"
                ),
                optionsMr = listOf(
                    "भैरव, भैरवी, अल्हैया बिलावल, आसावरी",
                    "बिहाग, केदार, तिलक कामोद, भैरव",
                    "वृंदावनी सारंग, बिहाग, केदार, आसावरी",
                    "भैरवी, तिलक कामोद, बिहाग, अल्हैया बिलावल"
                ),
                correctIndex = 0,
                explanationEn = "Bhairav (early dawn), Bhairavi & Alhaiyya Bilawal (morning), and Asawari (late morning) are morning raags.",
                explanationMr = "भैरव (पहाट), भैरवी व अल्हैया बिलावल (सकाळ) आणि आसावरी (सकाळचा दुसरा प्रहर) हे प्रातःकालीन राग आहेत."
            ),
            q(
                id = "pp3_jt_7",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which Praveshika Poorna raag is traditionally sung both in the morning and as the concluding piece of any concert?",
                promptMr = "प्रवेशिका पूर्ण मधील कोणता राग सकाळी तसेच कोणत्याही मैफिलीच्या शेवटी गायला जातो?",
                optionsEn = listOf("Raag Bhairav", "Raag Asawari", "Raag Bhairavi", "Raag Tilak Kamod"),
                optionsMr = listOf("राग भैरव", "राग आसावरी", "राग भैरवी", "राग तिलक कामोद"),
                correctIndex = 2,
                explanationEn = "Raag Bhairavi is a morning raag traditionally chosen to conclude classical concerts with serene grace.",
                explanationMr = "राग भैरवी हा प्रातःकालीन राग असून शास्त्रीय मैफिलीची सांगताही या रागाने करण्याची परंपरा आहे."
            ),
            q(
                id = "pp3_jt_8",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Bihag, Kedar, and Tilak Kamod are all performed during which part of the 24-hour cycle?",
                promptMr = "बिहाग, केदार आणि तिलक कामोद हे तिन्ही राग दिवसाच्या कोणत्या भागात गायले जातात?",
                optionsEn = listOf("Early Dawn", "Midday", "Late Afternoon", "Night (1st–2nd Prahar)"),
                optionsMr = listOf("पहाट", "दुपार", "संध्याकाळपूर्व (तिसरा प्रहर)", "रात्र (पहिला–दुसरा प्रहर)"),
                correctIndex = 3,
                explanationEn = "Kedar (1st–2nd Prahar of Night), Bihag (2nd Prahar of Night), and Tilak Kamod (2nd Prahar of Night) are all night raags.",
                explanationMr = "केदार, बिहाग आणि तिलक कामोद हे तिन्ही रात्रीच्या पहिल्या–दुसऱ्या प्रहरात गायले जाणारे राग आहेत."
            )
        )
    )

    // -------------------------------------------------------------------------
    // RAAG INFORMATION — Q4: Pakad & Special Patterns
    // -------------------------------------------------------------------------
    private fun raagPatternsPakadQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_raag_patterns",
        title = "Patterns & Pakad",
        titleMr = "स्वरसंगती व पकड",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_sp_1",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Identify the raag with Pakad: 'S m, m P, M' P D P m, P m R, S'",
                promptMr = "'सा म, म प, म॑ प ध प म, प म रे, सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Bihag", "Raag Kedar", "Raag Tilak Kamod", "Raag Bhairav"),
                optionsMr = listOf("राग बिहाग", "राग केदार", "राग तिलक कामोद", "राग भैरव"),
                correctIndex = 1,
                explanationEn = "The leap 'S m', sustained Ma, and the ornamental 'M' P D P m' return define Raag Kedar.",
                explanationMr = "'सा म' संगती आणि 'म॑ प ध प म' हा वक्र प्रयोग राग केदारची ओळख आहे."
            ),
            q(
                id = "pp3_sp_2",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag has the Pakad: 'P. N. S R G S, R P m G, S R G S N., P. N. S R G S'?",
                promptMr = "'प़ नि़ सा रे ग सा, रे प म ग, सा रे ग सा नि़, प़ नि़ सा रे ग सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Tilak Kamod", "Raag Alhaiyya Bilawal", "Raag Bihag", "Raag Vrindavani Sarang"),
                optionsMr = listOf("राग तिलक कामोद", "राग अल्हैया बिलावल", "राग बिहाग", "राग वृंदावनी सारंग"),
                correctIndex = 0,
                explanationEn = "Tilak Kamod weaves around Mandra P. N. S R G S and R P m G with Shuddha Ni.",
                explanationMr = "मंद्र 'प़ नि़ सा रे ग सा' आणि 'रे प म ग' ही राग तिलक कामोदची विशिष्ट पकड आहे."
            ),
            q(
                id = "pp3_sp_3",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag's Pakad is 'm P n d, m P d, m P g, R, S'?",
                promptMr = "'म प नि॒ ध॒, म प ध॒, म प ग॒, रे, सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Bhairavi", "Raag Asawari", "Raag Bhairav", "Raag Vrindavani Sarang"),
                optionsMr = listOf("राग भैरवी", "राग आसावरी", "राग भैरव", "राग वृंदावनी सारंग"),
                correctIndex = 1,
                explanationEn = "Raag Asawari ascends with S R m P d S' and descends through 'm P n d, m P d, m P g, R, S' using Komal Ga, Dha, and Ni.",
                explanationMr = "कोमल ग, ध, नि वापरून 'म प नि॒ ध॒, म प ध॒, म प ग॒, रे, सा' ही राग आसावरीची पकड आहे."
            ),
            q(
                id = "pp3_sp_4",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag uses the characteristic 'G m d d P, G m r r S' phrase with gentle Andolan on d and r?",
                promptMr = "कोमल ध आणि कोमल रे वर आंदोलनासह 'ग म ध॒ ध॒ प, ग म रे॒ रे॒ सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Bhairavi", "Raag Asawari", "Raag Bhairav", "Raag Bihag"),
                optionsMr = listOf("राग भैरवी", "राग आसावरी", "राग भैरव", "राग बिहाग"),
                correctIndex = 2,
                explanationEn = "Raag Bhairav highlights slow oscillations (Andolan) on Komal Dha and Komal Re with Shuddha Ga: G m d d P, G m r r S.",
                explanationMr = "कोमल ध आणि कोमल रे वर आंदोलनासह 'ग म ध॒ ध॒ प, ग म रे॒ रे॒ सा' ही राग भैरवची पकड आहे."
            ),
            q(
                id = "pp3_sp_5",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Identify the raag from its Aroh 'S G R G P D N S'' and Avroh 'S' N D P, D n D P, m G m R, S':",
                promptMr = "आरोह 'सा ग रे ग प ध नि सां' आणि अवरोह 'सां नि ध प, ध नि॒ ध प, म ग म रे, सा' वरून राग ओळखा:",
                optionsEn = listOf("Raag Alhaiyya Bilawal", "Raag Tilak Kamod", "Raag Bihag", "Raag Kedar"),
                optionsMr = listOf("राग अल्हैया बिलावल", "राग तिलक कामोद", "राग बिहाग", "राग केदार"),
                correctIndex = 0,
                explanationEn = "Alhaiyya Bilawal moves upward via 'S G R G P D N S'' (omitting Ma) and weaves Komal Ni into 'D n D P' on descent.",
                explanationMr = "आरोहात म वर्ज्य करून 'सा ग रे ग प ध नि सां' व अवरोहात 'ध नि॒ ध प' ही अल्हैया बिलावलची चाल आहे."
            ),
            q(
                id = "pp3_sp_6",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag rises through 'N. S G m P N S'' and uses a delicate touch of Teevra Ma (M') in its Avroh?",
                promptMr = "'नि़ सा ग म प नि सां' या आरोहासह अवरोहात तीव्र म (म॑) चा हलका वापर करणारा राग कोणता?",
                optionsEn = listOf("Raag Kedar", "Raag Bihag", "Raag Tilak Kamod", "Raag Vrindavani Sarang"),
                optionsMr = listOf("राग केदार", "राग बिहाग", "राग तिलक कामोद", "राग वृंदावनी सारंग"),
                correctIndex = 1,
                explanationEn = "Raag Bihag omits Re and Dha in Aroh ('N. S G m P N S'') and lightly uses Teevra Ma in Avroh around Pa ('P M' P G m G R S').",
                explanationMr = "राग बिहागच्या आरोहात रे व ध वर्ज्य असून अवरोहात 'प म॑ प ग म ग रे सा' असा अल्प तीव्र म लागतो."
            ),
            q(
                id = "pp3_sp_7",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag uses the Pakad 'm g S r S d. n. S' with all four Komal swaras?",
                promptMr = "चारही कोमल स्वरांसह 'म ग॒ सा रे॒ सा ध़॒ नि़॒ सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Bhairav", "Raag Asawari", "Raag Bhairavi", "Raag Vrindavani Sarang"),
                optionsMr = listOf("राग भैरव", "राग आसावरी", "राग भैरवी", "राग वृंदावनी सारंग"),
                correctIndex = 2,
                explanationEn = "Raag Bhairavi descends gracefully via 'm g S r S' and touches lower Komal Dha–Ni before resolving to Sa.",
                explanationMr = "'म ग॒ सा रे॒ सा ध़॒ नि़॒ सा' ही चारही कोमल स्वरांची राग भैरवीची पकड आहे."
            ),
            q(
                id = "pp3_sp_8",
                category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
                isMr = isMr,
                promptEn = "Which raag has the concise Aroh 'S R m P S'' (omitting Ga, Dha, and Ni on ascent)?",
                promptMr = "ज्याचा आरोह 'सा रे म प सां' असा संक्षिप्त आहे, असा राग कोणता?",
                optionsEn = listOf("Raag Tilak Kamod", "Raag Vrindavani Sarang", "Raag Kedar", "Raag Asawari"),
                optionsMr = listOf("राग तिलक कामोद", "राग वृंदावनी सारंग", "राग केदार", "राग आसावरी"),
                correctIndex = 0,
                explanationEn = "In this syllabus tradition, Raag Tilak Kamod ascends directly via 'S R m P S'' before unfolding its vakra Pakad phrases.",
                explanationMr = "अभ्यासक्रमानुसार राग तिलक कामोदचा आरोह 'सा रे म प सां' असा आहे."
            )
        )
    )

    // -------------------------------------------------------------------------
    // CONCEPTS — Q2: Vocal Forms & Ornaments (Praveshika Poorna)
    // -------------------------------------------------------------------------
    private fun vocalFormsOrnamentsQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_concepts_forms_ornaments",
        title = "Vocal Forms & Ornaments",
        titleMr = "गायन प्रकार व अलंकार",
        category = PreloadedQuizCategory.CONCEPTS,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_fo_1",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which ancient vocal form is accompanied by Pakhawaj in Chautaal (12) or Tevra (7) and begins with Nom-Tom alaap?",
                promptMr = "चौताल (१२) किंवा तीव्रा (७) तालात पखवाजाच्या साथीने व नोम-तोम आलापाने सुरू होणारा प्राचीन गायन प्रकार कोणता?",
                optionsEn = listOf("Khayal", "Dhrupad", "Tarana", "Lakshangeet"),
                optionsMr = listOf("ख्याल", "ध्रुपद", "तराणा", "लक्षणगीत"),
                correctIndex = 1,
                explanationEn = "Dhrupad is the oldest surviving classical vocal genre, solemn in character with Nom-Tom alaap and Pakhawaj accompaniment.",
                explanationMr = "ध्रुपद हा सर्वात प्राचीन व गंभीर गायन प्रकार असून यात पखवाजाची साथ व नोम-तोम आलाप असतो."
            ),
            q(
                id = "pp3_fo_2",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which vocal form depicts Krishna's spring festival of Hori and is set in a 14-matra taal with bold bol-bant?",
                promptMr = "होळी व कृष्णलीलेशी संबंधित असून १४ मात्रेच्या तालात बोल-बांट व लयकारीसह गायला जाणारा प्रकार कोणता?",
                optionsEn = listOf("Dhamaar", "Tarana", "Dhrupad", "Bada Khayal"),
                optionsMr = listOf("धमार", "तराणा", "ध्रुपद", "बडा ख्याल"),
                correctIndex = 0,
                explanationEn = "Dhamaar is traditionally set in 14-matra Dhamaar taal, portraying Hori themes with energetic Pakhawaj layakari.",
                explanationMr = "धमार हा गायन प्रकार १४ मात्रेच्या धमार तालात होळीचे वर्णन करत बोल-बांटसह सादर केला जातो."
            ),
            q(
                id = "pp3_fo_3",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which brisk classical form uses rhythmic non-lexical syllables such as 'odani', 'tanom', and 'dere-na'?",
                promptMr = "'ओदानी', 'तनोम', 'देरे-ना' यांसारख्या लयबद्ध बोलांचा वापर करणारी द्रुत रचना कोणती?",
                optionsEn = listOf("Lakshangeet", "Dhamaar", "Tarana", "Dhrupad"),
                optionsMr = listOf("लक्षणगीत", "धमार", "तराणा", "ध्रुपद"),
                correctIndex = 2,
                explanationEn = "Tarana is performed in Drut laya using rhythmic syllabic patterns (tanom, dere-na, yalali), often closing a Khayal recital.",
                explanationMr = "तराणा ही द्रुत लयीतील रचना असून त्यात तनोम, देरे-ना, ओदानी यांसारखे बोल वापरले जातात."
            ),
            q(
                id = "pp3_fo_4",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "What makes a 'Lakshangeet' uniquely valuable for music students?",
                promptMr = "'लक्षणगीत' संगीताच्या विद्यार्थ्यांसाठी का उपयुक्त ठरते?",
                optionsEn = listOf(
                    "It is always sung without any taal",
                    "Its lyrics directly describe the Raag's Thaat, Vadi, Samvadi, Jaati, and singing time",
                    "It uses only non-lexical percussion syllables",
                    "It can only be performed on Pakhawaj"
                ),
                optionsMr = listOf(
                    "ते नेहमी तालाशिवाय गायले जाते",
                    "त्याच्या शब्दांतूनच रागाचा थाट, वादी, संवादी, जाती व समय समजतो",
                    "त्यात फक्त तबल्याचे बोल असतात",
                    "ते फक्त पखवाजावर वाजवले जाते"
                ),
                correctIndex = 1,
                explanationEn = "A Lakshangeet teaches the grammatical traits of the very Raag in which it is composed directly through its lyrics.",
                explanationMr = "लक्षणगीताच्या शब्दांतच त्याच रागाचा थाट, वादी, संवादी, वर्ज्य स्वर व गायन समय स्पष्ट केलेला असतो."
            ),
            q(
                id = "pp3_fo_5",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which ornament is a seamless, unbroken glide connecting one swara to another without a pitch gap?",
                promptMr = "आवाज न तोडता एका स्वरावरून दुसऱ्या स्वरावर अखंड सरकत जाण्याच्या क्रियेस काय म्हणतात?",
                optionsEn = listOf("Khatka", "Murki", "Meend", "Gamak"),
                optionsMr = listOf("खटका", "मुरकी", "मींड", "गमक"),
                correctIndex = 2,
                explanationEn = "Meend is a smooth, unbroken pitch glide between swaras, adding deep emotional expression.",
                explanationMr = "एका स्वरावरून दुसऱ्या स्वरावर अखंडपणे जाणे म्हणजे मींड होय."
            ),
            q(
                id = "pp3_fo_6",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "How do Gamak and Murki contrast in vocal ornamentation?",
                promptMr = "गमक आणि मुरकी या दोन अलंकारांमध्ये मुख्य फरक कोणता?",
                optionsEn = listOf(
                    "Gamak is a deep, weighty oscillation; Murki is a crisp, delicate 3–4 swara turn",
                    "Gamak omits all vowels; Murki omits all taal",
                    "Gamak is only for Thumri; Murki is only for Dhrupad",
                    "Gamak is softer and faster than Murki"
                ),
                optionsMr = listOf(
                    "गमक गंभीर व जोरकस आंदोलन आहे, तर मुरकी ३–४ स्वरांची चपळ व नाजूक फिरत आहे",
                    "गमकात स्वर नसतात; मुरकीत ताल नसतो",
                    "गमक फक्त ठुमरीत व मुरकी फक्त ध्रुपदात असते",
                    "गमक मुरकीपेक्षा अधिक हलका व वेगवान असतो"
                ),
                correctIndex = 0,
                explanationEn = "Gamak produces heavy chest resonance and bold oscillation, while Murki adds light, sparkling 3–4 swara agility.",
                explanationMr = "गमक म्हणजे स्वराचे गंभीर व भारदस्त आंदोलन, तर मुरकी म्हणजे ३–४ स्वरांची वेगवान, नाजूक फिरत."
            ),
            q(
                id = "pp3_fo_7",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "What is a 'Khatka' in Hindustani vocal music?",
                promptMr = "हिंदुस्थानी संगीतात 'खटका' कशाला म्हणतात?",
                optionsEn = listOf(
                    "A long slow alaap on Sa",
                    "A quick, sharp cluster of neighboring notes accenting a main swara",
                    "A silent beat in the taal cycle",
                    "A 16-beat Khayal structure"
                ),
                optionsMr = listOf(
                    "सा स्वरावर केलेला संथ आलाप",
                    "मुख्य स्वराभोवतीचे स्वर हलक्या झटक्याने वेगाने घेऊन पुन्हा मुख्य स्वरावर येणे",
                    "तालातील खाली मात्रा",
                    "१६ मात्रांची ख्याल रचना"
                ),
                correctIndex = 1,
                explanationEn = "Khatka ornaments a primary pitch by crisply touching its adjacent swaras with a light jerk.",
                explanationMr = "मुख्य स्वराभोवतीचे स्वर हलक्या झटक्याने चपळाईने घेऊन मुख्य स्वरावर येण्याला खटका म्हणतात."
            ),
            q(
                id = "pp3_fo_8",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "What is a 'Sparsha' or 'Kan Swara'?",
                promptMr = "'स्पर्श स्वर' किंवा 'कण स्वर' म्हणजे काय?",
                optionsEn = listOf(
                    "The loudest Sam beat in a composition",
                    "A full-beat trill repeated four times",
                    "A fleeting grace note that gently brushes before or after the main swara",
                    "The concluding Tarana syllable"
                ),
                optionsMr = listOf(
                    "बंदिशीतील सर्वात मोठी सम",
                    "एक संपूर्ण मात्रा टिकणारा स्वर",
                    "मुख्य स्वरापूर्वी किंवा नंतर घेतलेला अत्यंत हलका स्पर्श स्वर",
                    "तराण्याच्या शेवटचा बोल"
                ),
                correctIndex = 2,
                explanationEn = "Sparsha / Kan Swara gently touches an adjacent note without taking its own full rhythmic beat.",
                explanationMr = "मुख्य स्वराला लागूनच अत्यंत थोड्या काळासाठी घेतलेल्या सहायक स्वराला कण किंवा स्पर्श स्वर म्हणतात."
            )
        )
    )

    // -------------------------------------------------------------------------
    // CONCEPTS — Q3: Raag Rules, 10 Thaats & Layakari (Praveshika Poorna)
    // -------------------------------------------------------------------------
    private fun raagRulesThaatsLayakariQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_concepts_rules_thaats",
        title = "Raag Rules, Thaats & Layakari",
        titleMr = "राग नियम, थाट व लयकारी",
        category = PreloadedQuizCategory.CONCEPTS,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_rt_1",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "In Pt. Bhatkhande's 10-Thaat system, how many swaras must a Thaat contain and can it be sung directly?",
                promptMr = "पं. भातखंडे यांच्या १० थाट पद्धतीत थाटात किती स्वर असतात आणि थाट प्रत्यक्ष गायला जातो का?",
                optionsEn = listOf(
                    "7 swaras in order; yes, every Thaat is sung on stage",
                    "7 swaras in sequential order; no, a Thaat is purely theoretical and not sung directly",
                    "5 swaras; no, only Raags are sung",
                    "6 swaras; yes, before every Khayal"
                ),
                optionsMr = listOf(
                    "क्रमाने ७ स्वर; हो, थाट मैफिलीत गायला जातो",
                    "क्रमाने ७ स्वर; नाही, थाट ही केवळ सैद्धांतिक चौकट असून तो गायला जात नाही",
                    "५ स्वर; नाही, फक्त राग गायले जातात",
                    "६ स्वर; हो, ख्यालापूर्वी गायला जातो"
                ),
                correctIndex = 1,
                explanationEn = "Every Thaat is a theoretical 7-swara scale in ascending order used to classify Raags; it lacks ranjakata (musical charm) and is never sung directly.",
                explanationMr = "थाटात सातही स्वर क्रमशः असतात; पण रंजकता नसल्याने थाट प्रत्यक्ष गायला जात नाही — त्यातून राग निर्माण होतात."
            ),
            q(
                id = "pp3_rt_2",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "According to core Hindustani Raag grammar, which two swaras can NEVER both be omitted simultaneously?",
                promptMr = "शास्त्रीय राग नियमानुसार कोणते दोन स्वर एकाच वेळी वर्ज्य असू शकत नाहीत?",
                optionsEn = listOf("Re and Ga", "Ga and Ni", "Ma and Pa", "Dha and Ni"),
                optionsMr = listOf("रे आणि ग", "ग आणि नि", "म आणि प", "ध आणि नि"),
                correctIndex = 2,
                explanationEn = "While Audav ragas need at least 5 swaras, Ma and Pa cannot both be omitted in the same Raag (keeping upper/lower tetrachord balance).",
                explanationMr = "रागात किमान ५ स्वर आवश्यक असतात आणि म व प हे दोन्ही स्वर एकाच वेळी वर्ज्य नसतात."
            ),
            q(
                id = "pp3_rt_3",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "What musical interval relationship normally exists between a Raag's Vadi and Samvadi swaras?",
                promptMr = "रागातील वादी आणि संवादी स्वरांमध्ये साधारणतः कोणता स्वरसंवाद असतो?",
                optionsEn = listOf(
                    "2nd or 3rd interval",
                    "4th or 5th consonance (Sa–Ma or Sa–Pa bhava)",
                    "Always consecutive semitones",
                    "Always an octave apart"
                ),
                optionsMr = listOf(
                    "फक्त एक स्वराचे अंतर",
                    "षड्ज–मध्यम (४था) किंवा षड्ज–पंचम (५वा) भाव",
                    "लगतचे अर्धस्वर",
                    "नेहमी अष्टकाचे अंतर"
                ),
                correctIndex = 1,
                explanationEn = "Vadi and Samvadi sit a 4th or 5th apart (Sa–Ma or Sa–Pa consonance), with one in Poorvang and the other in Uttarang.",
                explanationMr = "वादी आणि संवादीत षड्ज-मध्यम किंवा षड्ज-पंचम भाव असतो; एक पूर्वांगात तर दुसरा उत्तरांगात असतो."
            ),
            q(
                id = "pp3_rt_4",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which three Thaats are newly spotlighted in Praveshika Poorna alongside Bilawal, Kalyan, Khamaj, and Kafi?",
                promptMr = "बिलावल, कल्याण, खमाज आणि काफी व्यतिरिक्त प्रवेशिका पूर्णमध्ये कोणते तीन थाट प्रामुख्याने अभ्यासले जातात?",
                optionsEn = listOf(
                    "Poorvi, Marwa, and Todi",
                    "Bhairav, Asavari, and Bhairavi",
                    "Bhairav, Poorvi, and Todi",
                    "Marwa, Asavari, and Poorvi"
                ),
                optionsMr = listOf(
                    "पूर्वी, मारवा आणि तोडी",
                    "भैरव, आसावरी आणि भैरवी",
                    "भैरव, पूर्वी आणि तोडी",
                    "मारवा, आसावरी आणि पूर्वी"
                ),
                correctIndex = 1,
                explanationEn = "Praveshika Poorna introduces Bhairav Thaat (r, d), Asavari Thaat (g, d, n), and Bhairavi Thaat (r, g, d, n).",
                explanationMr = "प्रवेशिका पूर्ण स्तरावर भैरव (रे॒, ध॒), आसावरी (ग॒, ध॒, नि॒) आणि भैरवी (रे॒, ग॒, ध॒, नि॒) हे तीन थाट येतात."
            ),
            q(
                id = "pp3_rt_5",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which sequence shows the exact swaras of Bhairav Thaat?",
                promptMr = "भैरव थाटातील स्वरांचा अचूक क्रम कोणता?",
                optionsEn = listOf(
                    "Sa, Komal Re, Ga, Ma, Pa, Komal Dha, Ni, Sa'",
                    "Sa, Re, Komal Ga, Ma, Pa, Komal Dha, Komal Ni, Sa'",
                    "Sa, Komal Re, Komal Ga, Ma, Pa, Komal Dha, Komal Ni, Sa'",
                    "Sa, Komal Re, Ga, Teevra Ma, Pa, Komal Dha, Ni, Sa'"
                ),
                optionsMr = listOf(
                    "सा, कोमल रे, ग, म, प, कोमल ध, नि, सां",
                    "सा, रे, कोमल ग, म, प, कोमल ध, कोमल नि, सां",
                    "सा, कोमल रे, कोमल ग, म, प, कोमल ध, कोमल नि, सां",
                    "सा, कोमल रे, ग, तीव्र म, प, कोमल ध, नि, सां"
                ),
                correctIndex = 0,
                explanationEn = "Bhairav Thaat pairs Komal Re and Komal Dha with Shuddha Ga, Ma, Pa, and Ni: S r G m P d N S'.",
                explanationMr = "भैरव थाटात रे व ध कोमल, तर ग, म, प व नि शुद्ध असतात: सा रे॒ ग म प ध॒ नि सां."
            ),
            q(
                id = "pp3_rt_6",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "In Layakari, what is 'Tigun'?",
                promptMr = "लयकारीमध्ये 'तिगुन' म्हणजे काय?",
                optionsEn = listOf(
                    "2 beats per matra (2:1)",
                    "3 beats or bols evenly fitted inside each 1 matra (3:1)",
                    "4 beats per matra (4:1)",
                    "3 matras across 2 baseline matras (3:2)"
                ),
                optionsMr = listOf(
                    "१ मात्रेत २ बोल (दुप्पट वेग)",
                    "प्रत्येक १ मात्रेत ३ समान बोल बसविणे (तिप्पट वेग, ३:१)",
                    "१ मात्रेत ४ बोल (चौपट वेग)",
                    "२ मात्रांच्या काळात ३ बोल (३:२)"
                ),
                correctIndex = 1,
                explanationEn = "Tigun is triple-speed layakari (3:1), fitting three equal bols or swaras cleanly inside each single matra.",
                explanationMr = "तिगुन म्हणजे तिप्पट लयकारी (३:१) — एका मात्रेत तीन समान बोल किंवा स्वर म्हणणे."
            ),
            q(
                id = "pp3_rt_7",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "Which speed ratio defines 'Chaugun' layakari?",
                promptMr = "'चौगुन' लयकारीचे प्रमाण कोणते आहे?",
                optionsEn = listOf("2:1", "3:1", "4:1", "5:4"),
                optionsMr = listOf("२:१", "३:१", "४:१", "५:४"),
                correctIndex = 2,
                explanationEn = "Chaugun places 4 equal bols or swaras within 1 baseline matra (4:1 speed), widely used in brisk taans and padhant.",
                explanationMr = "चौगुन (४:१) म्हणजे एका मात्रेत चार समान बोल किंवा स्वर चपळाईने सादर करणे."
            ),
            q(
                id = "pp3_rt_8",
                category = PreloadedQuizCategory.CONCEPTS,
                isMr = isMr,
                promptEn = "How do Bada Khayal and Chhota Khayal differ in a concert performance?",
                promptMr = "मैफिलीत 'बडा ख्याल' आणि 'छोटा ख्याल' यांमध्ये काय फरक असतो?",
                optionsEn = listOf(
                    "Bada Khayal is in Vilambit (slow) laya; Chhota Khayal follows in Madhya or Drut laya",
                    "Bada Khayal uses Pakhawaj; Chhota Khayal uses Harmonium only",
                    "Bada Khayal has no Antara; Chhota Khayal has no Sthayi",
                    "Bada Khayal is always sung without taans"
                ),
                optionsMr = listOf(
                    "बडा ख्याल विलंबित लयीत तर छोटा ख्याल मध्य किंवा द्रुत लयीत गायला जातो",
                    "बडा ख्याल पखवाजावर व छोटा ख्याल फक्त संवादिनीवर होतो",
                    "बड्या ख्यालात अंतरा नसतो; छोट्या ख्यालात स्थायी नसतो",
                    "बड्या ख्यालात ताना अजिबात नसतात"
                ),
                correctIndex = 0,
                explanationEn = "A Khayal recital typically opens with expressive Vilambit Bada Khayal and transitions into brisk Madhya/Drut Chhota Khayal, both structured into Sthayi and Antara.",
                explanationMr = "ख्याल गायनात प्रथम विलंबित बडा ख्याल व त्यानंतर मध्य/द्रुत लयीत छोटा ख्याल (दोन्ही स्थायी-अंतरासह) गायला जातो."
            )
        )
    )

    // -------------------------------------------------------------------------
    // HISTORY — Q2: Natya Shastra & Classical Treatises (Praveshika Poorna)
    // -------------------------------------------------------------------------
    private fun classicalHistoryTreatisesQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp3_history_treatises",
        title = "Natya Shastra & Classical Heritage",
        titleMr = "नाट्यशास्त्र व शास्त्रीय परंपरा",
        category = PreloadedQuizCategory.HISTORY,
        difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
        isGuestFree = false,
        levelOrder = 3,
        questions = listOf(
            q(
                id = "pp3_ht_1",
                category = PreloadedQuizCategory.HISTORY,
                isMr = isMr,
                promptEn = "Who is the sage credited with authoring the ancient treatise 'Natya Shastra'?",
                promptMr = "प्राचीन 'नाट्यशास्त्र' या प्रमाण ग्रंथाचे रचयिता कोण मानले जातात?",
                optionsEn = listOf("Sharngadeva", "Bharata Muni", "Matanga Muni", "Pt. V. N. Bhatkhande"),
                optionsMr = listOf("शारंगदेव", "भरत मुनी", "मतंग मुनी", "पं. वि. ना. भातखंडे"),
                correctIndex = 1,
                explanationEn = "Sage Bharata Muni authored the Natya Shastra, the earliest foundational treatise on Indian music, rhythm, instruments, and drama.",
                explanationMr = "भरत मुनींनी रचलेले नाट्यशास्त्र हा भारतीय संगीत, ताल, वाद्ये व नाट्यकलेचा सर्वात प्राचीन ग्रंथ आहे."
            ),
            q(
                id = "pp3_ht_2",
                category = PreloadedQuizCategory.HISTORY,
                isMr = isMr,
                promptEn = "Which key musical concepts are famously described in Bharata's Natya Shastra?",
                promptMr = "भरत मुनींच्या नाट्यशास्त्रात खालीलपैकी कोणत्या प्रमुख संगीत संकल्पनांचे वर्णन आढळते?",
                optionsEn = listOf(
                    "The 10-Thaat system and Bhatkhande Lipi",
                    "22 Shrutis, Grama–Murchhana, and Rasa aesthetics",
                    "Khayal Gharanas of Gwalior and Agra",
                    "Harmonized Western staff notation"
                ),
                optionsMr = listOf(
                    "१० थाट पद्धती व भातखंडे स्वरलिपी",
                    "२२ श्रुती, ग्राम–मूर्च्छना आणि रस सिद्धांत",
                    "ग्वाल्हेर व आग्रा ख्याल घराणी",
                    "पाश्चात्त्य स्टाफ नोटेशन"
                ),
                correctIndex = 1,
                explanationEn = "The Natya Shastra establishes the 22-Shruti octave division, the Grama–Murchhana modal framework, and Rasa theory.",
                explanationMr = "नाट्यशास्त्रात २२ श्रुती, ग्राम–मूर्च्छना पद्धती आणि रससिद्धांताचे सखोल विवेचन आहे."
            ),
            q(
                id = "pp3_ht_3",
                category = PreloadedQuizCategory.HISTORY,
                isMr = isMr,
                promptEn = "In the 22-Shruti framework rooted in Bharata's treatise, how many microtonal shrutis make up an octave?",
                promptMr = "भरत मुनींच्या शास्त्रीय परंपरेनुसार एका सप्तकात एकूण किती श्रुती मानल्या गेल्या आहेत?",
                optionsEn = listOf("12 Shrutis", "16 Shrutis", "22 Shrutis", "24 Shrutis"),
                optionsMr = listOf("१२ श्रुती", "१६ श्रुती", "२२ श्रुती", "२४ श्रुती"),
                correctIndex = 2,
                explanationEn = "Indian music theory recognizes 22 Shrutis (microtonal intervals) across the octave, out of which the 7 Shuddha and 5 Vikrit swaras are selected.",
                explanationMr = "भारतीय संगीतशास्त्रात सप्तकात एकूण २२ श्रुती मानल्या असून त्यातून ७ शुद्ध व ५ विकृत स्वर निवडले जातात."
            ),
            q(
                id = "pp3_ht_4",
                category = PreloadedQuizCategory.HISTORY,
                isMr = isMr,
                promptEn = "What is 'Sandhiprakash' time in Hindustani Raag tradition, exemplified by early-dawn Raag Bhairav?",
                promptMr = "सकाळच्या राग भैरवमधून दिसणारा 'संधिप्रकाश' समय म्हणजे काय?",
                optionsEn = listOf(
                    "Exactly midnight (12 AM)",
                    "The twilight transition hours around sunrise or sunset",
                    "Midday noon hours",
                    "Late afternoon before evening"
                ),
                optionsMr = listOf(
                    "मध्यरात्री बरोबर १२ वाजता",
                    "सूर्योदय (पहाट) किंवा सूर्यास्ताच्या वेळेचा संधीकाळ",
                    "दुपारचे १२ वाजता",
                    "दुपारनंतरचा तिसरा प्रहर"
                ),
                correctIndex = 1,
                explanationEn = "Sandhiprakash refers to twilight (dawn or dusk), when morning ragas like Bhairav use Komal Re and Komal Dha with Shuddha Ga and Ni.",
                explanationMr = "सूर्योदय किंवा सूर्यास्ताच्या संधीकाळाला संधिप्रकाश समय म्हणतात; पहाटेचा राग भैरव हा याचे प्रमुख उदाहरण आहे."
            ),
            q(
                id = "pp3_ht_5",
                category = PreloadedQuizCategory.HISTORY,
                isMr = isMr,
                promptEn = "Which traditional percussion instrument accompanies both Dhrupad and Dhamaar recitals?",
                promptMr = "ध्रुपद आणि धमार गायनाला पारंपरिकरीत्या कोणत्या तालवाद्याची साथ केली जाते?",
                optionsEn = listOf("Tabla", "Pakhawaj", "Manjira", "Dholak"),
                optionsMr = listOf("तबला", "पखवाज", "मंजिरी", "ढोलकी"),
                correctIndex = 1,
                explanationEn = "The barrel-shaped Pakhawaj provides resonant bass accompaniment for Dhrupad and Dhamaar in taals like Chautaal, Tevra, and Dhamaar.",
                explanationMr = "ध्रुपद व धमार गायनाला चौताल, तीव्रा व धमार तालात पखवाजाची गंभीर साथ केली जाते."
            ),
            q(
                id = "pp3_ht_6",
                category = PreloadedQuizCategory.HISTORY,
                isMr = isMr,
                promptEn = "In ABGMV's 7-level examination path, what does passing Praveshika Poorna (Level 3) signify?",
                promptMr = "ABGMV च्या ७ स्तरीय परीक्षाक्रमात 'प्रवेशिका पूर्ण' (स्तर ३) उत्तीर्ण होण्याचे महत्त्व काय?",
                optionsEn = listOf(
                    "Completion of the introductory Praveshika foundation before advancing to Madhyama levels",
                    "Final doctoral degree after Visharad Poorna",
                    "First beginner exam before Prarambhik",
                    "Instrumental-only specialization without theory"
                ),
                optionsMr = listOf(
                    "प्रवेशिका टप्पा पूर्ण करून प्रगत 'मध्यमा' पातळीवर प्रवेश करण्याची पात्रता",
                    "विशारद पूर्ण नंतरची सर्वोच्च पदवी",
                    "प्रारंभिकच्या आधीची पहिली परीक्षा",
                    "केवळ वाद्य वादनाची परीक्षा"
                ),
                correctIndex = 0,
                explanationEn = "Praveshika Poorna (Level 3) completes the foundational Praveshika stage (8 key ragas, 10-Thaat rules, vocal forms, ornaments, and Natya Shastra) before Madhyama Pratham (Level 4).",
                explanationMr = "प्रवेशिका पूर्ण (स्तर ३) हा प्रारंभिक व प्रवेशिका टप्प्याचा कळस असून यानंतर विद्यार्थी मध्यमा स्तराकडे वाटचाल करतात."
            )
        )
    )
}
