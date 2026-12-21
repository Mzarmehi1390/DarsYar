package com.mzarmehi1390.darsyar.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds durable exam-taking session fields while preserving all existing app state. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE app_state ADD COLUMN activeExamQuestionNumber INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE app_state ADD COLUMN activeExamDeadlineEpochMillis INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE app_state ADD COLUMN activeExamRemainingSeconds INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE app_state ADD COLUMN activeExamIsPaused INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "UPDATE app_state SET activeExamIsPaused = 1 " +
                "WHERE activeExamId IS NOT NULL AND activeExamDeadlineEpochMillis IS NULL " +
                "AND activeExamRemainingSeconds = 0",
        )
    }
}

/** Adds a durable focus-timer snapshot without changing existing exam state. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE app_state ADD COLUMN studyTimerDurationSeconds INTEGER NOT NULL DEFAULT 1500")
        db.execSQL("ALTER TABLE app_state ADD COLUMN studyTimerRemainingSeconds INTEGER NOT NULL DEFAULT 1500")
        db.execSQL("ALTER TABLE app_state ADD COLUMN studyTimerDeadlineEpochMillis INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE app_state ADD COLUMN studyTimerStartedAtEpochMillis INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE app_state ADD COLUMN studyTimerSubject TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE app_state ADD COLUMN studyTimerIsPaused INTEGER NOT NULL DEFAULT 1")
    }
}

/** Adds an optional exam date without changing existing answer sheets. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE exam_sheets ADD COLUMN scheduledDate TEXT DEFAULT NULL")
    }
}

/** Adds an optional task due reminder while preserving existing task rows. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE study_tasks ADD COLUMN reminderDaysBefore INTEGER DEFAULT NULL")
    }
}

/** Adds a task priority with a normal default for every existing task row. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE study_tasks ADD COLUMN priority TEXT NOT NULL DEFAULT 'normal'")
    }
}

/** Adds local subject decks and their question/answer cards without touching other tables. */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS flashcard_decks (
                id TEXT NOT NULL PRIMARY KEY,
                subject TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS flashcard_cards (
                id TEXT NOT NULL PRIMARY KEY,
                deckId TEXT NOT NULL,
                question TEXT NOT NULL,
                answer TEXT NOT NULL,
                isKnown INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_flashcard_cards_deckId ON flashcard_cards (deckId)",
        )
    }
}

/**
 * Adds optional task tags and a flashcard deck review schedule while
 * preserving every existing task, deck, card and progress row.
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE study_tasks ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE flashcard_decks ADD COLUMN reviewDate TEXT DEFAULT NULL")
    }
}

/** Adds each task's local reminder time, defaulting existing reminders to 09:00. */
val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE study_tasks ADD COLUMN reminderMinuteOfDay INTEGER NOT NULL DEFAULT 540")
    }
}

/** Stores real study intervals separately from planned study_sessions. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS study_records (
                id TEXT NOT NULL PRIMARY KEY,
                subject TEXT NOT NULL,
                startedAtEpochMillis INTEGER NOT NULL,
                endedAtEpochMillis INTEGER NOT NULL,
                durationSeconds INTEGER NOT NULL,
                dateKey TEXT NOT NULL,
                linkedScheduledSessionId TEXT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_study_records_startedAtEpochMillis ON study_records (startedAtEpochMillis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_study_records_dateKey ON study_records (dateKey)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_study_records_subject_startedAtEpochMillis ON study_records (subject, startedAtEpochMillis)")
    }
}

/**
 * Every migration from version 1 to the current database version. Both the app's
 * dependency graph and the background reminder receiver open the database with
 * this list, so an older install never drops or fails to open its data.
 */
val ALL_MIGRATIONS: Array<Migration> = arrayOf(
    MIGRATION_1_2,
    MIGRATION_2_3,
    MIGRATION_3_4,
    MIGRATION_4_5,
    MIGRATION_5_6,
    MIGRATION_6_7,
    MIGRATION_7_8,
    MIGRATION_8_9,
    MIGRATION_9_10,
)
