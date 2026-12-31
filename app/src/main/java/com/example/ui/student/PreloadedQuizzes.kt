package com.example.ui.student

enum class PreloadedQuizCategory(val id: String, val labelEn: String, val labelMr: String) {
    ALL("ALL", "Mixed", "मिश्र"),
    TAAL("TAAL", "Taal", "ताल"),
    PRARAMBHIK_RAAG("PRARAMBHIK_RAAG", "Raag Information", "राग माहिती"),
    RAAG_RECOGNITION("RAAG_RECOGNITION", "Raag recognition", "राग ओळख"),
    RAAG_TAAL_INFO("RAAG_TAAL_INFO", "Raag & Taal info", "राग आणि ताल"),
    CONCEPTS("CONCEPTS", "Concepts", "संकल्पना"),
    HISTORY("HISTORY", "History", "इतिहास"),
    MUSIC_NOTATION("MUSIC_NOTATION", "Music Notation", "स्वरलिपी")
}

enum class PreloadedQuizDifficulty(val id: String, val labelEn: String, val labelMr: String, val maxLevel: Int) {
    FOUNDATION("FOUNDATION", "Foundation", "मूलभूत", 2),
    INTERMEDIATE("INTERMEDIATE", "Intermediate", "मध्यम", 4),
    EXAM_READINESS("EXAM_READINESS", "Exam readiness", "परीक्षा सज्जता", 7)
}

data class PreloadedQuizQuestion(
    val id: String,
    val category: PreloadedQuizCategory,
    val difficulty: PreloadedQuizDifficulty,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PreloadedQuiz(
    val id: String,
    val title: String,
    val titleMr: String,
    val category: PreloadedQuizCategory,
    val difficulty: PreloadedQuizDifficulty,
    val questions: List<PreloadedQuizQuestion>,
    val isGuestFree: Boolean = false,
    val levelOrder: Int = 1
)

object PreloadedQuizzesCatalog {
    val allQuestions: List<PreloadedQuizQuestion> = listOf(
        // --- RAAG RECOGNITION ---
        PreloadedQuizQuestion(
            id = "rr_1",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Which raag uses the characteristic phrase 'Ni Re Ga Re, Sa' with Teevra Ma?",
            options = listOf("Yaman", "Bhoopali", "Bilawal", "Durga"),
            correctIndex = 0,
            explanation = "Raag Yaman belongs to Kalyan Thaat and prominently features Teevra Ma and the Ni–Re–Ga phrase."
        ),
        PreloadedQuizQuestion(
            id = "rr_2",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Which pentatonic raag uses 'Sa Re Ga Pa Dha Ṡa' with both Ma and Ni omitted?",
            options = listOf("Yaman", "Bhoopali", "Kafi", "Bhairav"),
            correctIndex = 1,
            explanation = "Bhoopali is an Audav–Audav raag (Sa Re Ga Pa Dha) skipping Ma and Ni completely."
        ),
        PreloadedQuizQuestion(
            id = "rr_3",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Which early-morning raag features gentle oscillations on Komal Re and Komal Dha?",
            options = listOf("Khamaj", "Bhimpalasi", "Bhairav", "Bageshree"),
            correctIndex = 2,
            explanation = "Raag Bhairav is a revered Sandhiprakash morning raag known for its slow Andolan on Komal Re and Komal Dha."
        ),
        PreloadedQuizQuestion(
            id = "rr_4",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "Which raag uses Komal Ga and Komal Ni, ascending as 'Ṇi Sa Ga Ma Pa Ni Ṡa'?",
            options = listOf("Bhimpalasi", "Bhoopali", "Bhairav", "Yaman"),
            correctIndex = 0,
            explanation = "Bhimpalasi (Kafi Thaat) omits Re and Dha in Aaroh, giving the signature Ṇi–Sa–Ga–Ma–Pa contour."
        ),
        PreloadedQuizQuestion(
            id = "rr_5",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "Which evening raag omits Pa completely and highlights 'Ga Ma Dha Ni Ṡa'?",
            options = listOf("Durga", "Bageshree", "Des", "Kedar"),
            correctIndex = 1,
            explanation = "Bageshree (Kafi Thaat) omits Re and Pa in Aaroh and centers warmly around Madhyam (Ma)."
        ),
        PreloadedQuizQuestion(
            id = "rr_6",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.EXAM_READINESS,
            prompt = "Which Thaat uses Komal Re, Komal Ga, Komal Dha, and Teevra Ma together?",
            options = listOf("Todi", "Bhairavi", "Purvi", "Marwa"),
            correctIndex = 0,
            explanation = "Miyan ki Todi / Todi Thaat combines Komal Re, Ga, Dha with Teevra Ma and Shuddha Ni."
        ),

        // --- RAAG & TAAL INFO ---
        PreloadedQuizQuestion(
            id = "rt_1",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "How many matras (beats) are in Teental?",
            options = listOf("8", "12", "14", "16"),
            correctIndex = 3,
            explanation = "Teental has 16 matras divided into 4 equal vibhags of 4 beats each."
        ),
        PreloadedQuizQuestion(
            id = "rt_2",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Which taal has 6 matras divided into 2 vibhags of 3 beats?",
            options = listOf("Dadra", "Keherwa", "Rupak", "Jhaptal"),
            correctIndex = 0,
            explanation = "Dadra has 6 matras (3 + 3), with Sam on beat 1 and Khaali on beat 4."
        ),
        PreloadedQuizQuestion(
            id = "rt_3",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "What is the traditional singing time of Raag Bhoopali?",
            options = listOf("First prahar of night", "Early morning", "Midday", "Late afternoon"),
            correctIndex = 0,
            explanation = "Raag Bhoopali is sung in the first prahar of the night (evening, roughly 6–9 PM)."
        ),
        PreloadedQuizQuestion(
            id = "rt_4",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "How many matras are in Jhaptal and what is its vibhag structure?",
            options = listOf("10 (2–3–2–3)", "12 (2–2–2–2–2–2)", "14 (5–2–3–4)", "7 (3–2–2)"),
            correctIndex = 0,
            explanation = "Jhaptal has 10 matras arranged in four vibhags of 2, 3, 2, and 3 beats."
        ),
        PreloadedQuizQuestion(
            id = "rt_5",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "Which 7-matra taal uniquely shows Khaali on matra 1 in common practice?",
            options = listOf("Rupak", "Dadra", "Ektal", "Keherwa"),
            correctIndex = 0,
            explanation = "Rupak (3–2–2) begins with 'Tin Tin Na' and shows Khaali on beat 1."
        ),
        PreloadedQuizQuestion(
            id = "rt_6",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.EXAM_READINESS,
            prompt = "How is Ektal's 12-matra cycle divided into vibhags?",
            options = listOf("4 + 4 + 4", "2 + 2 + 2 + 2 + 2 + 2", "3 + 3 + 3 + 3", "5 + 2 + 5"),
            correctIndex = 1,
            explanation = "Ektal has 6 vibhags of 2 matras each, with 4 taalis and 2 khaalis."
        ),
        PreloadedQuizQuestion(
            id = "rt_7",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.EXAM_READINESS,
            prompt = "How many matras are in Dhamar Taal?",
            options = listOf("10", "12", "14", "16"),
            correctIndex = 2,
            explanation = "Dhamar Taal has 14 matras arranged in 5–2–3–4 vibhags, used for Holi compositions."
        ),

        // --- CONCEPTS ---
        PreloadedQuizQuestion(
            id = "co_1",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "How many Shuddha (natural) swaras are in a Saptak?",
            options = listOf("5", "7", "10", "12"),
            correctIndex = 1,
            explanation = "A Saptak contains 7 Shuddha swaras: Sa, Re, Ga, Ma, Pa, Dha, and Ni."
        ),
        PreloadedQuizQuestion(
            id = "co_2",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Which two swaras are Achal (fixed) and never become Komal or Teevra?",
            options = listOf("Re and Dha", "Ga and Ni", "Sa and Pa", "Ma and Pa"),
            correctIndex = 2,
            explanation = "Sa (Shadja) and Pa (Pancham) are Achal swaras — their pitch stays fixed."
        ),
        PreloadedQuizQuestion(
            id = "co_3",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Which swara has a Teevra (sharp) form in Hindustani classical music?",
            options = listOf("Re", "Ga", "Ma", "Dha"),
            correctIndex = 2,
            explanation = "Only Madhyam (Ma) takes a Teevra form; Re, Ga, Dha, and Ni take Komal forms."
        ),
        PreloadedQuizQuestion(
            id = "co_4",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "What is the most prominent or 'king' swara of a raag called?",
            options = listOf("Samvadi", "Vadi", "Anuvadi", "Vivadi"),
            correctIndex = 1,
            explanation = "The Vadi swara receives the greatest emphasis and defines the raag's mood."
        ),
        PreloadedQuizQuestion(
            id = "co_5",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "A raag with 5 swaras in Aaroh and 7 in Avroh has which Jati?",
            options = listOf("Audav–Sampurna", "Shadav–Audav", "Sampurna–Sampurna", "Audav–Shadav"),
            correctIndex = 0,
            explanation = "Audav = 5 notes, Shadav = 6 notes, and Sampurna = 7 notes."
        ),
        PreloadedQuizQuestion(
            id = "co_6",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.EXAM_READINESS,
            prompt = "Which concept describes gently moving from one raag's shade away and returning clearly?",
            options = listOf("Avirbhav–Tirobhav", "Meend", "Kan Swara", "Arohan"),
            correctIndex = 0,
            explanation = "Tirobhav subtly obscures a raag with an allied shade; Avirbhav restores its true identity."
        ),

        // --- HISTORY ---
        PreloadedQuizQuestion(
            id = "hi_1",
            category = PreloadedQuizCategory.HISTORY,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Who organized Hindustani raags into the 10-Thaat system widely taught today?",
            options = listOf("Pt. Vishnu Narayan Bhatkhande", "Tansen", "Amir Khusrau", "Swami Haridas"),
            correctIndex = 0,
            explanation = "Pt. V. N. Bhatkhande codified the modern 10-Thaat system and accessible notation method."
        ),
        PreloadedQuizQuestion(
            id = "hi_2",
            category = PreloadedQuizCategory.HISTORY,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "Who founded the Akhil Bharatiya Gandharva Mahavidyalaya Mandal syllabus lineage?",
            options = listOf("Pt. Vishnu Digambar Paluskar", "Pt. Ravi Shankar", "Baiju Bawra", "Ustad Allauddin Khan"),
            correctIndex = 0,
            explanation = "Pt. V. D. Paluskar founded Gandharva Mahavidyalaya in 1901 to make classical music accessible to all."
        ),
        PreloadedQuizQuestion(
            id = "hi_3",
            category = PreloadedQuizCategory.HISTORY,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "Which ancient Sanskrit treatise is famous for formulating the Rasa theory and early music?",
            options = listOf("Natya Shastra", "Sangeet Parijat", "Bhavprakash", "Ramayana"),
            correctIndex = 0,
            explanation = "Bharata Muni's Natya Shastra is a foundational source on drama, rasa, and Indian music."
        ),
        PreloadedQuizQuestion(
            id = "hi_4",
            category = PreloadedQuizCategory.HISTORY,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "Who authored the 13th-century treatise 'Sangeet Ratnakar'?",
            options = listOf("Sharngadeva", "Matanga", "Ahobala", "Sarangapani"),
            correctIndex = 0,
            explanation = "Sharngadeva wrote Sangeet Ratnakar, bridging ancient and medieval Indian music traditions."
        ),
        PreloadedQuizQuestion(
            id = "hi_5",
            category = PreloadedQuizCategory.HISTORY,
            difficulty = PreloadedQuizDifficulty.EXAM_READINESS,
            prompt = "Which scholar was known as one of the Navaratnas (nine gems) in Emperor Akbar's court?",
            options = listOf("Miyan Tansen", "Pt. Bhatkhande", "Sadarang", "Adarang"),
            correctIndex = 0,
            explanation = "Miyan Tansen was the legendary Dhrupad maestro in Akbar's royal court."
        ),

        // --- MUSIC NOTATION ---
        PreloadedQuizQuestion(
            id = "mn_1",
            category = PreloadedQuizCategory.MUSIC_NOTATION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "In Bhatkhande notation, what does a horizontal line underneath a swara (e.g., Ṟ) signify?",
            options = listOf("Komal (flat) swara", "Teevra (sharp) swara", "Mandra Saptak", "Taar Saptak"),
            correctIndex = 0,
            explanation = "An underline denotes a Komal swara (Re, Ga, Dha, or Ni lowered by a semitone)."
        ),
        PreloadedQuizQuestion(
            id = "mn_2",
            category = PreloadedQuizCategory.MUSIC_NOTATION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "In Bhatkhande notation, what symbol marks the Sam (first beat of a taal)?",
            options = listOf("×", "0", "2", "|"),
            correctIndex = 0,
            explanation = "'×' denotes Sam, '0' denotes Khaali, and numerals like 2, 3, 4 mark other taalis."
        ),
        PreloadedQuizQuestion(
            id = "mn_3",
            category = PreloadedQuizCategory.MUSIC_NOTATION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            prompt = "What does a dot placed below a swara indicate in Bhatkhande notation?",
            options = listOf("Mandra Saptak (lower octave)", "Taar Saptak (upper octave)", "Komal swara", "Pause / breath"),
            correctIndex = 0,
            explanation = "A dot below marks Mandra Saptak; a dot above marks Taar Saptak."
        ),
        PreloadedQuizQuestion(
            id = "mn_4",
            category = PreloadedQuizCategory.MUSIC_NOTATION,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            prompt = "What does a short vertical line above 'M' (M̍) represent in Bhatkhande notation?",
            options = listOf("Teevra Madhyam", "Komal Madhyam", "Mandra Ma", "Meend on Ma"),
            correctIndex = 0,
            explanation = "Teevra Ma is written with a vertical stroke above the note."
        ),
        PreloadedQuizQuestion(
            id = "mn_5",
            category = PreloadedQuizCategory.MUSIC_NOTATION,
            difficulty = PreloadedQuizDifficulty.EXAM_READINESS,
            prompt = "What does a curved arc drawn over a group of swaras indicate?",
            options = listOf("Meend (smooth glide)", "Khaali beat", "Sam beat", "Rest"),
            correctIndex = 0,
            explanation = "An arc over consecutive notes shows a smooth Meend glide connecting them."
        )
    )

    val quizzes: List<PreloadedQuiz> = listOf(
        PreloadedQuiz(
            id = "quiz_raag_recognition",
            title = "Raag recognition",
            titleMr = "राग ओळख",
            category = PreloadedQuizCategory.RAAG_RECOGNITION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            questions = allQuestions.filter { it.category == PreloadedQuizCategory.RAAG_RECOGNITION },
            isGuestFree = true,
            levelOrder = 1
        ),
        PreloadedQuiz(
            id = "quiz_raag_taal_info",
            title = "Raag & Taal info",
            titleMr = "राग आणि ताल",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            questions = allQuestions.filter { it.category == PreloadedQuizCategory.RAAG_TAAL_INFO },
            levelOrder = 4
        ),
        PreloadedQuiz(
            id = "quiz_concepts",
            title = "Concepts",
            titleMr = "संकल्पना",
            category = PreloadedQuizCategory.CONCEPTS,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            questions = allQuestions.filter { it.category == PreloadedQuizCategory.CONCEPTS },
            levelOrder = 1
        ),
        PreloadedQuiz(
            id = "quiz_history",
            title = "History",
            titleMr = "इतिहास",
            category = PreloadedQuizCategory.HISTORY,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            questions = allQuestions.filter { it.category == PreloadedQuizCategory.HISTORY },
            levelOrder = 1
        ),
        PreloadedQuiz(
            id = "quiz_music_notation",
            title = "Music Notation",
            titleMr = "स्वरलिपी",
            category = PreloadedQuizCategory.MUSIC_NOTATION,
            difficulty = PreloadedQuizDifficulty.FOUNDATION,
            questions = allQuestions.filter { it.category == PreloadedQuizCategory.MUSIC_NOTATION },
            isGuestFree = true,
            levelOrder = 1
        )
    )

    fun buildSession(
        category: PreloadedQuizCategory,
        difficulty: PreloadedQuizDifficulty,
        requestedCount: Int
    ): PreloadedQuiz {
        val inCategory = if (category == PreloadedQuizCategory.ALL) {
            allQuestions
        } else {
            allQuestions.filter { it.category == category }
        }
        val exactMatch = inCategory.filter { it.difficulty == difficulty }
        val sameCatRest = inCategory.filter { it.difficulty != difficulty }
        val others = allQuestions.filter { it !in inCategory }.shuffled()

        val orderedPool = (exactMatch + sameCatRest + others).distinctBy { it.id }
        val selected = orderedPool.take(requestedCount.coerceAtMost(orderedPool.size))
        return PreloadedQuiz(
            id = "preloaded_${category.id}_${difficulty.id}_${selected.size}",
            title = category.labelEn,
            titleMr = category.labelMr,
            category = category,
            difficulty = difficulty,
            questions = selected
        )
    }
}

data class TeacherQuizPayload(
    val category: PreloadedQuizCategory = PreloadedQuizCategory.RAAG_TAAL_INFO,
    val difficulty: PreloadedQuizDifficulty = PreloadedQuizDifficulty.FOUNDATION,
    val questions: List<PreloadedQuizQuestion> = emptyList()
)

object TeacherQuizJsonCodec {
    fun encode(payload: TeacherQuizPayload): String {
        val root = org.json.JSONObject().apply {
            put("category", payload.category.id)
            put("difficulty", payload.difficulty.id)
            val arr = org.json.JSONArray()
            payload.questions.forEachIndexed { idx, q ->
                arr.put(
                    org.json.JSONObject().apply {
                        put("id", q.id.ifBlank { "tq_${idx + 1}" })
                        put("prompt", q.prompt.trim())
                        put("options", org.json.JSONArray(q.options.map { it.trim() }))
                        put("correctIndex", q.correctIndex.coerceIn(0, (q.options.size - 1).coerceAtLeast(0)))
                        put("explanation", q.explanation.trim())
                    }
                )
            }
            put("questions", arr)
        }
        return root.toString()
    }

    fun decode(rawJson: String): TeacherQuizPayload {
        if (rawJson.isBlank()) return TeacherQuizPayload()
        return runCatching {
            val root = org.json.JSONObject(rawJson)
            val catId = root.optString("category", PreloadedQuizCategory.RAAG_TAAL_INFO.id)
            val diffId = root.optString("difficulty", PreloadedQuizDifficulty.FOUNDATION.id)
            val category = PreloadedQuizCategory.entries.firstOrNull { it.id == catId }
                ?: PreloadedQuizCategory.RAAG_TAAL_INFO
            val difficulty = PreloadedQuizDifficulty.entries.firstOrNull { it.id == diffId }
                ?: PreloadedQuizDifficulty.FOUNDATION
            val arr = root.optJSONArray("questions") ?: org.json.JSONArray()
            val questions = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val prompt = obj.optString("prompt").trim()
                    val optArr = obj.optJSONArray("options") ?: continue
                    val options = (0 until optArr.length()).map { idx -> optArr.optString(idx).trim() }
                        .filter { it.isNotBlank() }
                    if (prompt.isBlank() || options.size < 2) continue
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    add(
                        PreloadedQuizQuestion(
                            id = obj.optString("id").ifBlank { "tq_${i + 1}" },
                            category = category,
                            difficulty = difficulty,
                            prompt = prompt,
                            options = options,
                            correctIndex = correctIdx,
                            explanation = obj.optString("explanation").trim()
                        )
                    )
                }
            }
            TeacherQuizPayload(category = category, difficulty = difficulty, questions = questions)
        }.getOrDefault(TeacherQuizPayload())
    }
}

fun com.example.data.local.CurriculumItemEntity.toPreloadedQuiz(): PreloadedQuiz? {
    if (pillar != "QUIZZES" || subType != "TEACHER_QUIZ" || contentStatus != "ACTIVE") return null
    val payload = TeacherQuizJsonCodec.decode(compositionsJson)
    if (payload.questions.isEmpty()) return null
    return PreloadedQuiz(
        id = id,
        title = titleEn.ifBlank { raagOrTopic },
        titleMr = titleMr.ifBlank { titleEn.ifBlank { raagOrTopic } },
        category = payload.category,
        difficulty = payload.difficulty,
        questions = payload.questions,
        isGuestFree = sharingTier == "PUBLIC_APPROVED",
        levelOrder = levelOrder.coerceIn(1, 7)
    )
}

