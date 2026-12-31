package com.example.ui.student

/**
 * Curated bilingual (EN/MR) quiz sets covering all 7 ABGMV Prarambhik (Level 1) raags:
 * Bhupali, Durga, Kafi, Bhimpalasi, Bageshri, Desh, and Khamaj.
 *
 * Every fact aligns directly with NaadSyllabusPrarambhikRaags.kt:
 * - Bhupali: Bilawal | Ga / Dha | Audav–Audav (Ma, Ni omitted) | Evening 1st Prahar | All Shuddha
 * - Durga: Bilawal | Ma / Sa | Audav–Audav (Ga, Ni omitted) | Night 2nd Prahar | All Shuddha
 * - Kafi: Kafi | Pa / Sa | Sampoorna–Sampoorna | Night 2nd Prahar | Komal Ga, Komal Ni
 * - Bhimpalasi: Kafi | Ma / Sa | Audav–Sampoorna (Re, Dha omitted in Aroh) | Afternoon 3rd Prahar | Komal Ga, Komal Ni
 * - Bageshri: Kafi | Ma / Sa | Audav–Shadav/Sampoorna (Re, Pa omitted in Aroh) | Night 2nd Prahar | Komal Ga, Komal Ni
 * - Desh: Khamaj | Re / Pa | Audav–Sampoorna (Ga, Dha omitted in Aroh) | Night 2nd Prahar | Shuddha Ni in Aroh, Komal Ni in Avroh
 * - Khamaj: Khamaj | Ga / Ni | Shadav–Sampoorna (Re omitted in Aroh) | Night 2nd Prahar | Shuddha Ni in Aroh, Komal Ni in Avroh
 */
object PrarambhikRaagQuizzes {

    private fun q(
        id: String,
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
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        prompt = if (isMr) promptMr else promptEn,
        options = if (isMr) optionsMr else optionsEn,
        correctIndex = correctIndex,
        explanation = if (isMr) explanationMr else explanationEn
    )

    fun buildQuizzes(isMr: Boolean): List<PreloadedQuiz> = listOf(
        thaatQuiz(isMr),
        vadiSamvadiQuiz(isMr),
        jaatiAndTimeQuiz(isMr),
        swarasAndTraitsQuiz(isMr),
        specialPatternsQuiz(isMr)
    )

    private fun thaatQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pr_raag_thaat",
        title = "Thaat",
        titleMr = "थाट",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = true,
        levelOrder = 1,
        questions = listOf(
            q(
                id = "pr_th_1",
                isMr = isMr,
                promptEn = "Which Thaat does Raag Bhupali (Bhoop) belong to?",
                promptMr = "राग भूपाली (भूप) कोणत्या थाटातला आहे?",
                optionsEn = listOf("Bilawal", "Kalyan", "Khamaj", "Kafi"),
                optionsMr = listOf("बिलावल", "कल्याण", "खमाज", "काफी"),
                correctIndex = 0,
                explanationEn = "Raag Bhupali belongs to Bilawal Thaat and uses only Shuddha swaras (Ma and Ni omitted).",
                explanationMr = "राग भूपाली बिलावल थाटाचा असून त्यात सर्व शुद्ध स्वर (म व नि वर्ज्य) लागतात."
            ),
            q(
                id = "pr_th_2",
                isMr = isMr,
                promptEn = "Which Thaat does Raag Durga belong to?",
                promptMr = "राग दुर्गा कोणत्या थाटातला आहे?",
                optionsEn = listOf("Bilawal", "Kalyan", "Kafi", "Bhairav"),
                optionsMr = listOf("बिलावल", "कल्याण", "काफी", "भैरव"),
                correctIndex = 0,
                explanationEn = "Raag Durga belongs to Bilawal Thaat and uses only Shuddha swaras (Ga and Ni omitted).",
                explanationMr = "राग दुर्गा बिलावल थाटाचा असून त्यात सर्व शुद्ध स्वर (ग व नि वर्ज्य) लागतात."
            ),
            q(
                id = "pr_th_3",
                isMr = isMr,
                promptEn = "Which Thaat is the parent scale of Raag Bhimpalasi?",
                promptMr = "राग भीमपलासी कोणत्या थाटातला आहे?",
                optionsEn = listOf("Khamaj", "Asavari", "Kafi", "Bhairavi"),
                optionsMr = listOf("खमाज", "आसावरी", "काफी", "भैरवी"),
                correctIndex = 2,
                explanationEn = "Bhimpalasi belongs to Kafi Thaat (Komal Ga and Komal Ni).",
                explanationMr = "भीमपलासी काफी थाटाचा (कोमल ग व कोमल नि) राग आहे."
            ),
            q(
                id = "pr_th_4",
                isMr = isMr,
                promptEn = "Which Thaat does Raag Bageshri belong to?",
                promptMr = "राग बागेश्री कोणत्या थाटातला आहे?",
                optionsEn = listOf("Bilawal", "Kalyan", "Khamaj", "Kafi"),
                optionsMr = listOf("बिलावल", "कल्याण", "खमाज", "काफी"),
                correctIndex = 3,
                explanationEn = "Bageshri belongs to Kafi Thaat and uses Komal Ga and Komal Ni.",
                explanationMr = "बागेश्री काफी थाटाचा असून यात कोमल ग आणि कोमल नि वापरले जातात."
            ),
            q(
                id = "pr_th_5",
                isMr = isMr,
                promptEn = "Raag Desh belongs to which parent Thaat?",
                promptMr = "राग देश कोणत्या थाटातला आहे?",
                optionsEn = listOf("Kafi", "Khamaj", "Bilawal", "Kalyan"),
                optionsMr = listOf("काफी", "खमाज", "बिलावल", "कल्याण"),
                correctIndex = 1,
                explanationEn = "Raag Desh belongs to Khamaj Thaat (Shuddha Ni in Aroh, Komal Ni in Avroh).",
                explanationMr = "राग देश खमाज थाटाचा आहे (आरोहात शुद्ध नि आणि अवरोहात कोमल नि)."
            ),
            q(
                id = "pr_th_6",
                isMr = isMr,
                promptEn = "Which trio of Prarambhik raags all belong to Kafi Thaat?",
                promptMr = "खालीलपैकी कोणते तिन्ही प्रारंभिक राग काफी थाटाचे आहेत?",
                optionsEn = listOf(
                    "Kafi, Bhimpalasi, Bageshri",
                    "Desh, Khamaj, Bhupali",
                    "Durga, Bhupali, Kafi",
                    "Bhimpalasi, Desh, Khamaj"
                ),
                optionsMr = listOf(
                    "काफी, भीमपलासी, बागेश्री",
                    "देश, खमाज, भूपाली",
                    "दुर्गा, भूपाली, काफी",
                    "भीमपलासी, देश, खमाज"
                ),
                correctIndex = 0,
                explanationEn = "Kafi, Bhimpalasi, and Bageshri all belong to Kafi Thaat and share Komal Ga and Komal Ni.",
                explanationMr = "काफी, भीमपलासी आणि बागेश्री हे तिन्ही काफी थाटाचे (कोमल ग, कोमल नि) राग आहेत."
            ),
            q(
                id = "pr_th_7",
                isMr = isMr,
                promptEn = "Which pair of Prarambhik raags belong to Khamaj Thaat?",
                promptMr = "खालीलपैकी कोणते दोन प्रारंभिक राग खमाज थाटाचे आहेत?",
                optionsEn = listOf(
                    "Bhupali and Durga",
                    "Kafi and Bageshri",
                    "Desh and Khamaj",
                    "Bhimpalasi and Durga"
                ),
                optionsMr = listOf(
                    "भूपाली आणि दुर्गा",
                    "काफी आणि बागेश्री",
                    "देश आणि खमाज",
                    "भीमपलासी आणि दुर्गा"
                ),
                correctIndex = 2,
                explanationEn = "Both Desh and Khamaj belong to Khamaj Thaat and use Shuddha Ni in Aroh and Komal Ni in Avroh.",
                explanationMr = "देश आणि खमाज हे दोन्ही खमाज थाटाचे असून त्यात आरोहात शुद्ध नि व अवरोहात कोमल नि येतो."
            )
        )
    )

    private fun vadiSamvadiQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pr_raag_vadi_samvadi",
        title = "Vadi & Samvadi",
        titleMr = "वादी व संवादी",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = true,
        levelOrder = 1,
        questions = listOf(
            q(
                id = "pr_vs_1",
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Bhupali?",
                promptMr = "राग भूपालीचे वादी आणि संवादी स्वर कोणते?",
                optionsEn = listOf("Ma – Sa", "Ga – Dha", "Re – Pa", "Ga – Ni"),
                optionsMr = listOf("म – सा", "ग – ध", "रे – प", "ग – नि"),
                correctIndex = 1,
                explanationEn = "In Raag Bhupali, Ga is Vadi and Dha is Samvadi.",
                explanationMr = "राग भूपालीमध्ये ग वादी आणि ध संवादी आहे."
            ),
            q(
                id = "pr_vs_2",
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Desh?",
                promptMr = "राग देशचे वादी आणि संवादी स्वर कोणते?",
                optionsEn = listOf("Re – Pa", "Pa – Sa", "Ga – Ni", "Ga – Dha"),
                optionsMr = listOf("रे – प", "प – सा", "ग – नि", "ग – ध"),
                correctIndex = 0,
                explanationEn = "Raag Desh has Re as Vadi and Pa as Samvadi.",
                explanationMr = "राग देशमध्ये रे वादी आणि प संवादी आहे."
            ),
            q(
                id = "pr_vs_3",
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Khamaj?",
                promptMr = "राग खमाजचे वादी आणि संवादी स्वर कोणते?",
                optionsEn = listOf("Re – Pa", "Ma – Sa", "Ga – Ni", "Pa – Sa"),
                optionsMr = listOf("रे – प", "म – सा", "ग – नि", "प – सा"),
                correctIndex = 2,
                explanationEn = "Raag Khamaj has Ga as Vadi and Ni as Samvadi.",
                explanationMr = "राग खमाजमध्ये ग वादी आणि नि संवादी आहे."
            ),
            q(
                id = "pr_vs_4",
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Kafi?",
                promptMr = "राग काफीचे वादी आणि संवादी स्वर कोणते?",
                optionsEn = listOf("Ga – Dha", "Ma – Sa", "Re – Pa", "Pa – Sa"),
                optionsMr = listOf("ग – ध", "म – सा", "रे – प", "प – सा"),
                correctIndex = 3,
                explanationEn = "Raag Kafi has Pa as Vadi and Sa as Samvadi.",
                explanationMr = "राग काफीमध्ये प वादी आणि सा संवादी आहे."
            ),
            q(
                id = "pr_vs_5",
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Durga?",
                promptMr = "राग दुर्गाचे वादी आणि संवादी स्वर कोणते?",
                optionsEn = listOf("Ma – Sa", "Pa – Sa", "Ga – Dha", "Re – Pa"),
                optionsMr = listOf("म – सा", "प – सा", "ग – ध", "रे – प"),
                correctIndex = 0,
                explanationEn = "Raag Durga (Bilawal Thaat) has Ma as Vadi and Sa as Samvadi.",
                explanationMr = "राग दुर्गा (बिलावल थाट) मध्ये म वादी आणि सा संवादी आहे."
            ),
            q(
                id = "pr_vs_6",
                isMr = isMr,
                promptEn = "Which Kafi-Thaat raag has Vadi Ma and Samvadi Sa, and is sung in the afternoon?",
                promptMr = "काफी थाटातील कोणता राग म वादी, सा संवादी असून दुपारी गायला जातो?",
                optionsEn = listOf("Raag Kafi", "Raag Desh", "Raag Bhimpalasi", "Raag Khamaj"),
                optionsMr = listOf("राग काफी", "राग देश", "राग भीमपलासी", "राग खमाज"),
                correctIndex = 2,
                explanationEn = "Raag Bhimpalasi has Vadi Ma, Samvadi Sa, and is sung in the afternoon (3rd Prahar).",
                explanationMr = "राग भीमपलासीचा वादी म, संवादी सा असून तो दुपारी (तिसऱ्या प्रहरात) गायला जातो."
            ),
            q(
                id = "pr_vs_7",
                isMr = isMr,
                promptEn = "Which three Prarambhik raags share Ma as Vadi and Sa as Samvadi?",
                promptMr = "खालीलपैकी कोणत्या तीन प्रारंभिक रागांचा वादी म व संवादी सा आहे?",
                optionsEn = listOf(
                    "Bhupali, Khamaj, Desh",
                    "Durga, Bhimpalasi, Bageshri",
                    "Kafi, Desh, Khamaj",
                    "Durga, Bhupali, Kafi"
                ),
                optionsMr = listOf(
                    "भूपाली, खमाज, देश",
                    "दुर्गा, भीमपलासी, बागेश्री",
                    "काफी, देश, खमाज",
                    "दुर्गा, भूपाली, काफी"
                ),
                correctIndex = 1,
                explanationEn = "Durga, Bhimpalasi, and Bageshri all have Ma as Vadi and Sa as Samvadi.",
                explanationMr = "दुर्गा, भीमपलासी आणि बागेश्री या तिन्ही रागांचा वादी म आणि संवादी सा आहे."
            )
        )
    )

    private fun jaatiAndTimeQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pr_raag_jaati_time",
        title = "Jaati & Time",
        titleMr = "जाती व समय",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = true,
        levelOrder = 1,
        questions = listOf(
            q(
                id = "pr_jt_1",
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Bhupali and Raag Durga?",
                promptMr = "राग भूपाली आणि राग दुर्गा यांची जाती कोणती आहे?",
                optionsEn = listOf("Audav–Audav", "Shadav–Sampoorna", "Audav–Sampoorna", "Sampoorna–Sampoorna"),
                optionsMr = listOf("औडव–औडव", "षाडव–संपूर्ण", "औडव–संपूर्ण", "संपूर्ण–संपूर्ण"),
                correctIndex = 0,
                explanationEn = "Both Bhupali and Durga use 5 swaras in both Aroh and Avroh (Audav–Audav).",
                explanationMr = "भूपाली आणि दुर्गा या दोन्ही रागांच्या आरोह व अवरोहात प्रत्येकी ५ स्वर असल्याने त्यांची जाती औडव–औडव आहे."
            ),
            q(
                id = "pr_jt_2",
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Kafi?",
                promptMr = "राग काफीची जाती कोणती आहे?",
                optionsEn = listOf("Audav–Audav", "Shadav–Sampoorna", "Sampoorna–Sampoorna", "Audav–Shadav"),
                optionsMr = listOf("औडव–औडव", "षाडव–संपूर्ण", "संपूर्ण–संपूर्ण", "औडव–षाडव"),
                correctIndex = 2,
                explanationEn = "Raag Kafi uses all 7 swaras in both Aroh and Avroh (Sampoorna–Sampoorna).",
                explanationMr = "राग काफीच्या आरोह व अवरोहात सर्व ७ स्वर लागतात म्हणून त्याची जाती संपूर्ण–संपूर्ण आहे."
            ),
            q(
                id = "pr_jt_3",
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Khamaj?",
                promptMr = "राग खमाजची जाती कोणती आहे?",
                optionsEn = listOf("Audav–Audav", "Shadav–Sampoorna", "Sampoorna–Sampoorna", "Audav–Sampoorna"),
                optionsMr = listOf("औडव–औडव", "षाडव–संपूर्ण", "संपूर्ण–संपूर्ण", "औडव–संपूर्ण"),
                correctIndex = 1,
                explanationEn = "Khamaj omits Re in Aroh (6 swaras) and uses all 7 swaras in Avroh (Shadav–Sampoorna).",
                explanationMr = "खमाजच्या आरोहात रे वर्ज्य (६ स्वर) व अवरोहात ७ स्वर असल्याने जाती षाडव–संपूर्ण आहे."
            ),
            q(
                id = "pr_jt_4",
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Bhimpalasi and Raag Desh?",
                promptMr = "राग भीमपलासी आणि राग देश यांची जाती कोणती आहे?",
                optionsEn = listOf("Audav–Audav", "Shadav–Shadav", "Sampoorna–Sampoorna", "Audav–Sampoorna"),
                optionsMr = listOf("औडव–औडव", "षाडव–षाडव", "संपूर्ण–संपूर्ण", "औडव–संपूर्ण"),
                correctIndex = 3,
                explanationEn = "Both Bhimpalasi (Re, Dha omitted in Aroh) and Desh (Ga, Dha omitted in Aroh) are Audav–Sampoorna.",
                explanationMr = "भीमपलासी (आरोहात रे, ध वर्ज्य) व देश (आरोहात ग, ध वर्ज्य) दोन्ही औडव–संपूर्ण जातीचे आहेत."
            ),
            q(
                id = "pr_jt_5",
                isMr = isMr,
                promptEn = "What is the traditional singing time of Raag Bhimpalasi?",
                promptMr = "राग भीमपलासीचा गायन समय कोणता आहे?",
                optionsEn = listOf(
                    "Afternoon (3rd Prahar)",
                    "Early morning",
                    "Evening (1st Prahar)",
                    "Night (2nd Prahar)"
                ),
                optionsMr = listOf(
                    "दुपार (तिसरा प्रहर)",
                    "सकाळ (प्रातःकाळ)",
                    "संध्याकाळ (पहिला प्रहर)",
                    "रात्र (दुसरा प्रहर)"
                ),
                correctIndex = 0,
                explanationEn = "Among Prarambhik raags, Bhimpalasi is uniquely an afternoon raag (3rd Prahar of the day).",
                explanationMr = "प्रारंभिक रागांमध्ये भीमपलासी हा दिवसाच्या तिसऱ्या प्रहरात (दुपारी) गायला जाणारा राग आहे."
            ),
            q(
                id = "pr_jt_6",
                isMr = isMr,
                promptEn = "What is the traditional singing time of Raag Bhupali?",
                promptMr = "राग भूपालीचा गायन समय कोणता आहे?",
                optionsEn = listOf(
                    "Early morning",
                    "Afternoon (3rd Prahar)",
                    "Evening (1st Prahar of Night)",
                    "Late night (4th Prahar)"
                ),
                optionsMr = listOf(
                    "सकाळ (प्रातःकाळ)",
                    "दुपार (तिसरा प्रहर)",
                    "संध्याकाळ (रात्रीचा पहिला प्रहर)",
                    "उत्तर रात्र (चौथा प्रहर)"
                ),
                correctIndex = 2,
                explanationEn = "Raag Bhupali is sung in the evening — the 1st Prahar of Night.",
                explanationMr = "राग भूपाली रात्रीच्या पहिल्या प्रहरात (संध्याकाळी) गायला जातो."
            ),
            q(
                id = "pr_jt_7",
                isMr = isMr,
                promptEn = "Which Prarambhik raag is classified as Audav–Shadav/Sampoorna?",
                promptMr = "खालीलपैकी कोणत्या प्रारंभिक रागाची जाती औडव–षाडव/संपूर्ण आहे?",
                optionsEn = listOf("Raag Kafi", "Raag Bageshri", "Raag Bhupali", "Raag Khamaj"),
                optionsMr = listOf("राग काफी", "राग बागेश्री", "राग भूपाली", "राग खमाज"),
                correctIndex = 1,
                explanationEn = "Raag Bageshri omits Re and Pa in Aroh (Audav) and uses Shadav/Sampoorna movement in Avroh.",
                explanationMr = "राग बागेश्रीच्या आरोहात रे व प वर्ज्य (औडव) असून अवरोह षाडव/संपूर्ण असतो."
            ),
            q(
                id = "pr_jt_8",
                isMr = isMr,
                promptEn = "Durga, Kafi, Bageshri, Desh, and Khamaj are all traditionally sung during which prahar?",
                promptMr = "दुर्गा, काफी, बागेश्री, देश आणि खमाज हे राग सामान्यतः कोणत्या प्रहरात गायले जातात?",
                optionsEn = listOf(
                    "Morning (1st Prahar)",
                    "Midday (2nd Prahar of Day)",
                    "Afternoon (3rd Prahar)",
                    "Night (2nd Prahar)"
                ),
                optionsMr = listOf(
                    "सकाळ (पहिला प्रहर)",
                    "मध्यान्ह (दिवसाचा दुसरा प्रहर)",
                    "दुपार (तिसरा प्रहर)",
                    "रात्र (दुसरा प्रहर)"
                ),
                correctIndex = 3,
                explanationEn = "All five are 2nd Prahar of Night raags (while Bhupali is 1st Prahar evening and Bhimpalasi is afternoon).",
                explanationMr = "हे पाचही राग रात्रीच्या दुसऱ्या प्रहरात गायले जातात (भूपाली पहिल्या प्रहरात व भीमपलासी दुपारी)."
            )
        )
    )

    private fun swarasAndTraitsQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pr_raag_swaras",
        title = "Swaras & Traits",
        titleMr = "स्वर व वैशिष्ट्ये",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = true,
        levelOrder = 1,
        questions = listOf(
            q(
                id = "pr_sw_1",
                isMr = isMr,
                promptEn = "Which group of Prarambhik raags use Komal Ga (g) and Komal Ni (n)?",
                promptMr = "खालीलपैकी कोणत्या प्रारंभिक रागांमध्ये कोमल ग आणि कोमल नि लागतात?",
                optionsEn = listOf(
                    "Bhupali, Durga, Desh",
                    "Kafi, Bhimpalasi, Bageshri",
                    "Khamaj, Desh, Durga",
                    "Bhupali, Kafi, Khamaj"
                ),
                optionsMr = listOf(
                    "भूपाली, दुर्गा, देश",
                    "काफी, भीमपलासी, बागेश्री",
                    "खमाज, देश, दुर्गा",
                    "भूपाली, काफी, खमाज"
                ),
                correctIndex = 1,
                explanationEn = "Kafi, Bhimpalasi, and Bageshri all belong to Kafi Thaat and use Komal Ga and Komal Ni.",
                explanationMr = "काफी, भीमपलासी आणि बागेश्री हे तिन्ही काफी थाटाचे असून त्यात कोमल ग व कोमल नि वापरतात."
            ),
            q(
                id = "pr_sw_2",
                isMr = isMr,
                promptEn = "Which Prarambhik raag uses ALL 7 swaras with Komal Ga and Komal Ni?",
                promptMr = "कोमल ग व कोमल नि सह सर्व ७ स्वर वापरणारा प्रारंभिक राग कोणता?",
                optionsEn = listOf("Raag Kafi", "Raag Bhimpalasi", "Raag Bageshri", "Raag Desh"),
                optionsMr = listOf("राग काफी", "राग भीमपलासी", "राग बागेश्री", "राग देश"),
                correctIndex = 0,
                explanationEn = "Raag Kafi is Sampoorna–Sampoorna with Komal Ga and Komal Ni (unlike Bhimpalasi/Bageshri which omit notes in Aroh).",
                explanationMr = "राग काफी संपूर्ण–संपूर्ण असून त्यात कोमल ग व कोमल नि सह सर्व सातही स्वर लागतात."
            ),
            q(
                id = "pr_sw_3",
                isMr = isMr,
                promptEn = "Which Prarambhik raag omits Ma and Ni completely?",
                promptMr = "कोणत्या प्रारंभिक रागात म आणि नि हे दोन्ही स्वर पूर्णपणे वर्ज्य असतात?",
                optionsEn = listOf("Raag Durga", "Raag Khamaj", "Raag Bhupali", "Raag Desh"),
                optionsMr = listOf("राग दुर्गा", "राग खमाज", "राग भूपाली", "राग देश"),
                correctIndex = 2,
                explanationEn = "Bhupali uses only Sa, Re, Ga, Pa, and Dha — omitting Ma and Ni in both Aroh and Avroh.",
                explanationMr = "भूपालीत फक्त सा, रे, ग, प, ध हे स्वर लागतात — म आणि नि दोन्ही वर्ज्य असतात."
            ),
            q(
                id = "pr_sw_4",
                isMr = isMr,
                promptEn = "Which Prarambhik raag uses only Shuddha swaras and omits Ga and Ni?",
                promptMr = "सर्व शुद्ध स्वर वापरणारा आणि ग व नि वर्ज्य असलेला प्रारंभिक राग कोणता?",
                optionsEn = listOf("Raag Bhupali", "Raag Kafi", "Raag Bhimpalasi", "Raag Durga"),
                optionsMr = listOf("राग भूपाली", "राग काफी", "राग भीमपलासी", "राग दुर्गा"),
                correctIndex = 3,
                explanationEn = "Raag Durga (Bilawal Thaat) uses Sa, Re, Ma, Pa, and Dha — all Shuddha, omitting Ga and Ni.",
                explanationMr = "राग दुर्गा (बिलावल थाट) मध्ये सा, रे, म, प, ध हे सर्व शुद्ध स्वर लागतात; ग व नि वर्ज्य असतात."
            ),
            q(
                id = "pr_sw_5",
                isMr = isMr,
                promptEn = "Which raag uses Komal Ga & Komal Ni and omits Re & Dha in Aroh?",
                promptMr = "कोमल ग व कोमल नि वापरून आरोहात रे व ध वर्ज्य करणारा राग कोणता?",
                optionsEn = listOf("Raag Bhimpalasi", "Raag Bageshri", "Raag Kafi", "Raag Desh"),
                optionsMr = listOf("राग भीमपलासी", "राग बागेश्री", "राग काफी", "राग देश"),
                correctIndex = 0,
                explanationEn = "Bhimpalasi omits Re and Dha in Aroh (Ṇi Sa g m P n Ṡa) and uses all 7 swaras in Avroh.",
                explanationMr = "भीमपलासीच्या आरोहात रे आणि ध वर्ज्य असतात, तर अवरोहात सातही स्वर लागतात."
            ),
            q(
                id = "pr_sw_6",
                isMr = isMr,
                promptEn = "Which raag uses Komal Ga & Komal Ni and omits Re & Pa in Aroh?",
                promptMr = "कोमल ग व कोमल नि वापरून आरोहात रे व प वर्ज्य करणारा राग कोणता?",
                optionsEn = listOf("Raag Bhimpalasi", "Raag Khamaj", "Raag Bageshri", "Raag Durga"),
                optionsMr = listOf("राग भीमपलासी", "राग खमाज", "राग बागेश्री", "राग दुर्गा"),
                correctIndex = 2,
                explanationEn = "Bageshri omits Re and Pa in Aroh (ṇ S g m D n Ṡa).",
                explanationMr = "बागेश्रीच्या आरोहात रे आणि प वर्ज्य असतात (नि़॒ सा ग॒ म ध नि॒ सां)."
            ),
            q(
                id = "pr_sw_7",
                isMr = isMr,
                promptEn = "Which pair of Prarambhik raags use Shuddha Ni in Aroh and Komal Ni in Avroh?",
                promptMr = "आरोहात शुद्ध नि आणि अवरोहात कोमल नि वापरणारी प्रारंभिक रागांची जोडी कोणती?",
                optionsEn = listOf(
                    "Bhupali and Durga",
                    "Desh and Khamaj",
                    "Kafi and Bhimpalasi",
                    "Bageshri and Kafi"
                ),
                optionsMr = listOf(
                    "भूपाली आणि दुर्गा",
                    "देश आणि खमाज",
                    "काफी आणि भीमपलासी",
                    "बागेश्री आणि काफी"
                ),
                correctIndex = 1,
                explanationEn = "Both Desh and Khamaj (Khamaj Thaat) ascend with Shuddha Ni and descend with Komal Ni.",
                explanationMr = "देश आणि खमाज (खमाज थाट) या दोन्ही रागांत आरोहात शुद्ध नि व अवरोहात कोमल नि येतो."
            ),
            q(
                id = "pr_sw_8",
                isMr = isMr,
                promptEn = "In Raag Khamaj, which single swara is omitted in Aroh?",
                promptMr = "राग खमाजच्या आरोहात कोणता एकमेव स्वर वर्ज्य आहे?",
                optionsEn = listOf("Ga", "Pa", "Dha", "Re"),
                optionsMr = listOf("ग", "प", "ध", "रे"),
                correctIndex = 3,
                explanationEn = "Khamaj omits only Re in Aroh (Sa Ga Ma Pa Dha Ni Ṡa), making it Shadav in ascent.",
                explanationMr = "खमाजच्या आरोहात फक्त रे वर्ज्य आहे (सा ग म प ध नि सां), म्हणून आरोह षाडव आहे."
            )
        )
    )

    private fun specialPatternsQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pr_raag_patterns",
        title = "Special Patterns",
        titleMr = "विशेष स्वरसंगती",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = true,
        levelOrder = 1,
        questions = listOf(
            q(
                id = "pr_sp_1",
                isMr = isMr,
                promptEn = "Which raag has the Pakad: 'G R P G, P G R, G R S D. S'?",
                promptMr = "'ग रे प ग, प ग रे, ग रे सा ध़ सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Durga", "Raag Bhupali", "Raag Desh", "Raag Khamaj"),
                optionsMr = listOf("राग दुर्गा", "राग भूपाली", "राग देश", "राग खमाज"),
                correctIndex = 1,
                explanationEn = "The Ga–Re–Pa–Ga glide and Ḍa–Sa cadence define Raag Bhupali (no Ma or Ni).",
                explanationMr = "ग–रे–प–ग आणि ध़–सा ही स्वरसंगती राग भूपालीची (म, नि वर्ज्य) ओळख आहे."
            ),
            q(
                id = "pr_sp_2",
                isMr = isMr,
                promptEn = "Which raag features the Pakad: 'm P D, m R P, D m R, D., D. S'?",
                promptMr = "'म प ध, म रे प, ध म रे, ध़, ध़ सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Durga", "Raag Bhupali", "Raag Bageshri", "Raag Kafi"),
                optionsMr = listOf("राग दुर्गा", "राग भूपाली", "राग बागेश्री", "राग काफी"),
                correctIndex = 0,
                explanationEn = "Ma–Pa–Dha, Ma–Re–Pa, Dha–Ma–Re, Dha.–Sa (with no Ga or Ni) is the signature chalan of Raag Durga.",
                explanationMr = "ग व नि नसलेली 'म प ध, म रे प, ध म रे, ध़, ध़ सा' ही राग दुर्गाची वैशिष्ट्यपूर्ण पकड आहे."
            ),
            q(
                id = "pr_sp_3",
                isMr = isMr,
                promptEn = "Which raag's Aroh starts from lower-octave Komal Ni as 'n. S g m D n S''?",
                promptMr = "कोणत्या रागाचा आरोह मंद्र सप्तकातील कोमल नि पासून 'नि़॒ सा ग॒ म ध नि॒ सां' असा सुरू होतो?",
                optionsEn = listOf("Raag Bhimpalasi", "Raag Kafi", "Raag Bageshri", "Raag Desh"),
                optionsMr = listOf("राग भीमपलासी", "राग काफी", "राग बागेश्री", "राग देश"),
                correctIndex = 2,
                explanationEn = "Raag Bageshri omits Re and Pa in Aroh and begins from lower-octave Komal Ni: n. S g m D n S'.",
                explanationMr = "राग बागेश्रीचा आरोह मंद्र कोमल नि पासून सुरू होतो आणि त्यात रे व प वर्ज्य असतात."
            ),
            q(
                id = "pr_sp_4",
                isMr = isMr,
                promptEn = "Which raag's Pakad is 'g m D n D m, P D m, g, R, S'?",
                promptMr = "'ग॒ म ध नि॒ ध म, प ध म, ग॒, रे, सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Kafi", "Raag Desh", "Raag Bhimpalasi", "Raag Bageshri"),
                optionsMr = listOf("राग काफी", "राग देश", "राग भीमपलासी", "राग बागेश्री"),
                correctIndex = 3,
                explanationEn = "In Bageshri, Pa appears briefly in the Pakad phrase 'P D m' before resolving to Komal g, R, S.",
                explanationMr = "बागेश्रीच्या पकडीत 'प ध म' मध्ये प चा अल्प वापर होऊन ग॒, रे, सा वर विश्रांती येते."
            ),
            q(
                id = "pr_sp_5",
                isMr = isMr,
                promptEn = "Which raag's Aroh begins from lower-octave Komal Ni as 'n. S g m P n S''?",
                promptMr = "कोणत्या रागाचा आरोह 'नि़॒ सा ग॒ म प नि॒ सां' असा मंद्र कोमल नि पासून सुरू होतो?",
                optionsEn = listOf("Raag Bhimpalasi", "Raag Bageshri", "Raag Khamaj", "Raag Durga"),
                optionsMr = listOf("राग भीमपलासी", "राग बागेश्री", "राग खमाज", "राग दुर्गा"),
                correctIndex = 0,
                explanationEn = "Bhimpalasi omits Re and Dha in Aroh and rises through g–m–P–n–S'.",
                explanationMr = "भीमपलासीच्या आरोहात रे आणि ध वर्ज्य राहून नि़॒–सा–ग॒–म–प–नि॒–सां अशी चाल असते."
            ),
            q(
                id = "pr_sp_6",
                isMr = isMr,
                promptEn = "Which raag features the Pakad: 'g m P n, D P m P g m, S g m g R, S'?",
                promptMr = "'ग॒ म प नि॒, ध प म प ग॒ म, सा ग॒ म ग॒ रे, सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Bageshri", "Raag Bhimpalasi", "Raag Kafi", "Raag Khamaj"),
                optionsMr = listOf("राग बागेश्री", "राग भीमपलासी", "राग काफी", "राग खमाज"),
                correctIndex = 1,
                explanationEn = "The phrase 'm P g m' and return 'S g m g R, S' distinctly identify Raag Bhimpalasi.",
                explanationMr = "'म प ग॒ म' आणि 'सा ग॒ म ग॒ रे, सा' ही राग भीमपलासीची विशिष्ट पकड आहे."
            ),
            q(
                id = "pr_sp_7",
                isMr = isMr,
                promptEn = "Which raag has the Pakad: 'R m P n D P, D m G R, P m G R, G, N., S'?",
                promptMr = "'रे म प नि॒ ध प, ध म ग रे, प म ग रे, ग, नि़, सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Khamaj", "Raag Kafi", "Raag Desh", "Raag Bhupali"),
                optionsMr = listOf("राग खमाज", "राग काफी", "राग देश", "राग भूपाली"),
                correctIndex = 2,
                explanationEn = "Raag Desh highlights 'R m P n D P', descending with Shuddha Ga to Re and resolving via G–N.–S.",
                explanationMr = "राग देशमध्ये 'रे म प नि॒ ध प' आणि अखेरीस 'ग, नि़, सा' अशी गोड संगती येते."
            ),
            q(
                id = "pr_sp_8",
                isMr = isMr,
                promptEn = "Which raag features the Pakad: 'G m P D n D P D, G P m G, R S'?",
                promptMr = "'ग म प ध नि॒ ध प ध, ग प म ग, रे सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Desh", "Raag Bhupali", "Raag Kafi", "Raag Khamaj"),
                optionsMr = listOf("राग देश", "राग भूपाली", "राग काफी", "राग खमाज"),
                correctIndex = 3,
                explanationEn = "This swaying Dha–n–Dha–Pa–Dha phrase with Shuddha Ga & Komal Ni in descent defines Raag Khamaj.",
                explanationMr = "ध–नि॒–ध–प–ध आणि ग प म ग, रे सा ही स्वरसंगती राग खमाजची ओळख आहे."
            )
        )
    )
}
