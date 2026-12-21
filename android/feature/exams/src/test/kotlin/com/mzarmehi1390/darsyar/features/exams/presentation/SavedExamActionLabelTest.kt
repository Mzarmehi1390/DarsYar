package com.mzarmehi1390.darsyar.features.exams.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedExamActionLabelTest {
    @Test
    fun activeSheetUsesResumeActionEvenWhenItHasNoAnswers() {
        assertEquals("بازگشت به آزمون", savedExamActionLabel(isActive = true, hasAnswers = false))
    }

    @Test
    fun inactiveSheetWithoutAnswersUsesStartAction() {
        assertEquals("شروع آزمون", savedExamActionLabel(isActive = false, hasAnswers = false))
    }

    @Test
    fun inactiveSheetWithAnswersUsesContinueAction() {
        assertEquals("ادامه آزمون", savedExamActionLabel(isActive = false, hasAnswers = true))
    }
}
