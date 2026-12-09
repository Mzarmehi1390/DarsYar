package com.mzarmehi1390.darsyar.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mzarmehi1390.darsyar.core.database.DarsYarDatabase
import com.mzarmehi1390.darsyar.core.database.entity.AppStateEntity
import com.mzarmehi1390.darsyar.core.database.entity.ExamSheetEntity
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Debug-only seeding entry point for emulator instrumentation runs.
 *
 * Process-recovery checks need an already-active exam, and recreating one through
 * the creation dialog made those checks depend on IME and dialog touch delivery
 * instead of on durable state. The exam sheet and the selected paused session are
 * written directly, and the selection plus its timer live in one app-state row,
 * so a reader can never observe a half-seeded exam. It is compiled into debug
 * builds only and never ships.
 */
@AndroidEntryPoint
class EmulatorStateSeedReceiver : BroadcastReceiver() {
    @Inject
    lateinit var database: DarsYarDatabase

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SEED_ACTIVE_EXAM) return
        val examName = intent.getStringExtra(EXTRA_EXAM_NAME)?.trim().orEmpty()
        if (examName.isEmpty()) return
        val remainingSeconds = intent.getIntExtra(EXTRA_REMAINING_SECONDS, DEFAULT_REMAINING_SECONDS)
            .coerceIn(1, MAX_REMAINING_SECONDS)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val sheetId = UUID.randomUUID().toString()
                // Selection first, sheet second: a reader only sees the seeded
                // exam as active once both the selection and its paused timer are
                // durable, so the card cannot appear before the timer is stored.
                database.appStateDao().upsert(
                    AppStateEntity(
                        activeExamId = sheetId,
                        activeExamQuestionNumber = 1,
                        activeExamDeadlineEpochMillis = null,
                        activeExamRemainingSeconds = remainingSeconds,
                        activeExamIsPaused = true,
                        legacyImportCompleted = true,
                        updatedAtEpochMillis = System.currentTimeMillis(),
                    ),
                )
                database.examSheetDao().upsertAll(
                    listOf(
                        ExamSheetEntity(
                            id = sheetId,
                            name = examName,
                            questionCount = DEFAULT_QUESTION_COUNT,
                            durationSeconds = DEFAULT_DURATION_SECONDS,
                            negativeMarking = false,
                            isCompleted = false,
                            answersJson = "{}",
                            answerKeyJson = "{}",
                            markedJson = "[]",
                        ),
                    ),
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val ACTION_SEED_ACTIVE_EXAM = "com.mzarmehi1390.darsyar.action.SEED_ACTIVE_EXAM"
        const val EXTRA_EXAM_NAME = "exam_name"
        const val EXTRA_REMAINING_SECONDS = "remaining_seconds"
        const val DEFAULT_QUESTION_COUNT = 20
        const val DEFAULT_DURATION_SECONDS = 30 * 60
        const val DEFAULT_REMAINING_SECONDS = 20 * 60
        const val MAX_REMAINING_SECONDS = 86_400
    }
}
