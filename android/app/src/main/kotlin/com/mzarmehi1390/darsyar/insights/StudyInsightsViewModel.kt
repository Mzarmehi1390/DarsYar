package com.mzarmehi1390.darsyar.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.features.exams.domain.ExamRepository
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StudyInsightsData(
    val records: List<StudyRecord> = emptyList(),
    val tasks: List<StudyTask> = emptyList(),
    val examResults: List<ExamResult> = emptyList(),
    val weeklyGoalMinutes: Int = WeeklyStudyGoal.DEFAULT_MINUTES,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

@HiltViewModel
class StudyInsightsViewModel @Inject constructor(
    plannerRepository: PlannerRepository,
    examRepository: ExamRepository,
    preferencesRepository: DarsYarPreferencesRepository,
) : ViewModel() {
    val uiState: StateFlow<StudyInsightsData> = combine(
        plannerRepository.observeStudyRecords(),
        plannerRepository.observeTasks(),
        examRepository.observeExamResults(),
        preferencesRepository.preferences,
    ) { records, tasks, examResults, preferences ->
        StudyInsightsData(
            records = records,
            tasks = tasks,
            examResults = examResults,
            weeklyGoalMinutes = preferences.weeklyGoalMinutes,
            isLoading = false,
        )
    }
        .catch { throwable ->
            if (throwable is CancellationException) throw throwable
            emit(
                StudyInsightsData(
                    isLoading = false,
                    errorMessage = throwable.message ?: "خطا در دریافت اطلاعات بینش مطالعه",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudyInsightsData(),
        )
}
