package com.mzarmehi1390.darsyar.features.settings.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.mzarmehi1390.darsyar.core.common.DailyStudyReminder
import com.mzarmehi1390.darsyar.core.common.JalaliDate
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.common.TaskReminder
import com.mzarmehi1390.darsyar.core.common.calendar.PlannerCalendar
import com.mzarmehi1390.darsyar.core.common.models.StudyTask
import com.mzarmehi1390.darsyar.core.database.DarsYarDatabaseFactory
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.feature.settings.R
import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Local-only daily study reminder: one alarm at the chosen wall-clock time,
 * rescheduled after each firing, after device restarts and after clock or
 * timezone changes. No network calls and no exact-alarm permission are needed;
 * exact delivery is used when the system already permits it.
 */
object StudyReminderScheduler {
    const val CHANNEL_ID = "daily_study_reminder"
    const val NOTIFICATION_ID = 4201
    const val ACTION_SHOW_REMINDER =
        "com.mzarmehi1390.darsyar.action.SHOW_STUDY_REMINDER"
    const val ACTION_SHOW_TASK_REMINDER =
        "com.mzarmehi1390.darsyar.action.SHOW_TASK_REMINDER"
    const val EXTRA_OPEN_PLANNER = "com.mzarmehi1390.darsyar.extra.OPEN_PLANNER"
    const val EXTRA_TASK_ID = "com.mzarmehi1390.darsyar.extra.TASK_ID"
    const val EXTRA_TASK_TITLE = "com.mzarmehi1390.darsyar.extra.TASK_TITLE"
    const val EXTRA_TASK_MESSAGE = "com.mzarmehi1390.darsyar.extra.TASK_MESSAGE"

    private const val REQUEST_CODE_ALARM = 4202
    private const val REQUEST_CODE_NOTIFICATION = 4203
    private const val REQUEST_CODE_TASK_ALARM = 4204
    private const val TASK_NOTIFICATION_ID = 4202
    private const val TASK_NOTIFICATION_TAG_PREFIX = "task-reminder-"

    fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun areNotificationsEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.areNotificationsEnabled()
        } else {
            true
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "یادآور مطالعه",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "یادآوری روزانهٔ مطالعه در درس‌یار"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun schedule(context: Context, minuteOfDay: Int) {
        val pendingIntent = reminderPendingIntent(context)
        val triggerAt = nextTriggerAtMillis(
            minuteOfDay = minuteOfDay,
            nowMillis = System.currentTimeMillis(),
            timeZone = TimeZone.getDefault(),
        )
        scheduleAlarm(context, triggerAt, pendingIntent)
    }

    fun scheduleTaskReminder(context: Context, task: StudyTask) {
        cancelTaskReminder(context, task.id)
        val daysBefore = task.reminderDaysBefore ?: return
        if (task.done) return
        val triggerAt = TaskReminder.triggerAtMillis(
            dueDateIso = task.dueDate,
            daysBefore = daysBefore,
            minuteOfDay = task.reminderMinuteOfDay,
        ) ?: return
        val title = task.title.trim().ifBlank { "وظیفه" }
        val dueLabel = task.dueDate
            ?.let { PersianDigits.toPersianDigits(JalaliDate.formatIsoDateKey(it)) }
            .orEmpty()
        val message = if (dueLabel.isNotBlank()) {
            "«$title» تا $dueLabel فرصت داری."
        } else {
            "«$title» سررسید نزدیک است."
        }
        val pendingIntent = taskReminderPendingIntent(
            context = context,
            taskId = task.id,
            title = title.ifBlank { "یادآور وظیفه" },
            message = message,
        )
        scheduleAlarm(context, triggerAt, pendingIntent)
    }

    fun cancelTaskReminder(context: Context, taskId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        try {
            alarmManager?.cancel(taskReminderPendingIntent(context, taskId, null, null))
        } catch (_: Exception) {
            // Cancellation is best-effort; the task row is already updated.
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        try {
            manager?.cancel(taskNotificationTag(taskId), TASK_NOTIFICATION_ID)
        } catch (_: Exception) {
            // Notification cleanup must never block task persistence.
        }
    }

    /**
     * Incomplete tasks with a reminder whose due date has not passed yet.
     * Alarms are cleared on device reboot, so these are the ones to re-arm.
     */
    fun pendingTaskReminders(tasks: Iterable<StudyTask>, today: LocalDate): List<StudyTask> =
        tasks.filter { task ->
            !task.done &&
                task.reminderDaysBefore != null &&
                PlannerCalendar.parseDateKey(task.dueDate)
                    ?.let { dueDate -> !dueDate.isBefore(today) } == true &&
                TaskReminder.triggerAtMillis(
                    dueDateIso = task.dueDate,
                    daysBefore = task.reminderDaysBefore,
                    minuteOfDay = task.reminderMinuteOfDay,
                ) != null
        }

    /** Re-arms every upcoming task reminder after a reboot or clock change. */
    fun rescheduleTaskReminders(
        context: Context,
        tasks: Iterable<StudyTask>,
        today: LocalDate = LocalDate.now(),
    ) {
        pendingTaskReminders(tasks, today).forEach { task ->
            scheduleTaskReminder(context, task)
        }
    }

    private fun scheduleAlarm(
        context: Context,
        triggerAt: Long,
        pendingIntent: PendingIntent,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pendingIntent)
        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        try {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent,
            )
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.cancel(reminderPendingIntent(context))
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(NOTIFICATION_ID)
    }

    fun nextTriggerAtMillis(
        minuteOfDay: Int,
        nowMillis: Long,
        timeZone: TimeZone,
    ): Long {
        val safeMinute = DailyStudyReminder.sanitize(minuteOfDay)
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeMinute / 60)
            set(Calendar.MINUTE, safeMinute % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= nowMillis) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    fun showNotification(context: Context) {
        if (!areNotificationsEnabled(context) || !hasNotificationPermission(context)) return
        ensureNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val contentIntent = openPlannerPendingIntent(context)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            Notification.Builder(context)
        }
        val notification = builder
            .setSmallIcon(R.drawable.ic_study_reminder)
            .setContentTitle("وقت مطالعه است")
            .setContentText("یک جلسهٔ کوتاه مطالعه برای امروزت برنامه‌ریزی کن.")
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .build()
        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // The user may revoke notification permission between check and post.
        }
    }

    internal fun showTaskNotification(
        context: Context,
        taskId: String,
        title: String,
        message: String,
    ) {
        if (!areNotificationsEnabled(context) || !hasNotificationPermission(context)) return
        ensureNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val body = message.ifBlank { "سررسید این وظیفه نزدیک است." }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            Notification.Builder(context)
        }
        val notification = builder
            .setSmallIcon(R.drawable.ic_study_reminder)
            .setContentTitle(title.ifBlank { "یادآور وظیفه" })
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setContentIntent(openPlannerPendingIntent(context))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .build()
        try {
            manager.notify(taskNotificationTag(taskId), TASK_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // The user may revoke notification permission between check and post.
        }
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            action = ACTION_SHOW_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun taskReminderPendingIntent(
        context: Context,
        taskId: String,
        title: String?,
        message: String?,
    ): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            action = ACTION_SHOW_TASK_REMINDER
            data = Uri.parse("darsyar://task-reminder/${Uri.encode(taskId)}")
            putExtra(EXTRA_TASK_ID, taskId)
            if (title != null) putExtra(EXTRA_TASK_TITLE, title)
            if (message != null) putExtra(EXTRA_TASK_MESSAGE, message)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TASK_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun taskNotificationTag(taskId: String): String =
        "$TASK_NOTIFICATION_TAG_PREFIX${taskId.ifBlank { "default" }}"

    private fun openPlannerPendingIntent(context: Context): PendingIntent {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(context.packageName)
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        launchIntent.putExtra(EXTRA_OPEN_PLANNER, true)
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_NOTIFICATION,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/** Displays the reminder and keeps the next day scheduled; also repairs boot/clock shifts. */
class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val sourceIntent = intent ?: return
        val action = sourceIntent.action ?: return
        val appContext = context.applicationContext
        if (action == StudyReminderScheduler.ACTION_SHOW_TASK_REMINDER) {
            StudyReminderScheduler.showTaskNotification(
                context = appContext,
                taskId = sourceIntent.getStringExtra(StudyReminderScheduler.EXTRA_TASK_ID).orEmpty(),
                title = sourceIntent.getStringExtra(StudyReminderScheduler.EXTRA_TASK_TITLE).orEmpty(),
                message = sourceIntent.getStringExtra(StudyReminderScheduler.EXTRA_TASK_MESSAGE).orEmpty(),
            )
            return
        }
        when (action) {
            StudyReminderScheduler.ACTION_SHOW_REMINDER,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> Unit
            else -> return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val preferences = DarsYarPreferencesRepository(appContext).preferences.first()
                if (preferences.dailyReminderEnabled) {
                    val minute = preferences.dailyReminderMinuteOfDay
                    try {
                        StudyReminderScheduler.schedule(appContext, minute)
                    } catch (_: Exception) {
                        // Keep trying to show today's reminder even if re-arming fails.
                    }
                    if (action == StudyReminderScheduler.ACTION_SHOW_REMINDER) {
                        StudyReminderScheduler.showNotification(appContext)
                    }
                } else {
                    StudyReminderScheduler.cancel(appContext)
                }
                if (action in TASK_REMINDER_REPAIR_ACTIONS) {
                    try {
                        repairTaskReminders(appContext)
                    } catch (_: Exception) {
                        // Task reminder repair is independent of the daily reminder.
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A reminder failure must never crash the process.
            } finally {
                pendingResult.finish()
            }
        }
    }

    /** Re-arms stored task reminders, which the system clears on reboot and clock changes. */
    private suspend fun repairTaskReminders(context: Context) {
        val database = DarsYarDatabaseFactory.create(context)
        try {
            val tasks = database.studyTaskDao().observeAll().first().map { row ->
                StudyTask(
                    id = row.id,
                    title = row.title,
                    subject = row.subject,
                    done = row.isDone,
                    dueDate = row.dueDate,
                    reminderDaysBefore = row.reminderDaysBefore,
                    reminderMinuteOfDay = row.reminderMinuteOfDay,
                )
            }
            StudyReminderScheduler.rescheduleTaskReminders(context, tasks)
        } finally {
            runCatching { database.close() }
        }
    }

    private companion object {
        val TASK_REMINDER_REPAIR_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
