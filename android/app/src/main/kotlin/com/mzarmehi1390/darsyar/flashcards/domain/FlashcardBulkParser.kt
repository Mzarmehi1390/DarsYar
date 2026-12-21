package com.mzarmehi1390.darsyar.flashcards.domain

/** One valid flashcard parsed from a bulk-entry line. */
data class FlashcardBulkEntry(
    val lineNumber: Int,
    val question: String,
    val answer: String,
)

object FlashcardBulkParser {
    /** Parses valid question/answer pairs, skipping blank and malformed lines. */
    fun parse(text: String): List<FlashcardBulkEntry> =
        text.lineSequence().mapIndexedNotNull { index, rawLine ->
            val line = rawLine.trim()
            if (line.isBlank()) return@mapIndexedNotNull null

            val delimiterIndex = listOf(line.indexOf('|'), line.indexOf('—'))
                .filter { it >= 0 }
                .minOrNull()
                ?: return@mapIndexedNotNull null
            val question = FlashcardOperations.normalizeCardText(line.substring(0, delimiterIndex))
            val answer = FlashcardOperations.normalizeCardText(line.substring(delimiterIndex + 1))
            if (question.isBlank() || answer.isBlank()) return@mapIndexedNotNull null

            FlashcardBulkEntry(
                lineNumber = index + 1,
                question = question,
                answer = answer,
            )
        }.toList()
}
