package com.mzarmehi1390.darsyar.features.planner.domain

import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import java.time.LocalDate

/** Today's completed focus intervals and total focused minutes. */
data class TodayFocusSummary(
    val intervals: Int = 0,
    val totalMinutes: Int = 0,
) {
    val hasHistory: Boolean
        get() = intervals > 0
}

object TodayFocusSummaryOperations {
    fun from(records: Iterable<StudyRecord>, today: LocalDate): TodayFocusSummary {
        val todayKey = PlannerCalendar.dateKey(today)
        var intervals = 0
        var totalSeconds = 0L
        records.forEach { record ->
            if (record.dateKey == todayKey && record.durationSeconds > 0) {
                intervals += 1
                totalSeconds += record.durationSeconds
            }
        }
        return TodayFocusSummary(
            intervals = intervals,
            totalMinutes = (totalSeconds / 60L)
                .coerceIn(0L, Int.MAX_VALUE.toLong())
                .toInt(),
        )
    }
}
