package com.mzarmehi1390.darsyar.data

import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.TaskTags
import com.mzarmehi1390.darsyar.core.database.entity.ExamResultEntity
import com.mzarmehi1390.darsyar.core.database.entity.ExamSheetEntity
import com.mzarmehi1390.darsyar.core.database.entity.FlashcardCardEntity
import com.mzarmehi1390.darsyar.core.database.entity.FlashcardDeckEntity
import com.mzarmehi1390.darsyar.core.database.entity.StudyRecordEntity
import com.mzarmehi1390.darsyar.core.database.entity.StudySessionEntity
import com.mzarmehi1390.darsyar.core.database.entity.StudyTaskEntity
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import org.json.JSONArray
import org.json.JSONObject

internal fun StudyTask.toEntity() = StudyTaskEntity(
    id = id,
    title = title,
    subject = subject,
    isDone = done,
    dueDate = dueDate,
    reminderDaysBefore = reminderDaysBefore,
    priority = priority.storageValue,
    tags = TaskTags.toStorage(tags),
    reminderMinuteOfDay = TaskReminder.sanitizeMinuteOfDay(reminderMinuteOfDay),
)

internal fun StudyTaskEntity.toDomain() = StudyTask(
    id = id,
    title = title,
    subject = subject,
    done = isDone,
    dueDate = dueDate,
    reminderDaysBefore = reminderDaysBefore,
    priority = TaskPriority.fromStorage(priority),
    tags = TaskTags.fromStorage(tags),
    reminderMinuteOfDay = TaskReminder.sanitizeMinuteOfDay(reminderMinuteOfDay),
)

internal fun StudySession.toEntity() = StudySessionEntity(
    id = id,
    title = title,
    subject = subject,
    weekday = weekday,
    startMinutes = startMinutes,
    durationMinutes = durationMinutes,
    completed = completed,
    scheduledDate = scheduledDate,
)

internal fun StudySessionEntity.toDomain() = StudySession(
    id = id,
    title = title,
    subject = subject,
    weekday = weekday,
    startMinutes = startMinutes,
    durationMinutes = durationMinutes,
    completed = completed,
    scheduledDate = scheduledDate,
)

internal fun ExamSheet.toEntity() = ExamSheetEntity(
    id = id,
    name = name,
    questionCount = questionCount,
    durationSeconds = durationSeconds,
    negativeMarking = negativeMarking,
    isCompleted = isCompleted,
    answersJson = answers.toJsonObject(),
    answerKeyJson = answerKey.toJsonObject(),
    markedJson = marked.toJsonArray(),
    scheduledDate = scheduledDate,
)

internal fun ExamSheetEntity.toDomain() = ExamSheet(
    id = id,
    name = name,
    questionCount = questionCount,
    durationSeconds = durationSeconds,
    negativeMarking = negativeMarking,
    isCompleted = isCompleted,
    answers = answersJson.toIntMap(),
    answerKey = answerKeyJson.toIntMap(),
    marked = markedJson.toIntSet(),
    scheduledDate = scheduledDate,
)

internal fun ExamResult.toEntity() = ExamResultEntity(
    id = id,
    examId = examId,
    examName = examName,
    completedAt = completedAt,
    questionCount = questionCount,
    correct = correct,
    wrong = wrong,
    unanswered = unanswered,
    keyedQuestions = keyedQuestions,
    percentage = percentage,
    negativeMarking = negativeMarking,
    answersJson = answers.toJsonObject(),
    answerKeyJson = answerKey.toJsonObject(),
)

internal fun ExamResultEntity.toDomain() = ExamResult(
    id = id,
    examId = examId,
    examName = examName,
    completedAt = completedAt,
    questionCount = questionCount,
    correct = correct,
    wrong = wrong,
    unanswered = unanswered,
    keyedQuestions = keyedQuestions,
    percentage = percentage,
    negativeMarking = negativeMarking,
    answers = answersJson.toIntMap(),
    answerKey = answerKeyJson.toIntMap(),
)

private fun Map<Int, Int>.toJsonObject(): String = JSONObject().apply {
    for ((question, answer) in this@toJsonObject) put(question.toString(), answer)
}.toString()

private fun Set<Int>.toJsonArray(): String = JSONArray().apply {
    this@toJsonArray.sorted().forEach { put(it) }
}.toString()

private fun String.toIntMap(): Map<Int, Int> = runCatching {
    val json = JSONObject(this)
    buildMap {
        val keys = json.keys()
        while (keys.hasNext()) {
            val rawKey = keys.next()
            val question = rawKey.toIntOrNull() ?: continue
            if (!json.isNull(rawKey)) put(question, json.getInt(rawKey))
        }
    }
}.getOrDefault(emptyMap())

private fun String.toIntSet(): Set<Int> = runCatching {
    val json = JSONArray(this)
    buildSet {
        for (index in 0 until json.length()) {
            if (!json.isNull(index)) add(json.getInt(index))
        }
    }
}.getOrDefault(emptySet())

internal fun StudyRecord.toEntity() = StudyRecordEntity(
    id = id,
    subject = subject,
    startedAtEpochMillis = startedAtEpochMillis,
    endedAtEpochMillis = endedAtEpochMillis,
    durationSeconds = durationSeconds,
    dateKey = dateKey,
    linkedScheduledSessionId = linkedScheduledSessionId,
)

internal fun StudyRecordEntity.toDomain() = StudyRecord(
    id = id,
    subject = subject,
    startedAtEpochMillis = startedAtEpochMillis,
    endedAtEpochMillis = endedAtEpochMillis,
    durationSeconds = durationSeconds,
    dateKey = dateKey,
    linkedScheduledSessionId = linkedScheduledSessionId,
)

internal fun FlashcardDeck.toEntity() = FlashcardDeckEntity(
    id = id,
    subject = subject,
    reviewDate = reviewDate,
)

internal fun FlashcardDeckEntity.toDomain() = FlashcardDeck(
    id = id,
    subject = subject,
    reviewDate = reviewDate,
)

internal fun Flashcard.toEntity() = FlashcardCardEntity(
    id = id,
    deckId = deckId,
    question = question,
    answer = answer,
    isKnown = known,
)

internal fun FlashcardCardEntity.toDomain() = Flashcard(
    id = id,
    deckId = deckId,
    question = question,
    answer = answer,
    known = isKnown,
)
