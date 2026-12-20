package com.mzarmehi1390.darsyar.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mzarmehi1390.darsyar.core.common.RecentSearchQueries
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.features.exams.domain.ExamRepository
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlobalSearchData(
    val tasks: List<StudyTask> = emptyList(),
    val sessions: List<StudySession> = emptyList(),
    val examSheets: List<ExamSheet> = emptyList(),
    val examResults: List<ExamResult> = emptyList(),
    val recentQueries: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

@HiltViewModel
class GlobalSearchViewModel @Inject constructor(
    plannerRepository: PlannerRepository,
    examRepository: ExamRepository,
    private val preferencesRepository: DarsYarPreferencesRepository,
) : ViewModel() {
    val uiState: StateFlow<GlobalSearchData> = combine(
        plannerRepository.observeTasks(),
        plannerRepository.observeStudySessions(),
        examRepository.observeExamSheets(),
        examRepository.observeExamResults(),
        preferencesRepository.preferences,
    ) { tasks, sessions, examSheets, examResults, preferences ->
        GlobalSearchData(
            tasks = tasks,
            sessions = sessions,
            examSheets = examSheets,
            examResults = examResults,
            recentQueries = preferences.recentSearchQueries,
            isLoading = false,
        )
    }
        .catch { throwable ->
            if (throwable is CancellationException) throw throwable
            emit(
                GlobalSearchData(
                    isLoading = false,
                    errorMessage = throwable.message ?: "خطا در دریافت اطلاعات جست‌وجو",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GlobalSearchData(),
        )

    fun recordSearch(query: String) {
        val normalized = RecentSearchQueries.normalize(query) ?: return
        if (uiState.value.recentQueries.firstOrNull() == normalized) return
        viewModelScope.launch { preferencesRepository.recordRecentSearch(normalized) }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { preferencesRepository.removeRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { preferencesRepository.clearRecentSearches() }
    }
}
