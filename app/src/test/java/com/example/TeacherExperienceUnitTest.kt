package com.example

import com.example.auth.AARNA_EMAIL
import com.example.auth.NAAD_GURU_DISPLAY_NAME
import com.example.auth.NAAD_GURU_EMAIL
import com.example.auth.SAANVI_EMAIL
import com.example.auth.SHILPA_EMAIL
import com.example.auth.allowedRolesForEmail
import com.example.auth.defaultDisplayNameForEmail
import com.example.auth.defaultRoleForEmail
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.NaadSeedData
import com.example.data.remote.extractGoogleDriveFolderId
import com.example.data.remote.formatDriveFileSize
import com.example.data.remote.formatDriveModifiedDate
import com.example.data.remote.parseDriveFilesJson
import com.example.model.UserRole
import com.example.ui.components.buildStudentInvitePayload
import com.example.ui.components.generateQrBitmap
import com.example.ui.components.parseStudentInvitePayload
import com.example.ui.student.BandishComposition
import com.example.ui.student.BandishJsonCodec
import com.example.ui.student.BandishLaya
import com.example.ui.student.BhatkhandeAvartan
import com.example.ui.student.BhatkhandeCell
import com.example.ui.student.BhatkhandeSection
import com.example.ui.student.BhatkhandeSwara
import com.example.ui.student.CompositionCategory
import com.example.ui.student.PreloadedQuizCategory
import com.example.ui.student.PreloadedQuizDifficulty
import com.example.ui.student.PreloadedQuizQuestion
import com.example.ui.student.TeacherQuizJsonCodec
import com.example.ui.student.TeacherQuizPayload
import com.example.ui.student.buildBandishesForRaag
import com.example.ui.student.compositionCategory
import com.example.ui.student.resolveEffectiveRoutine
import com.example.ui.student.toPreloadedQuiz
import com.example.ui.teacher.buildWhatsAppHomeworkMessage
import com.example.ui.teacher.buildWhatsAppNotationMessage
import com.example.ui.teacher.buildWhatsAppPracticePlanMessage
import com.example.ui.teacher.buildWhatsAppRecordingMessage
import com.example.ui.teacher.buildWhatsAppTeacherQuizMessage
import com.example.ui.teacher.buildWhatsAppWeeklyPlanMessage
import com.example.ui.teacher.inferShareMimeType
import com.example.ui.teacher.swaraSequenceToAvartans
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TeacherExperienceUnitTest {

    private fun sampleRaag(
        id: String = "raag_yaman_l1",
        name: String = "Raag Yaman"
    ) = CurriculumItemEntity(
        id = id,
        levelOrder = 1,
        pillar = "RAAG",
        subType = "RAAG_COMPLETE",
        raagOrTopic = name,
        thaatOrGroup = "Kalyan Thaat",
        sourceId = "",
        sourceCitation = "ABGMV",
        titleEn = name,
        titleHi = name,
        titleMr = name,
        bodyEn = "Kalyan Thaat",
        bodyHi = "Kalyan Thaat",
        bodyMr = "Kalyan Thaat",
        arohTokens = "नि़|N.|-1;रे|R|2;ग|G|4;म'|M'|6;ध|D|9;नि|N|11;सा'|S'|12",
        avrohTokens = "सा'|S'|12;नि|N|11;ध|D|9;प|P|7;म'|M'|6;ग|G|4;रे|R|2;सा|S|0",
        pakadTokens = "नि़|N.|-1;रे|R|2;ग|G|4;रे|R|2;सा|S|0",
        sharingTier = "PUBLIC_APPROVED"
    )

    @Test
    fun buildWhatsAppHomeworkMessage_includesRaagArohAvrohAndFeedback_enAndMr() {
        val raag = sampleRaag()
        val msgEn = buildWhatsAppHomeworkMessage(
            studentName = "Shilpa",
            title = "Yaman Alaap & Bandish",
            instructions = "Sing Sthayi slowly in Teental.",
            dueDateIso = "2026-05-01",
            teacherFeedback = "Keep Ni steady.",
            linkedRaag = raag,
            isMr = false
        )
        assertTrue(msgEn.contains("Namaste Shilpa"))
        assertTrue(msgEn.contains("*Assignment:* Yaman Alaap & Bandish"))
        assertTrue(msgEn.contains("Raag: Raag Yaman"))
        assertTrue(msgEn.contains("Aroh: N. R G M' D N S'"))
        assertTrue(msgEn.contains("Avroh: S' N D P M' G R S"))
        assertTrue(msgEn.contains("Pakad: N. R G R S"))
        assertTrue(msgEn.contains("*Guru Feedback:* Keep Ni steady."))

        val msgMr = buildWhatsAppHomeworkMessage(
            studentName = "शिल्पा",
            title = "यमन आलाप व बंदिश",
            instructions = "त्रितालात सावकाश सराव करा.",
            dueDateIso = "2026-05-01",
            teacherFeedback = "",
            linkedRaag = raag,
            isMr = true
        )
        assertTrue(msgMr.contains("नमस्ते शिल्पा"))
        assertTrue(msgMr.contains("*विषय:* यमन आलाप व बंदिश"))
        assertTrue(msgMr.contains("आरोह:"))
        assertTrue(msgMr.contains("अवरोह:"))
        assertTrue(!msgMr.contains("*गुरु अभिप्राय:*"))
    }

    @Test
    fun swaraSequenceToAvartans_groupsBeatsIntoTaalVibhagsAndPadsRemainder() {
        val notes = List(18) {
            BhatkhandeSwara(glyphMr = "सा", glyphEn = "Sa")
        }
        val teentalLines = swaraSequenceToAvartans(notes, "Teental (16 Matras)")
        assertEquals(2, teentalLines.size)
        assertEquals(listOf(4, 4, 4, 4), teentalLines[0].vibhags.map { it.size })
        assertEquals(listOf(4, 4, 4, 4), teentalLines[1].vibhags.map { it.size })
        assertEquals("×", teentalLines[0].vibhags[0][0].taalSign)
        assertTrue(teentalLines[1].vibhags[0][2].notes.first().isSustain)

        val ektaalLines = swaraSequenceToAvartans(notes.take(10), "Ektaal (12 Matras)")
        assertEquals(1, ektaalLines.size)
        assertEquals(listOf(3, 3, 3, 3), ektaalLines[0].vibhags.map { it.size })
    }

    @Test
    fun compositionCategory_recognizesAlaapAndTaan_andDecodesLinkedItemsWithPhoto() {
        val baseComp = BandishComposition(
            id = "teacher_comp",
            title = "Yaman Vistara",
            titleMr = "यमन विस्तार",
            formEn = "Alaap",
            formMr = "आलाप",
            taal = "Teental (16 Matras)",
            laya = "Madhya",
            layaTag = BandishLaya.MADHYA,
            startNoteEn = "Sam (×)",
            startNoteMr = "सम (×)",
            sections = emptyList(),
            photoUri = "/data/user/0/com.example/files/content_photos/yaman_notes.jpg"
        )
        assertEquals(CompositionCategory.ALAAP, baseComp.compositionCategory())
        assertEquals(
            CompositionCategory.TAAN,
            baseComp.copy(formEn = "Sapaat Taan").compositionCategory()
        )
        assertEquals(
            CompositionCategory.SARGAMGEET,
            baseComp.copy(formEn = "Sargamgeet").compositionCategory()
        )
        assertEquals(
            CompositionCategory.DHRUT_KHYAL,
            baseComp.copy(formEn = "Dhrut Khyal").compositionCategory()
        )

        val raag = sampleRaag(id = "raag_yaman_l1", name = "Raag Yaman")
        val customTaan = baseComp.copy(
            id = "teacher_taan_1",
            title = "Yaman 16-Beat Sapaat Taan",
            titleMr = "यमन सपाट तान",
            formEn = "Taan",
            formMr = "तान",
            laya = "Drut",
            layaTag = BandishLaya.DRUT,
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Taan",
                    labelMr = "तान",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    BhatkhandeCell(1, listOf(BhatkhandeSwara("सा", "Sa")), "", "", "×"),
                                    BhatkhandeCell(2, listOf(BhatkhandeSwara("रे", "Re")), "", "", "")
                                )
                            )
                        )
                    )
                )
            )
        )
        val extraItem = CurriculumItemEntity(
            id = "item_teacher_taan_1",
            levelOrder = 1,
            pillar = "RAAG",
            subType = "BANDISH",
            raagOrTopic = raag.raagOrTopic,
            thaatOrGroup = "Bandish",
            sourceId = "${raag.id}:Taan",
            sourceCitation = "Teacher Studio",
            titleEn = customTaan.title,
            titleHi = customTaan.title,
            titleMr = customTaan.titleMr,
            bodyEn = "Sapaat Taan",
            bodyHi = "Sapaat Taan",
            bodyMr = "सपाट तान",
            compositionsJson = BandishJsonCodec.encode(listOf(customTaan)),
            sharingTier = "GROUP",
            photoUri = customTaan.photoUri
        )

        val merged = buildBandishesForRaag(raag, listOf(extraItem), emptyList())
        val decodedTaan = merged.firstOrNull { it.id == "teacher_taan_1" && it.formEn == "Taan" }
        assertTrue(decodedTaan != null)
        assertEquals("/data/user/0/com.example/files/content_photos/yaman_notes.jpg", decodedTaan?.photoUri)
        assertTrue(merged.size > 1)
    }

    @Test
    fun seedRoster_containsOnlyKhopadeStudentsForNaadaguru_andZeroDummyHomework() {
        val students = NaadSeedData.students
        assertEquals(3, students.size)
        assertEquals(
            setOf("shilpa.a.khopade@gmail.com", "aarna.khopade@gmail.com", "saanvi.khopade@gmail.com"),
            students.map { it.email }.toSet()
        )
        assertTrue(students.all { it.teacherEmail == "naadaguru@gmail.com" })
        assertTrue(students.all { it.groupName.isEmpty() })
        assertTrue(NaadSeedData.buildSeedHomework(0L).isEmpty())
        assertTrue(NaadSeedData.buildSeedLogs(0L).isEmpty())
        assertTrue(NaadSeedData.assessments.isEmpty())
    }

    @Test
    fun seedPracticePlans_preloadedForAll7Levels_andResolvedByLevel() {
        val levelRoutines = NaadSeedData.routines.filter { it.scope == "LEVEL" }
        val levelsCovered = levelRoutines.map { it.targetId }.toSet()
        assertEquals((1..7).map { "level_$it" }.toSet(), levelsCovered)
        assertEquals(49, levelRoutines.size)

        val resolvedL3 = resolveEffectiveRoutine(
            routines = NaadSeedData.routines,
            studentId = "stu_aarna",
            groupName = "Naadaguru Batch",
            dayOfWeek = 2,
            levelOrder = 3
        )
        assertEquals("LEVEL", resolvedL3?.scope)
        assertEquals("level_3", resolvedL3?.targetId)
    }

    @Test
    fun whatsappContentShare_formatsNotationAndRecordingMessagesCleanly() {
        val comp = BandishComposition(
            id = "c1",
            title = "Bhopali Sapaat Taan",
            titleMr = "भूपाली सपाट तान",
            formEn = "Taan",
            formMr = "तान",
            taal = "Teental (16 Matras)",
            laya = "Drut",
            sections = listOf(
                BhatkhandeSection(
                    labelEn = "Taan",
                    labelMr = "तान",
                    avartans = listOf(
                        BhatkhandeAvartan(
                            listOf(
                                listOf(
                                    BhatkhandeCell(1, listOf(BhatkhandeSwara("सा", "Sa")), "", "", "×"),
                                    BhatkhandeCell(2, listOf(BhatkhandeSwara("रे", "Re")), "", "", "")
                                )
                            )
                        )
                    )
                )
            )
        )
        val msg = buildWhatsAppNotationMessage(
            title = comp.title,
            raagName = "Raag Bhupali",
            formLabel = "Taan",
            taal = comp.taal,
            laya = comp.laya,
            lyrics = "",
            composition = comp,
            studentName = "Saanvi Khopade",
            isMr = false
        )
        assertTrue(msg.contains("Namaste Saanvi Khopade"))
        assertTrue(msg.contains("Bhopali Sapaat Taan"))
        assertTrue(msg.contains("[Taan]"))
        assertTrue(msg.contains("Sa Re"))

        val rec = AudioRecordingEntity(
            id = "rec_1",
            studentId = "stu_shilpa",
            title = "Yaman Alap Demo",
            category = "COMPOSITION",
            raagTag = "Raag Yaman",
            filePath = "/tmp/demo.m4a",
            durationMs = 12000L,
            createdAtMs = 1L,
            compositionType = "Chhota Khayal"
        )
        val recMsg = buildWhatsAppRecordingMessage(rec, "Aarna Khopade", isMr = false)
        assertTrue(recMsg.contains("Namaste Aarna Khopade"))
        assertTrue(recMsg.contains("Yaman Alap Demo"))
        assertTrue(recMsg.contains("Raag Yaman"))
    }

    @Test
    fun studentInviteQr_encodesDecodesAllFormats_andGeneratesBitmap() {
        val payloadEn = buildStudentInvitePayload(
            teacherEmail = "NaadaGuru@Gmail.com",
            teacherName = "Naad Guru",
            defaultLevel = 3
        )
        val decodedEn = parseStudentInvitePayload(payloadEn)
        assertNotNull(decodedEn)
        assertEquals("naadaguru@gmail.com", decodedEn?.teacherEmail)
        assertEquals("Naad Guru", decodedEn?.teacherName)
        assertEquals(3, decodedEn?.defaultLevel)

        val payloadMr = buildStudentInvitePayload(
            teacherEmail = "guru@naad.in",
            teacherName = "पंडित गुरु",
            defaultLevel = 5
        )
        val decodedMr = parseStudentInvitePayload(payloadMr)
        assertEquals("guru@naad.in", decodedMr?.teacherEmail)
        assertEquals("पंडित गुरु", decodedMr?.teacherName)
        assertEquals(5, decodedMr?.defaultLevel)

        val fromJson = parseStudentInvitePayload("""{"teacherEmail":"guru@naad.in","teacherName":"Guru Ji","level":4}""")
        assertEquals("guru@naad.in", fromJson?.teacherEmail)
        assertEquals("Guru Ji", fromJson?.teacherName)
        assertEquals(4, fromJson?.defaultLevel)

        val fromEmail = parseStudentInvitePayload("  naadaguru@gmail.com  ")
        assertEquals("naadaguru@gmail.com", fromEmail?.teacherEmail)
        assertEquals(1, fromEmail?.defaultLevel)

        val fromWhatsAppText = parseStudentInvitePayload("Join my class:\n$payloadEn\nSee you soon!")
        assertEquals("naadaguru@gmail.com", fromWhatsAppText?.teacherEmail)
        assertEquals(3, fromWhatsAppText?.defaultLevel)

        assertNull(parseStudentInvitePayload("not-an-invite"))

        val bmp = generateQrBitmap(payloadEn, 256)
        assertNotNull(bmp)
        assertEquals(256, bmp?.width)
        assertEquals(256, bmp?.height)
    }

    @Test
    fun teacherQuizCodec_preservesQuestionsAndGuestVisibility() {
        val payload = TeacherQuizPayload(
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
            questions = listOf(
                PreloadedQuizQuestion(
                    id = "q1",
                    category = PreloadedQuizCategory.RAAG_TAAL_INFO,
                    difficulty = PreloadedQuizDifficulty.INTERMEDIATE,
                    prompt = "Which swara is Tivra in Raag Yaman?",
                    options = listOf("Madhyam", "Nishad", "Gandhar", "Dhaivat"),
                    correctIndex = 0,
                    explanation = "Raag Yaman uses Tivra Madhyam (M')."
                )
            )
        )
        val encoded = TeacherQuizJsonCodec.encode(payload)
        val decoded = TeacherQuizJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(PreloadedQuizCategory.RAAG_TAAL_INFO, decoded.category)
        assertEquals(1, decoded.questions.size)
        assertEquals(0, decoded.questions.first().correctIndex)

        val baseItem = CurriculumItemEntity(
            id = "tquiz_1",
            levelOrder = 2,
            pillar = "QUIZZES",
            subType = "TEACHER_QUIZ",
            raagOrTopic = PreloadedQuizCategory.RAAG_TAAL_INFO.id,
            thaatOrGroup = "Restricted",
            sourceId = "TEACHER-QUIZ-1",
            sourceCitation = "Guru Quiz",
            titleEn = "Yaman Swar Check",
            titleHi = "Yaman Swar Check",
            titleMr = "Yaman Swar Check",
            bodyEn = "1 Qs",
            bodyHi = "1 Qs",
            bodyMr = "1 प्रश्न",
            sharingTier = "GROUP",
            createdByRole = "TEACHER",
            compositionsJson = encoded
        )

        val restrictedQuiz = baseItem.toPreloadedQuiz()
        assertNotNull(restrictedQuiz)
        assertFalse(restrictedQuiz!!.isGuestFree)
        assertEquals(2, restrictedQuiz.levelOrder)

        val publicQuiz = baseItem.copy(sharingTier = "PUBLIC_APPROVED").toPreloadedQuiz()
        assertNotNull(publicQuiz)
        assertTrue(publicQuiz!!.isGuestFree)
    }

    @Test
    fun whatsappPracticePlanQuizAndMimeHelpers_formatAccurately() {
        assertEquals("audio/mp4", inferShareMimeType("/data/user/0/app/files/recordings/take1.m4a", "audio/*"))
        assertEquals("audio/mpeg", inferShareMimeType("content://media/external/audio/song.mp3?foo=1", "audio/*"))
        assertEquals("image/png", inferShareMimeType("/cache/share_qr/naad_join_qr.png", "image/*"))
        assertEquals("image/jpeg", inferShareMimeType("content://picker/123", "image/*", resolverMimeType = "image/jpeg"))
        assertEquals("audio/*", inferShareMimeType("content://picker/999", "audio/*", resolverMimeType = "application/octet-stream"))

        val routine = NaadSeedData.routines.first { it.scope == "LEVEL" && it.targetId == "level_1" && it.dayOfWeek == 1 }
        val dailyMsg = buildWhatsAppPracticePlanMessage(
            scopeLabel = "Level 1",
            dayName = "Monday",
            routine = routine,
            studentName = "Shilpa Khopade",
            isMr = false
        )
        assertTrue(dailyMsg.contains("Namaste Shilpa Khopade"))
        assertTrue(dailyMsg.contains("Level 1 · Monday"))
        assertTrue(dailyMsg.contains(routine.title))
        assertTrue(dailyMsg.contains("${routine.targetMinutes} mins"))

        val weekly = (1..7).map { day ->
            day to NaadSeedData.routines.firstOrNull { it.scope == "LEVEL" && it.targetId == "level_1" && it.dayOfWeek == day }
        }
        val weeklyMsg = buildWhatsAppWeeklyPlanMessage("स्तर १", weekly, "आरणा खोपडे", isMr = true)
        assertTrue(weeklyMsg.contains("साप्ताहिक सराव योजना"))
        assertTrue(weeklyMsg.contains("नमस्ते आरणा खोपडे"))
        assertTrue(weeklyMsg.contains("सोम"))
        assertTrue(weeklyMsg.contains("रवि"))

        val quizMsg = buildWhatsAppTeacherQuizMessage(
            title = "Yaman Check",
            category = PreloadedQuizCategory.RAAG_TAAL_INFO,
            levelOrder = 2,
            isPublic = true,
            questions = listOf(
                PreloadedQuizQuestion(
                    id = "q1",
                    category = PreloadedQuizCategory.RAAG_TAAL_INFO,
                    difficulty = PreloadedQuizDifficulty.FOUNDATION,
                    prompt = "Thaat of Yaman?",
                    options = listOf("Kalyan", "Bilawal"),
                    correctIndex = 0,
                    explanation = ""
                )
            ),
            studentName = "Saanvi",
            isMr = false
        )
        assertTrue(quizMsg.contains("Naad Music — Quiz: Yaman Check"))
        assertTrue(quizMsg.contains("Namaste Saanvi"))
        assertTrue(quizMsg.contains("(Public)"))
        assertTrue(quizMsg.contains("1. Thaat of Yaman?"))
        assertTrue(quizMsg.contains("A) Kalyan"))
    }

    @Test
    fun driveHomeworkHelpers_parseUrlsAndFilesAccurately() {
        assertEquals(
            "1AbCdEfGhIjKlMnOpQrStUvWxYz",
            extractGoogleDriveFolderId("https://drive.google.com/drive/folders/1AbCdEfGhIjKlMnOpQrStUvWxYz?usp=sharing")
        )
        assertEquals(
            "1AbCdEfGhIjKlMnOpQrStUvWxYz",
            extractGoogleDriveFolderId("https://drive.google.com/drive/u/0/folders/1AbCdEfGhIjKlMnOpQrStUvWxYz/")
        )
        assertEquals(
            "1AbCdEfGhIjKlMnOpQrStUvWxYz",
            extractGoogleDriveFolderId("https://drive.google.com/open?id=1AbCdEfGhIjKlMnOpQrStUvWxYz")
        )
        assertEquals(
            "1AbCdEfGhIjKlMnOpQrStUvWxYz012",
            extractGoogleDriveFolderId("  1AbCdEfGhIjKlMnOpQrStUvWxYz012  ")
        )
        assertNull(extractGoogleDriveFolderId("not a folder link"))
        assertNull(extractGoogleDriveFolderId("short"))

        assertEquals("512 B", formatDriveFileSize(512L))
        assertEquals("42 KB", formatDriveFileSize(42L * 1024L))
        assertEquals("2.5 MB", formatDriveFileSize((2.5 * 1024 * 1024).toLong()))
        assertEquals("", formatDriveFileSize(0L))
        assertEquals("2026-12-29", formatDriveModifiedDate("2026-12-29T16:22:00.000Z"))

        val sampleJson = """
            {
              "files": [
                {
                  "id": "file_audio_1",
                  "name": "Yaman_Aalap.m4a",
                  "mimeType": "audio/mp4",
                  "modifiedTime": "2026-12-29T10:00:00.000Z",
                  "size": "204800",
                  "webViewLink": "https://drive.google.com/file/d/file_audio_1/view",
                  "trashed": false
                },
                {
                  "id": "subfolder_1",
                  "name": "Archive",
                  "mimeType": "application/vnd.google-apps.folder",
                  "modifiedTime": "2026-12-28T10:00:00.000Z"
                },
                {
                  "id": "trashed_1",
                  "name": "Old_Take.m4a",
                  "mimeType": "audio/mp4",
                  "trashed": true
                },
                {
                  "id": "file_img_1",
                  "name": "Notation_Photo.jpg",
                  "mimeType": "image/jpeg",
                  "modifiedTime": "2026-12-27T09:00:00.000Z",
                  "size": "512000"
                }
              ]
            }
        """.trimIndent()

        val parsed = parseDriveFilesJson(sampleJson)
        assertEquals(2, parsed.size)
        assertTrue(parsed[0].isAudio)
        assertFalse(parsed[0].isImage)
        assertTrue(parsed[1].isImage)
        assertFalse(parsed[1].isAudio)
        assertEquals("https://drive.google.com/file/d/file_img_1/view", parsed[1].effectiveWebLink)
    }

    @Test
    fun accountRolesAndSeedData_matchApprovedRosterAndHaveNoDummyNames() {
        assertEquals(
            listOf(UserRole.TEACHER, UserRole.ADMIN),
            allowedRolesForEmail(NAAD_GURU_EMAIL, isVerifiedAdmin = true)
        )
        assertEquals(
            listOf(UserRole.STUDENT, UserRole.PARENT),
            allowedRolesForEmail(SHILPA_EMAIL, isVerifiedAdmin = false)
        )
        assertEquals(
            listOf(UserRole.STUDENT),
            allowedRolesForEmail(AARNA_EMAIL, isVerifiedAdmin = false)
        )
        assertEquals(
            listOf(UserRole.STUDENT),
            allowedRolesForEmail(SAANVI_EMAIL, isVerifiedAdmin = false)
        )

        assertEquals(
            UserRole.STUDENT,
            defaultRoleForEmail(SHILPA_EMAIL, UserRole.TEACHER, isVerifiedAdmin = false)
        )
        assertEquals(
            UserRole.TEACHER,
            defaultRoleForEmail(NAAD_GURU_EMAIL, UserRole.STUDENT, isVerifiedAdmin = true)
        )

        assertEquals(NAAD_GURU_DISPLAY_NAME, defaultDisplayNameForEmail(NAAD_GURU_EMAIL, ""))
        assertEquals(NAAD_GURU_DISPLAY_NAME, defaultDisplayNameForEmail(NAAD_GURU_EMAIL, "Ananya"))
        assertEquals("Shilpa Khopade", defaultDisplayNameForEmail(SHILPA_EMAIL, "Shilpa Khopade"))

        assertTrue(NaadSeedData.buildSeedPublicSubmissions(0L).isEmpty())
        assertEquals(
            listOf("Shilpa Khopade", "Aarna Khopade", "Saanvi Khopade"),
            NaadSeedData.students.map { it.name }
        )
        val shilpa = NaadSeedData.students.first { it.id == "stu_shilpa" }
        assertEquals("", shilpa.parentName)
        assertEquals(
            listOf("Shilpa Khopade", "Shilpa Khopade"),
            NaadSeedData.students.filter { it.id == "stu_aarna" || it.id == "stu_saanvi" }.map { it.parentName }
        )
    }
}
