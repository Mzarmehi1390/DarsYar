package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.core.common.TaskPriority
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskRescheduleOperationsTest {
    private val today = LocalDate.parse("2026-11-28")

    @Test
    fun movingToTomorrowUpdatesDueDateAndPullsReminderIntoTheFuture() {
        val task = StudyTask(
            id = "task-1",
            title = "مرور فصل",
            subject = "ریاضی",
            done = true,
            dueDate = "2026-12-10",
            reminderDaysBefore = 3,
            priority = TaskPriority.High,
        )

        val moved = TaskRescheduleOperations.reschedule(
            task = task,
            target = TaskRescheduleTarget.Tomorrow,
            today = today,
        )

        assertEquals("2026-11-29", moved.dueDate)
        assertEquals(1, moved.reminderDaysBefore)
        assertEquals(task.copy(dueDate = "2026-11-29", reminderDaysBefore = 1), moved)
        assertEquals("مرور فصل", moved.title)
        assertEquals("ریاضی", moved.subject)
        assertTrue(moved.done)
        assertEquals(TaskPriority.High, moved.priority)
    }

    @Test
    fun movingToNextWeekKeepsValidReminderLeadsAndAddsSevenDays() {
        val base = StudyTask("t", "مرور", "علوم", dueDate = "2026-12-01")
        listOf(1, 3, 7).forEach { days ->
            val moved = TaskRescheduleOperations.reschedule(
                task = base.copy(reminderDaysBefore = days),
                target = TaskRescheduleTarget.NextWeek,
                today = today,
            )

            assertEquals("2026-12-05", moved.dueDate)
            assertEquals(days, moved.reminderDaysBefore)
        }
    }

    @Test
    fun reschedulingWithoutReminderKeepsItOffAndPreservesOtherFields() {
        val task = StudyTask(
            id = "t",
            title = "بدون یادآور",
            subject = "زبان",
            dueDate = null,
            priority = TaskPriority.Low,
        )

        val moved = TaskRescheduleOperations.reschedule(
            task = task,
            target = TaskRescheduleTarget.Tomorrow,
            today = today,
        )

        assertEquals("2026-11-29", moved.dueDate)
        assertNull(moved.reminderDaysBefore)
        assertEquals(task.copy(dueDate = "2026-11-29"), moved)
        assertEquals(TaskPriority.Low, moved.priority)
    }
}
