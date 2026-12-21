package com.mzarmehi1390.darsyar

import android.app.Application
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.data.AutomaticBackupObserver
import com.mzarmehi1390.darsyar.features.settings.reminder.StudyReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class DarsYarApplication : Application() {
    @Inject lateinit var automaticBackupObserver: AutomaticBackupObserver

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        StudyReminderScheduler.ensureNotificationChannel(this)
        automaticBackupObserver.start(applicationScope)
        val appContext = applicationContext
        applicationScope.launch {
            try {
                val preferences = DarsYarPreferencesRepository(appContext).preferences.first()
                if (preferences.dailyReminderEnabled) {
                    StudyReminderScheduler.schedule(
                        appContext,
                        preferences.dailyReminderMinuteOfDay,
                    )
                } else {
                    StudyReminderScheduler.cancel(appContext)
                }
            } catch (_: Exception) {
                // Reminder repair must never keep the app from starting.
            }
        }
    }
}
