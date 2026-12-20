package com.mzarmehi1390.darsyar.features.exams.domain

import com.mzarmehi1390.darsyar.core.common.PersianDigits

/** Result of parsing a pasted answer key before it is merged into a sheet. */
data class AnswerKeyPasteResult(
    val answers: Map<Int, Int> = emptyMap(),
    val ignoredEntries: Int = 0,
) {
    val hasAnswers: Boolean
        get() = answers.isNotEmpty()
}

/**
 * Parses a pasted answer key such as «۱-الف ۲-ب ۳-ج» or a plain sequence
 * such as «الف ب ج د» / «ابجد». Blank or malformed entries are ignored
 * and counted so the editor can show clear clay feedback.
 */
object AnswerKeyPasteParser {
    private val optionByLetter = mapOf(
        "الف" to 0,
        "ا" to 0,
        "أ" to 0,
        "إ" to 0,
        "آ" to 0,
        "a" to 0,
        "ب" to 1,
        "b" to 1,
        "ج" to 2,
        "c" to 2,
        "د" to 3,
        "d" to 3,
    )
    private val numberedPair = Regex("^([0-9]{1,3})-(.+)$")
    private val numberedPrefix = Regex("([0-9]{1,3})\\s*[-ـ–—:=.]+\\s*")
    private val separators = Regex("[\\s,;|]+")

    fun parse(raw: String, questionCount: Int): AnswerKeyPasteResult {
        val safeQuestionCount = questionCount.coerceAtLeast(0)
        val tokens = tokenize(raw)
        if (tokens.isEmpty()) return AnswerKeyPasteResult()

        val numbered = tokens.any { numberedPair.matches(it) }
        val answers = mutableMapOf<Int, Int>()
        var ignored = 0

        if (numbered) {
            tokens.forEach { token ->
                val match = numberedPair.matchEntire(token)
                if (match == null) {
                    ignored += 1
                    return@forEach
                }
                val question = match.groupValues[1].toIntOrNull()
                val option = optionOf(match.groupValues[2])
                if (question == null || option == null || question !in 1..safeQuestionCount) {
                    ignored += 1
                } else {
                    answers[question] = option
                }
            }
        } else {
            var nextQuestion = 1
            tokens.forEach { token ->
                val parsedOptions = parsePlainSequence(token)
                if (parsedOptions == null) {
                    ignored += 1
                    return@forEach
                }
                parsedOptions.forEach { option ->
                    if (nextQuestion <= safeQuestionCount) {
                        answers[nextQuestion] = option
                    } else {
                        ignored += 1
                    }
                    nextQuestion += 1
                }
            }
        }
        return AnswerKeyPasteResult(answers = answers, ignoredEntries = ignored)
    }

    private fun tokenize(raw: String): List<String> {
        val normalized = PersianDigits.toLatinDigits(raw)
            .replace("،", ",")
            .replace("؛", ";")
            .replace("–", "-")
            .replace("—", "-")
            .replace("ـ", "-")
            .replace(numberedPrefix, "$1-")
        return normalized
            .split(separators)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    private fun optionOf(raw: String): Int? =
        optionByLetter[raw.trim().lowercase()]

    private fun parsePlainSequence(token: String): List<Int>? {
        val value = token.trim().lowercase()
        if (value.isEmpty()) return null
        optionOf(value)?.let { return listOf(it) }
        val options = mutableListOf<Int>()
        var index = 0
        while (index < value.length) {
            if (value.startsWith("الف", index)) {
                options += 0
                index += 3
            } else {
                val option = optionOf(value[index].toString()) ?: return null
                options += option
                index += 1
            }
        }
        return options
    }
}
