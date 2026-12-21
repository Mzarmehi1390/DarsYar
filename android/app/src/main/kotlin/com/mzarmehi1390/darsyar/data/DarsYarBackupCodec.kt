package com.mzarmehi1390.darsyar.data

import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.TaskTags
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Portable, versioned JSON contract shared with the legacy Flutter application.
 *
 * Parsing and validation are deliberately completed before a caller can mutate
 * the database. Unknown object properties are ignored for forward compatibility,
 * while unknown schema versions and malformed known fields are rejected.
 */
internal object DarsYarBackupCodec {
    const val APP_NAME = "DarsYar"
    const val SCHEMA_VERSION = 1
    const val MAX_BACKUP_BYTES = 10 * 1024 * 1024

    private val json = Json {
        prettyPrint = true
        prettyPrintIndent = "  "
    }

    private val supportedIncludedCategories = setOf(
        "tasks",
        "studySessions",
        "studyRecords",
        "exams",
        "flashcards",
    )

    fun encode(
        snapshot: DarsYarSnapshot,
        exportedAt: String,
        includedCategories: DarsYarRestoreSelection = DarsYarRestoreSelection.ALL,
    ): String {
        require(includedCategories.hasSelectedCategory) {
            "Select at least one backup category to export."
        }
        if (includedCategories.exams) {
            require(snapshot.exams.isNotEmpty()) { "A backup must contain at least one exam sheet." }
        }
        val tasks = if (includedCategories.tasks) snapshot.tasks else emptyList()
        val studySessions = if (includedCategories.studySessions) snapshot.studySessions else emptyList()
        val studyRecords = if (includedCategories.studyRecords) snapshot.studyRecords else emptyList()
        val exams = if (includedCategories.exams) snapshot.exams else emptyList()
        val results = if (includedCategories.exams) snapshot.results else emptyList()
        val flashcardDecks = if (includedCategories.flashcards) snapshot.flashcardDecks else emptyList()
        val flashcards = if (includedCategories.flashcards) snapshot.flashcards else emptyList()
        val activeId = if (includedCategories.exams) {
            snapshot.activeExamId
                ?.takeIf { requested -> snapshot.exams.any { it.id == requested } }
                ?: snapshot.exams.first().id
        } else {
            null
        }
        val payload = buildJsonObject {
            put("app", JsonPrimitive(APP_NAME))
            put("schemaVersion", JsonPrimitive(SCHEMA_VERSION))
            put("exportedAt", JsonPrimitive(exportedAt))
            if (includedCategories != DarsYarRestoreSelection.ALL) {
                put("includedCategories", buildJsonArray {
                    if (includedCategories.tasks) add(JsonPrimitive("tasks"))
                    if (includedCategories.studySessions) add(JsonPrimitive("studySessions"))
                    if (includedCategories.studyRecords) add(JsonPrimitive("studyRecords"))
                    if (includedCategories.exams) add(JsonPrimitive("exams"))
                    if (includedCategories.flashcards) add(JsonPrimitive("flashcards"))
                })
            }
            put("activeExamId", activeId?.let { JsonPrimitive(it) } ?: JsonNull)
            put("tasks", buildJsonArray {
                tasks.forEach { task ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(task.id))
                        put("title", JsonPrimitive(task.title))
                        put("subject", JsonPrimitive(task.subject))
                        put("done", JsonPrimitive(task.done))
                        putNullable("dueDate", task.dueDate)
                        val reminderDaysBefore = task.reminderDaysBefore
                        if (reminderDaysBefore != null) {
                            put("reminderDaysBefore", JsonPrimitive(reminderDaysBefore))
                        }
                        if (task.reminderMinuteOfDay != TaskReminder.DEFAULT_MINUTE_OF_DAY) {
                            put("reminderMinuteOfDay", JsonPrimitive(task.reminderMinuteOfDay))
                        }
                        if (task.priority != TaskPriority.Normal) {
                            put("priority", JsonPrimitive(task.priority.storageValue))
                        }
                        val tags = TaskTags.sanitize(task.tags)
                        if (tags.isNotEmpty()) {
                            put("tags", buildJsonArray {
                                tags.forEach { tag -> add(JsonPrimitive(tag)) }
                            })
                        }
                    })
                }
            })
            put("studySessions", buildJsonArray {
                studySessions.forEach { session ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(session.id))
                        put("title", JsonPrimitive(session.title))
                        put("subject", JsonPrimitive(session.subject))
                        put("weekday", JsonPrimitive(session.weekday))
                        put("startMinutes", JsonPrimitive(session.startMinutes))
                        put("durationMinutes", JsonPrimitive(session.durationMinutes))
                        put("completed", JsonPrimitive(session.completed))
                        putNullable("scheduledDate", session.scheduledDate)
                    })
                }
            })
            put("studyRecords", buildJsonArray {
                studyRecords.forEach { record ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(record.id))
                        put("subject", JsonPrimitive(record.subject))
                        put("startedAtEpochMillis", JsonPrimitive(record.startedAtEpochMillis))
                        put("endedAtEpochMillis", JsonPrimitive(record.endedAtEpochMillis))
                        put("durationSeconds", JsonPrimitive(record.durationSeconds))
                        put("dateKey", JsonPrimitive(record.dateKey))
                        putNullable("linkedScheduledSessionId", record.linkedScheduledSessionId)
                    })
                }
            })
            put("exams", buildJsonArray {
                exams.forEach { exam ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(exam.id))
                        put("name", JsonPrimitive(exam.name))
                        put("questionCount", JsonPrimitive(exam.questionCount))
                        put("durationSeconds", JsonPrimitive(exam.durationSeconds))
                        put("negativeMarking", JsonPrimitive(exam.negativeMarking))
                        put("isCompleted", JsonPrimitive(exam.isCompleted))
                        put("answers", exam.answers.toJsonObject())
                        put("answerKey", exam.answerKey.toJsonObject())
                        put("marked", buildJsonArray {
                            exam.marked.sorted().forEach { add(JsonPrimitive(it)) }
                        })
                        putNullable("scheduledDate", exam.scheduledDate)
                    })
                }
            })
            put("results", buildJsonArray {
                results.forEach { result ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(result.id))
                        putNullable("examId", result.examId)
                        put("examName", JsonPrimitive(result.examName))
                        put("completedAt", JsonPrimitive(result.completedAt))
                        put("questionCount", JsonPrimitive(result.questionCount))
                        put("correct", JsonPrimitive(result.correct))
                        put("wrong", JsonPrimitive(result.wrong))
                        put("unanswered", JsonPrimitive(result.unanswered))
                        put("keyedQuestions", JsonPrimitive(result.keyedQuestions))
                        put("percentage", result.percentage?.let(::JsonPrimitive) ?: JsonNull)
                        put("negativeMarking", JsonPrimitive(result.negativeMarking))
                        put("answers", result.answers.toJsonObject())
                        put("answerKey", result.answerKey.toJsonObject())
                    })
                }
            })
            put("flashcardDecks", buildJsonArray {
                flashcardDecks.forEach { deck ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(deck.id))
                        put("subject", JsonPrimitive(deck.subject))
                        val reviewDate = deck.reviewDate
                        if (reviewDate != null) put("reviewDate", JsonPrimitive(reviewDate))
                    })
                }
            })
            put("flashcards", buildJsonArray {
                flashcards.forEach { card ->
                    add(buildJsonObject {
                        put("id", JsonPrimitive(card.id))
                        put("deckId", JsonPrimitive(card.deckId))
                        put("question", JsonPrimitive(card.question))
                        put("answer", JsonPrimitive(card.answer))
                        put("known", JsonPrimitive(card.known))
                    })
                }
            })
        }
        return json.encodeToString(JsonElement.serializer(), payload)
    }

    fun validateExportSize(raw: String) {
        val encodedBytes = raw.toByteArray(Charsets.UTF_8).size
        if (encodedBytes > MAX_BACKUP_BYTES) {
            throw BackupPayloadTooLargeException(MAX_BACKUP_BYTES)
        }
    }

    fun decode(raw: String): DarsYarSnapshot = decodeDocument(raw).snapshot

    fun decodeDocument(raw: String): DarsYarBackupDocument {
        val root = try {
            json.parseToJsonElement(raw).jsonObject
        } catch (exception: Exception) {
            throw BackupFormatException("Malformed backup JSON.", exception)
        }
        val includedCategories = decodeIncludedCategories(root)
        val hasCategoryMetadata = root.containsKey("includedCategories")

        if (root["app"].stringValue("app") != APP_NAME ||
            root["schemaVersion"].intValue("schemaVersion") != SCHEMA_VERSION
        ) {
            throw BackupFormatException("Unsupported backup format or schema version.")
        }

        val tasks = root.requiredArray("tasks").mapIndexed { index, element ->
            val item = element.objectValue("tasks[$index]")
            val dueDate = item.optionalString("dueDate", "tasks[$index]").also {
                validateDate(it, "tasks[$index].dueDate")
            }
            val reminderDaysBefore = item.optionalInt("reminderDaysBefore", "tasks[$index]")
            if (reminderDaysBefore != null) {
                if (!TaskReminder.isValidDaysBefore(reminderDaysBefore)) {
                    invalid("tasks[$index].reminderDaysBefore")
                }
                if (dueDate == null) invalid("tasks[$index].reminderDaysBefore")
            }
            val reminderMinuteOfDay = item["reminderMinuteOfDay"]
                ?.intValue("tasks[$index].reminderMinuteOfDay")
                ?: TaskReminder.DEFAULT_MINUTE_OF_DAY
            if (!TaskReminder.isValidMinuteOfDay(reminderMinuteOfDay)) {
                invalid("tasks[$index].reminderMinuteOfDay")
            }
            val priority = item.optionalString("priority", "tasks[$index]")?.let { raw ->
                TaskPriority.parseOrNull(raw) ?: invalid("tasks[$index].priority")
            } ?: TaskPriority.default
            val tags = decodeTaskTags(item, "tasks[$index]")
            StudyTask(
                id = item.requiredString("id", "tasks[$index]"),
                title = item.requiredString("title", "tasks[$index]"),
                subject = item.optionalString("subject", "tasks[$index]") ?: "عمومی",
                done = item.optionalBoolean("done", "tasks[$index]") ?: false,
                dueDate = dueDate,
                reminderDaysBefore = reminderDaysBefore,
                priority = priority,
                tags = tags,
                reminderMinuteOfDay = reminderMinuteOfDay,
            )
        }
        validateUniqueIds(tasks.map { it.id }, "tasks")

        val sessions = root.requiredArray("studySessions").mapIndexed { index, element ->
            val item = element.objectValue("studySessions[$index]")
            val weekday = item.optionalInt("weekday", "studySessions[$index]") ?: 0
            val start = item.optionalInt("startMinutes", "studySessions[$index]") ?: 960
            val duration = item.optionalInt("durationMinutes", "studySessions[$index]") ?: 55
            if (weekday !in 0..6) invalid("studySessions[$index].weekday")
            if (start !in 0 until 1440) invalid("studySessions[$index].startMinutes")
            if (duration < 1 || duration > 1440 - start) {
                invalid("studySessions[$index].durationMinutes")
            }
            val date = item.optionalString("scheduledDate", "studySessions[$index]")
            validateDate(date, "studySessions[$index].scheduledDate")
            StudySession(
                id = item.requiredString("id", "studySessions[$index]"),
                title = item.requiredString("title", "studySessions[$index]"),
                subject = item.optionalString("subject", "studySessions[$index]") ?: "عمومی",
                weekday = weekday,
                startMinutes = start,
                durationMinutes = duration,
                completed = item.optionalBoolean("completed", "studySessions[$index]") ?: false,
                scheduledDate = date,
            )
        }
        validateUniqueIds(sessions.map { it.id }, "studySessions")

        val exams = root.requiredArray("exams").mapIndexed { index, element ->
            val item = element.objectValue("exams[$index]")
            val count = item.optionalInt("questionCount", "exams[$index]") ?: 20
            val duration = item.optionalInt("durationSeconds", "exams[$index]") ?: 1800
            if (count !in 1..200) invalid("exams[$index].questionCount")
            if (duration !in 1..86400) invalid("exams[$index].durationSeconds")
            val answers = item.optionalQuestionMap("answers", count, "exams[$index]")
            val answerKey = item.optionalQuestionMap("answerKey", count, "exams[$index]")
            val marked = item.optionalQuestionSet("marked", count, "exams[$index]")
            val scheduledDate = item.optionalString("scheduledDate", "exams[$index]")
            validateDate(scheduledDate, "exams[$index].scheduledDate")
            ExamSheet(
                id = item.requiredString("id", "exams[$index]"),
                name = item.requiredString("name", "exams[$index]"),
                questionCount = count,
                durationSeconds = duration,
                negativeMarking = item.optionalBoolean("negativeMarking", "exams[$index]") ?: false,
                isCompleted = item.optionalBoolean("isCompleted", "exams[$index]") ?: false,
                answers = answers,
                answerKey = answerKey,
                marked = marked,
                scheduledDate = scheduledDate,
            )
        }
        if (includedCategories.exams && exams.isEmpty()) {
            throw BackupFormatException("Backup has no exam sheets.")
        }
        validateUniqueIds(exams.map { it.id }, "exams")

        // Missing studyRecords identifies a legacy backup and means empty history.
        val studyRecordElements = when (val element = root["studyRecords"]) {
            null -> JsonArray(emptyList())
            is JsonArray -> element
            else -> invalid("studyRecords")
        }
        val studyRecords = studyRecordElements.mapIndexed { index, element ->
            val scope = "studyRecords[$index]"
            val item = element.objectValue(scope)
            val startedAt = item.optionalLong("startedAtEpochMillis", scope) ?: invalid("$scope.startedAtEpochMillis")
            val endedAt = item.optionalLong("endedAtEpochMillis", scope) ?: invalid("$scope.endedAtEpochMillis")
            val duration = item.optionalInt("durationSeconds", scope) ?: invalid("$scope.durationSeconds")
            val dateKey = item.requiredString("dateKey", scope)
            validateDate(dateKey, "$scope.dateKey")
            if (startedAt < 0L || endedAt <= startedAt || duration <= 0 ||
                duration.toLong() > (endedAt - startedAt) / 1000L + 1L
            ) invalid("$scope.interval")
            StudyRecord(
                id = item.requiredString("id", scope),
                subject = item.optionalString("subject", scope)?.takeIf(String::isNotBlank) ?: "عمومی",
                startedAtEpochMillis = startedAt,
                endedAtEpochMillis = endedAt,
                durationSeconds = duration,
                dateKey = dateKey,
                linkedScheduledSessionId = item.optionalString("linkedScheduledSessionId", scope),
            )
        }
        validateUniqueIds(studyRecords.map { it.id }, "studyRecords")

        val resultElements = root.requiredArray("results")
        // Flutter accepts missing/empty result IDs and does not enforce result-ID
        // uniqueness. Room uses the ID as a primary key, so normalize collisions
        // deterministically instead of rejecting a valid legacy backup or silently
        // replacing one historical result with another during restore.
        val preferredResultIds = resultElements.mapIndexed { index, element ->
            element.objectValue("results[$index]")
                .optionalString("id", "results[$index]")
                ?.takeIf(String::isNotEmpty)
        }
        val reservedResultIds = preferredResultIds.filterNotNull().toSet()
        val assignedResultIds = hashSetOf<String>()
        val results = resultElements.mapIndexed { index, element ->
            val item = element.objectValue("results[$index]")
            val preferredId = preferredResultIds[index]
            val resultId = preferredId
                ?.takeIf(assignedResultIds::add)
                ?: generateUniqueLegacyResultId(index, reservedResultIds, assignedResultIds).also {
                    assignedResultIds += it
                }
            val count = item.optionalInt("questionCount", "results[$index]") ?: 0
            val keyed = item.optionalInt("keyedQuestions", "results[$index]") ?: 0
            val correct = item.optionalInt("correct", "results[$index]") ?: 0
            val wrong = item.optionalInt("wrong", "results[$index]") ?: 0
            val unanswered = item.optionalInt("unanswered", "results[$index]") ?: 0
            if (count !in 0..200 || keyed !in 0..count ||
                correct !in 0..keyed || wrong !in 0..(keyed - correct) ||
                unanswered !in 0..count
            ) invalid("results[$index].score")
            val percentage = item.optionalDouble("percentage", "results[$index]")
            if (percentage != null && percentage !in 0.0..100.0) {
                invalid("results[$index].percentage")
            }
            ExamResult(
                id = resultId,
                examId = item.optionalString("examId", "results[$index]"),
                examName = item.optionalString("examName", "results[$index]") ?: "آزمون",
                completedAt = item.optionalString("completedAt", "results[$index]") ?: "",
                questionCount = count,
                correct = correct,
                wrong = wrong,
                unanswered = unanswered,
                keyedQuestions = keyed,
                percentage = percentage,
                negativeMarking = item.optionalBoolean("negativeMarking", "results[$index]") ?: false,
                answers = item.optionalQuestionMap("answers", count, "results[$index]", nullAsEmpty = false),
                answerKey = item.optionalQuestionMap("answerKey", count, "results[$index]", nullAsEmpty = false),
            )
        }
        validateUniqueIds(results.map { it.id }, "results")

        // Older backups have no flashcard collections and restore as empty decks.
        val deckElements = root.optionalArray("flashcardDecks")
        val flashcardDecks = deckElements.mapIndexed { index, element ->
            val scope = "flashcardDecks[$index]"
            val item = element.objectValue(scope)
            val reviewDate = item.optionalString("reviewDate", scope)
            validateDate(reviewDate, "$scope.reviewDate")
            FlashcardDeck(
                id = item.requiredString("id", scope),
                subject = item.requiredString("subject", scope),
                reviewDate = reviewDate,
            )
        }
        validateUniqueIds(flashcardDecks.map { it.id }, "flashcardDecks")

        val cardElements = root.optionalArray("flashcards")
        val deckIds = flashcardDecks.mapTo(hashSetOf()) { it.id }
        val flashcards = cardElements.mapIndexed { index, element ->
            val scope = "flashcards[$index]"
            val item = element.objectValue(scope)
            val deckId = item.requiredString("deckId", scope)
            if (deckId !in deckIds) invalid("$scope.deckId")
            Flashcard(
                id = item.requiredString("id", scope),
                deckId = deckId,
                question = item.requiredString("question", scope),
                answer = item.requiredString("answer", scope),
                known = item.optionalBoolean("known", scope) ?: false,
            )
        }
        validateUniqueIds(flashcards.map { it.id }, "flashcards")

        if (!includedCategories.tasks && tasks.isNotEmpty()) invalid("includedCategories.tasks")
        if (!includedCategories.studySessions && sessions.isNotEmpty()) invalid("includedCategories.studySessions")
        if (!includedCategories.studyRecords && studyRecords.isNotEmpty()) invalid("includedCategories.studyRecords")
        if (!includedCategories.exams && (exams.isNotEmpty() || results.isNotEmpty())) {
            invalid("includedCategories.exams")
        }
        if (!includedCategories.flashcards && (flashcardDecks.isNotEmpty() || flashcards.isNotEmpty())) {
            invalid("includedCategories.flashcards")
        }
        if (hasCategoryMetadata && includedCategories.studyRecords && root["studyRecords"] == null) {
            invalid("studyRecords")
        }
        if (hasCategoryMetadata && includedCategories.flashcards &&
            (root["flashcardDecks"] == null || root["flashcards"] == null)
        ) {
            invalid("flashcards")
        }

        // Flutter treats a missing, stale, or non-string active ID as a
        // recoverable selection issue and falls back to the first exam.
        val requestedActiveId = (root["activeExamId"] as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.content
        if (!includedCategories.exams && requestedActiveId != null) invalid("activeExamId")
        val activeId = requestedActiveId
            ?.takeIf { requested -> exams.any { it.id == requested } }
            ?: exams.firstOrNull()?.id

        return DarsYarBackupDocument(
            snapshot = DarsYarSnapshot(
                tasks = tasks,
                studySessions = sessions,
                studyRecords = studyRecords,
                exams = exams,
                results = results,
                activeExamId = activeId,
                flashcardDecks = flashcardDecks,
                flashcards = flashcards,
            ),
            includedCategories = includedCategories,
        )
    }

    private fun decodeIncludedCategories(root: JsonObject): DarsYarRestoreSelection {
        val element = root["includedCategories"] ?: return DarsYarRestoreSelection.ALL
        val array = element as? JsonArray ?: invalid("includedCategories")
        val names = array.mapIndexed { index, value ->
            val primitive = value as? JsonPrimitive ?: invalid("includedCategories[$index]")
            if (!primitive.isString) invalid("includedCategories[$index]")
            primitive.content
        }
        if (names.size != names.toSet().size || names.any { it !in supportedIncludedCategories }) {
            invalid("includedCategories")
        }
        val selection = DarsYarRestoreSelection(
            tasks = "tasks" in names,
            studySessions = "studySessions" in names,
            studyRecords = "studyRecords" in names,
            exams = "exams" in names,
            flashcards = "flashcards" in names,
        )
        if (!selection.hasSelectedCategory) invalid("includedCategories")
        return selection
    }

    private fun JsonObject.optionalArray(key: String): JsonArray = when (val element = this[key]) {
        null -> JsonArray(emptyList())
        is JsonArray -> element
        else -> invalid(key)
    }

    /** Missing tags files are legacy backups and restore with no task tags. */
    private fun decodeTaskTags(item: JsonObject, scope: String): List<String> {
        val element = item["tags"] ?: return emptyList()
        if (element === JsonNull) return emptyList()
        val array = element as? JsonArray ?: invalid("$scope.tags")
        val rawTags = array.mapIndexed { tagIndex, raw ->
            val primitive = raw as? JsonPrimitive
                ?: invalid("$scope.tags[$tagIndex]")
            if (!primitive.isString) invalid("$scope.tags[$tagIndex]")
            val content = primitive.content
            if (content.isBlank() || content.trim().removePrefix("#").trim().length > TaskTags.MAX_TAG_LENGTH) {
                invalid("$scope.tags[$tagIndex]")
            }
            content
        }
        if (rawTags.size > TaskTags.MAX_TAGS) invalid("$scope.tags")
        return TaskTags.sanitize(rawTags)
    }

    private fun JsonObject.requiredArray(key: String): JsonArray =
        this[key]?.let { element ->
            element as? JsonArray ?: invalid(key)
        } ?: invalid(key)

    private fun JsonElement?.intValue(field: String): Int {
        val primitive = this as? JsonPrimitive ?: invalid(field)
        if (primitive.isString) invalid(field)
        val value = primitive.doubleOrNull ?: invalid(field)
        if (!value.isFinite() ||
            value % 1.0 != 0.0 ||
            value < Int.MIN_VALUE ||
            value > Int.MAX_VALUE
        ) {
            invalid(field)
        }
        return value.toInt()
    }

    private fun JsonElement?.stringValue(field: String): String =
        this?.jsonPrimitive?.takeIf { it.isString }?.content ?: invalid(field)

    private fun JsonObject.requiredString(key: String, scope: String = ""): String =
        optionalString(key, scope)?.takeIf { it.isNotBlank() } ?: invalid("$scope.$key")

    private fun JsonObject.optionalString(key: String, scope: String): String? {
        val element = this[key] ?: return null
        if (element === JsonNull) return null
        val primitive = element as? JsonPrimitive ?: invalid("$scope.$key")
        if (!primitive.isString) invalid("$scope.$key")
        return primitive.content
    }

    private fun JsonObject.optionalBoolean(key: String, scope: String): Boolean? {
        val element = this[key] ?: return null
        if (element === JsonNull) return null
        return (element as? JsonPrimitive)?.booleanOrNull ?: invalid("$scope.$key")
    }

    private fun JsonObject.optionalLong(key: String, scope: String): Long? {
        val element = this[key] ?: return null
        if (element === JsonNull) return null
        val primitive = element as? JsonPrimitive ?: invalid("$scope.$key")
        if (primitive.isString) invalid("$scope.$key")
        return primitive.longOrNull ?: invalid("$scope.$key")
    }

    private fun JsonObject.optionalInt(key: String, scope: String): Int? {
        val element = this[key] ?: return null
        if (element === JsonNull) return null
        return element.intValue("$scope.$key")
    }

    private fun JsonObject.optionalDouble(key: String, scope: String): Double? {
        val element = this[key] ?: return null
        if (element === JsonNull) return null
        val value = (element as? JsonPrimitive)?.doubleOrNull ?: invalid("$scope.$key")
        if (!value.isFinite()) invalid("$scope.$key")
        return value
    }

    private fun generateUniqueLegacyResultId(
        index: Int,
        reservedIds: Set<String>,
        assignedIds: Set<String>,
    ): String {
        val base = "legacy-result-$index"
        var candidate = base
        var suffix = 1
        while (candidate in reservedIds || candidate in assignedIds) {
            candidate = "$base-$suffix"
            suffix++
        }
        return candidate
    }

    private fun JsonObject.optionalQuestionMap(
        key: String,
        questionCount: Int,
        scope: String,
        nullAsEmpty: Boolean = true,
    ): Map<Int, Int> {
        val element = this[key] ?: return emptyMap()
        if (element === JsonNull) {
            if (nullAsEmpty) return emptyMap()
            invalid("$scope.$key")
        }
        val source = element as? JsonObject ?: invalid("$scope.$key")
        return buildMap {
            source.forEach { (rawQuestion, rawAnswer) ->
                val question = rawQuestion.toIntOrNull() ?: invalid("$scope.$key")
                val answer = rawAnswer.intValue("$scope.$key")
                if (question !in 1..questionCount || answer !in 0..3) {
                    invalid("$scope.$key")
                }
                if (containsKey(question)) invalid("$scope.$key")
                put(question, answer)
            }
        }
    }

    private fun JsonObject.optionalQuestionSet(
        key: String,
        questionCount: Int,
        scope: String,
    ): Set<Int> {
        val element = this[key] ?: return emptySet()
        if (element === JsonNull) return emptySet()
        val source = element as? JsonArray ?: invalid("$scope.$key")
        return buildSet {
            source.forEach { raw ->
                val question = raw.intValue("$scope.$key")
                if (question !in 1..questionCount || !add(question)) invalid("$scope.$key")
            }
        }
    }

    private fun JsonObject.toJsonObject(): JsonObject = buildJsonObject {
        this@toJsonObject.toSortedMap().forEach { (question, answer) ->
            put(question.toString(), answer)
        }
    }

    private fun Map<Int, Int>.toJsonObject(): JsonObject = buildJsonObject {
        this@toJsonObject.toSortedMap().forEach { (question, answer) ->
            put(question.toString(), JsonPrimitive(answer))
        }
    }

    private fun JsonObjectBuilder.putNullable(key: String, value: String?) {
        if (value == null) {
            put(key, JsonNull)
        } else {
            put(key, JsonPrimitive(value))
        }
    }

    private fun validateUniqueIds(ids: List<String>, collection: String) {
        if (ids.any(String::isBlank) || ids.size != ids.toSet().size) {
            invalid("$collection IDs")
        }
    }

    private fun validateDate(value: String?, field: String) {
        if (value == null) return
        try {
            if (LocalDate.parse(value).toString() != value) invalid(field)
        } catch (exception: DateTimeParseException) {
            invalid(field)
        }
    }

    private fun invalid(field: String): Nothing =
        throw BackupFormatException("Invalid backup field: $field.")

    private fun JsonElement.objectValue(field: String): JsonObject =
        this as? JsonObject ?: invalid(field)
}

data class DarsYarBackupDocument(
    val snapshot: DarsYarSnapshot,
    val includedCategories: DarsYarRestoreSelection,
)

class BackupFormatException(
    message: String,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause)
