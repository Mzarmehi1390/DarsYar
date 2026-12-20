package com.mzarmehi1390.darsyar.features.exams.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerKeyPasteParserTest {
    @Test
    fun parsesNumberedPersianKeyAndFillsEveryQuestion() {
        val result = AnswerKeyPasteParser.parse("۱-الف ۲-ب ۳-ج ۴-د", 4)

        assertEquals(mapOf(1 to 0, 2 to 1, 3 to 2, 4 to 3), result.answers)
        assertEquals(0, result.ignoredEntries)
        assertTrue(result.hasAnswers)
    }

    @Test
    fun acceptsLineBreaksCommasColonsAndSpacedDashes() {
        val result = AnswerKeyPasteParser.parse("۱: الف\n۲ - ب، ۳=ج | ۴-د", 4)

        assertEquals(mapOf(1 to 0, 2 to 1, 3 to 2, 4 to 3), result.answers)
        assertEquals(0, result.ignoredEntries)
    }

    @Test
    fun parsesPlainSeparatedAndCompactOptionSequences() {
        val separated = AnswerKeyPasteParser.parse("الف، ب، ج، د", 4)
        val compact = AnswerKeyPasteParser.parse("ابجد", 4)
        val latin = AnswerKeyPasteParser.parse("A B C D", 4)

        assertEquals(mapOf(1 to 0, 2 to 1, 3 to 2, 4 to 3), separated.answers)
        assertEquals(separated.answers, compact.answers)
        assertEquals(separated.answers, latin.answers)
        assertEquals(0, compact.ignoredEntries)
    }

    @Test
    fun ignoresMalformedOptionLettersAndOutOfRangeQuestions() {
        val result = AnswerKeyPasteParser.parse("۱-الف، ۲-ه، ۳-ب، ۹-ج، سلام", 3)

        assertEquals(mapOf(1 to 0, 3 to 1), result.answers)
        assertEquals(3, result.ignoredEntries)
    }

    @Test
    fun numberedPasteIgnoresUnnumberedTokens() {
        val result = AnswerKeyPasteParser.parse("۱-الف ب ۲-ب", 3)

        assertEquals(mapOf(1 to 0, 2 to 1), result.answers)
        assertEquals(1, result.ignoredEntries)
    }

    @Test
    fun ignoresPlainEntriesBeyondTheQuestionCount() {
        val result = AnswerKeyPasteParser.parse("الف ب ج د", 2)

        assertEquals(mapOf(1 to 0, 2 to 1), result.answers)
        assertEquals(2, result.ignoredEntries)
    }

    @Test
    fun blankAndMalformedInputNeverInventAnswers() {
        val blank = AnswerKeyPasteParser.parse("  \n\t ", 5)
        val malformed = AnswerKeyPasteParser.parse("کلید نامعتبر ۵-ه ۰-الف", 5)

        assertFalse(blank.hasAnswers)
        assertEquals(0, blank.ignoredEntries)
        assertFalse(malformed.hasAnswers)
        assertTrue(malformed.ignoredEntries > 0)
    }
}
