package com.mzarmehi1390.darsyar.features.dashboard.domain

import com.mzarmehi1390.darsyar.core.common.models.StudySession
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardTodaySummaryTest {
    @Test
    fun includesOnlyTasksDueTodayAndOrdersIncompleteFirst() {
        val today = LocalDate.parse("2026-12-04")
        val tasks = listOf(
            StudyTask("late", "فردا", "ریاضی", dueDate = "2026-12-05"),
            StudyTask("done", "تکمیل‌شده", "علوم", done = true, dueDate = "2026-12-04"),
            StudyTask("pending", "ناتمام", "فارسی", dueDate = "2026-12-04"),
            StudyTask("none", "بدون تاریخ", "عمومی"),
        )
        val summary = DashboardTodaySummary.from(tasks, emptyList(), today)
        assertEquals(listOf("pending", "done"), summary.dueTasks.map(StudyTask::id))
    }

    @Test
    fun concreteSessionDateOverridesWeeklyWeekdayAndLegacySessionsRepeatByWeekday() {
        val friday = LocalDate.parse("2026-12-04") // Friday = 5 with Sunday-based persisted index.
        val sessions = listOf(
            StudySession("legacy", "جلسه هفتگی", "ریاضی", 5, 600, 45),
            StudySession("today", "جلسه امروز", "علوم", 1, 540, 30, scheduledDate = "2026-12-04"),
            StudySession("other-date", "جلسه روز دیگر", "فارسی", 5, 480, 20, scheduledDate = "2026-12-05"),
        )
        val summary = DashboardTodaySummary.from(emptyList(), sessions, friday)
        assertEquals(listOf("today", "legacy"), summary.sessions.map(StudySession::id))
    }
}
