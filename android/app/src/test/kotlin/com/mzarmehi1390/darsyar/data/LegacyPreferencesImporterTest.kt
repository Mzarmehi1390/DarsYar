package com.mzarmehi1390.darsyar.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mzarmehi1390.darsyar.core.database.DarsYarDatabase
import com.mzarmehi1390.darsyar.core.database.entity.AppStateEntity
import com.mzarmehi1390.darsyar.core.database.entity.StudyTaskEntity
import com.mzarmehi1390.darsyar.core.database.entity.StudyRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LegacyPreferencesImporterTest {
    private lateinit var database: DarsYarDatabase
    private lateinit var preferences: android.content.SharedPreferences
    private lateinit var importer: LegacyPreferencesImporter

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        preferences = context.getSharedPreferences(
            LegacyPreferencesImporter.LEGACY_PREFERENCES_FILE,
            Context.MODE_PRIVATE,
        )
        preferences.edit().clear().commit()
        database = Room.inMemoryDatabaseBuilder(
            context,
            DarsYarDatabase::class.java,
        ).allowMainThreadQueries().build()
        importer = LegacyPreferencesImporter(context, database)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
        database.close()
    }

    @Test
    fun importsAllCurrentCollectionsAndPreservesLegacySource() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"task-1","title":"مرور ریاضی","subject":"ریاضی","done":true,"dueDate":"2026-11-24"}]""",
            )
            .putString(
                "flutter.darsyar.studySessions",
                """[{"id":"session-1","title":"فیزیک","subject":"فیزیک","weekday":1,"startMinutes":600,"durationMinutes":55,"completed":false,"scheduledDate":"2026-11-23"}]""",
            )
            .putString(
                "flutter.darsyar.exams",
                """[{"id":"exam-1","name":"آزمون اول","questionCount":2,"durationSeconds":1800,"answers":{"1":2},"answerKey":{"1":2,"2":0},"marked":[2]}]""",
            )
            .putString(
                "flutter.darsyar.results",
                """[{"id":"result-1","examId":"exam-1","examName":"آزمون اول","completedAt":"2026-11-23T10:00:00Z","questionCount":2,"correct":1,"wrong":0,"unanswered":1,"keyedQuestions":2,"percentage":50.0,"answers":{"1":2},"answerKey":{"1":2,"2":0}}]""",
            )
            .putString("flutter.darsyar.activeExamId", "exam-1")
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        assertEquals(1, database.studyTaskDao().count())
        assertEquals(1, database.studySessionDao().count())
        assertEquals(1, database.examSheetDao().count())
        assertEquals(1, database.examResultDao().getAll().size)

        val task = database.studyTaskDao().findById("task-1")
        assertEquals("مرور ریاضی", task?.title)
        assertEquals("2026-11-24", task?.dueDate)

        val session = database.studySessionDao().findById("session-1")
        assertEquals("2026-11-23", session?.scheduledDate)
        assertEquals(1, session?.weekday)

        val exam = database.examSheetDao().findById("exam-1")
        assertEquals("{\"1\":2,\"2\":0}", exam?.answerKeyJson)
        assertEquals("[2]", exam?.markedJson)
        assertEquals("exam-1", database.appStateDao().get()?.activeExamId)
        assertTrue(database.appStateDao().get()?.activeExamIsPaused == true)

        // Import must be read-only with respect to the Flutter source file.
        assertTrue(preferences.contains("flutter.darsyar.tasks"))
        assertEquals(
            LegacyImportOutcome.ALREADY_IMPORTED,
            importer.importIfNeeded(),
        )
    }

    @Test
    fun parsesLegacyTaskAndSessionIsoDatesLikeFlutterDateTimeTryParse() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[
                    {"id":"task-date","title":"Task","dueDate":"2026-11-24T23:15:00Z"},
                    {"id":"task-lowercase-z","title":"Lowercase UTC","dueDate":"2026-11-24T23:15:00z"},
                    {"id":"task-compact-date","title":"Compact date","dueDate":"20261125"},
                    {"id":"task-offset-without-colon","title":"Compact offset","dueDate":"2026-11-24T00:30:00+0200"},
                    {"id":"task-invalid-date","title":"Invalid date","dueDate":"not-a-date"}
                ]""".trimIndent(),
            )
            .putString(
                "flutter.darsyar.studySessions",
                """[
                    {"id":"session-date","title":"Session","scheduledDate":"2026-11-24T00:30:00+02:00","weekday":5}
                ]""".trimIndent(),
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        assertEquals("2026-11-24", database.studyTaskDao().findById("task-date")?.dueDate)
        assertEquals("2026-11-24", database.studyTaskDao().findById("task-lowercase-z")?.dueDate)
        assertEquals("2026-11-25", database.studyTaskDao().findById("task-compact-date")?.dueDate)
        assertEquals("2026-11-23", database.studyTaskDao().findById("task-offset-without-colon")?.dueDate)
        assertEquals(null, database.studyTaskDao().findById("task-invalid-date")?.dueDate)
        val session = database.studySessionDao().findById("session-date")
        assertEquals("2026-11-23", session?.scheduledDate)
        assertEquals(1, session?.weekday)
    }

    @Test
    fun taskAndSessionRequiredStringsPreserveFlutterEmptyAndWhitespaceValues() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"","title":""},{"id":"   ","title":"   "}]""",
            )
            .putString(
                "flutter.darsyar.studySessions",
                """[{"id":"","title":""},{"id":"   ","title":"   "}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())

        assertEquals("", database.studyTaskDao().findById("")?.title)
        assertEquals("   ", database.studyTaskDao().findById("   ")?.title)
        assertEquals("", database.studySessionDao().findById("")?.title)
        assertEquals("   ", database.studySessionDao().findById("   ")?.title)
    }

    @Test
    fun wrongTypedLegacyCollectionAndActiveExamKeysPreserveRecognizedSingleSheetData() = runBlocking {
        preferences.edit()
            .putInt("flutter.darsyar.tasks", 42)
            .putInt("flutter.darsyar.exams", 42)
            .putString("flutter.darsyar.answers", """{"1":2}""")
            .putInt("flutter.darsyar.activeExamId", 99)
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        assertEquals(0, database.studyTaskDao().count())
        assertEquals("default", database.appStateDao().get()?.activeExamId)
        assertEquals(1, database.examSheetDao().count())
        val importedExam = database.examSheetDao().findById("default")
        assertEquals(20, importedExam?.questionCount)
        assertEquals("{\"1\":2}", importedExam?.answersJson)
    }

    @Test
    fun freshInstallDoesNotCreateAnAutomaticExam() = runBlocking {
        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())

        assertEquals(0, database.examSheetDao().count())
        assertEquals(null, database.appStateDao().get()?.activeExamId)
        assertTrue(database.appStateDao().get()?.legacyImportCompleted == true)
    }

    @Test
    fun emptyExamCollectionDoesNotCreateAnAutomaticExam() = runBlocking {
        preferences.edit().putString("flutter.darsyar.exams", "[]").commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())

        assertEquals(0, database.examSheetDao().count())
        assertEquals(null, database.appStateDao().get()?.activeExamId)
    }

    @Test
    fun emptyExamCollectionStillPreservesRecognizedLegacySingleSheetData() = runBlocking {
        preferences.edit()
            .putString("flutter.darsyar.exams", "[]")
            .putInt("flutter.darsyar.count", 2)
            .putString("flutter.darsyar.answers", """{"1":3}""")
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())

        val sheet = database.examSheetDao().findById("default")
        assertEquals(2, sheet?.questionCount)
        assertEquals("{\"1\":3}", sheet?.answersJson)
    }

    @Test
    fun malformedLegacyCollectionDoesNotCompleteImportAndCanBeRetried() = runBlocking {
        preferences.edit()
            .putString("flutter.darsyar.tasks", """[{invalid-json]""")
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("Malformed legacy JSON must fail the import.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("darsyar.tasks"))
        }

        assertEquals(null, database.appStateDao().get())
        assertEquals(0, database.studyTaskDao().count())

        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"recovered-task","title":"Recovered task"}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        assertEquals("Recovered task", database.studyTaskDao().findById("recovered-task")?.title)
        assertTrue(database.appStateDao().get()?.legacyImportCompleted == true)
    }

    @Test
    fun malformedLegacySingleExamPayloadRollsBackAndCanBeRetried() = runBlocking {
        preferences.edit()
            .putInt("flutter.darsyar.count", 3)
            .putString("flutter.darsyar.answers", """{"1":1""")
            .putString("flutter.darsyar.answerKey", """{"1":1}""")
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("Malformed legacy exam answers must fail the import.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("darsyar.answers"))
        }

        assertEquals(null, database.appStateDao().get())
        assertEquals(0, database.examSheetDao().count())

        preferences.edit()
            .putString("flutter.darsyar.answers", """{"1":1,"2":0}""")
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        assertEquals("""{"1":1,"2":0}""", database.examSheetDao().findById("default")?.answersJson)
        assertTrue(database.appStateDao().get()?.legacyImportCompleted == true)
    }

    @Test
    fun importsLegacySingleSheetWhenMultiSheetKeyWasNeverCreated() = runBlocking {
        preferences.edit()
            .putInt("flutter.darsyar.count", 3)
            .putString("flutter.darsyar.answers", """{"1":1,"3":2}""")
            .putString("flutter.darsyar.answerKey", """{"1":1,"2":0}""")
            .putString("flutter.darsyar.marked", """[2,3]""")
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val sheet = database.examSheetDao().findById("default")
        assertEquals(3, sheet?.questionCount)
        assertEquals("{\"1\":1,\"2\":0}", sheet?.answerKeyJson)
        assertEquals("{\"1\":1,\"3\":2}", sheet?.answersJson)
        assertEquals("[2,3]", sheet?.markedJson)
    }

    @Test
    fun invalidRecordAfterValidRecordRollsBackEntireImportAndCanBeRetried() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"valid-task","title":"Valid task"},{"id":"invalid-task"}]""",
            )
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("An invalid record must fail the entire import.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("index 1"))
        }

        assertEquals(0, database.studyTaskDao().count())
        assertEquals(null, database.appStateDao().get())

        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"valid-task","title":"Valid task"},{"id":"repaired-task","title":"Repaired task"}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        assertEquals(2, database.studyTaskDao().count())
        assertTrue(database.appStateDao().get()?.legacyImportCompleted == true)
    }

    @Test
    fun duplicateLegacyIdentifiersRejectImportWithoutDroppingRecords() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"duplicate","title":"First"},{"id":"duplicate","title":"Second"}]""",
            )
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("Duplicate identifiers must fail the import.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("duplicate"))
        }

        assertEquals(0, database.studyTaskDao().count())
        assertEquals(null, database.appStateDao().get())
    }


    @Test
    fun duplicateLegacyExamIdentifiersRejectImportWithoutDroppingSheets() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.exams",
                """[{"id":"same","name":"First"},{"id":"same","name":"Second"}]""",
            )
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("Duplicate exam identifiers must fail the entire import.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("duplicate"))
        }

        assertEquals(0, database.examSheetDao().count())
        assertEquals(null, database.appStateDao().get())
    }

    @Test
    fun importsEveryHistoricalResultAndNormalizesOnlyCollidingLegacyIds() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.results",
                """[
                    {"id":"duplicate","examName":"نتیجهٔ اول"},
                    {"id":"duplicate","examName":"نتیجهٔ دوم"},
                    {"id":"legacy-result-1","examName":"شناسهٔ رزروشده"},
                    {"examName":"بدون شناسه"}
                ]""".trimIndent(),
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val results = database.examResultDao().getAll()
        assertEquals(4, results.size)
        assertEquals(4, results.map { it.id }.toSet().size)
        assertEquals(
            setOf("نتیجهٔ اول", "نتیجهٔ دوم", "شناسهٔ رزروشده", "بدون شناسه"),
            results.map { it.examName }.toSet(),
        )
        assertEquals("duplicate", results.single { it.examName == "نتیجهٔ اول" }.id)
        assertEquals("legacy-result-1-1", results.single { it.examName == "نتیجهٔ دوم" }.id)
        assertEquals("legacy-result-1", results.single { it.examName == "شناسهٔ رزروشده" }.id)
        assertEquals("legacy-result-3", results.single { it.examName == "بدون شناسه" }.id)
    }

    @Test
    fun reservesEveryExplicitResultIdBeforeGeneratingMissingAndBlankIds() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.results",
                """[
                    {"examName":"شناسهٔ خالی اول"},
                    {"id":"","examName":"شناسهٔ خالی دوم"},
                    {"id":"duplicate","examName":"شناسهٔ تکراری اول"},
                    {"id":"duplicate","examName":"شناسهٔ تکراری دوم"},
                    {"id":"legacy-result-0","examName":"رزرو صفر"},
                    {"id":"legacy-result-1","examName":"رزرو یک"}
                ]""".trimIndent(),
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val results = database.examResultDao().getAll().associateBy { it.examName }

        assertEquals(6, results.size)
        assertEquals(6, results.values.map { it.id }.toSet().size)
        assertEquals("legacy-result-0-1", results["شناسهٔ خالی اول"]?.id)
        assertEquals("legacy-result-1-1", results["شناسهٔ خالی دوم"]?.id)
        assertEquals("duplicate", results["شناسهٔ تکراری اول"]?.id)
        assertEquals("legacy-result-3", results["شناسهٔ تکراری دوم"]?.id)
        assertEquals("legacy-result-0", results["رزرو صفر"]?.id)
        assertEquals("legacy-result-1", results["رزرو یک"]?.id)
    }

    @Test
    fun preservesWhitespaceOnlyNonEmptyResultIdsLikeFlutterModel() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.results",
                """[
                    {"id":"   ","examName":"شناسهٔ فاصله"},
                    {"id":"","examName":"شناسهٔ خالی"},
                    {"examName":"شناسهٔ حذف‌شده"}
                ]""".trimIndent(),
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val results = database.examResultDao().getAll().associateBy { it.examName }

        assertEquals(3, results.size)
        assertEquals("   ", results["شناسهٔ فاصله"]?.id)
        assertEquals("legacy-result-1", results["شناسهٔ خالی"]?.id)
        assertEquals("legacy-result-2", results["شناسهٔ حذف‌شده"]?.id)
    }

    @Test
    fun skipsLegacyImportWhenOnlyNativeStudyHistoryExists() = runBlocking {
        database.studyRecordDao().insert(
            StudyRecordEntity(
                id = "focus-native",
                subject = "ریاضی",
                startedAtEpochMillis = 1_795_600_000_000L,
                endedAtEpochMillis = 1_795_600_900_000L,
                durationSeconds = 900,
                dateKey = "2026-11-24",
                linkedScheduledSessionId = null,
            ),
        )
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"legacy-task","title":"Legacy"}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.SKIPPED_NATIVE_DATA, importer.importIfNeeded())
        assertEquals(1, database.studyRecordDao().count())
        assertEquals(null, database.studyTaskDao().findById("legacy-task"))
        assertTrue(database.appStateDao().get()?.legacyImportCompleted == true)
    }
    @Test
    fun skipsImportWhenNativeDataAlreadyExists() = runBlocking {
        database.studyTaskDao().upsertAll(
            listOf(
                StudyTaskEntity(
                    id = "native-task",
                    title = "Native",
                    subject = "ریاضی",
                    isDone = false,
                    dueDate = null,
                ),
            ),
        )
        database.appStateDao().upsert(
            AppStateEntity(activeExamId = "native-exam", updatedAtEpochMillis = 1L),
        )
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"legacy-task","title":"Legacy"}]""",
            )
            .commit()

        assertEquals(
            LegacyImportOutcome.SKIPPED_NATIVE_DATA,
            importer.importIfNeeded(),
        )
        assertEquals(1, database.studyTaskDao().count())
        assertEquals(null, database.studyTaskDao().findById("legacy-task"))
        assertTrue(database.appStateDao().get()?.legacyImportCompleted == true)
        assertEquals("native-exam", database.appStateDao().get()?.activeExamId)
        assertTrue(database.appStateDao().get()?.activeExamIsPaused == true)
    }

    @Test
    fun skipPreservesADurableSessionInsteadOfResettingItsTimer() = runBlocking {
        database.studyTaskDao().upsertAll(
            listOf(
                StudyTaskEntity(
                    id = "native-task",
                    title = "Native",
                    subject = "ریاضی",
                    isDone = false,
                    dueDate = null,
                ),
            ),
        )
        database.appStateDao().upsert(
            AppStateEntity(
                activeExamId = "native-exam",
                activeExamQuestionNumber = 4,
                activeExamDeadlineEpochMillis = null,
                activeExamRemainingSeconds = 1_200,
                activeExamIsPaused = true,
                updatedAtEpochMillis = 1L,
            ),
        )
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"legacy-task","title":"Legacy"}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.SKIPPED_NATIVE_DATA, importer.importIfNeeded())

        val state = checkNotNull(database.appStateDao().get())
        assertEquals("native-exam", state.activeExamId)
        assertEquals(1_200, state.activeExamRemainingSeconds)
        assertEquals(4, state.activeExamQuestionNumber)
        assertTrue(state.activeExamIsPaused)
        assertTrue(state.legacyImportCompleted)
    }

    @Test
    fun recalculatesPercentageWhenLegacyValueIsMissingOrInvalid() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.results",
                """[
                    {"id":"missing-percentage","questionCount":3,"keyedQuestions":3,"correct":2,"wrong":1,"unanswered":0},
                    {"id":"invalid-percentage","questionCount":3,"keyedQuestions":3,"correct":2,"wrong":1,"unanswered":0,"percentage":"invalid","negativeMarking":true},
                    {"id":"high-percentage","questionCount":3,"keyedQuestions":3,"correct":1,"wrong":2,"unanswered":0,"percentage":150},
                    {"id":"low-percentage","questionCount":3,"keyedQuestions":3,"correct":2,"wrong":1,"unanswered":0,"percentage":-10}
                ]""".trimIndent(),
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val results = database.examResultDao().getAll().associateBy { it.id }
        assertEquals(200.0 / 3.0, results["missing-percentage"]?.percentage!!, 0.0001)
        assertEquals(500.0 / 9.0, results["invalid-percentage"]?.percentage!!, 0.0001)
        assertEquals(100.0, results["high-percentage"]?.percentage!!, 0.0001)
        assertEquals(0.0, results["low-percentage"]?.percentage!!, 0.0001)
    }

    @Test
    fun rejectsWrongTypedLegacyTaskFieldsWithoutCompletingImport() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"task-1","title":"Task","subject":42}]""",
            )
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("A non-string task subject must fail like the Flutter model cast.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("darsyar.tasks"))
        }

        assertEquals(0, database.studyTaskDao().count())
        assertEquals(null, database.appStateDao().get())
    }

    @Test
    fun nonStringLegacyResultFieldsUseFlutterModelFallbacks() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.results",
                """[{"id":42,"examId":42,"examName":42,"completedAt":42}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val result = database.examResultDao().getAll().single()
        assertEquals("legacy-result-0", result.id)
        assertEquals(null, result.examId)
        assertEquals("آزمون", result.examName)
        assertEquals("", result.completedAt)
    }


    @Test
    fun numericAndBooleanLegacyFieldsKeepDartTypeSemantics() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.studySessions",
                """[{"id":"session-1","title":"Session","weekday":"4","startMinutes":"600","durationMinutes":55.9,"completed":false}]""",
            )
            .putString(
                "flutter.darsyar.exams",
                """[{"id":"exam-1","name":"Exam","questionCount":"3","durationSeconds":"60","negativeMarking":"true","isCompleted":"true","answers":{"1":"2","2":2.9},"answerKey":{"1":"1"},"marked":["2",2.8]}]""",
            )
            .putString(
                "flutter.darsyar.results",
                """[{"id":"result-1","questionCount":4,"keyedQuestions":3,"correct":"2","wrong":1.8,"unanswered":"1","negativeMarking":"true","answers":{"1":"2","2":2.9,"5":3.9},"answerKey":{"5":1.8}}]""",
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())

        val session = database.studySessionDao().findById("session-1")
        assertEquals(0, session?.weekday)
        assertEquals(960, session?.startMinutes)
        assertEquals(55, session?.durationMinutes)
        assertEquals(false, session?.completed)

        val exam = database.examSheetDao().findById("exam-1")
        assertEquals(20, exam?.questionCount)
        assertEquals(1800, exam?.durationSeconds)
        assertEquals(false, exam?.negativeMarking)
        assertEquals(false, exam?.isCompleted)
        assertEquals("{\"2\":2}", exam?.answersJson)
        assertEquals("[2]", exam?.markedJson)

        val result = database.examResultDao().getAll().single()
        assertEquals(4, result.questionCount)
        assertEquals(3, result.keyedQuestions)
        assertEquals(0, result.correct)
        assertEquals(1, result.wrong)
        assertEquals(0, result.unanswered)
        assertEquals(false, result.negativeMarking)
        assertEquals("{\"2\":2,\"5\":3}", result.answersJson)
        assertEquals("{\"5\":1}", result.answerKeyJson)
    }

    @Test
    fun wrongTypedNullableTaskBooleanRejectsImport() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.tasks",
                """[{"id":"task-1","title":"Task","done":"true"}]""",
            )
            .commit()

        try {
            importer.importIfNeeded()
            throw AssertionError("A string must not be coerced into a legacy boolean.")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("darsyar.tasks"))
        }

        assertEquals(0, database.studyTaskDao().count())
        assertEquals(null, database.appStateDao().get())
    }



    @Test
    fun legacyExamSheetUsesFlutterDefaultsOnlyForMissingOrNullStrings() = runBlocking {
        preferences.edit()
            .putString(
                "flutter.darsyar.exams",
                """[
                    {"questionCount":2},
                    {"id":"","name":"","questionCount":3}
                ]""".trimIndent(),
            )
            .commit()

        assertEquals(LegacyImportOutcome.IMPORTED, importer.importIfNeeded())
        val exams = database.examSheetDao().observeAll().first().associateBy { it.id }
        assertEquals(2, exams.size)
        assertEquals("آزمون", exams["default"]?.name)
        assertEquals(2, exams["default"]?.questionCount)
        assertEquals("", exams[""]?.name)
        assertEquals(3, exams[""]?.questionCount)
    }


}
