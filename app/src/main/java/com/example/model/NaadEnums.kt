package com.example.model

enum class UserRole(val labelEn: String, val labelMr: String) {
    STUDENT("Student", "विद्यार्थी"),
    TEACHER("Teacher", "गुरु / शिक्षक"),
    PARENT("Parent (Read-Only)", "पालक (केवळ वाचन)"),
    ADMIN("Curriculum Admin", "अभ्यासक्रम प्रशासक")
}
enum class NaadThemePalette(val labelEn: String, val labelMr: String) {
    ROYAL_PURPLE_GOLD("Royal Purple & Gold", "राजेशाही जांभळा आणि सोनेरी"),
    ARCHIVAL_SINDOOR("Peacock Teal & Sunburst", "मोरपंखी आणि सोनपिवळा"),
    RAGA_DAWN("Morning Saffron & Sky", "केशरी आणि आकाश"),
    INDIGO_BRASS("Royal Blue & Marigold", "राजेशाही निळा आणि झेंडू")
}
enum class NaadLanguage(val code: String, val shortLabel: String, val nativeLabel: String) {
    EN("EN", "EN", "English"),
    MR("MR", "मराठी", "मराठी");

    companion object {
        fun fromName(raw: String?): NaadLanguage = when (raw?.uppercase()) {
            "MR", "HI" -> MR
            else -> EN
        }
    }
}

enum class StudyPillar(val order: Int) {
    RAAG(1),
    THEORY(2),
    TAALS(3),
    CHARTS(4),
    QUIZZES(5)
}

enum class HomeworkStatus {
    ASSIGNED,
    SUBMITTED,
    REVIEWED
}

enum class SharingTier {
    OFFICIAL,
    TO_BE_VERIFIED,
    ONLY_ME,
    GROUP,
    PUBLIC_PENDING,
    PUBLIC_APPROVED
}

enum class AssessmentOrigin {
    TEACHER_ASSESSMENT,
    PRACTICE_QUIZ,
    OFFICIAL_ABGMV_RECORD
}

enum class QuizCategory(val labelEn: String, val labelMr: String) {
    RAAG_RECOGNITION("Raag Recognition", "राग ओळख"),
    RAAG_TAAL_INFO("Raag & Taal Info", "राग आणि ताल माहिती"),
    CONCEPTS("Concepts", "संकल्पना"),
    HISTORY("History", "इतिहास"),
    MUSIC_NOTATION("Music Notation", "स्वरलिपी")
}

enum class QuizDifficulty(val labelEn: String, val labelMr: String) {
    FOUNDATION("Foundation", "प्राथमिक"),
    INTERMEDIATE("Intermediate", "मध्यम"),
    ADVANCED("Exam Readiness", "विशारद स्तर")
}

enum class SaTonic(val label: String, val midiNote: Int, val labelMr: String, val firestoreSymbol: String) {
    C("C · Safed 1", 60, "C · सफेद १", "C"),
    C_SHARP("C# · Kali 1", 61, "C# · काळी १", "C#"),
    D("D · Safed 2", 62, "D · सफेद २", "D"),
    D_SHARP("D# · Kali 2", 63, "D# · काळी २", "D#"),
    E("E · Safed 3", 64, "E · सफेद ३", "E"),
    F("F · Safed 4", 65, "F · सफेद ४", "F"),
    F_SHARP("F# · Kali 3", 66, "F# · काळी ३", "F#"),
    G("G · Safed 5", 67, "G · सफेद ५", "G"),
    G_SHARP("G# · Kali 4", 68, "G# · काळी ४", "G#"),
    A("A · Safed 6", 69, "A · सफेद ६", "A"),
    A_SHARP("A# · Kali 5", 70, "A# · काळी ५", "A#"),
    B("B · Safed 7", 71, "B · सफेद ७", "B");

    companion object {
        fun fromName(raw: String): SaTonic {
            val clean = raw.trim()
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.firestoreSymbol.equals(clean, ignoreCase = true)
            } ?: G_SHARP
        }
    }
}

/**
 * Hindustani classical music notation systems supported across Naad.
 * Default is [BHATKHANDE]; [PALUSKAR] reflects ABGMV / Pt. V. D. Paluskar conventions.
 */
enum class NotationSystem(
    val labelEn: String,
    val labelMr: String,
    val shortLabelEn: String,
    val shortLabelMr: String
) {
    BHATKHANDE("Bhatkhande", "भातखंडे", "Bhatkhande", "भातखंडे"),
    PALUSKAR("Paluskar", "पलुस्कर", "Paluskar", "पलुस्कर");

    fun label(language: NaadLanguage): String =
        if (language == NaadLanguage.MR) labelMr else labelEn

    fun shortLabel(language: NaadLanguage): String =
        if (language == NaadLanguage.MR) shortLabelMr else shortLabelEn

    companion object {
        fun fromName(raw: String?): NotationSystem =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: BHATKHANDE
    }
}
