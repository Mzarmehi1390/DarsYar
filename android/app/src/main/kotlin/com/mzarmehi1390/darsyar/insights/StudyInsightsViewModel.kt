package com.mzarmehi1390.darsyar.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.features.exams.domain.ExamRepository
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyRecord
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudyTask
import com.mzarmehi1390.darsyar.flashcards.domain.FlashcardRepository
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
    val flashcardDecks: List<FlashcardDeck> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
    val weeklyGoalMinutes: Int? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

private data class StudyInsightCollections(
    val records: List<StudyRecord>,
    val tasks: List<StudyTask>,
    val examResults: List<ExamResult>,
    val weeklyGoalMinutes: Int?,
)

private data class FlashcardInsightCollections(
    val decks: List<FlashcardDeck>,
    val cards: List<Flashcard>,
)

@HiltViewModel
class StudyInsightsViewModel @Inject constructor(
    plannerRepository: PlannerRepository,
    examRepository: ExamRepository,
    flashcardRepository: FlashcardRepository,
    preferencesRepository: DarsYarPreferencesRepository,
) : ViewModel() {
    val uiState: StateFlow<StudyInsightsData> = combine(
        combine(
            plannerRepository.observeStudyRecords(),
            plannerRepository.observeTasks(),
            examRepository.observeExamResults(),
            preferencesRepository.preferences,
        ) { records, tasks, examResults, preferences ->
            StudyInsightCollections(
                records = records,
                tasks = tasks,
                examResults = examResults,
                weeklyGoalMinutes = preferences.weeklyGoalMinutes,
            )
        },
        combine(
            flashcardRepository.observeFlashcardDecks(),
            flashcardRepository.observeFlashcards(),
        ) { decks, cards -> FlashcardInsightCollections(decks, cards) },
    ) { study, flashcards ->
        StudyInsightsData(
            records = study.records,
            tasks = study.tasks,
            examResults = study.examResults,
            flashcardDecks = flashcards.decks,
            flashcards = flashcards.cards,
            weeklyGoalMinutes = study.weeklyGoalMinutes,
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
