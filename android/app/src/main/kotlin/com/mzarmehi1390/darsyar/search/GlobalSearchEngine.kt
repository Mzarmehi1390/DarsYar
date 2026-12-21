package com.mzarmehi1390.darsyar.search

import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.features.exams.domain.ExamHistoryDateTime
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import java.time.ZoneId

enum class SearchFilter {
    All,
    Tasks,
    Sessions,
    ExamSheets,
    ExamResults,
    Flashcards,
}

data class GlobalSearchResults(
    val tasks: List<StudyTask> = emptyList(),
    val sessions: List<StudySession> = emptyList(),
    val examSheets: List<ExamSheet> = emptyList(),
    val examResults: List<ExamResult> = emptyList(),
    val flashcardDecks: List<FlashcardDeck> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
) {
    val totalCount: Int
        get() = tasks.size + sessions.size + examSheets.size + examResults.size +
            flashcardDecks.size + flashcards.size
}

/**
 * Pure, presentation-only search across the app's existing collections.
 *
 * Queries match titles, subjects, exam names and dates in Persian or Latin
 * digits, with Arabic letter variants and separators normalized. Every token
 * must match, and a blank query returns no results so the screen can show its
 * calm prompt instead of dumping the whole database.
 */
object GlobalSearchEngine {
    private val whitespace = Regex("\\s+")
    private val weekdayNames = listOf(
        "یکشنبه",
        "دوشنبه",
        "سه‌شنبه",
        "چهارشنبه",
        "پنجشنبه",
        "جمعه",
        "شنبه",
    )

    fun search(
        query: String,
        filter: SearchFilter,
        tasks: List<StudyTask>,
        sessions: List<StudySession>,
        examSheets: List<ExamSheet>,
        examResults: List<ExamResult>,
        flashcardDecks: List<FlashcardDeck> = emptyList(),
        flashcards: List<Flashcard> = emptyList(),
    ): GlobalSearchResults {
        val tokens = normalizeQuery(query).split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return GlobalSearchResults()
        val deckSubjectById = flashcardDecks.associate { deck -> deck.id to deck.subject }

        return GlobalSearchResults(
            tasks = if (filter == SearchFilter.All || filter == SearchFilter.Tasks) {
                tasks.filter { task ->
                    matches(
                        tokens,
                        joinFields(
                            task.title,
                            task.subject,
                            dateText(task.dueDate),
                            task.tags.joinToString(" "),
                        ),
                    )
                }
            } else {
                emptyList()
            },
            sessions = if (filter == SearchFilter.All || filter == SearchFilter.Sessions) {
                sessions.filter { session ->
                    val dateOrWeekday = if (session.scheduledDate != null) {
                        dateText(session.scheduledDate)
                    } else {
                        weekdayNames.getOrElse(session.weekday) { "" }
                    }
                    matches(tokens, joinFields(session.title, session.subject, dateOrWeekday))
                }
            } else {
                emptyList()
            },
            examSheets = if (filter == SearchFilter.All || filter == SearchFilter.ExamSheets) {
                examSheets.filter { sheet ->
                    matches(tokens, joinFields(sheet.name, dateText(sheet.scheduledDate)))
                }
            } else {
                emptyList()
            },
            examResults = if (filter == SearchFilter.All || filter == SearchFilter.ExamResults) {
                examResults.filter { result ->
                    matches(tokens, joinFields(result.examName, instantText(result.completedAt)))
                }
            } else {
                emptyList()
            },
            flashcardDecks = if (filter == SearchFilter.All || filter == SearchFilter.Flashcards) {
                flashcardDecks.filter { deck ->
                    matches(tokens, joinFields(deck.subject, dateText(deck.reviewDate)))
                }
            } else {
                emptyList()
            },
            flashcards = if (filter == SearchFilter.All || filter == SearchFilter.Flashcards) {
                flashcards.filter { card ->
                    matches(
                        tokens,
                        joinFields(
                            card.question,
                            card.answer,
                            deckSubjectById[card.deckId],
                        ),
                    )
                }
            } else {
                emptyList()
            },
        )
    }

    private fun matches(tokens: List<String>, haystack: String): Boolean {
        val normalizedHaystack = normalize(haystack)
        return tokens.all { token -> normalizedHaystack.contains(token) }
    }

    private fun joinFields(vararg values: String?): String =
        values.asSequence().filterNot { it.isNullOrBlank() }.joinToString(" ")

    private fun normalizeQuery(value: String): String = normalize(value)

    private fun normalize(value: String): String =
        PersianDigits.toLatinDigits(value)
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('\u200c', ' ')
            .replace('-', '/')
            .replace(whitespace, " ")
            .trim()
            .lowercase()

    private fun dateText(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val date = PlannerCalendar.parseDateKey(raw)
            ?: runCatching { LocalDate.parse(raw) }.getOrNull()
        if (date == null) return raw
        val jalali = PersianDigits.toPersianDigits(
            JalaliDate.fromGregorian(date).toDisplayString(),
        )
        return "$raw $date $jalali"
    }

    private fun instantText(raw: String): String {
        if (raw.isBlank()) return ""
        val date = ExamHistoryDateTime.parseInstant(raw)
            ?.atZone(ZoneId.systemDefault())
            ?.toLocalDate()
        if (date == null) return raw
        val jalali = PersianDigits.toPersianDigits(
            JalaliDate.fromGregorian(date).toDisplayString(),
        )
        return "$raw $date $jalali"
    }
}
