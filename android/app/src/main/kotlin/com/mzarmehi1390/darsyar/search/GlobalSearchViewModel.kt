package com.mzarmehi1390.darsyar.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mzarmehi1390.darsyar.core.common.RecentSearchQueries
import com.mzarmehi1390.darsyar.core.common.models.Flashcard
import com.mzarmehi1390.darsyar.core.common.models.FlashcardDeck
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.features.exams.domain.ExamRepository
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamResult
import com.mzarmehi1390.darsyar.features.exams.domain.models.ExamSheet
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerRepository
import com.mzarmehi1390.darsyar.features.planner.domain.models.StudySession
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
import kotlinx.coroutines.launch

data class GlobalSearchData(
    val tasks: List<StudyTask> = emptyList(),
    val sessions: List<StudySession> = emptyList(),
    val examSheets: List<ExamSheet> = emptyList(),
    val examResults: List<ExamResult> = emptyList(),
    val flashcardDecks: List<FlashcardDeck> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
    val recentQueries: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

private data class SearchStudyCollections(
    val tasks: List<StudyTask>,
    val sessions: List<StudySession>,
    val examSheets: List<ExamSheet>,
    val examResults: List<ExamResult>,
)

private data class SearchFlashcardCollections(
    val decks: List<FlashcardDeck>,
    val cards: List<Flashcard>,
)

@HiltViewModel
class GlobalSearchViewModel @Inject constructor(
    plannerRepository: PlannerRepository,
    examRepository: ExamRepository,
    flashcardRepository: FlashcardRepository,
    private val preferencesRepository: DarsYarPreferencesRepository,
) : ViewModel() {
    val uiState: StateFlow<GlobalSearchData> = combine(
        combine(
            plannerRepository.observeTasks(),
            plannerRepository.observeStudySessions(),
            examRepository.observeExamSheets(),
            examRepository.observeExamResults(),
        ) { tasks, sessions, examSheets, examResults ->
            SearchStudyCollections(tasks, sessions, examSheets, examResults)
        },
        combine(
            flashcardRepository.observeFlashcardDecks(),
            flashcardRepository.observeFlashcards(),
        ) { decks, cards -> SearchFlashcardCollections(decks, cards) },
        preferencesRepository.preferences,
    ) { study, flashcards, preferences ->
        GlobalSearchData(
            tasks = study.tasks,
            sessions = study.sessions,
            examSheets = study.examSheets,
            examResults = study.examResults,
            flashcardDecks = flashcards.decks,
            flashcards = flashcards.cards,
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
