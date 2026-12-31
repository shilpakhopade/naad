package com.example.ui.student

/**
 * Curated bilingual (EN/MR) quiz sets for ABGMV Praveshika Pratham (Level 2).
 * Draws from Raag Yaman (Level 2) combined with all 7 Prarambhik raags
 * (Bhupali, Durga, Kafi, Bhimpalasi, Bageshri, Desh, Khamaj).
 *
 * Syllabus alignment (NaadSyllabusPraveshikaPrathamRaags & NaadSyllabusPrarambhikRaags):
 * - Yaman: Kalyan Thaat | Ga / Ni | Shadav–Sampoorna (Pa omitted in Aroh) |
 *          Evening (1st Prahar) | Teevra Ma (M'), rest Shuddha |
 *          Aroh: N. R G M' D N S' | Avroh: S' N D P M' G R S | Pakad: N. R G R S, P M' G R S
 */
object PraveshikaPrathamRaagQuizzes {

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
        thaatAndSwarasQuiz(isMr),
        vadiSamvadiQuiz(isMr),
        jaatiAndTimeQuiz(isMr),
        patternsAndPakadQuiz(isMr)
    )

    private fun thaatAndSwarasQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp_raag_thaat_swaras",
        title = "Thaat & Swaras",
        titleMr = "थाट व स्वर",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = false,
        levelOrder = 2,
        questions = listOf(
            q(
                id = "pp_ts_1",
                isMr = isMr,
                promptEn = "Which Thaat does Raag Yaman belong to?",
                promptMr = "राग यमन कोणत्या थाटातला आहे?",
                optionsEn = listOf("Bilawal", "Kalyan", "Khamaj", "Kafi"),
                optionsMr = listOf("बिलावल", "कल्याण", "खमाज", "काफी"),
                correctIndex = 1,
                explanationEn = "Raag Yaman is the signature raag of Kalyan Thaat, featuring Teevra Madhyam (Ma').",
                explanationMr = "राग यमन कल्याण थाटाचा प्रमुख राग असून त्यात तीव्र मध्यम (म॑) वापरला जातो."
            ),
            q(
                id = "pp_ts_2",
                isMr = isMr,
                promptEn = "Which pair of raags studied up to Praveshika Pratham both belong to Bilawal Thaat?",
                promptMr = "प्रवेशिका प्रथमपर्यंतच्या अभ्यासक्रमात कोणते दोन राग बिलावल थाटाचे आहेत?",
                optionsEn = listOf(
                    "Durga and Bhupali",
                    "Yaman and Desh",
                    "Yaman and Bhupali",
                    "Kafi and Khamaj"
                ),
                optionsMr = listOf(
                    "दुर्गा आणि भूपाली",
                    "यमन आणि देश",
                    "यमन आणि भूपाली",
                    "काफी आणि खमाज"
                ),
                correctIndex = 0,
                explanationEn = "Both Durga and Bhupali belong to Bilawal Thaat (all Shuddha swaras), whereas Yaman belongs to Kalyan Thaat.",
                explanationMr = "दुर्गा आणि भूपाली हे दोन्ही बिलावल थाटाचे (सर्व शुद्ध स्वर) राग आहेत, तर यमन कल्याण थाटाचा आहे."
            ),
            q(
                id = "pp_ts_3",
                isMr = isMr,
                promptEn = "Which vikrit swara distinguishes Raag Yaman from all seven Prarambhik raags?",
                promptMr = "प्रारंभिक स्तरातील सातही रागांपेक्षा राग यमनमध्ये कोणता वेगळा विकृत स्वर लागतो?",
                optionsEn = listOf("Komal Re", "Komal Ga", "Teevra Ma", "Komal Dha"),
                optionsMr = listOf("कोमल रे", "कोमल ग", "तीव्र म", "कोमल ध"),
                correctIndex = 2,
                explanationEn = "Yaman uses Teevra Ma (M') with all other swaras Shuddha; none of the Prarambhik raags use Teevra Ma.",
                explanationMr = "यमनमध्ये तीव्र मध्यम (म॑) वापरला जातो; प्रारंभिक स्तरातील एकाही रागात तीव्र म नाही."
            ),
            q(
                id = "pp_ts_4",
                isMr = isMr,
                promptEn = "Which swara is omitted in the Aroh of Raag Yaman?",
                promptMr = "राग यमनच्या आरोहात कोणता स्वर वर्ज्य असतो?",
                optionsEn = listOf("Re", "Ga", "Pa", "Dha"),
                optionsMr = listOf("रे", "ग", "प", "ध"),
                correctIndex = 2,
                explanationEn = "Yaman omits Pa in Aroh (N. R G M' D N S') while using all 7 swaras in Avroh.",
                explanationMr = "यमनच्या आरोहात प वर्ज्य असतो (नि़ रे ग म॑ ध नि सां) आणि अवरोहात सातही स्वर लागतात."
            ),
            q(
                id = "pp_ts_5",
                isMr = isMr,
                promptEn = "How do Bhupali and Yaman differ in their treatment of Ma and Ni?",
                promptMr = "भूपाली आणि यमन यांच्यात म व नि स्वरांबाबत कोणता फरक आहे?",
                optionsEn = listOf(
                    "Bhupali uses Komal Ni; Yaman omits Ma",
                    "Bhupali omits Ma & Ni; Yaman uses Teevra Ma & Shuddha Ni",
                    "Bhupali uses Shuddha Ma; Yaman uses Komal Ni",
                    "Both omit Pa in Aroh"
                ),
                optionsMr = listOf(
                    "भूपालीत कोमल नि असतो; यमनमध्ये म वर्ज्य असतो",
                    "भूपालीत म व नि वर्ज्य असतात; यमनमध्ये तीव्र म व शुद्ध नि लागतो",
                    "भूपालीत शुद्ध म लागतो; यमनमध्ये कोमल नि लागतो",
                    "दोन्हीत आरोहात प वर्ज्य असतो"
                ),
                correctIndex = 1,
                explanationEn = "Bhupali omits Ma and Ni completely, whereas Yaman prominently uses Teevra Ma and Shuddha Ni.",
                explanationMr = "भूपालीत म व नि पूर्णपणे वर्ज्य असतात, तर यमनमध्ये तीव्र म आणि शुद्ध नि प्रमुख असतात."
            ),
            q(
                id = "pp_ts_6",
                isMr = isMr,
                promptEn = "Which of these raags uses BOTH Shuddha Ni and Komal Ni, rather than only Shuddha Ni like Yaman?",
                promptMr = "यमनप्रमाणे फक्त शुद्ध नि न वापरता शुद्ध नि आणि कोमल नि दोन्ही वापरणारा राग कोणता?",
                optionsEn = listOf("Raag Durga", "Raag Bhupali", "Raag Desh", "Raag Yaman"),
                optionsMr = listOf("राग दुर्गा", "राग भूपाली", "राग देश", "राग यमन"),
                correctIndex = 2,
                explanationEn = "Raag Desh (and Khamaj) uses Shuddha Ni in Aroh and Komal Ni in Avroh; Yaman uses only Shuddha Ni.",
                explanationMr = "राग देश (आणि खमाज) मध्ये आरोहात शुद्ध नि व अवरोहात कोमल नि येतो; यमनमध्ये फक्त शुद्ध नि असतो."
            ),
            q(
                id = "pp_ts_7",
                isMr = isMr,
                promptEn = "Which Prarambhik raags use Komal Ga and Komal Ni (unlike Yaman, which keeps them Shuddha)?",
                promptMr = "यमनमध्ये शुद्ध ग व नि असताना, कोणत्या रागांत कोमल ग व कोमल नि वापरले जातात?",
                optionsEn = listOf(
                    "Kafi, Bhimpalasi, Bageshri",
                    "Bhupali, Durga, Khamaj",
                    "Desh, Khamaj, Bhupali",
                    "Durga, Kafi, Desh"
                ),
                optionsMr = listOf(
                    "काफी, भीमपलासी, बागेश्री",
                    "भूपाली, दुर्गा, खमाज",
                    "देश, खमाज, भूपाली",
                    "दुर्गा, काफी, देश"
                ),
                correctIndex = 0,
                explanationEn = "Kafi, Bhimpalasi, and Bageshri (Kafi Thaat) take Komal Ga and Komal Ni; Yaman uses all Shuddha swaras except Teevra Ma.",
                explanationMr = "काफी, भीमपलासी आणि बागेश्री (काफी थाट) यांत कोमल ग व कोमल नि असतात; यमनमध्ये तीव्र म वगळता सर्व शुद्ध स्वर असतात."
            ),
            q(
                id = "pp_ts_8",
                isMr = isMr,
                promptEn = "Between Yaman, Durga, and Khamaj, which one uses strictly Shuddha swaras with no vikrit swaras at all?",
                promptMr = "यमन, दुर्गा आणि खमाज यांपैकी एकही विकृत स्वर नसलेला (फक्त शुद्ध स्वरांचा) राग कोणता?",
                optionsEn = listOf("Raag Yaman", "Raag Khamaj", "Raag Bhimpalasi", "Raag Durga"),
                optionsMr = listOf("राग यमन", "राग खमाज", "राग भीमपलासी", "राग दुर्गा"),
                correctIndex = 3,
                explanationEn = "Raag Durga (Bilawal Thaat) uses only Shuddha swaras (S R m P D). Yaman has Teevra Ma and Khamaj has Komal Ni.",
                explanationMr = "राग दुर्गा (बिलावल थाट) मध्ये फक्त शुद्ध स्वर लागतात; यमनमध्ये तीव्र म व खमाजमध्ये कोमल नि असतो."
            )
        )
    )

    private fun vadiSamvadiQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp_raag_vadi_samvadi",
        title = "Vadi & Samvadi",
        titleMr = "वादी व संवादी",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = false,
        levelOrder = 2,
        questions = listOf(
            q(
                id = "pp_vs_1",
                isMr = isMr,
                promptEn = "What are the Vadi and Samvadi swaras of Raag Yaman?",
                promptMr = "राग यमनचे वादी आणि संवादी स्वर कोणते?",
                optionsEn = listOf("Ga – Dha", "Ga – Ni", "Ma – Sa", "Re – Pa"),
                optionsMr = listOf("ग – ध", "ग – नि", "म – सा", "रे – प"),
                correctIndex = 1,
                explanationEn = "In Raag Yaman, Ga is Vadi and Shuddha Ni is Samvadi.",
                explanationMr = "राग यमनमध्ये ग वादी आणि शुद्ध नि संवादी असतो."
            ),
            q(
                id = "pp_vs_2",
                isMr = isMr,
                promptEn = "Which Prarambhik raag shares the exact same Vadi (Ga) and Samvadi (Ni) swara names as Raag Yaman?",
                promptMr = "राग यमनप्रमाणेच ग वादी आणि नि संवादी असलेला प्रारंभिक राग कोणता?",
                optionsEn = listOf("Raag Bhupali", "Raag Desh", "Raag Khamaj", "Raag Kafi"),
                optionsMr = listOf("राग भूपाली", "राग देश", "राग खमाज", "राग काफी"),
                correctIndex = 2,
                explanationEn = "Both Yaman and Khamaj have Ga as Vadi and Ni as Samvadi (while Bhupali has Ga–Dha).",
                explanationMr = "यमन आणि खमाज या दोन्ही रागांचा वादी ग व संवादी नि आहे (भूपालीचा वादी ग व संवादी ध आहे)."
            ),
            q(
                id = "pp_vs_3",
                isMr = isMr,
                promptEn = "Both Bhupali and Yaman have Ga as their Vadi. What are their respective Samvadis?",
                promptMr = "भूपाली आणि यमन या दोन्हीचा वादी ग आहे; त्यांचे संवादी स्वर कोणते?",
                optionsEn = listOf(
                    "Bhupali: Dha | Yaman: Ni",
                    "Bhupali: Ni | Yaman: Dha",
                    "Bhupali: Pa | Yaman: Sa",
                    "Bhupali: Sa | Yaman: Ma'"
                ),
                optionsMr = listOf(
                    "भूपाली: ध | यमन: नि",
                    "भूपाली: नि | यमन: ध",
                    "भूपाली: प | यमन: सा",
                    "भूपाली: सा | यमन: म॑"
                ),
                correctIndex = 0,
                explanationEn = "Bhupali omits Ni so Dha is its Samvadi; Yaman emphasizes Ni as its Samvadi.",
                explanationMr = "भूपालीत नि वर्ज्य असल्याने ध संवादी आहे, तर यमनमध्ये नि संवादी आहे."
            ),
            q(
                id = "pp_vs_4",
                isMr = isMr,
                promptEn = "Which raag has Pa as Vadi and Sa as Samvadi?",
                promptMr = "प वादी आणि सा संवादी असलेला राग कोणता?",
                optionsEn = listOf("Raag Yaman", "Raag Desh", "Raag Kafi", "Raag Bageshri"),
                optionsMr = listOf("राग यमन", "राग देश", "राग काफी", "राग बागेश्री"),
                correctIndex = 2,
                explanationEn = "Raag Kafi has Pa as Vadi and Sa as Samvadi (while Bhimpalasi/Bageshri/Durga have Ma–Sa).",
                explanationMr = "राग काफीचा वादी प आणि संवादी सा आहे."
            ),
            q(
                id = "pp_vs_5",
                isMr = isMr,
                promptEn = "Which raag in Khamaj Thaat has Re as Vadi and Pa as Samvadi?",
                promptMr = "खमाज थाटातील कोणत्या रागाचा वादी रे आणि संवादी प आहे?",
                optionsEn = listOf("Raag Khamaj", "Raag Desh", "Raag Yaman", "Raag Bhupali"),
                optionsMr = listOf("राग खमाज", "राग देश", "राग यमन", "राग भूपाली"),
                correctIndex = 1,
                explanationEn = "Raag Desh has Re as Vadi and Pa as Samvadi, whereas Khamaj has Ga as Vadi and Ni as Samvadi.",
                explanationMr = "राग देशचा वादी रे व संवादी प आहे, तर खमाजचा ग व नि आहे."
            ),
            q(
                id = "pp_vs_6",
                isMr = isMr,
                promptEn = "Which set of raags all have Ma as Vadi and Sa as Samvadi?",
                promptMr = "खालीलपैकी कोणत्या सर्व रागांचा वादी म आणि संवादी सा आहे?",
                optionsEn = listOf(
                    "Durga, Bhimpalasi, Bageshri",
                    "Yaman, Bhupali, Khamaj",
                    "Desh, Kafi, Yaman",
                    "Kafi, Bhimpalasi, Khamaj"
                ),
                optionsMr = listOf(
                    "दुर्गा, भीमपलासी, बागेश्री",
                    "यमन, भूपाली, खमाज",
                    "देश, काफी, यमन",
                    "काफी, भीमपलासी, खमाज"
                ),
                correctIndex = 0,
                explanationEn = "Durga, Bhimpalasi, and Bageshri share Ma as Vadi and Sa as Samvadi.",
                explanationMr = "दुर्गा, भीमपलासी आणि बागेश्री या तिन्ही रागांत म वादी व सा संवादी आहे."
            ),
            q(
                id = "pp_vs_7",
                isMr = isMr,
                promptEn = "Why can Ga and Ni serve as the Vadi–Samvadi pair in Raag Yaman?",
                promptMr = "राग यमनमध्ये ग–नि ही वादी–संवादी जोडी का बनते?",
                optionsEn = listOf(
                    "They are consecutive swaras",
                    "They have a Pancham-bhav (5th / 7-semitone) consonance",
                    "They are both omitted in Aroh",
                    "They are both Komal swaras"
                ),
                optionsMr = listOf(
                    "ते लागोपाठ येणारे स्वर आहेत",
                    "त्यांच्यात पंच्यांतर (षड्ज-पंचम भाव) संवादिता आहे",
                    "ते दोन्ही आरोहात वर्ज्य आहेत",
                    "ते दोन्ही कोमल स्वर आहेत"
                ),
                correctIndex = 1,
                explanationEn = "From Shuddha Ga to Shuddha Ni is a 5th consonance (Sa–Pa relation), the classic Vadi–Samvadi spacing.",
                explanationMr = "शुद्ध ग पासून शुद्ध नि पर्यंत पंचम भाव (सा–प अंतर) असल्याने ग–नि ही वादी–संवादी जोडी ठरते."
            ),
            q(
                id = "pp_vs_8",
                isMr = isMr,
                promptEn = "Match the raag correctly to Vadi Re – Samvadi Pa:",
                promptMr = "रे वादी – प संवादी असलेल्या योग्य रागाची निवड करा:",
                optionsEn = listOf("Raag Yaman", "Raag Durga", "Raag Bageshri", "Raag Desh"),
                optionsMr = listOf("राग यमन", "राग दुर्गा", "राग बागेश्री", "राग देश"),
                correctIndex = 3,
                explanationEn = "Raag Desh has Vadi Re and Samvadi Pa; Yaman has Ga–Ni, Durga and Bageshri have Ma–Sa.",
                explanationMr = "राग देशमध्ये रे वादी आणि प संवादी आहे; यमनमध्ये ग–नि तर दुर्गा व बागेश्रीमध्ये म–सा आहे."
            )
        )
    )

    private fun jaatiAndTimeQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp_raag_jaati_time",
        title = "Jaati & Time",
        titleMr = "जाती व समय",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = false,
        levelOrder = 2,
        questions = listOf(
            q(
                id = "pp_jt_1",
                isMr = isMr,
                promptEn = "What is the Jaati of Raag Yaman when Pa is omitted in Aroh?",
                promptMr = "आरोहात प वर्ज्य ठेवल्यास राग यमनची जाती कोणती होते?",
                optionsEn = listOf("Audav–Audav", "Shadav–Sampoorna", "Audav–Sampoorna", "Sampoorna–Sampoorna"),
                optionsMr = listOf("औडव–औडव", "षाडव–संपूर्ण", "औडव–संपूर्ण", "संपूर्ण–संपूर्ण"),
                correctIndex = 1,
                explanationEn = "Omitting Pa in Aroh gives 6 swaras in Aroh (Shadav) and all 7 swaras in Avroh (Sampoorna).",
                explanationMr = "आरोहात प वर्ज्य असल्याने ६ स्वर (षाडव) आणि अवरोहात ७ स्वर (संपूर्ण) म्हणून जाती षाडव–संपूर्ण होते."
            ),
            q(
                id = "pp_jt_2",
                isMr = isMr,
                promptEn = "Which two raags up to Praveshika Pratham are Shadav–Sampoorna?",
                promptMr = "प्रवेशिका प्रथमपर्यंतच्या अभ्यासक्रमातील कोणते दोन राग षाडव–संपूर्ण जातीचे आहेत?",
                optionsEn = listOf(
                    "Yaman and Khamaj",
                    "Yaman and Bhupali",
                    "Desh and Bhimpalasi",
                    "Durga and Kafi"
                ),
                optionsMr = listOf(
                    "यमन आणि खमाज",
                    "यमन आणि भूपाली",
                    "देश आणि भीमपलासी",
                    "दुर्गा आणि काफी"
                ),
                correctIndex = 0,
                explanationEn = "Yaman omits Pa in Aroh and Khamaj omits Re in Aroh — both have 6 swaras in Aroh and 7 in Avroh.",
                explanationMr = "यमनच्या आरोहात प आणि खमाजच्या आरोहात रे वर्ज्य असल्याने दोन्ही षाडव–संपूर्ण जातीचे आहेत."
            ),
            q(
                id = "pp_jt_3",
                isMr = isMr,
                promptEn = "What is the traditional singing time of Raag Yaman?",
                promptMr = "राग यमनचा पारंपरिक गायन समय कोणता आहे?",
                optionsEn = listOf(
                    "Morning (1st Prahar)",
                    "Afternoon (3rd Prahar)",
                    "Evening (1st Prahar of Night)",
                    "Midnight (3rd Prahar of Night)"
                ),
                optionsMr = listOf(
                    "सकाळ (पहिला प्रहर)",
                    "दुपार (तिसरा प्रहर)",
                    "संध्याकाळ (रात्रीचा पहिला प्रहर)",
                    "मध्यरात्र (रात्रीचा तिसरा प्रहर)"
                ),
                correctIndex = 2,
                explanationEn = "Raag Yaman is sung in the evening — the 1st Prahar of Night.",
                explanationMr = "राग यमन रात्रीच्या पहिल्या प्रहरात (संध्याकाळी) गायला जातो."
            ),
            q(
                id = "pp_jt_4",
                isMr = isMr,
                promptEn = "Which pair of raags are both sung in the Evening (1st Prahar of Night)?",
                promptMr = "खालीलपैकी कोणते दोन्ही राग संध्याकाळी (रात्रीच्या पहिल्या प्रहरात) गायले जातात?",
                optionsEn = listOf(
                    "Yaman and Bhupali",
                    "Yaman and Bhimpalasi",
                    "Desh and Durga",
                    "Bageshri and Khamaj"
                ),
                optionsMr = listOf(
                    "यमन आणि भूपाली",
                    "यमन आणि भीमपलासी",
                    "देश आणि दुर्गा",
                    "बागेश्री आणि खमाज"
                ),
                correctIndex = 0,
                explanationEn = "Both Yaman (Kalyan Thaat) and Bhupali (Bilawal Thaat) are 1st Prahar evening raags.",
                explanationMr = "यमन (कल्याण थाट) आणि भूपाली (बिलावल थाट) हे दोन्ही संध्याकाळी (पहिल्या प्रहरात) गायले जातात."
            ),
            q(
                id = "pp_jt_5",
                isMr = isMr,
                promptEn = "Contrast the Jaatis of Bhupali, Desh, and Yaman:",
                promptMr = "भूपाली, देश आणि यमन यांच्या जातींचा अचूक क्रम ओळखा:",
                optionsEn = listOf(
                    "Bhupali: Audav–Audav | Desh: Audav–Sampoorna | Yaman: Shadav–Sampoorna",
                    "Bhupali: Shadav–Sampoorna | Desh: Audav–Audav | Yaman: Sampoorna–Sampoorna",
                    "Bhupali: Audav–Sampoorna | Desh: Shadav–Shadav | Yaman: Audav–Audav",
                    "All three are Sampoorna–Sampoorna"
                ),
                optionsMr = listOf(
                    "भूपाली: औडव–औडव | देश: औडव–संपूर्ण | यमन: षाडव–संपूर्ण",
                    "भूपाली: षाडव–संपूर्ण | देश: औडव–औडव | यमन: संपूर्ण–संपूर्ण",
                    "भूपाली: औडव–संपूर्ण | देश: षाडव–षाडव | यमन: औडव–औडव",
                    "तिन्ही संपूर्ण–संपूर्ण आहेत"
                ),
                correctIndex = 0,
                explanationEn = "Bhupali uses 5+5 notes, Desh uses 5+7 notes, and Yaman (with Pa omitted in Aroh) uses 6+7 notes.",
                explanationMr = "भूपालीत ५+५ स्वर (औडव–औडव), देशमध्ये ५+७ (औडव–संपूर्ण) आणि यमनमध्ये ६+७ स्वर (षाडव–संपूर्ण) असतात."
            ),
            q(
                id = "pp_jt_6",
                isMr = isMr,
                promptEn = "Which of these 8 raags (Yaman + 7 Prarambhik raags) is sung in the Afternoon (3rd Prahar)?",
                promptMr = "यमन आणि ७ प्रारंभिक रागांपैकी दुपारी (तिसऱ्या प्रहरात) गायला जाणारा राग कोणता?",
                optionsEn = listOf("Raag Yaman", "Raag Desh", "Raag Bhimpalasi", "Raag Bageshri"),
                optionsMr = listOf("राग यमन", "राग देश", "राग भीमपलासी", "राग बागेश्री"),
                correctIndex = 2,
                explanationEn = "Raag Bhimpalasi is the sole afternoon raag in this group; Yaman & Bhupali are 1st Prahar and the rest 2nd Prahar.",
                explanationMr = "या समूहात फक्त भीमपलासी दुपारी (तिसऱ्या प्रहरात) गायला जातो."
            ),
            q(
                id = "pp_jt_7",
                isMr = isMr,
                promptEn = "Which raag in this group uses all 7 swaras in both Aroh and Avroh (Sampoorna–Sampoorna)?",
                promptMr = "आरोह आणि अवरोह दोन्हीत सातही स्वर वापरणारा (संपूर्ण–संपूर्ण) राग कोणता?",
                optionsEn = listOf("Raag Yaman", "Raag Kafi", "Raag Khamaj", "Raag Durga"),
                optionsMr = listOf("राग यमन", "राग काफी", "राग खमाज", "राग दुर्गा"),
                correctIndex = 1,
                explanationEn = "Raag Kafi uses all 7 swaras in both Aroh and Avroh. Yaman omits Pa in Aroh, Khamaj omits Re in Aroh, and Durga omits Ga & Ni.",
                explanationMr = "राग काफीची जाती संपूर्ण–संपूर्ण आहे; यमनमध्ये प (आरोह), खमाजमध्ये रे (आरोह) आणि दुर्गामध्ये ग–नि वर्ज्य आहेत."
            ),
            q(
                id = "pp_jt_8",
                isMr = isMr,
                promptEn = "If a student begins an evening concert in the 1st Prahar and then transitions to the 2nd Prahar, which sequence fits?",
                promptMr = "मैफिलीत पहिल्या प्रहरापासून दुसऱ्या प्रहराकडे जाताना रागांचा कोणता क्रम योग्य आहे?",
                optionsEn = listOf(
                    "Bageshri → Bhimpalasi",
                    "Yaman → Bageshri",
                    "Desh → Bhupali",
                    "Khamaj → Yaman"
                ),
                optionsMr = listOf(
                    "बागेश्री → भीमपलासी",
                    "यमन → बागेश्री",
                    "देश → भूपाली",
                    "खमाज → यमन"
                ),
                correctIndex = 1,
                explanationEn = "Yaman belongs to the 1st Prahar of Night (evening), followed naturally by 2nd Prahar raags like Bageshri, Desh, Khamaj, or Durga.",
                explanationMr = "यमन पहिल्या प्रहराचा राग असून त्यानंतर दुसऱ्या प्रहरातील बागेश्री, देश, खमाज किंवा दुर्गा गायला जातो."
            )
        )
    )

    private fun patternsAndPakadQuiz(isMr: Boolean) = PreloadedQuiz(
        id = "quiz_pp_raag_patterns",
        title = "Patterns & Pakad",
        titleMr = "स्वरसंगती व पकड",
        category = PreloadedQuizCategory.PRARAMBHIK_RAAG,
        difficulty = PreloadedQuizDifficulty.FOUNDATION,
        isGuestFree = false,
        levelOrder = 2,
        questions = listOf(
            q(
                id = "pp_sp_1",
                isMr = isMr,
                promptEn = "What is the correct Aroh of Raag Yaman (without Pa)?",
                promptMr = "राग यमनचा योग्य आरोह (प वर्ज्य करून) कोणता आहे?",
                optionsEn = listOf(
                    "S R G M' P D N S'",
                    "N. R G M' D N S'",
                    "N. S G M' D N S'",
                    "S R G m D N S'"
                ),
                optionsMr = listOf(
                    "सा रे ग म॑ प ध नि सां",
                    "नि़ रे ग म॑ ध नि सां",
                    "नि़ सा ग म॑ ध नि सां",
                    "सा रे ग म ध नि सां"
                ),
                correctIndex = 1,
                explanationEn = "Raag Yaman's Aroh begins from lower-octave Shuddha Ni and omits Pa: N. R G M' D N S'.",
                explanationMr = "राग यमनचा आरोह मंद्र शुद्ध नि पासून सुरू होतो व त्यात प वर्ज्य असतो: नि़ रे ग म॑ ध नि सां."
            ),
            q(
                id = "pp_sp_2",
                isMr = isMr,
                promptEn = "Which Pakad belongs to Raag Yaman?",
                promptMr = "खालीलपैकी कोणती पकड राग यमनची आहे?",
                optionsEn = listOf(
                    "N. R G R S, P M' G R S",
                    "G R P G, P G R, G R S D. S",
                    "m P D, m R P, D m R, D., D. S",
                    "g m D n D m, P D m, g, R, S"
                ),
                optionsMr = listOf(
                    "नि़ रे ग रे सा, प म॑ ग रे सा",
                    "ग रे प ग, प ग रे, ग रे सा ध़ सा",
                    "म प ध, म रे प, ध म रे, ध़, ध़ सा",
                    "ग॒ म ध नि॒ ध म, प ध म, ग॒, रे, सा"
                ),
                correctIndex = 0,
                explanationEn = "'N. R G R S, P M' G R S' is the characteristic Pakad of Raag Yaman featuring lower Shuddha Ni and Teevra Ma.",
                explanationMr = "'नि़ रे ग रे सा, प म॑ ग रे सा' ही मंद्र शुद्ध नि व तीव्र म असलेली राग यमनची पकड आहे."
            ),
            q(
                id = "pp_sp_3",
                isMr = isMr,
                promptEn = "Which raag starts its Aroh from lower SHUDDHA Ni (N.) rather than lower Komal Ni?",
                promptMr = "मंद्र कोमल नि ऐवजी मंद्र शुद्ध नि (नि़) पासून आरोह सुरू होणारा राग कोणता?",
                optionsEn = listOf("Raag Bageshri", "Raag Bhimpalasi", "Raag Yaman", "Raag Kafi"),
                optionsMr = listOf("राग बागेश्री", "राग भीमपलासी", "राग यमन", "राग काफी"),
                correctIndex = 2,
                explanationEn = "Yaman (and Desh) starts its Aroh from lower Shuddha Ni (N.), whereas Bageshri and Bhimpalasi start from lower Komal Ni (n.).",
                explanationMr = "यमन (आणि देश) चा आरोह मंद्र शुद्ध नि पासून सुरू होतो, तर बागेश्री व भीमपलासीचा मंद्र कोमल नि पासून."
            ),
            q(
                id = "pp_sp_4",
                isMr = isMr,
                promptEn = "Which raag's Pakad is 'R m P n D P, D m G R, P m G R, G, N., S'?",
                promptMr = "'रे म प नि॒ ध प, ध म ग रे, प म ग रे, ग, नि़, सा' ही पकड कोणत्या रागाची आहे?",
                optionsEn = listOf("Raag Yaman", "Raag Khamaj", "Raag Desh", "Raag Bhimpalasi"),
                optionsMr = listOf("राग यमन", "राग खमाज", "राग देश", "राग भीमपलासी"),
                correctIndex = 2,
                explanationEn = "Raag Desh moves through 'R m P n D P' and resolves with 'G, N., S'.",
                explanationMr = "राग देशमध्ये 'रे म प नि॒ ध प' आणि अखेरीस 'ग, नि़, सा' ही संगती येते."
            ),
            q(
                id = "pp_sp_5",
                isMr = isMr,
                promptEn = "What is the Pakad of Raag Khamaj?",
                promptMr = "राग खमाजची पकड कोणती आहे?",
                optionsEn = listOf(
                    "G m P D n D P D, G P m G, R S",
                    "N. R G R S, P M' G R S",
                    "g m D n D m, P D m, g, R, S",
                    "G R P G, P G R, G R S D. S"
                ),
                optionsMr = listOf(
                    "ग म प ध नि॒ ध प ध, ग प म ग, रे सा",
                    "नि़ रे ग रे सा, प म॑ ग रे सा",
                    "ग॒ म ध नि॒ ध म, प ध म, ग॒, रे, सा",
                    "ग रे प ग, प ग रे, ग रे सा ध़ सा"
                ),
                correctIndex = 0,
                explanationEn = "Raag Khamaj uses Shuddha Ga with Komal Ni around Dha–Pa–Dha: G m P D n D P D, G P m G, R S.",
                explanationMr = "राग खमाजची पकड 'ग म प ध नि॒ ध प ध, ग प म ग, रे सा' ही आहे."
            ),
            q(
                id = "pp_sp_6",
                isMr = isMr,
                promptEn = "Which three raags include the lower-octave glide back to Sa ('D. S' or 'N. S') in their Pakad?",
                promptMr = "खालीलपैकी कोणत्या तीन रागांच्या पकडीत मंद्र ध किंवा नि वरून सा वर येणारी स्वरसंगती आहे?",
                optionsEn = listOf(
                    "Bhupali, Durga, Desh",
                    "Bhimpalasi, Kafi, Khamaj",
                    "Bageshri, Bhimpalasi, Kafi",
                    "Durga, Kafi, Khamaj"
                ),
                optionsMr = listOf(
                    "भूपाली, दुर्गा, देश",
                    "भीमपलासी, काफी, खमाज",
                    "बागेश्री, भीमपलासी, काफी",
                    "दुर्गा, काफी, खमाज"
                ),
                correctIndex = 0,
                explanationEn = "Bhupali (G R S D. S) and Durga (D m R, D., D. S) use D. S, while Desh resolves with G, N., S.",
                explanationMr = "भूपाली आणि दुर्गाच्या पकडीत 'ध़ सा' तर देशच्या पकडीत 'नि़ सा' ही मंद्र स्वरांची संगती येते."
            ),
            q(
                id = "pp_sp_7",
                isMr = isMr,
                promptEn = "Identify the raag from its Avroh: 'S' n D m, P D m, g R S'",
                promptMr = "'सां नि॒ ध म, प ध म, ग॒ रे सा' या अवरोहावरून राग ओळखा:",
                optionsEn = listOf("Raag Bhimpalasi", "Raag Bageshri", "Raag Yaman", "Raag Kafi"),
                optionsMr = listOf("राग भीमपलासी", "राग बागेश्री", "राग यमन", "राग काफी"),
                correctIndex = 1,
                explanationEn = "In Bageshri's Avroh, Pa is skipped on the descent from Dha to Ma (S' n D m), then touched briefly via P D m before g R S.",
                explanationMr = "बागेश्रीच्या अवरोहात ध वरून थेट म वर येताना 'प ध म, ग॒ रे सा' अशी वक्र चाल असते."
            ),
            q(
                id = "pp_sp_8",
                isMr = isMr,
                promptEn = "Why does Raag Yaman's Avroh ('S' N D P M' G R S') include Pa even though its Aroh omits Pa?",
                promptMr = "राग यमनच्या आरोहात प वर्ज्य असूनही अवरोहात प का घेतला जातो?",
                optionsEn = listOf(
                    "Because Yaman uses Komal Pa in descent",
                    "Because Pa is omitted only in Aroh (making Yaman Shadav–Sampoorna)",
                    "Because Yaman is Audav–Audav",
                    "Because Pa is the Vadi swara"
                ),
                optionsMr = listOf(
                    "कारण अवरोहात कोमल प लागतो",
                    "कारण प फक्त आरोहात वर्ज्य आहे (यमनची जाती षाडव–संपूर्ण आहे)",
                    "कारण यमन औडव–औडव आहे",
                    "कारण प वादी स्वर आहे"
                ),
                correctIndex = 1,
                explanationEn = "In Yaman's N. R G M' D N S' Aroh, Pa is skipped, but in Avroh and Pakad (S' N D P M' G R S; P M' G R S), Pa is clearly sung.",
                explanationMr = "यमनच्या आरोहात प वर्ज्य असला तरी अवरोहात आणि पकडीत (प म॑ ग रे सा) प स्पष्टपणे वापरला जातो."
            )
        )
    )
}
