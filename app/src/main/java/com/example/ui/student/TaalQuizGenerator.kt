package com.example.ui.student

import com.example.audio.NotationParser
import com.example.audio.TaalAccent
import com.example.audio.TaalMatra
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.CurriculumItemEntity
import kotlin.random.Random

/**
 * Generates deterministic, cumulative, curriculum-accurate Taal quizzes directly from the
 * live ABGMV Taal syllabus items (`levelOrder 1..7`).
 *
 * - Each level N quiz draws exclusively from taals introduced in levels `1..N`.
 * - Each quiz guarantees at least 4 questions testing taals introduced at level N itself.
 * - Every MCQ has 4 distinct options and a single unambiguously correct answer.
 * - Uses fixed seeds per quiz/set so saved attempts and answer reviews stay stable.
 */
object TaalQuizGenerator {

    private data class ParsedTaal(
        val id: String,
        val levelOrder: Int,
        val nameEn: String,
        val nameMr: String,
        val matraCount: Int,
        val vibhagSizes: List<Int>,
        val vibhagPattern: String,
        val samBeat: Int?,
        val taaliBeats: List<Int>,
        val khaaliBeats: List<Int>,
        val matras: List<TaalMatra>
    )

    private enum class QuestionKind {
        MATRA_COUNT,
        WHICH_TAAL_MATRA_COUNT,
        VIBHAG_STRUCTURE,
        WHICH_TAAL_VIBHAG,
        TAALI_BEATS,
        KHAALI_BEATS,
        SAM_OR_FIRST_BEAT,
        BOL_ON_MATRA
    }

    private val commonMatraCounts = listOf(4, 6, 7, 8, 9, 10, 12, 14, 16)
    private val commonVibhags = listOf(
        "2+2",
        "3+3",
        "3+2+2",
        "4+4",
        "2+2+2+2",
        "4+2+3",
        "2+3+2+3",
        "2+2+2+2+2",
        "2+2+2+2+2+2",
        "3+4+3+4",
        "5+2+3+4",
        "2+2+2+2+2+2+2",
        "4+4+4+4"
    )
    private val fallbackBolsEn = listOf("Dha", "Dhin", "Tin", "Ta", "Na", "Dhi", "Ti", "Kat", "Tu", "Dhage", "Tirakita")
    private val fallbackBolsMr = listOf("धा", "धिं", "तिं", "ता", "ना", "धी", "ती", "कत", "तू", "धागे", "तिरकिट")

    fun buildQuizzes(
        taals: List<CurriculumItemEntity>,
        levels: List<AbgmvLevelEntity>,
        isMr: Boolean
    ): List<PreloadedQuiz> {
        val parsed = taals
            .filter { it.pillar == "TAALS" && it.taalBolGrid.isNotBlank() }
            .mapNotNull(::parseTaal)
            .sortedWith(compareBy<ParsedTaal> { it.levelOrder }.thenBy { it.matraCount }.thenBy { it.nameEn })

        if (parsed.isEmpty()) return emptyList()

        val activeLevels = parsed.map { it.levelOrder }.distinct().sorted()

        return activeLevels.flatMap { lvl ->
            val difficulty = when {
                lvl <= 2 -> PreloadedQuizDifficulty.FOUNDATION
                lvl <= 4 -> PreloadedQuizDifficulty.INTERMEDIATE
                else -> PreloadedQuizDifficulty.EXAM_READINESS
            }

            listOf(
                buildSingleQuiz(
                    id = "quiz_taal_l${lvl}_s1",
                    title = "Structure",
                    titleMr = "रचना",
                    levelOrder = lvl,
                    difficulty = difficulty,
                    allTaals = parsed,
                    isMr = isMr,
                    isGuestFree = lvl == 1,
                    bolHeavy = false,
                    seed = 1000 + lvl * 31 + 1
                ),
                buildSingleQuiz(
                    id = "quiz_taal_l${lvl}_s2",
                    title = "Theka & Bols",
                    titleMr = "ठेका व बोल",
                    levelOrder = lvl,
                    difficulty = difficulty,
                    allTaals = parsed,
                    isMr = isMr,
                    isGuestFree = lvl == 1,
                    bolHeavy = true,
                    seed = 1000 + lvl * 31 + 2
                )
            )
        }
    }

    private fun parseTaal(item: CurriculumItemEntity): ParsedTaal? {
        val matras = NotationParser.parseTaalGrid(item.taalBolGrid)
        if (matras.isEmpty()) return null

        val vibhags = mutableListOf<MutableList<TaalMatra>>()
        matras.forEachIndexed { idx, matra ->
            val startsNew = idx == 0 ||
                matra.vibhagMarker.isNotBlank() ||
                matra.accentType == TaalAccent.SAM ||
                matra.accentType == TaalAccent.TAALI ||
                matra.accentType == TaalAccent.KHAALI
            if (startsNew) {
                vibhags.add(mutableListOf(matra))
            } else {
                vibhags.last().add(matra)
            }
        }
        val vibhagSizes = vibhags.map { it.size }
        val samBeat = matras.firstOrNull { it.accentType == TaalAccent.SAM }?.matraNumber
        val taaliBeats = matras
            .filter { it.accentType == TaalAccent.SAM || it.accentType == TaalAccent.TAALI }
            .map { it.matraNumber }
        val khaaliBeats = matras
            .filter { it.accentType == TaalAccent.KHAALI }
            .map { it.matraNumber }

        val cleanNameEn = item.titleEn.substringBefore(" —").substringBefore("—").trim().ifBlank { item.raagOrTopic }
        val cleanNameMr = item.titleMr.substringBefore(" —").substringBefore("—").trim().ifBlank { cleanNameEn }

        return ParsedTaal(
            id = item.id,
            levelOrder = item.levelOrder,
            nameEn = cleanNameEn,
            nameMr = cleanNameMr,
            matraCount = if (item.taalBeatsPerCycle > 0) item.taalBeatsPerCycle else matras.size,
            vibhagSizes = vibhagSizes,
            vibhagPattern = vibhagSizes.joinToString("+"),
            samBeat = samBeat,
            taaliBeats = taaliBeats,
            khaaliBeats = khaaliBeats,
            matras = matras
        )
    }

    private fun buildSingleQuiz(
        id: String,
        title: String,
        titleMr: String,
        levelOrder: Int,
        difficulty: PreloadedQuizDifficulty,
        allTaals: List<ParsedTaal>,
        isMr: Boolean,
        isGuestFree: Boolean,
        bolHeavy: Boolean,
        seed: Int
    ): PreloadedQuiz {
        val rng = Random(seed)
        val ownTaals = allTaals.filter { it.levelOrder == levelOrder }
        val lowerTaals = allTaals.filter { it.levelOrder < levelOrder }
        val cumulativePool = ownTaals + lowerTaals

        val targetTotal = 10
        val minOwnQuestions = if (lowerTaals.isEmpty()) targetTotal else 5
        val targetLowerQuestions = targetTotal - minOwnQuestions

        val usedKeys = mutableSetOf<String>()
        val questions = mutableListOf<PreloadedQuizQuestion>()

        val structureOrder = listOf(
            QuestionKind.MATRA_COUNT,
            QuestionKind.VIBHAG_STRUCTURE,
            QuestionKind.TAALI_BEATS,
            QuestionKind.KHAALI_BEATS,
            QuestionKind.WHICH_TAAL_MATRA_COUNT,
            QuestionKind.WHICH_TAAL_VIBHAG,
            QuestionKind.SAM_OR_FIRST_BEAT,
            QuestionKind.BOL_ON_MATRA
        )
        val bolOrder = listOf(
            QuestionKind.BOL_ON_MATRA,
            QuestionKind.BOL_ON_MATRA,
            QuestionKind.BOL_ON_MATRA,
            QuestionKind.TAALI_BEATS,
            QuestionKind.KHAALI_BEATS,
            QuestionKind.VIBHAG_STRUCTURE,
            QuestionKind.MATRA_COUNT,
            QuestionKind.WHICH_TAAL_VIBHAG,
            QuestionKind.WHICH_TAAL_MATRA_COUNT,
            QuestionKind.SAM_OR_FIRST_BEAT
        )
        val preferredKinds = if (bolHeavy) bolOrder else structureOrder

        fun tryAddFromPool(pool: List<ParsedTaal>, desiredCount: Int, tagPrefix: String) {
            if (pool.isEmpty()) return
            var attempts = 0
            var added = 0
            while (added < desiredCount && attempts < 140) {
                attempts++
                val taal = pool[rng.nextInt(pool.size)]
                val kind = preferredKinds[(added + attempts) % preferredKinds.size]
                val q = generateQuestion(
                    qId = "${id}_${tagPrefix}_${questions.size + 1}",
                    taal = taal,
                    kind = kind,
                    cumulativePool = cumulativePool,
                    difficulty = difficulty,
                    isMr = isMr,
                    rng = rng,
                    usedKeys = usedKeys
                )
                if (q != null) {
                    questions.add(q)
                    added++
                }
            }
        }

        tryAddFromPool(ownTaals, minOwnQuestions, "own")
        if (lowerTaals.isNotEmpty()) {
            tryAddFromPool(lowerTaals, targetLowerQuestions, "rev")
        }
        // Fallback fill from ownTaals if lower pool had fewer unique combinations
        if (questions.size < targetTotal) {
            tryAddFromPool(cumulativePool, targetTotal - questions.size, "mix")
        }
        // Final deterministic bol fill to guarantee 10 questions even for tiny single-taal levels
        var safety = 0
        while (questions.size < targetTotal && safety < 80) {
            safety++
            val taal = cumulativePool[safety % cumulativePool.size]
            val q = generateQuestion(
                qId = "${id}_fill_${questions.size + 1}",
                taal = taal,
                kind = QuestionKind.BOL_ON_MATRA,
                cumulativePool = cumulativePool,
                difficulty = difficulty,
                isMr = isMr,
                rng = rng,
                usedKeys = usedKeys
            )
            if (q != null) questions.add(q)
        }

        questions.shuffle(rng)

        return PreloadedQuiz(
            id = id,
            title = title,
            titleMr = titleMr,
            category = PreloadedQuizCategory.TAAL,
            difficulty = difficulty,
            questions = questions,
            isGuestFree = isGuestFree,
            levelOrder = levelOrder
        )
    }

    private fun generateQuestion(
        qId: String,
        taal: ParsedTaal,
        kind: QuestionKind,
        cumulativePool: List<ParsedTaal>,
        difficulty: PreloadedQuizDifficulty,
        isMr: Boolean,
        rng: Random,
        usedKeys: MutableSet<String>
    ): PreloadedQuizQuestion? {
        val taalName = if (isMr) taal.nameMr else taal.nameEn
        val fmtNum: (Int) -> String = { n -> if (isMr) toDevanagariDigits(n.toString()) else n.toString() }
        val fmtPattern: (String) -> String = { p -> if (isMr) toDevanagariDigits(p) else p }

        return when (kind) {
            QuestionKind.MATRA_COUNT -> {
                val key = "mc_${taal.id}"
                if (!usedKeys.add(key)) return null
                val correct = fmtNum(taal.matraCount)
                val distractors = commonMatraCounts
                    .filter { it != taal.matraCount }
                    .shuffled(rng)
                    .take(3)
                    .map(fmtNum)
                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "$taalName तालात एकूण किती मात्रा असतात?"
                    } else {
                        "How many matras does $taalName have?"
                    },
                    correctOption = correct,
                    distractors = distractors,
                    explanation = if (isMr) {
                        "$taalName मध्ये ${fmtNum(taal.matraCount)} मात्रा आणि ${fmtNum(taal.vibhagSizes.size)} विभाग (${fmtPattern(taal.vibhagPattern)}) असतात."
                    } else {
                        "$taalName has ${taal.matraCount} matras arranged in ${taal.vibhagSizes.size} vibhags (${taal.vibhagPattern})."
                    },
                    rng = rng
                )
            }

            QuestionKind.WHICH_TAAL_MATRA_COUNT -> {
                val sameCountInPool = cumulativePool.count { it.matraCount == taal.matraCount }
                if (sameCountInPool > 1) return null
                val key = "wmc_${taal.matraCount}"
                if (!usedKeys.add(key)) return null
                val distractors = cumulativePool
                    .filter { it.matraCount != taal.matraCount }
                    .map { if (isMr) it.nameMr else it.nameEn }
                    .distinct()
                    .filter { it != taalName }
                    .shuffled(rng)
                    .take(3)
                if (distractors.size < 3) return null
                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "खालीलपैकी कोणत्या तालात ${fmtNum(taal.matraCount)} मात्रा आहेत?"
                    } else {
                        "Which taal has ${taal.matraCount} matras?"
                    },
                    correctOption = taalName,
                    distractors = distractors,
                    explanation = if (isMr) {
                        "$taalName मध्ये ${fmtNum(taal.matraCount)} मात्रा (${fmtPattern(taal.vibhagPattern)}) असतात."
                    } else {
                        "$taalName has ${taal.matraCount} matras (${taal.vibhagPattern})."
                    },
                    rng = rng
                )
            }

            QuestionKind.VIBHAG_STRUCTURE -> {
                val key = "vs_${taal.id}"
                if (!usedKeys.add(key)) return null
                val correct = fmtPattern(taal.vibhagPattern)
                val distractors = commonVibhags
                    .filter { it != taal.vibhagPattern }
                    .shuffled(rng)
                    .take(3)
                    .map(fmtPattern)
                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "$taalName तालाची विभाग रचना कोणती आहे?"
                    } else {
                        "What is the vibhag (division) structure of $taalName?"
                    },
                    correctOption = correct,
                    distractors = distractors,
                    explanation = if (isMr) {
                        "$taalName चे ${fmtNum(taal.vibhagSizes.size)} विभाग ${fmtPattern(taal.vibhagPattern)} असे असतात."
                    } else {
                        "$taalName is divided into ${taal.vibhagSizes.size} vibhags: ${taal.vibhagPattern}."
                    },
                    rng = rng
                )
            }

            QuestionKind.WHICH_TAAL_VIBHAG -> {
                val samePatternInPool = cumulativePool.count { it.vibhagPattern == taal.vibhagPattern }
                if (samePatternInPool > 1) return null
                val key = "wv_${taal.vibhagPattern}"
                if (!usedKeys.add(key)) return null
                val distractors = cumulativePool
                    .filter { it.vibhagPattern != taal.vibhagPattern }
                    .map { if (isMr) it.nameMr else it.nameEn }
                    .distinct()
                    .filter { it != taalName }
                    .shuffled(rng)
                    .take(3)
                if (distractors.size < 3) return null
                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "कोणत्या तालाची विभाग रचना ${fmtPattern(taal.vibhagPattern)} आहे?"
                    } else {
                        "Which taal has the vibhag structure ${taal.vibhagPattern}?"
                    },
                    correctOption = taalName,
                    distractors = distractors,
                    explanation = if (isMr) {
                        "$taalName (${fmtNum(taal.matraCount)} मात्रा) ची विभाग रचना ${fmtPattern(taal.vibhagPattern)} आहे."
                    } else {
                        "$taalName (${taal.matraCount} matras) has the vibhag structure ${taal.vibhagPattern}."
                    },
                    rng = rng
                )
            }

            QuestionKind.TAALI_BEATS -> {
                if (taal.taaliBeats.isEmpty()) return null
                val key = "tb_${taal.id}"
                if (!usedKeys.add(key)) return null
                val correct = formatBeatList(taal.taaliBeats, isMr)
                val distractors = mutableSetOf<String>()
                var tries = 0
                while (distractors.size < 3 && tries < 60) {
                    tries++
                    val candidateCount = taal.taaliBeats.size.coerceAtLeast(1)
                    val fakeBeats = (1..taal.matraCount)
                        .shuffled(rng)
                        .take(candidateCount)
                        .sorted()
                    val formatted = formatBeatList(fakeBeats, isMr)
                    if (formatted != correct) distractors.add(formatted)
                }
                if (distractors.size < 3) return null
                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "$taalName तालात कोणत्या मात्रांवर टाळी (समसह) येते?"
                    } else {
                        "Which matras of $taalName carry a Taali (clap, including Sam)?"
                    },
                    correctOption = correct,
                    distractors = distractors.toList(),
                    explanation = if (isMr) {
                        val khaaliText = if (taal.khaaliBeats.isEmpty()) "खाली नाही" else "खाली ${formatBeatList(taal.khaaliBeats, true)} वर"
                        "$taalName मध्ये टाळी $correct मात्रेवर आणि $khaaliText असते."
                    } else {
                        val khaaliText = if (taal.khaaliBeats.isEmpty()) "no Khaali" else "Khaali on ${formatBeatList(taal.khaaliBeats, false)}"
                        "$taalName carries Taali on $correct and has $khaaliText."
                    },
                    rng = rng
                )
            }

            QuestionKind.KHAALI_BEATS -> {
                val key = "kb_${taal.id}"
                if (!usedKeys.add(key)) return null
                val noneLabel = if (isMr) "खाली नाही" else "No Khaali"
                val correct = if (taal.khaaliBeats.isEmpty()) noneLabel else formatBeatList(taal.khaaliBeats, isMr)
                val distractors = mutableSetOf<String>()
                if (taal.khaaliBeats.isNotEmpty() && rng.nextBoolean()) {
                    distractors.add(noneLabel)
                }
                var tries = 0
                while (distractors.size < 3 && tries < 60) {
                    tries++
                    val count = taal.khaaliBeats.size.coerceAtLeast(1)
                    val fakeBeats = (1..taal.matraCount)
                        .shuffled(rng)
                        .take(count)
                        .sorted()
                    val formatted = formatBeatList(fakeBeats, isMr)
                    if (formatted != correct) distractors.add(formatted)
                }
                if (distractors.size < 3) return null
                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "$taalName तालात कोणत्या मात्रेवर खाली असते?"
                    } else {
                        "Which matra(s) carry Khaali in $taalName?"
                    },
                    correctOption = correct,
                    distractors = distractors.toList(),
                    explanation = if (taal.khaaliBeats.isEmpty()) {
                        if (isMr) "$taalName तालात खाली नसते; सर्व विभाग टाळीने दर्शवले जातात." else "$taalName has no Khaali; every vibhag starts with a Taali."
                    } else {
                        if (isMr) "$taalName तालात खाली $correct वर येते." else "In $taalName, Khaali falls on $correct."
                    },
                    rng = rng
                )
            }

            QuestionKind.SAM_OR_FIRST_BEAT -> {
                val key = "sam_${taal.id}"
                if (!usedKeys.add(key)) return null
                val firstIsKhaali = taal.samBeat == null && taal.khaaliBeats.contains(1)
                val correct: String
                val prompt: String
                val explanation: String
                val distractors: List<String>

                if (firstIsKhaali) {
                    correct = if (isMr) "खाली (०)" else "Khaali (0)"
                    prompt = if (isMr) {
                        "$taalName तालाची पहिली मात्रा कशाने दर्शवली जाते?"
                    } else {
                        "How is the 1st matra of $taalName uniquely marked?"
                    }
                    explanation = if (isMr) {
                        "$taalName ची सुरुवात 'तिं' बोलाने आणि खाली (०) ने होते; टाळी ४ व ६ वर असते."
                    } else {
                        "$taalName uniquely begins with Khaali (0) on beat 1, with Taali on beats 4 and 6."
                    }
                    distractors = if (isMr) {
                        listOf("दुसरी टाळी (२)", "तिसरी टाळी (३)", "चौथी टाळी (४)")
                    } else {
                        listOf("2nd Taali (2)", "3rd Taali (3)", "4th Taali (4)")
                    }
                } else {
                    val sam = taal.samBeat ?: 1
                    correct = fmtNum(sam)
                    prompt = if (isMr) {
                        "$taalName तालात सम (×) कोणत्या मात्रेवर असतो?"
                    } else {
                        "Which matra is Sam (×) in $taalName?"
                    }
                    explanation = if (isMr) {
                        "$taalName तालाचा सम नेहमी मात्रे ${fmtNum(sam)} वर असतो."
                    } else {
                        "Sam (×) in $taalName falls on matra $sam."
                    }
                    distractors = (2..taal.matraCount.coerceAtLeast(5))
                        .filter { it != sam }
                        .shuffled(rng)
                        .take(3)
                        .map(fmtNum)
                }

                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = prompt,
                    correctOption = correct,
                    distractors = distractors,
                    explanation = explanation,
                    rng = rng
                )
            }

            QuestionKind.BOL_ON_MATRA -> {
                val eligible = taal.matras.filter { m ->
                    val rom = m.bolRoman.trim()
                    val dev = m.bolDevanagari.trim()
                    rom.isNotEmpty() && rom != "—" && rom != "-" && rom != "ऽ" &&
                        dev.isNotEmpty() && dev != "—" && dev != "-" && dev != "ऽ"
                }
                if (eligible.isEmpty()) return null
                val chosen = eligible[rng.nextInt(eligible.size)]
                val key = "bol_${taal.id}_${chosen.matraNumber}"
                if (!usedKeys.add(key)) return null

                val correct = if (isMr) chosen.bolDevanagari.trim() else chosen.bolRoman.trim()
                val sameTaalPool = eligible
                    .map { if (isMr) it.bolDevanagari.trim() else it.bolRoman.trim() }
                    .distinct()
                    .filter { !it.equals(correct, ignoreCase = true) }
                val fallback = (if (isMr) fallbackBolsMr else fallbackBolsEn)
                    .filter { !it.equals(correct, ignoreCase = true) && it !in sameTaalPool }
                val distractors = (sameTaalPool.shuffled(rng) + fallback.shuffled(rng))
                    .distinctBy { it.lowercase() }
                    .take(3)
                if (distractors.size < 3) return null

                val thekaSummary = taal.matras.joinToString(" – ") {
                    if (isMr) it.bolDevanagari else it.bolRoman
                }

                buildMcq(
                    id = qId,
                    difficulty = difficulty,
                    prompt = if (isMr) {
                        "$taalName तालात ${fmtNum(chosen.matraNumber)} व्या मात्रेवर कोणता बोल येतो?"
                    } else {
                        "What bol falls on matra ${chosen.matraNumber} of $taalName?"
                    },
                    correctOption = correct,
                    distractors = distractors,
                    explanation = if (isMr) {
                        "$taalName ठेका: $thekaSummary"
                    } else {
                        "$taalName theka: $thekaSummary"
                    },
                    rng = rng
                )
            }
        }
    }

    private fun buildMcq(
        id: String,
        difficulty: PreloadedQuizDifficulty,
        prompt: String,
        correctOption: String,
        distractors: List<String>,
        explanation: String,
        rng: Random
    ): PreloadedQuizQuestion? {
        val uniqueDistractors = distractors
            .filter { !it.equals(correctOption, ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .take(3)
        if (uniqueDistractors.size < 3) return null
        val options = (uniqueDistractors + correctOption).shuffled(rng)
        val correctIdx = options.indexOf(correctOption)
        if (correctIdx !in 0..3) return null
        return PreloadedQuizQuestion(
            id = id,
            category = PreloadedQuizCategory.TAAL,
            difficulty = difficulty,
            prompt = prompt,
            options = options,
            correctIndex = correctIdx,
            explanation = explanation
        )
    }

    private fun formatBeatList(beats: List<Int>, isMr: Boolean): String {
        val fmt: (Int) -> String = { if (isMr) toDevanagariDigits(it.toString()) else it.toString() }
        return when (beats.size) {
            0 -> if (isMr) "नाही" else "None"
            1 -> fmt(beats[0])
            2 -> if (isMr) "${fmt(beats[0])} आणि ${fmt(beats[1])}" else "${fmt(beats[0])} and ${fmt(beats[1])}"
            else -> {
                val head = beats.dropLast(1).joinToString(", ", transform = fmt)
                val last = fmt(beats.last())
                if (isMr) "$head आणि $last" else "$head and $last"
            }
        }
    }
}
