package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PlannerWeekCopyServiceTest {
    @Test
    fun createNextWeekPlan_shiftsDatesAndResetsCompletionWithoutMutatingSources() {
        val session = StudySession("s", "مرور", "علوم", 2, 540, 60, true, "2026-11-24")
        val task = StudyTask("t", "تمرین", "ریاضی", true, "2026-11-25")
        val plan = PlannerWeekCopyService().createNextWeekPlan(
            listOf(session), listOf(task), LocalDate.parse("2026-11-21"),
            { "new-${it.id}" }, { "new-${it.id}" },
        )
        assertEquals(LocalDate.parse("2026-11-28"), plan.targetWeekStart)
        assertEquals("2026-12-01", plan.copiedSessions.single().scheduledDate)
        assertEquals("2026-12-02", plan.copiedTasks.single().dueDate)
        assertFalse(plan.copiedSessions.single().completed)
        assertFalse(plan.copiedTasks.single().done)
        assertEquals(session, plan.sourceSessions.single())
        assertEquals(task, plan.sourceTasks.single())
    }

    @Test
    fun createNextWeekPlan_ignoresLegacyWeekdayOnlySessionsAndUndatedTasksLikeFlutter() {
        val legacySession = StudySession("legacy", "هفتگی", "علوم", 2, 540, 30, true)
        val plan = PlannerWeekCopyService().createNextWeekPlan(
            listOf(legacySession),
            listOf(StudyTask("t", "بدون سررسید", "عمومی")),
            LocalDate.parse("2026-11-21"),
            { "new-${it.id}" }, { "new-${it.id}" },
        )

        assertEquals(emptyList<StudySession>(), plan.sourceSessions)
        assertEquals(emptyList<StudySession>(), plan.copiedSessions)
        assertEquals(emptyList<StudyTask>(), plan.copiedTasks)
    }

    @Test
    fun createNextWeekPlan_copiesOnlyExplicitlyDatedSessionsInsideSourceWeek() {
        val legacy = StudySession("legacy", "مطالعه هفتگی", "علوم", 2, 540, 45, true)
        val datedTuesday = StudySession("dated-tue", "مطالعه", "علوم", 2, 600, 45, true, "2026-11-24")
        val malformed = StudySession("malformed", "داده خراب", "عمومی", 2, 700, 20, false, "not-a-date")
        val outsideWeek = StudySession("outside", "هفته دیگر", "علوم", 2, 800, 20, false, "2026-11-30")
        val datedSaturday = StudySession("dated-sat", "مرور", "ریاضی", 6, 600, 30, false, "2026-11-21")

        val plan = PlannerWeekCopyService().createNextWeekPlan(
            sessions = listOf(legacy, malformed, outsideWeek, datedTuesday, datedSaturday),
            tasks = emptyList(),
            sourceWeekStart = LocalDate.parse("2026-11-21"),
            createSessionId = { "copy-${it.id}" },
            createTaskId = { "copy-${it.id}" },
        )

        assertEquals(listOf("dated-tue", "dated-sat"), plan.sourceSessions.map { it.id })
        assertEquals(listOf("2026-12-01", "2026-11-28"), plan.copiedSessions.map { it.scheduledDate })
        assertEquals(listOf(2, 6), plan.copiedSessions.map { it.weekday })
        assertEquals(listOf(false, false), plan.copiedSessions.map { it.completed })
        assertEquals(listOf("copy-dated-tue", "copy-dated-sat"), plan.copiedSessions.map { it.id })
    }

    @Test
    fun createNextWeekPlan_doesNotTreatMalformedDatedSessionAsLegacy() {
        val malformed = StudySession("malformed", "داده خراب", "علوم", 2, 540, 45, false, "24/11/2026")

        val plan = PlannerWeekCopyService().createNextWeekPlan(
            sessions = listOf(malformed),
            tasks = emptyList(),
            sourceWeekStart = LocalDate.parse("2026-11-21"),
            createSessionId = { "copy-${it.id}" },
            createTaskId = { "copy-${it.id}" },
        )

        assertEquals(emptyList<StudySession>(), plan.sourceSessions)
        assertEquals(emptyList<StudySession>(), plan.copiedSessions)
    }

}
