package com.mzarmehi1390.darsyar.data

import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DarsYarBackupCodecTest {
    @Test
    fun roundTrip_preservesAllPortableCollectionsAndActiveExam() {
        val snapshot = DarsYarSnapshot(
            tasks = listOf(StudyTask("task-1", "مرور ریاضی", "ریاضی", true, "2026-11-25")),
            studySessions = listOf(
                StudySession("session-1", "فیزیک", "فیزیک", 2, 600, 45, true, "2026-11-24"),
                StudySession("session-legacy", "مرور", "عمومی", 4, 960, 55),
            ),
            studyRecords = listOf(StudyRecord("focus-1", "ریاضی", 1795600000000L, 1795600900000L, 900, "2026-11-24", "session-1")),
            exams = listOf(
                ExamSheet(
                    id = "exam-1",
                    name = "آزمون اول",
                    questionCount = 3,
                    durationSeconds = 900,
                    negativeMarking = true,
                    isCompleted = true,
                    answers = mapOf(1 to 2, 3 to 0),
                    answerKey = mapOf(1 to 2, 2 to 1),
                    marked = setOf(2, 3),
                    scheduledDate = "2026-12-10",
                ),
            ),
            results = listOf(
                ExamResult(
                    id = "result-1",
                    examId = "exam-1",
                    examName = "آزمون اول",
                    completedAt = "2026-11-23T12:00:00Z",
                    questionCount = 3,
                    correct = 1,
                    wrong = 1,
                    unanswered = 1,
                    keyedQuestions = 2,
                    percentage = 33.333,
                    negativeMarking = true,
                    answers = mapOf(1 to 2, 2 to 0),
                    answerKey = mapOf(1 to 2, 2 to 1),
                ),
            ),
            activeExamId = "exam-1",
        )

        val encoded = DarsYarBackupCodec.encode(snapshot, "2026-11-24T12:00:00Z")
        val restored = DarsYarBackupCodec.decode(encoded)

        assertEquals(snapshot, restored)
    }

    @Test
    fun selectiveExportContainsOnlyChosenCategoriesAndRestoresItsAvailability() {
        val exam = ExamSheet(id = "exam-secret", name = "آزمون خصوصی")
        val deck = FlashcardDeck("deck-secret", "فلش‌کارت خصوصی")
        val snapshot = DarsYarSnapshot(
            tasks = listOf(StudyTask("task-1", "کار انتخاب‌شده", "ریاضی")),
            studySessions = listOf(StudySession("session-secret", "جلسهٔ خصوصی", "علوم", 1, 480, 30)),
            studyRecords = listOf(StudyRecord("record-1", "ریاضی", 1000, 2000, 1, "2026-11-24")),
            exams = listOf(exam),
            results = listOf(
                ExamResult(
                    id = "result-secret",
                    examId = exam.id,
                    examName = exam.name,
                    completedAt = "2026-11-24T12:00:00Z",
                    questionCount = 1,
                    correct = 1,
                    wrong = 0,
                    unanswered = 0,
                    keyedQuestions = 1,
                    percentage = 100.0,
                ),
            ),
            activeExamId = exam.id,
            flashcardDecks = listOf(deck),
            flashcards = listOf(Flashcard("card-secret", deck.id, "پرسش خصوصی", "پاسخ خصوصی")),
        )
        val selection = DarsYarRestoreSelection(
            tasks = true,
            studySessions = false,
            studyRecords = true,
            exams = false,
            flashcards = false,
        )

        val encoded = DarsYarBackupCodec.encode(snapshot, "2026-11-24T12:00:00Z", selection)
        val document = DarsYarBackupCodec.decodeDocument(encoded)

        assertEquals(selection, document.includedCategories)
        assertEquals(snapshot.tasks, document.snapshot.tasks)
        assertEquals(emptyList<StudySession>(), document.snapshot.studySessions)
        assertEquals(snapshot.studyRecords, document.snapshot.studyRecords)
        assertEquals(emptyList<ExamSheet>(), document.snapshot.exams)
        assertEquals(emptyList<ExamResult>(), document.snapshot.results)
        assertEquals(null, document.snapshot.activeExamId)
        assertEquals(emptyList<FlashcardDeck>(), document.snapshot.flashcardDecks)
        assertEquals(emptyList<Flashcard>(), document.snapshot.flashcards)
        assertTrue("کار انتخاب‌شده" in encoded)
        assertTrue("جلسهٔ خصوصی" !in encoded)
        assertTrue("آزمون خصوصی" !in encoded)
        assertTrue("پرسش خصوصی" !in encoded)
    }

    @Test
    fun selectiveExportRejectsAnEmptyCategorySelection() {
        assertThrows(IllegalArgumentException::class.java) {
            DarsYarBackupCodec.encode(
                snapshot = DarsYarSnapshot(
                    tasks = emptyList(),
                    studySessions = emptyList(),
                    exams = emptyList(),
                    results = emptyList(),
                    activeExamId = null,
                ),
                exportedAt = "2026-11-24T12:00:00Z",
                includedCategories = DarsYarRestoreSelection(
                    tasks = false,
                    studySessions = false,
                    studyRecords = false,
                    exams = false,
                    flashcards = false,
                ),
            )
        }
    }

    @Test
    fun decode_rejectsUnknownAndEmptyIncludedCategoryMetadata() {
        val unknown = validBackup().replace(
            "\"activeExamId\": \"exam-1\",",
            "\"includedCategories\": [\"tasks\", \"futureCategory\"],\n" +
                "  \"activeExamId\": \"exam-1\",",
        )
        val empty = validBackup().replace(
            "\"activeExamId\": \"exam-1\",",
            "\"includedCategories\": [],\n  \"activeExamId\": \"exam-1\",",
        )

        assertThrows(BackupFormatException::class.java) { DarsYarBackupCodec.decode(unknown) }
        assertThrows(BackupFormatException::class.java) { DarsYarBackupCodec.decode(empty) }
    }

    @Test
    fun validateExportSize_acceptsExactLimitAndRejectsLargerUtf8Payloads() {
        val atLimit = "a".repeat(DarsYarBackupCodec.MAX_BACKUP_BYTES)
        DarsYarBackupCodec.validateExportSize(atLimit)

        val oversized = "a".repeat(DarsYarBackupCodec.MAX_BACKUP_BYTES + 1)
        assertThrows(BackupPayloadTooLargeException::class.java) {
            DarsYarBackupCodec.validateExportSize(oversized)
        }
    }

    @Test
    fun validateExportSize_measuresEncodedUtf8BytesRatherThanCharacters() {
        val bytesPerCharacter = "پ"
        val exactByteLimit = bytesPerCharacter.repeat(DarsYarBackupCodec.MAX_BACKUP_BYTES / 2)
        DarsYarBackupCodec.validateExportSize(exactByteLimit)

        assertThrows(BackupPayloadTooLargeException::class.java) {
            DarsYarBackupCodec.validateExportSize(exactByteLimit + bytesPerCharacter)
        }
    }

    @Test
    fun decode_acceptsLegacyExamWithoutScheduledDate() {
        assertEquals(null, DarsYarBackupCodec.decode(validBackup()).exams.single().scheduledDate)
    }

    @Test
    fun decode_rejectsInvalidScheduledExamDate() {
        val invalid = validBackup().replace(
            "\"marked\": []",
            "\"marked\": [], \"scheduledDate\": \"2026-02-30\"",
        )
        assertThrows(BackupFormatException::class.java) { DarsYarBackupCodec.decode(invalid) }
    }

    @Test
    fun decode_acceptsLegacyBackupWithoutStudyRecords() {
        assertTrue(DarsYarBackupCodec.decode(validBackup()).studyRecords.isEmpty())
    }

    @Test
    fun decode_rejectsInvalidStudyRecordIntervalsAndDuplicateIds() {
        val duplicate = validBackup().replace(
            "\"results\": []",
            "\"studyRecords\": [" +
                "{\"id\":\"r\",\"startedAtEpochMillis\":1000,\"endedAtEpochMillis\":2000,\"durationSeconds\":1,\"dateKey\":\"2026-11-24\"}," +
                "{\"id\":\"r\",\"startedAtEpochMillis\":2000,\"endedAtEpochMillis\":3000,\"durationSeconds\":1,\"dateKey\":\"2026-11-24\"}]," +
                "\"results\": []",
        )
        assertThrows(BackupFormatException::class.java) { DarsYarBackupCodec.decode(duplicate) }
        val invalidInterval = validBackup().replace(
            "\"results\": []",
            "\"studyRecords\": [{\"id\":\"r\",\"startedAtEpochMillis\":3000,\"endedAtEpochMillis\":2000,\"durationSeconds\":1,\"dateKey\":\"2026-11-24\"}],\"results\": []",
        )
        assertThrows(BackupFormatException::class.java) { DarsYarBackupCodec.decode(invalidInterval) }
    }

    @Test
    fun decode_rejectsMalformedJsonAndUnsupportedVersions() {
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode("{broken")
        }
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode("""{"app":"DarsYar","schemaVersion":99}""")
        }
    }

    @Test
    fun decode_rejectsDuplicateIdsAndInvalidExamAnswers() {
        val duplicateIds = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"t","title":"A"},{"id":"t","title":"B"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(duplicateIds)
        }

        val invalidAnswer = validBackup().replace(
            """"answers": {}""",
            """"answers": {"1": 4}""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidAnswer)
        }
    }

    @Test
    fun decode_rejectsQuestionKeysThatNormalizeToTheSameNumber() {
        val duplicateNormalizedKeys = validBackup().replace(
            """"answers": {}""",
            """"answers": {"1": 0, "01": 1}""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(duplicateNormalizedKeys)
        }
    }

    @Test
    fun taskReminderChoiceRoundTripsAndLegacyBackupsStayCompatible() {
        val legacy = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"legacy-task","title":"Task","dueDate":"2026-11-25"}]""",
        )
        val legacyTask = DarsYarBackupCodec.decode(legacy).tasks.single()
        assertEquals("legacy-task", legacyTask.id)
        assertNull(legacyTask.reminderDaysBefore)
        assertEquals(TaskReminder.DEFAULT_MINUTE_OF_DAY, legacyTask.reminderMinuteOfDay)

        val withReminder = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"reminded-task","title":"Task","dueDate":"2026-11-25","reminderDaysBefore":3}]""",
        )
        val decoded = DarsYarBackupCodec.decode(withReminder)
        assertEquals(3, decoded.tasks.single().reminderDaysBefore)

        val encoded = DarsYarBackupCodec.encode(decoded, "2026-11-24T12:00:00Z")
        assertEquals(decoded, DarsYarBackupCodec.decode(encoded))

        val invalidDays = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"bad","title":"Task","dueDate":"2026-11-25","reminderDaysBefore":0}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidDays)
        }
        val reminderWithoutDueDate = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"bad","title":"Task","reminderDaysBefore":1}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(reminderWithoutDueDate)
        }
    }

    @Test
    fun taskReminderTimeRoundTripsAndRejectsOutOfRangeValues() {
        val customMinuteOfDay = 8 * 60 + 15
        val withCustomTime = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"timed-task","title":"Task","reminderMinuteOfDay":495}]""",
        )
        val decoded = DarsYarBackupCodec.decode(withCustomTime)
        assertEquals(customMinuteOfDay, decoded.tasks.single().reminderMinuteOfDay)

        val encoded = DarsYarBackupCodec.encode(decoded, "2026-11-24T12:00:00Z")
        assertTrue(encoded.contains("\"reminderMinuteOfDay\": 495"))
        assertEquals(decoded, DarsYarBackupCodec.decode(encoded))

        listOf(-1, 24 * 60).forEach { invalidMinute ->
            val invalid = validBackup().replace(
                """"tasks": []""",
                """"tasks": [{"id":"bad","title":"Task","reminderMinuteOfDay":$invalidMinute}]""",
            )
            assertThrows(BackupFormatException::class.java) {
                DarsYarBackupCodec.decode(invalid)
            }
        }
    }

    @Test
    fun taskPriorityRoundTripsAndLegacyBackupsDefaultToNormal() {
        val legacy = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"legacy-task","title":"Task"}]""",
        )
        val legacyTask = DarsYarBackupCodec.decode(legacy).tasks.single()
        assertEquals(TaskPriority.Normal, legacyTask.priority)

        val withPriority = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"high-task","title":"Task","priority":"high"},{"id":"low-task","title":"Task 2","priority":"low"}]""",
        )
        val decoded = DarsYarBackupCodec.decode(withPriority)
        assertEquals(listOf(TaskPriority.High, TaskPriority.Low), decoded.tasks.map { it.priority })

        val encoded = DarsYarBackupCodec.encode(decoded, "2026-11-24T12:00:00Z")
        assertEquals(decoded, DarsYarBackupCodec.decode(encoded))

        val invalidPriority = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"bad","title":"Task","priority":"urgent"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidPriority)
        }
    }

    @Test
    fun decode_defaultsLegacyBackupsToEmptyFlashcardsAndRoundTripsDecksAndCards() {
        val legacy = DarsYarBackupCodec.decode(validBackup())
        assertTrue(legacy.flashcardDecks.isEmpty())
        assertTrue(legacy.flashcards.isEmpty())

        val withFlashcards = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [{"id":"deck-1","subject":"ریاضی"}],
              "flashcards": [
                {"id":"card-1","deckId":"deck-1","question":"سؤال","answer":"پاسخ","known":true},
                {"id":"card-2","deckId":"deck-1","question":"سؤال دوم","answer":"پاسخ دوم"}
              ]""",
        )
        val decoded = DarsYarBackupCodec.decode(withFlashcards)

        assertEquals(listOf(FlashcardDeck("deck-1", "ریاضی")), decoded.flashcardDecks)
        assertEquals(
            listOf(
                Flashcard("card-1", "deck-1", "سؤال", "پاسخ", known = true),
                Flashcard("card-2", "deck-1", "سؤال دوم", "پاسخ دوم", known = false),
            ),
            decoded.flashcards,
        )
        val encoded = DarsYarBackupCodec.encode(decoded, "2026-11-24T12:00:00Z")
        assertEquals(decoded, DarsYarBackupCodec.decode(encoded))
    }

    @Test
    fun decode_rejectsMalformedFlashcardCollections() {
        val missingDeck = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [],
              "flashcards": [{"id":"card-1","deckId":"missing","question":"سؤال","answer":"پاسخ"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(missingDeck)
        }

        val blankQuestion = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [{"id":"deck-1","subject":"ریاضی"}],
              "flashcards": [{"id":"card-1","deckId":"deck-1","question":" ","answer":"پاسخ"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(blankQuestion)
        }

        val duplicateDecks = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [
                {"id":"deck-1","subject":"ریاضی"},
                {"id":"deck-1","subject":"علوم"}
              ]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(duplicateDecks)
        }

        val duplicateCards = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [{"id":"deck-1","subject":"ریاضی"}],
              "flashcards": [
                {"id":"card-1","deckId":"deck-1","question":"یک","answer":"پاسخ"},
                {"id":"card-1","deckId":"deck-1","question":"دو","answer":"پاسخ"}
              ]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(duplicateCards)
        }

        val wrongType = validBackup().replace(
            """"results": []""",
            """"results": [], "flashcardDecks": {}""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(wrongType)
        }
    }

    @Test
    fun decode_rejectsInvalidDatesAndSessionRanges() {
        val invalidDate = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"task-1","title":"Task","dueDate":"2026-02-30"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidDate)
        }

        val invalidSession = validBackup().replace(
            """"studySessions": []""",
            """"studySessions": [{"id":"s","title":"S","weekday":7}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidSession)
        }
    }

    @Test
    fun decode_fallsBackToFirstExamWhenActiveIdIsStale() {
        val restored = DarsYarBackupCodec.decode(
            validBackup().replace(""""activeExamId": "exam-1"""", """"activeExamId": "missing""""),
        )
        assertEquals("exam-1", restored.activeExamId)
        assertTrue(restored.exams.isNotEmpty())
    }

    @Test
    fun decode_fallsBackToFirstExamWhenActiveIdIsMissingOrMalformed() {
        val missing = validBackup().replace(
            """"activeExamId": "exam-1",""",
            "",
        )
        val malformed = validBackup().replace(
            """"activeExamId": "exam-1"""",
            """"activeExamId": 42""",
        )
        assertEquals("exam-1", DarsYarBackupCodec.decode(missing).activeExamId)
        assertEquals("exam-1", DarsYarBackupCodec.decode(malformed).activeExamId)
    }

    @Test
    fun decode_acceptsIntegralJsonNumbersWithDecimalNotationLikeFlutter() {
        val compatible = validBackup()
            .replace("\"schemaVersion\": 1", "\"schemaVersion\": 1.0")
            .replace("\"questionCount\": 2", "\"questionCount\": 2.0")
            .replace("\"durationSeconds\": 600", "\"durationSeconds\": 600.0")
            .replace("\"answers\": {}", "\"answers\": {\"1\": 1.0}")
            .replace("\"answerKey\": {}", "\"answerKey\": {\"2\": 0.0}")
            .replace("\"marked\": []", "\"marked\": [2.0]")
            .replace("\"studySessions\": []", """
                "studySessions": [{
                  "id": "session-1",
                  "title": "مرور",
                  "weekday": 2.0,
                  "startMinutes": 480.0,
                  "durationMinutes": 55.0
                }]
            """.trimIndent())
            .replace("\"results\": []", """
                "results": [{
                  "id": "result-1",
                  "questionCount": 2.0,
                  "keyedQuestions": 2.0,
                  "correct": 1.0,
                  "wrong": 0.0,
                  "unanswered": 1.0,
                  "answers": {"1": 1.0},
                  "answerKey": {"1": 1.0}
                }]
            """.trimIndent())

        val restored = DarsYarBackupCodec.decode(compatible)

        assertEquals(2, restored.exams.single().questionCount)
        assertEquals(mapOf(1 to 1), restored.exams.single().answers)
        assertEquals(setOf(2), restored.exams.single().marked)
        assertEquals(480, restored.studySessions.single().startMinutes)
        assertEquals(1, restored.results.single().correct)
    }

    @Test
    fun decode_rejectsExplicitNullResultAnswerMapsLikeFlutter() {
        listOf("answers", "answerKey").forEach { field ->
            val invalid = validBackup().replace(
                "\"results\": []",
                "\"results\": [{\"questionCount\": 2, \"$field\": null}]",
            )
            assertThrows(BackupFormatException::class.java) {
                DarsYarBackupCodec.decode(invalid)
            }
        }
    }

    @Test
    fun decode_normalizesLegacyResultIdCollisionsWithoutDroppingRecords() {
        val backup = validBackup().replace(
            "\"results\": []",
            """
            "results": [
              {"id": "duplicate", "examName": "اول"},
              {"id": "duplicate", "examName": "دوم"},
              {"id": "", "examName": "سوم"},
              {"examName": "چهارم"},
              {"id": "legacy-result-2", "examName": "پنجم"}
            ]
            """.trimIndent(),
        )

        val results = DarsYarBackupCodec.decode(backup).results

        assertEquals(5, results.size)
        assertEquals("duplicate", results.first().id)
        assertEquals(5, results.map { it.id }.toSet().size)
        assertTrue(results.all { it.id.isNotEmpty() })
        assertEquals(listOf("اول", "دوم", "سوم", "چهارم", "پنجم"), results.map { it.examName })
    }

    @Test
    fun decode_rejectsNonNumericSchemaVersion() {
        val invalidVersion = validBackup().replace(
            "\"schemaVersion\": 1",
            "\"schemaVersion\": \"1\"",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidVersion)
        }
    }

    @Test
    fun taskTagsRoundTripAndLegacyBackupsRestoreWithoutTags() {
        val legacy = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"legacy-task","title":"Task"}]""",
        )
        assertTrue(DarsYarBackupCodec.decode(legacy).tasks.single().tags.isEmpty())

        val withTags = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"tagged","title":"Task","tags":["#مرور","مهم"]}]""",
        )
        val decoded = DarsYarBackupCodec.decode(withTags)
        assertEquals(listOf("مرور", "مهم"), decoded.tasks.single().tags)

        val encoded = DarsYarBackupCodec.encode(decoded, "2026-11-24T12:00:00Z")
        assertEquals(decoded, DarsYarBackupCodec.decode(encoded))

        val invalidType = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"bad","title":"Task","tags":"مرور"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidType)
        }
        val blankTag = validBackup().replace(
            """"tasks": []""",
            """"tasks": [{"id":"bad","title":"Task","tags":[" "]}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(blankTag)
        }
    }

    @Test
    fun deckReviewScheduleRoundTripsAndStaysOptionalForOlderBackups() {
        val legacy = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [{"id":"deck-1","subject":"ریاضی"}]""",
        )
        assertNull(DarsYarBackupCodec.decode(legacy).flashcardDecks.single().reviewDate)

        val scheduled = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [{"id":"deck-1","subject":"ریاضی","reviewDate":"2026-11-26"}]""",
        )
        val decoded = DarsYarBackupCodec.decode(scheduled)
        assertEquals("2026-11-26", decoded.flashcardDecks.single().reviewDate)

        val encoded = DarsYarBackupCodec.encode(decoded, "2026-11-24T12:00:00Z")
        assertEquals(decoded, DarsYarBackupCodec.decode(encoded))

        val invalidDate = validBackup().replace(
            """"results": []""",
            """"results": [],
              "flashcardDecks": [{"id":"deck-1","subject":"ریاضی","reviewDate":"2026-02-30"}]""",
        )
        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupCodec.decode(invalidDate)
        }
    }

    private fun validBackup() = """
        {
          "app": "DarsYar",
          "schemaVersion": 1,
          "exportedAt": "2026-11-24T12:00:00Z",
          "activeExamId": "exam-1",
          "tasks": [],
          "studySessions": [],
          "exams": [{
            "id": "exam-1",
            "name": "آزمون",
            "questionCount": 2,
            "durationSeconds": 600,
            "answers": {},
            "answerKey": {},
            "marked": []
          }],
          "results": []
        }
    """.trimIndent()
}
