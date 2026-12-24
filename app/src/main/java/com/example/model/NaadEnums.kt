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
    MR("MR", "मरा", "मराठी");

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

enum class SaTonic(val label: String, val midiNote: Int, val labelMr: String) {
    C("C · Safed 1", 60, "C · सफेद १"),
    C_SHARP("C# · Kali 1", 61, "C# · काळी १"),
    D("D · Safed 2", 62, "D · सफेद २"),
    D_SHARP("D# · Kali 2", 63, "D# · काळी २"),
    E("E · Safed 3", 64, "E · सफेद ३"),
    F("F · Safed 4", 65, "F · सफेद ४"),
    F_SHARP("F# · Kali 3", 66, "F# · काळी ३"),
    G("G · Safed 5", 67, "G · सफेद ५"),
    G_SHARP("G# · Kali 4", 68, "G# · काळी ४"),
    A("A · Safed 6", 69, "A · सफेद ६"),
    A_SHARP("A# · Kali 5", 70, "A# · काळी ५"),
    B("B · Safed 7", 71, "B · सफेद ७");

    companion object {
        fun fromName(raw: String): SaTonic =
            entries.firstOrNull { it.name == raw } ?: C
    }
}
