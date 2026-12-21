package com.mzarmehi1390.darsyar.features.settings.presentation

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.common.PersianDigits
import com.mzarmehi1390.darsyar.core.datastore.AutomaticBackupRetention
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferences
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextField
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarMotion
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSegmentedControl
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.LocalDarsYarAnimationsEnabled
import com.mzarmehi1390.darsyar.core.designsystem.darsYarAnimateContentSize
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.designsystem.darsYarEnterMotion
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPageBottomClearance
import com.mzarmehi1390.darsyar.core.designsystem.darsYarPressFeedback
import com.mzarmehi1390.darsyar.core.designsystem.darsYarSurfaceBackground
import com.mzarmehi1390.darsyar.features.settings.reminder.StudyReminderScheduler
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MIN_BACKUP_PASSWORD_LENGTH = 8

@Composable
fun BackupSettingsScreen(
    gateway: BackupSettingsGateway,
    preferencesRepository: DarsYarPreferencesRepository,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences by preferencesRepository.preferences.collectAsStateWithLifecycle(
        initialValue = DarsYarPreferences(),
    )
    var busy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var pendingBackup by remember { mutableStateOf<ValidatedBackup?>(null) }
    var backupRestoreSelection by remember { mutableStateOf(BackupCategorySelection.ALL) }
    var showBackupExportDialog by remember { mutableStateOf(false) }
    var backupExportSelection by remember { mutableStateOf(BackupCategorySelection.ALL) }
    var pendingManualBackupExportSelection by remember { mutableStateOf(BackupCategorySelection.ALL) }
    var pendingEncryptedBackup by remember { mutableStateOf<String?>(null) }
    var importBackupPassword by remember { mutableStateOf("") }
    var importBackupPasswordError by remember { mutableStateOf<String?>(null) }
    var backupPasswordConfigured by remember { mutableStateOf(false) }
    var showBackupPasswordSettings by remember { mutableStateOf(false) }
    var newBackupPassword by remember { mutableStateOf("") }
    var newBackupPasswordConfirmation by remember { mutableStateOf("") }
    var backupPasswordFormError by remember { mutableStateOf<String?>(null) }
    var pendingAutomaticBackupDeletion by remember { mutableStateOf<AutomaticBackupFile?>(null) }
    var automaticBackups by remember { mutableStateOf(emptyList<AutomaticBackupFile>()) }
    var automaticBackupListError by remember { mutableStateOf(false) }
    var reminderBusy by remember { mutableStateOf(false) }
    var reminderStatusMessage by remember { mutableStateOf<String?>(null) }
    var reminderStatusIsError by remember { mutableStateOf(false) }
    var showReminderTimePicker by remember { mutableStateOf(false) }
    var reminderPermissionDenied by remember { mutableStateOf(false) }
    var notificationPermissionGranted by remember {
        mutableStateOf(StudyReminderScheduler.hasNotificationPermission(context))
    }
    var notificationsEnabled by remember {
        mutableStateOf(StudyReminderScheduler.areNotificationsEnabled(context))
    }

    fun updateStatus(message: String?, isError: Boolean = false) {
        statusMessage = message
        statusIsError = isError
    }

    fun acceptValidatedBackup(backup: ValidatedBackup) {
        backupRestoreSelection = backup.summary.includedCategories
        pendingBackup = backup
    }

    suspend fun prepareBackup(raw: String) {
        val encrypted = withContext(Dispatchers.IO) { gateway.isEncryptedBackup(raw) }
        if (encrypted) {
            pendingBackup = null
            pendingEncryptedBackup = raw
            importBackupPassword = ""
            importBackupPasswordError = null
        } else {
            pendingEncryptedBackup = null
            acceptValidatedBackup(gateway.validateBackup(raw))
        }
    }

    LaunchedEffect(gateway) {
        try {
            backupPasswordConfigured = gateway.hasBackupPassword()
        } catch (_: Exception) {
            updateStatus("وضعیت رمزگذاری نسخهٔ پشتیبان خوانده نشد.", isError = true)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val granted = StudyReminderScheduler.hasNotificationPermission(context)
        val enabled = StudyReminderScheduler.areNotificationsEnabled(context)
        notificationPermissionGranted = granted
        notificationsEnabled = enabled
        if (granted && enabled) {
            reminderPermissionDenied = false
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true
            updateStatus(null)
            try {
                withContext(Dispatchers.IO) {
                    val json = gateway.exportBackup(pendingManualBackupExportSelection)
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("Unable to open selected destination.")
                    output.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
                }
                updateStatus("نسخهٔ پشتیبان با موفقیت ذخیره شد.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateStatus("ذخیرهٔ نسخهٔ پشتیبان انجام نشد.", isError = true)
            } finally {
                busy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true
            updateStatus(null)
            try {
                prepareBackup(readBackupFile(context, gateway, uri))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateStatus(
                    "فایل انتخاب‌شده معتبر نیست یا خواندن آن ممکن نشد.",
                    isError = true,
                )
            } finally {
                busy = false
            }
        }
    }

    val folderTreeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true
            updateStatus(null)
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                    )
                }
                preferencesRepository.setAutomaticBackupFolderUri(uri.toString())
                preferencesRepository.setAutomaticBackupEnabled(true)
                updateStatus("پوشهٔ پشتیبان انتخاب شد و پشتیبان‌گیری خودکار روشن شد.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                try {
                    preferencesRepository.recordAutomaticBackupFailure()
                } catch (_: Exception) {
                    // Keep the folder permission error local to this settings screen.
                }
                updateStatus("دسترسی پایدار به پوشهٔ انتخاب‌شده ممکن نشد.", isError = true)
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(
        preferences.automaticBackupFolderUri,
        preferences.lastAutomaticBackupAtEpochMillis,
    ) {
        val folderUri = preferences.automaticBackupFolderUri
        if (folderUri.isNullOrBlank()) {
            automaticBackups = emptyList()
            automaticBackupListError = false
        } else {
            try {
                automaticBackups = withContext(Dispatchers.IO) {
                    gateway.listAutomaticBackups(folderUri)
                }
                automaticBackupListError = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                automaticBackups = emptyList()
                automaticBackupListError = true
            }
        }
    }

    fun openBackupPasswordSettings() {
        if (busy) return
        newBackupPassword = ""
        newBackupPasswordConfirmation = ""
        backupPasswordFormError = null
        showBackupPasswordSettings = true
    }

    fun saveBackupPassword() {
        if (busy) return
        if (newBackupPassword.length < MIN_BACKUP_PASSWORD_LENGTH) {
            backupPasswordFormError = "گذرواژه باید دست‌کم ۸ نویسه باشد."
            return
        }
        if (newBackupPassword != newBackupPasswordConfirmation) {
            backupPasswordFormError = "تکرار گذرواژه با آن یکسان نیست."
            return
        }
        val password = newBackupPassword
        scope.launch {
            busy = true
            backupPasswordFormError = null
            updateStatus(null)
            try {
                withContext(Dispatchers.IO) { gateway.setBackupPassword(password) }
                backupPasswordConfigured = true
                showBackupPasswordSettings = false
                newBackupPassword = ""
                newBackupPasswordConfirmation = ""
                updateStatus("رمزگذاری نسخه‌های جدید پشتیبان فعال شد.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                backupPasswordFormError = "ذخیرهٔ امن گذرواژه انجام نشد؛ دوباره تلاش کن."
            } finally {
                busy = false
            }
        }
    }

    fun disableBackupEncryption() {
        if (busy) return
        scope.launch {
            busy = true
            updateStatus(null)
            try {
                withContext(Dispatchers.IO) { gateway.clearBackupPassword() }
                backupPasswordConfigured = false
                showBackupPasswordSettings = false
                newBackupPassword = ""
                newBackupPasswordConfirmation = ""
                updateStatus("رمزگذاری نسخه‌های جدید خاموش شد؛ نسخه‌های قبلی همچنان گذرواژهٔ خود را می‌خواهند.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                backupPasswordFormError = "خاموش‌کردن رمزگذاری انجام نشد؛ دوباره تلاش کن."
            } finally {
                busy = false
            }
        }
    }

    fun confirmEncryptedBackupImport() {
        val raw = pendingEncryptedBackup ?: return
        if (busy) return
        scope.launch {
            busy = true
            importBackupPasswordError = null
            try {
                acceptValidatedBackup(gateway.validateBackup(raw, importBackupPassword))
                pendingEncryptedBackup = null
                importBackupPassword = ""
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                importBackupPasswordError = "گذرواژه نادرست است یا فایل رمزگذاری‌شده آسیب دیده است."
            } finally {
                busy = false
            }
        }
    }

    fun dismissEncryptedBackupPrompt() {
        if (busy) return
        pendingEncryptedBackup = null
        importBackupPassword = ""
        importBackupPasswordError = null
    }

    fun chooseAutomaticBackupFolder() {
        if (!busy) {
            folderTreeLauncher.launch(preferences.automaticBackupFolderUri?.let(Uri::parse))
        }
    }

    fun setAutomaticBackupEnabled(enabled: Boolean) {
        if (busy) return
        if (enabled && preferences.automaticBackupFolderUri.isNullOrBlank()) {
            chooseAutomaticBackupFolder()
            return
        }
        scope.launch {
            busy = true
            updateStatus(null)
            try {
                preferencesRepository.setAutomaticBackupEnabled(enabled)
                updateStatus(if (enabled) "پشتیبان‌گیری خودکار روشن شد." else "پشتیبان‌گیری خودکار خاموش شد.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateStatus("تغییر تنظیم پشتیبان‌گیری انجام نشد.", isError = true)
            } finally {
                busy = false
            }
        }
    }

    fun setAutomaticBackupRetentionCount(count: Int) {
        if (busy || count == preferences.automaticBackupRetentionCount) return
        val folderUri = preferences.automaticBackupFolderUri
        scope.launch {
            busy = true
            updateStatus(null)
            var retentionSaved = false
            try {
                preferencesRepository.setAutomaticBackupRetentionCount(count)
                retentionSaved = true
                if (folderUri.isNullOrBlank()) {
                    updateStatus(
                        "سقف نگه‌داری روی ${PersianDigits.toPersianDigits(count.toString())} نسخه تنظیم شد.",
                    )
                } else {
                    val updatedBackups = withContext(Dispatchers.IO) {
                        gateway.pruneAutomaticBackups(folderUri, count)
                    }
                    automaticBackups = updatedBackups
                    automaticBackupListError = false
                    preferencesRepository.setLastAutomaticBackupAt(
                        updatedBackups.firstOrNull()?.createdAtEpochMillis,
                    )
                    updateStatus(
                        "سقف نگه‌داری روی ${PersianDigits.toPersianDigits(count.toString())} نسخه تنظیم شد و فهرست به‌روز شد.",
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (retentionSaved && !folderUri.isNullOrBlank()) {
                    try {
                        val currentBackups = withContext(Dispatchers.IO) {
                            gateway.listAutomaticBackups(folderUri)
                        }
                        automaticBackups = currentBackups
                        automaticBackupListError = false
                        preferencesRepository.setLastAutomaticBackupAt(
                            currentBackups.firstOrNull()?.createdAtEpochMillis,
                        )
                    } catch (_: Exception) {
                        automaticBackupListError = true
                    }
                }
                updateStatus(
                    if (retentionSaved) {
                        "سقف جدید ذخیره شد، اما پاک‌سازی نسخه‌های قدیمی ممکن نشد؛ دسترسی پوشه را بررسی کن."
                    } else {
                        "ذخیرهٔ سقف نسخه‌های خودکار انجام نشد؛ دوباره تلاش کن."
                    },
                    isError = true,
                )
            } finally {
                busy = false
            }
        }
    }

    fun restoreAutomaticBackup(backupUri: String) {
        if (busy) return
        scope.launch {
            busy = true
            updateStatus(null)
            try {
                prepareBackup(readBackupFile(context, gateway, Uri.parse(backupUri)))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateStatus(
                    "نسخهٔ خودکار معتبر نیست یا دسترسی به آن ممکن نشد.",
                    isError = true,
                )
            } finally {
                busy = false
            }
        }
    }

    fun deleteAutomaticBackup(backup: AutomaticBackupFile) {
        val folderUri = preferences.automaticBackupFolderUri
        if (busy || folderUri.isNullOrBlank()) return
        scope.launch {
            busy = true
            updateStatus(null)
            try {
                val updatedBackups = withContext(Dispatchers.IO) {
                    gateway.deleteAutomaticBackup(folderUri, backup.uri)
                }
                automaticBackups = updatedBackups
                preferencesRepository.setLastAutomaticBackupAt(
                    updatedBackups.firstOrNull()?.createdAtEpochMillis,
                )
                pendingAutomaticBackupDeletion = null
                updateStatus("نسخهٔ خودکار حذف شد.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                pendingAutomaticBackupDeletion = null
                updateStatus("حذف نسخهٔ خودکار انجام نشد؛ پوشه را بررسی و دوباره تلاش کن.", isError = true)
            } finally {
                busy = false
            }
        }
    }

    fun updateReminderStatus(message: String?, isError: Boolean = false) {
        reminderStatusMessage = message
        reminderStatusIsError = isError
    }

    fun enableDailyReminder() {
        if (reminderBusy) return
        scope.launch {
            reminderBusy = true
            updateReminderStatus(null)
            try {
                val minute = preferences.dailyReminderMinuteOfDay
                preferencesRepository.setDailyReminderEnabled(true)
                withContext(Dispatchers.IO) {
                    StudyReminderScheduler.schedule(context, minute)
                }
                notificationPermissionGranted =
                    StudyReminderScheduler.hasNotificationPermission(context)
                notificationsEnabled = StudyReminderScheduler.areNotificationsEnabled(context)
                updateReminderStatus(
                    "یادآور روزانه در ساعت ${formatReminderTime(minute)} روشن شد.",
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                try {
                    preferencesRepository.setDailyReminderEnabled(false)
                } catch (_: Exception) {
                    // The error banner below still explains the failed enable attempt.
                }
                updateReminderStatus(
                    "فعال‌کردن یادآور انجام نشد. دوباره تلاش کن.",
                    isError = true,
                )
            } finally {
                reminderBusy = false
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        reminderPermissionDenied = !granted
        notificationPermissionGranted = granted
        notificationsEnabled = StudyReminderScheduler.areNotificationsEnabled(context)
        if (granted) {
            enableDailyReminder()
        } else {
            updateReminderStatus(null)
        }
    }

    fun toggleDailyReminder(enabled: Boolean) {
        if (reminderBusy) return
        if (!enabled) {
            scope.launch {
                reminderBusy = true
                updateReminderStatus(null)
                try {
                    preferencesRepository.setDailyReminderEnabled(false)
                    withContext(Dispatchers.IO) {
                        StudyReminderScheduler.cancel(context)
                    }
                    reminderPermissionDenied = false
                    notificationPermissionGranted =
                        StudyReminderScheduler.hasNotificationPermission(context)
                    notificationsEnabled = StudyReminderScheduler.areNotificationsEnabled(context)
                    updateReminderStatus("یادآور روزانه خاموش شد.")
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    updateReminderStatus("خاموش‌کردن یادآور انجام نشد.", isError = true)
                } finally {
                    reminderBusy = false
                }
            }
            return
        }
        if (!StudyReminderScheduler.hasNotificationPermission(context)) {
            reminderPermissionDenied = false
            updateReminderStatus(null)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            reminderPermissionDenied = false
            enableDailyReminder()
        }
    }

    fun saveReminderTime(minuteOfDay: Int) {
        if (reminderBusy) return
        showReminderTimePicker = false
        scope.launch {
            reminderBusy = true
            updateReminderStatus(null)
            try {
                preferencesRepository.setDailyReminderMinuteOfDay(minuteOfDay)
                if (preferences.dailyReminderEnabled) {
                    withContext(Dispatchers.IO) {
                        StudyReminderScheduler.schedule(context, minuteOfDay)
                    }
                }
                updateReminderStatus(
                    "ساعت یادآور به ${formatReminderTime(minuteOfDay)} تغییر کرد.",
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateReminderStatus("ذخیرهٔ ساعت یادآور انجام نشد.", isError = true)
            } finally {
                reminderBusy = false
            }
        }
    }

    fun openNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            )
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            updateReminderStatus("باز کردن تنظیمات اعلان ممکن نشد.", isError = true)
        }
    }

    if (showReminderTimePicker) {
        ReminderTimePickerDialog(
            initialMinuteOfDay = preferences.dailyReminderMinuteOfDay,
            onDismiss = { showReminderTimePicker = false },
            onConfirm = { minute -> saveReminderTime(minute) },
        )
    }

    if (showBackupPasswordSettings) {
        BackupPasswordSettingsDialog(
            passwordConfigured = backupPasswordConfigured,
            password = newBackupPassword,
            onPasswordChange = {
                newBackupPassword = it
                backupPasswordFormError = null
            },
            passwordConfirmation = newBackupPasswordConfirmation,
            onPasswordConfirmationChange = {
                newBackupPasswordConfirmation = it
                backupPasswordFormError = null
            },
            errorMessage = backupPasswordFormError,
            busy = busy,
            onSave = { saveBackupPassword() },
            onDisable = { disableBackupEncryption() },
            onDismiss = {
                if (!busy) {
                    showBackupPasswordSettings = false
                    newBackupPassword = ""
                    newBackupPasswordConfirmation = ""
                    backupPasswordFormError = null
                }
            },
        )
    }

    pendingEncryptedBackup?.let {
        BackupPasswordPromptDialog(
            password = importBackupPassword,
            onPasswordChange = {
                importBackupPassword = it
                importBackupPasswordError = null
            },
            errorMessage = importBackupPasswordError,
            busy = busy,
            onConfirm = { confirmEncryptedBackupImport() },
            onDismiss = { dismissEncryptedBackupPrompt() },
        )
    }

    if (showBackupExportDialog) {
        DarsYarAlertDialog(
            onDismissRequest = { if (!busy) showBackupExportDialog = false },
            title = {
                SettingsDialogTitle(
                    icon = DarsYarClayIcon.Backup,
                    title = "بخش‌های نسخهٔ پشتیبان",
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    Text(
                        text = "فقط بخش‌های انتخاب‌شده در فایل ذخیره می‌شوند. همهٔ بخش‌ها به‌طور پیش‌فرض انتخاب شده‌اند.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DarsYarSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = DarsYarTokens.compactCardCornerRadius,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.68f),
                        depth = DarsYarClayDepth.Recessed,
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DarsYarTokens.compactCardContentPadding),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                        ) {
                            BackupCategorySelectionRow(
                                title = "وظایف",
                                detail = "وظایف، مهلت‌ها و یادآورها",
                                selected = backupExportSelection.tasks,
                                enabled = !busy,
                                onSelectedChange = { backupExportSelection = backupExportSelection.copy(tasks = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "برنامهٔ مطالعه",
                                detail = "جلسه‌های برنامه‌ریزی‌شده",
                                selected = backupExportSelection.studySessions,
                                enabled = !busy,
                                onSelectedChange = { backupExportSelection = backupExportSelection.copy(studySessions = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "سوابق مطالعه",
                                detail = "سابقه‌های مطالعهٔ انجام‌شده",
                                selected = backupExportSelection.studyRecords,
                                enabled = !busy,
                                onSelectedChange = { backupExportSelection = backupExportSelection.copy(studyRecords = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "آزمون‌ها و نتایج",
                                detail = "برگه‌ها و نتیجه‌های آزمون",
                                selected = backupExportSelection.exams,
                                enabled = !busy,
                                onSelectedChange = { backupExportSelection = backupExportSelection.copy(exams = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "فلش‌کارت‌ها",
                                detail = "دسته‌ها و کارت‌ها",
                                selected = backupExportSelection.flashcards,
                                enabled = !busy,
                                onSelectedChange = { backupExportSelection = backupExportSelection.copy(flashcards = it) },
                            )
                        }
                    }
                    if (!backupExportSelection.hasSelectedCategory) {
                        Text(
                            text = "برای ساخت نسخه باید دست‌کم یک بخش را انتخاب کنی.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                SettingsClayActionButton(
                    text = "انتخاب محل ذخیره",
                    icon = DarsYarClayIcon.Backup,
                    primary = true,
                    enabled = !busy && backupExportSelection.hasSelectedCategory,
                    onClick = {
                        pendingManualBackupExportSelection = backupExportSelection
                        showBackupExportDialog = false
                        exportLauncher.launch("darsyar-backup.json")
                    },
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !busy,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { showBackupExportDialog = false },
                )
            },
        )
    }

    pendingBackup?.let { backup ->
        DarsYarAlertDialog(
            onDismissRequest = { if (!busy) pendingBackup = null },
            title = {
                SettingsDialogTitle(
                    icon = DarsYarClayIcon.Restore,
                    title = "بازیابی نسخهٔ پشتیبان؟",
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    Text(
                        text = "بخش‌های انتخاب‌شده با اطلاعات فایل جایگزین می‌شوند؛ بخش‌های دیگر حفظ می‌شوند.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DarsYarSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = DarsYarTokens.compactCardCornerRadius,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.68f),
                        depth = DarsYarClayDepth.Recessed,
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(DarsYarTokens.compactCardContentPadding),
                            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                        ) {
                            BackupCategorySelectionRow(
                                title = "وظایف",
                                detail = if (backup.summary.includedCategories.tasks) {
                                    formatBackupCount(backup.summary.taskCount, "کار")
                                } else {
                                    "در این فایل وجود ندارد"
                                },
                                selected = backupRestoreSelection.tasks,
                                enabled = !busy && backup.summary.includedCategories.tasks,
                                onSelectedChange = { backupRestoreSelection = backupRestoreSelection.copy(tasks = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "برنامهٔ مطالعه",
                                detail = if (backup.summary.includedCategories.studySessions) {
                                    formatBackupCount(backup.summary.studySessionCount, "جلسه")
                                } else {
                                    "در این فایل وجود ندارد"
                                },
                                selected = backupRestoreSelection.studySessions,
                                enabled = !busy && backup.summary.includedCategories.studySessions,
                                onSelectedChange = { backupRestoreSelection = backupRestoreSelection.copy(studySessions = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "سوابق مطالعه",
                                detail = if (backup.summary.includedCategories.studyRecords) {
                                    formatBackupCount(backup.summary.studyRecordCount, "سابقه")
                                } else {
                                    "در این فایل وجود ندارد"
                                },
                                selected = backupRestoreSelection.studyRecords,
                                enabled = !busy && backup.summary.includedCategories.studyRecords,
                                onSelectedChange = { backupRestoreSelection = backupRestoreSelection.copy(studyRecords = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "آزمون‌ها و نتایج",
                                detail = if (backup.summary.includedCategories.exams) {
                                    "${formatBackupCount(backup.summary.examCount, "آزمون")}، " +
                                        formatBackupCount(backup.summary.resultCount, "نتیجه")
                                } else {
                                    "در این فایل وجود ندارد"
                                },
                                selected = backupRestoreSelection.exams,
                                enabled = !busy && backup.summary.includedCategories.exams,
                                onSelectedChange = { backupRestoreSelection = backupRestoreSelection.copy(exams = it) },
                            )
                            BackupCategorySelectionRow(
                                title = "فلش‌کارت‌ها",
                                detail = if (backup.summary.includedCategories.flashcards) {
                                    "${formatBackupCount(backup.summary.flashcardDeckCount, "دسته")}، " +
                                        formatBackupCount(backup.summary.flashcardCount, "کارت")
                                } else {
                                    "در این فایل وجود ندارد"
                                },
                                selected = backupRestoreSelection.flashcards,
                                enabled = !busy && backup.summary.includedCategories.flashcards,
                                onSelectedChange = { backupRestoreSelection = backupRestoreSelection.copy(flashcards = it) },
                            )
                        }
                    }
                    if (!backupRestoreSelection.hasSelectedCategory) {
                        Text(
                            text = "برای ادامه دست‌کم یک بخش را انتخاب کن.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                SettingsClayActionButton(
                    text = "بازیابی بخش‌های انتخاب‌شده",
                    icon = DarsYarClayIcon.Restore,
                    primary = true,
                    enabled = !busy && backupRestoreSelection.hasSelectedCategory,
                    onClick = {
                        val selection = backupRestoreSelection
                        scope.launch {
                            busy = true
                            updateStatus(null)
                            try {
                                withContext(Dispatchers.IO) {
                                    gateway.restoreBackup(backup.json, selection)
                                }
                                pendingBackup = null
                                updateStatus("بخش‌های انتخاب‌شده با موفقیت بازیابی شدند.")
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                // Keep the validated backup available so the user can retry.
                                updateStatus(
                                    "بازیابی نسخهٔ پشتیبان انجام نشد. می‌توانی دوباره تلاش کنی.",
                                    isError = true,
                                )
                            } finally {
                                busy = false
                            }
                        }
                    },
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !busy,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { pendingBackup = null },
                )
            },
        )
    }

    pendingAutomaticBackupDeletion?.let { backup ->
        val scheme = MaterialTheme.colorScheme
        DarsYarAlertDialog(
            onDismissRequest = { if (!busy) pendingAutomaticBackupDeletion = null },
            title = {
                SettingsDialogTitle(
                    icon = DarsYarClayIcon.Delete,
                    title = "حذف نسخهٔ خودکار؟",
                )
            },
            text = {
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.errorContainer.copy(alpha = 0.72f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Text(
                        text = "نسخهٔ خودکار ${formatAutomaticBackupDate(backup.createdAtEpochMillis)} " +
                            "برای همیشه حذف می‌شود. نسخه‌های دیگر و فایل‌های پشتیبان دستی دست‌نخورده می‌مانند.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        color = scheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                DarsYarClayTextButton(
                    text = if (busy) "در حال حذف…" else "حذف دائمی",
                    enabled = !busy,
                    contentColor = scheme.error,
                    onClick = { deleteAutomaticBackup(backup) },
                    modifier = Modifier.defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
                )
            },
            dismissButton = {
                DarsYarClayTextButton(
                    text = "انصراف",
                    enabled = !busy,
                    contentColor = scheme.onSurfaceVariant,
                    onClick = { pendingAutomaticBackupDeletion = null },
                    modifier = Modifier.defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
                )
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = DarsYarTokens.pageHorizontalPadding,
                vertical = DarsYarTokens.pageVerticalPadding,
            )
            .padding(bottom = darsYarPageBottomClearance()),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        DarsYarPageHeader(
            title = "تنظیمات",
            clayIcon = DarsYarClayIcon.Settings,
            leading = { DarsYarBackAction(onBack) },
        )

        ThemeSection(
            selectedIndex = when (preferences.themeMode) {
                "light" -> 1
                "dark" -> 2
                else -> 0
            },
            onSelect = { index ->
                val mode = listOf("system", "light", "dark")[index]
                scope.launch { preferencesRepository.setThemeMode(mode) }
            },
        )

        SettingsToggleRow(
            title = "انیمیشن‌های برنامه",
            subtitle = "حرکت‌های نرم و انتقال‌های بین صفحه‌ها را روشن یا خاموش کن.",
            checked = preferences.animationsEnabled,
            onCheckedChange = { enabled ->
                scope.launch { preferencesRepository.setAnimationsEnabled(enabled) }
            },
            semanticLabel = "انیمیشن‌های برنامه",
        )

        ReminderSection(
            enabled = preferences.dailyReminderEnabled,
            minuteOfDay = preferences.dailyReminderMinuteOfDay,
            busy = reminderBusy,
            permissionDenied = reminderPermissionDenied,
            notificationsAvailable = notificationPermissionGranted && notificationsEnabled,
            statusMessage = reminderStatusMessage,
            statusIsError = reminderStatusIsError,
            onToggle = { enabled -> toggleDailyReminder(enabled) },
            onChooseTime = { showReminderTimePicker = true },
            onOpenNotificationSettings = { openNotificationSettings() },
        )

        LocalStorageSection()

        BackupSection(
            busy = busy,
            statusMessage = statusMessage,
            statusIsError = statusIsError,
            backupPasswordConfigured = backupPasswordConfigured,
            onConfigureBackupPassword = { openBackupPasswordSettings() },
            automaticBackupEnabled = preferences.automaticBackupEnabled,
            automaticBackupFolderSelected = !preferences.automaticBackupFolderUri.isNullOrBlank(),
            automaticBackupRetentionCount = preferences.automaticBackupRetentionCount,
            lastAutomaticBackupAtEpochMillis = preferences.lastAutomaticBackupAtEpochMillis,
            automaticBackupError = preferences.automaticBackupError,
            automaticBackupListError = automaticBackupListError,
            automaticBackups = automaticBackups,
            onChooseAutomaticBackupFolder = { chooseAutomaticBackupFolder() },
            onAutomaticBackupEnabledChange = { enabled -> setAutomaticBackupEnabled(enabled) },
            onAutomaticBackupRetentionCountChange = { count -> setAutomaticBackupRetentionCount(count) },
            onRestoreAutomaticBackup = { uri -> restoreAutomaticBackup(uri) },
            onRequestDeleteAutomaticBackup = { backup -> pendingAutomaticBackupDeletion = backup },
            onExport = {
                backupExportSelection = BackupCategorySelection.ALL
                showBackupExportDialog = true
            },
            onImport = { importLauncher.launch(arrayOf("application/json")) },
        )
    }
}

@Composable
private fun ThemeSection(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = scheme.primary.copy(alpha = 0.22f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Settings,
                    size = 44.dp,
                    containerColor = scheme.primaryContainer,
                )
                Text(
                    text = "پوستهٔ برنامه",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // Matches Flutter's three-part segmented control instead of
            // three independent buttons.
            DarsYarSegmentedControl(
                labels = listOf("سیستم", "روشن", "تیره"),
                semanticLabels = listOf("مطابق دستگاه", "پوسته روشن", "پوسته تیره"),
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ReminderSection(
    enabled: Boolean,
    minuteOfDay: Int,
    busy: Boolean,
    permissionDenied: Boolean,
    notificationsAvailable: Boolean,
    statusMessage: String?,
    statusIsError: Boolean,
    onToggle: (Boolean) -> Unit,
    onChooseTime: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = scheme.primary.copy(alpha = 0.22f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .darsYarPressFeedback(interaction, pressedScale = 0.985f)
                    .toggleable(
                        value = enabled,
                        enabled = !busy,
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Switch,
                        onValueChange = onToggle,
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription = "یادآور مطالعهٔ روزانه"
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Reminder,
                    size = 44.dp,
                    containerColor = if (enabled) {
                        scheme.primaryContainer
                    } else {
                        scheme.secondaryContainer
                    },
                    tint = if (enabled) scheme.primary else scheme.onSurfaceVariant,
                    accent = if (enabled) scheme.secondary else scheme.onSurfaceVariant,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = "یادآور مطالعهٔ روزانه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (enabled) {
                            "هر روز در ساعت ${formatReminderTime(minuteOfDay)} یادت می‌آید."
                        } else {
                            "با روشن‌کردن یادآور، هر روز در ساعت انتخابی یادت می‌آید."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(DarsYarTokens.tightContentSpacing))
                SettingsClaySwitch(checked = enabled)
            }

            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                depth = DarsYarClayDepth.Recessed,
                elevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                ) {
                    DarsYarClayIconWell(
                        icon = DarsYarClayIcon.FocusTimer,
                        size = 38.dp,
                        containerColor = scheme.primaryContainer.copy(alpha = 0.72f),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                    ) {
                        Text(
                            text = "ساعت یادآور",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatReminderTime(minuteOfDay),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = scheme.onSurface,
                        )
                    }
                    DarsYarClayTextButton(
                        text = "تغییر ساعت",
                        enabled = !busy,
                        onClick = onChooseTime,
                    )
                }
            }

            if (busy) {
                DarsYarSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .darsYarEnterMotion(fromOffsetY = 8.dp, fromScale = 0.98f),
                    cornerRadius = DarsYarTokens.controlCornerRadius,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                        Text(
                            text = "در حال ذخیرهٔ یادآور…",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else if (statusMessage != null) {
                ReminderStatusBanner(message = statusMessage, isError = statusIsError)
            }

            if ((enabled && !notificationsAvailable) || permissionDenied) {
                val noticeTitle = if (permissionDenied) {
                    "اجازهٔ اعلان داده نشده است"
                } else {
                    "اعلان‌های درس‌یار خاموش است"
                }
                DarsYarSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .darsYarEnterMotion(fromOffsetY = 8.dp, fromScale = 0.98f),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.tertiaryContainer.copy(alpha = 0.62f),
                    depth = DarsYarClayDepth.Raised,
                    elevation = DarsYarTokens.clayControlElevation,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                DarsYarTokens.compactContentSpacing,
                            ),
                        ) {
                            DarsYarClayIconWell(
                                icon = DarsYarClayIcon.Reminder,
                                size = 36.dp,
                                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(
                                    DarsYarTokens.microContentSpacing,
                                ),
                            ) {
                                Text(
                                    text = noticeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onTertiaryContainer,
                                )
                                Text(
                                    text = "برای دیدن یادآور، اعلان‌های درس‌یار را در تنظیمات دستگاه روشن کن.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onTertiaryContainer,
                                )
                            }
                        }
                        DarsYarClayTextButton(
                            text = "تنظیمات اعلان",
                            onClick = onOpenNotificationSettings,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderStatusBanner(
    message: String,
    isError: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (isError) scheme.errorContainer else scheme.secondaryContainer
    val contentColor = if (isError) scheme.onErrorContainer else scheme.onSecondaryContainer
    DarsYarSurface(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarEnterMotion(fromOffsetY = 8.dp, fromScale = 0.98f),
        cornerRadius = DarsYarTokens.controlCornerRadius,
        containerColor = containerColor,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayControlElevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DarsYarClayIconWell(
                icon = if (isError) DarsYarClayIcon.Cross else DarsYarClayIcon.Check,
                size = 34.dp,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                tint = if (isError) scheme.error else scheme.primary,
                accent = if (isError) scheme.error else scheme.secondary,
            )
            Text(
                text = message,
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                color = contentColor,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    initialMinuteOfDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialMinuteOfDay / 60,
        initialMinute = initialMinuteOfDay % 60,
        is24Hour = true,
    )
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        scrollBodyContent = false,
        title = {
            SettingsDialogTitle(
                icon = DarsYarClayIcon.Reminder,
                title = "ساعت یادآور مطالعه",
            )
        },
        text = {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                if (maxWidth < 264.dp) {
                    TimeInput(
                        state = timePickerState,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    TimePicker(state = timePickerState)
                }
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = "ذخیرهٔ ساعت",
                onClick = { onConfirm(timePickerState.hour * 60 + timePickerState.minute) },
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                onClick = onDismiss,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun BackupPasswordSettingsDialog(
    passwordConfigured: Boolean,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordConfirmation: String,
    onPasswordConfirmationChange: (String) -> Unit,
    errorMessage: String?,
    busy: Boolean,
    onSave: () -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            SettingsDialogTitle(
                icon = DarsYarClayIcon.Key,
                title = if (passwordConfigured) {
                    "تغییر گذرواژهٔ نسخهٔ پشتیبان"
                } else {
                    "تنظیم گذرواژهٔ نسخهٔ پشتیبان"
                },
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
            ) {
                Text(
                    text = if (passwordConfigured) {
                        "فایل‌های رمزگذاری‌شدهٔ قبلی با گذرواژهٔ قبلی باز می‌شوند؛ تنظیم گذرواژهٔ تازه آن‌ها را دوباره رمزگذاری نمی‌کند."
                    } else {
                        "این گذرواژه برای بازیابی نسخه‌ها روی دستگاه دیگر لازم است؛ آن را در جای امنی نگه‌دار."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                DarsYarClayTextField(
                    value = password,
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = onPasswordChange,
                    label = "گذرواژهٔ جدید",
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    visualTransformation = PasswordVisualTransformation(),
                )
                DarsYarClayTextField(
                    value = passwordConfirmation,
                    onValueChange = onPasswordConfirmationChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = "تکرار گذرواژهٔ جدید",
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSave() }),
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (passwordConfigured) {
                    DarsYarClayTextButton(
                        text = "خاموش‌کردن رمزگذاری نسخه‌های جدید",
                        enabled = !busy,
                        contentColor = scheme.error,
                        onClick = onDisable,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
                    )
                }
                if (errorMessage != null) BackupPasswordErrorText(errorMessage)
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (busy) "در حال ذخیره…" else "ذخیرهٔ گذرواژه",
                enabled = !busy,
                onClick = onSave,
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                enabled = !busy,
                contentColor = scheme.onSurfaceVariant,
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
            )
        },
    )
}

@Composable
private fun BackupPasswordPromptDialog(
    password: String,
    onPasswordChange: (String) -> Unit,
    errorMessage: String?,
    busy: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    DarsYarAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            SettingsDialogTitle(
                icon = DarsYarClayIcon.Key,
                title = "گذرواژهٔ نسخهٔ پشتیبان",
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
            ) {
                Text(
                    text = "این فایل رمزگذاری شده است. گذرواژه را وارد کن تا ابتدا فایل بررسی شود؛ اطلاعات فعلی تا تأیید بازیابی دست‌نخورده می‌ماند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                DarsYarClayTextField(
                    value = password,
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = onPasswordChange,
                    label = "گذرواژه",
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onConfirm() }),
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (errorMessage != null) BackupPasswordErrorText(errorMessage)
            }
        },
        confirmButton = {
            DarsYarActionButton(
                text = if (busy) "در حال بررسی…" else "بررسی گذرواژه",
                enabled = !busy && password.isNotEmpty(),
                onClick = onConfirm,
            )
        },
        dismissButton = {
            DarsYarClayTextButton(
                text = "انصراف",
                enabled = !busy,
                contentColor = scheme.onSurfaceVariant,
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
            )
        },
    )
}

@Composable
private fun BackupPasswordErrorText(message: String) {
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
private fun BackupCategorySelectionRow(
    title: String,
    detail: String,
    selected: Boolean,
    enabled: Boolean,
    onSelectedChange: (Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget)
            .darsYarPressFeedback(interactionSource, pressedScale = 0.99f)
            .toggleable(
                value = selected,
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Checkbox,
                onValueChange = onSelectedChange,
            )
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = null,
            enabled = enabled,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatBackupCount(count: Int, label: String): String =
    "${PersianDigits.toPersianDigits(count.toString())} $label"

private fun formatReminderTime(minuteOfDay: Int): String =
    PersianDigits.toPersianDigits(
        String.format(Locale.ROOT, "%02d:%02d", minuteOfDay / 60, minuteOfDay % 60),
    )

private suspend fun readBackupFile(
    context: android.content.Context,
    gateway: BackupSettingsGateway,
    uri: Uri,
): String = withContext(Dispatchers.IO) {
    context.contentResolver.openInputStream(uri)?.use { input ->
        gateway.readBackup(input)
    } ?: throw IllegalStateException("Unable to open selected backup.")
}

private fun formatAutomaticBackupDate(timestampEpochMillis: Long): String =
    PersianDigits.toPersianDigits(
        DateFormat.getDateTimeInstance(
            DateFormat.SHORT,
            DateFormat.SHORT,
            Locale("fa", "IR"),
        ).format(Date(timestampEpochMillis)),
    )

@Composable
private fun LocalStorageSection() {
    val scheme = MaterialTheme.colorScheme
    DarsYarSurface(
        modifier = Modifier.fillMaxWidth().darsYarAnimateContentSize(),
        cornerRadius = 26.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DarsYarClayIconWell(
                icon = DarsYarClayIcon.Storage,
                size = 44.dp,
                containerColor = scheme.secondaryContainer,
                contentDescription = "ذخیره‌سازی محلی",
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
            ) {
                Text(
                    text = "ذخیره‌سازی محلی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "وظایف، برنامه‌ها، سوابق مطالعه و پاسخ‌ها روی همین دستگاه ذخیره می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BackupSection(
    busy: Boolean,
    statusMessage: String?,
    statusIsError: Boolean,
    backupPasswordConfigured: Boolean,
    onConfigureBackupPassword: () -> Unit,
    automaticBackupEnabled: Boolean,
    automaticBackupFolderSelected: Boolean,
    automaticBackupRetentionCount: Int,
    lastAutomaticBackupAtEpochMillis: Long?,
    automaticBackupError: Boolean,
    automaticBackupListError: Boolean,
    automaticBackups: List<AutomaticBackupFile>,
    onChooseAutomaticBackupFolder: () -> Unit,
    onAutomaticBackupEnabledChange: (Boolean) -> Unit,
    onAutomaticBackupRetentionCountChange: (Int) -> Unit,
    onRestoreAutomaticBackup: (String) -> Unit,
    onRequestDeleteAutomaticBackup: (AutomaticBackupFile) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .darsYarAnimateContentSize()
            .darsYarSurfaceBackground(
                shape = RoundedCornerShape(30.dp),
                containerColor = scheme.surfaceContainerLow,
                borderColor = scheme.primary.copy(alpha = 0.20f),
                depth = DarsYarClayDepth.Floating,
                elevation = DarsYarTokens.clayFloatingElevation,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
        ) {
            // Icon-led heading, as in Flutter's backup section.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarClayIconWell(
                    icon = DarsYarClayIcon.Backup,
                    size = 44.dp,
                    containerColor = scheme.primaryContainer,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        text = "پشتیبان‌گیری و بازیابی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "از وظایف، برنامهٔ مطالعه و نتایج آزمون فایل پشتیبان بساز و در دستگاه دیگری بازیابی کن.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                depth = DarsYarClayDepth.Recessed,
                elevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DarsYarTokens.compactCardContentPadding),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    Text(
                        text = "رمزگذاری نسخه‌های پشتیبان",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = if (backupPasswordConfigured) {
                            "نسخه‌های دستی و خودکار جدید با گذرواژه محافظت می‌شوند. برای بازیابی در دستگاه دیگر، گذرواژه را به خاطر بسپار."
                        } else {
                            "با تنظیم گذرواژه، نسخه‌های دستی و خودکار جدید رمزگذاری می‌شوند."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    SettingsClayActionButton(
                        text = if (backupPasswordConfigured) "تغییر گذرواژه" else "تنظیم گذرواژه",
                        icon = DarsYarClayIcon.Key,
                        primary = false,
                        enabled = !busy,
                        onClick = onConfigureBackupPassword,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            SettingsToggleRow(
                title = "پشتیبان‌گیری خودکار",
                subtitle = if (automaticBackupEnabled) {
                    "پس از تغییر اطلاعات مطالعه، نسخهٔ تازه‌ای ذخیره می‌شود؛ حداکثر " +
                        "${PersianDigits.toPersianDigits(automaticBackupRetentionCount.toString())} " +
                        "نسخهٔ خودکار اخیر می‌مانند."
                } else {
                    "پس از انتخاب پوشه، نسخه‌های تازه ذخیره می‌شوند؛ حداکثر " +
                        "${PersianDigits.toPersianDigits(automaticBackupRetentionCount.toString())} " +
                        "نسخهٔ خودکار اخیر می‌مانند."
                },
                checked = automaticBackupEnabled,
                onCheckedChange = onAutomaticBackupEnabledChange,
                semanticLabel = "پشتیبان‌گیری خودکار",
            )
            DarsYarSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = DarsYarTokens.compactCardCornerRadius,
                containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                depth = DarsYarClayDepth.Recessed,
                elevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DarsYarTokens.compactCardContentPadding),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                ) {
                    Text(
                        text = if (automaticBackupFolderSelected) {
                            "پوشهٔ پشتیبان انتخاب شده است."
                        } else {
                            "برای ذخیرهٔ خودکار، یک پوشه در دستگاه انتخاب کن."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    SettingsClayActionButton(
                        text = if (automaticBackupFolderSelected) "تغییر پوشه" else "انتخاب پوشه",
                        icon = DarsYarClayIcon.Storage,
                        primary = false,
                        enabled = !busy,
                        onClick = onChooseAutomaticBackupFolder,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "سقف نسخه‌های خودکار",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    val retentionLabels = AutomaticBackupRetention.SUPPORTED_COUNTS.map { count ->
                        "${PersianDigits.toPersianDigits(count.toString())} نسخه"
                    }
                    DarsYarSegmentedControl(
                        labels = retentionLabels,
                        semanticLabels = AutomaticBackupRetention.SUPPORTED_COUNTS.map { count ->
                            "نگه‌داری ${PersianDigits.toPersianDigits(count.toString())} نسخهٔ خودکار"
                        },
                        selectedIndex = AutomaticBackupRetention.SUPPORTED_COUNTS
                            .indexOf(automaticBackupRetentionCount)
                            .coerceAtLeast(0),
                        onSelect = { index ->
                            onAutomaticBackupRetentionCountChange(
                                AutomaticBackupRetention.SUPPORTED_COUNTS[index],
                            )
                        },
                        enabled = !busy,
                    )
                    Text(
                        text = "با کاهش سقف، فقط نسخه‌های خودکار قدیمی‌تر پاک می‌شوند؛ فایل‌های دستی محفوظ می‌مانند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Text(
                        text = lastAutomaticBackupAtEpochMillis?.let { timestamp ->
                            "آخرین پشتیبان خودکار: ${formatAutomaticBackupDate(timestamp)}"
                        } ?: automaticBackups.firstOrNull()?.createdAtEpochMillis?.let { latest ->
                            "آخرین پشتیبان خودکار: ${formatAutomaticBackupDate(latest)}"
                        } ?: "هنوز نسخهٔ خودکاری ساخته نشده است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            if ((automaticBackupEnabled && automaticBackupError) || automaticBackupListError) {
                Text(
                    text = "پشتیبان‌گیری خودکار در دسترس نیست؛ دسترسی پوشه را بررسی یا دوباره انتخاب کن.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.error,
                )
            }
            automaticBackups.forEach { backup ->
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                    ) {
                        Text(
                            text = "نسخهٔ خودکار · ${formatAutomaticBackupDate(backup.createdAtEpochMillis)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onSurface,
                        )
                        DarsYarClayTextButton(
                            text = "بررسی و بازیابی",
                            enabled = !busy,
                            onClick = { onRestoreAutomaticBackup(backup.uri) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
                        )
                        DarsYarClayTextButton(
                            text = "حذف نسخهٔ خودکار",
                            enabled = !busy,
                            contentColor = scheme.error,
                            onClick = { onRequestDeleteAutomaticBackup(backup) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget),
                        )
                    }
                }
            }
            SettingsClayActionButton(
                text = "ساخت نسخهٔ پشتیبان",
                icon = DarsYarClayIcon.Backup,
                primary = true,
                enabled = !busy,
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
            )
            SettingsClayActionButton(
                text = "بازیابی از فایل",
                icon = DarsYarClayIcon.Restore,
                primary = false,
                enabled = !busy,
                onClick = onImport,
                modifier = Modifier.fillMaxWidth(),
            )
            if (busy) {
                DarsYarSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .darsYarEnterMotion(fromOffsetY = 8.dp, fromScale = 0.98f),
                    cornerRadius = DarsYarTokens.controlCornerRadius,
                    containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.68f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
                        Text(
                            text = "در حال پردازش…",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            statusMessage?.let { message ->
                val containerColor = if (statusIsError) {
                    scheme.errorContainer
                } else {
                    scheme.secondaryContainer
                }
                val contentColor = if (statusIsError) {
                    scheme.onErrorContainer
                } else {
                    scheme.onSecondaryContainer
                }
                DarsYarSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .darsYarEnterMotion(fromOffsetY = 8.dp, fromScale = 0.98f),
                    cornerRadius = DarsYarTokens.controlCornerRadius,
                    containerColor = containerColor,
                    depth = DarsYarClayDepth.Raised,
                    elevation = DarsYarTokens.clayControlElevation,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DarsYarClayIconWell(
                            icon = if (statusIsError) {
                                DarsYarClayIcon.Cross
                            } else {
                                DarsYarClayIcon.Check
                            },
                            size = 36.dp,
                            containerColor = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                            tint = if (statusIsError) scheme.error else scheme.primary,
                            accent = if (statusIsError) scheme.error else scheme.secondary,
                        )
                        Text(
                            text = message,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            color = contentColor,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.smallContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Key,
                    contentDescription = null,
                    size = 18.dp,
                )
                Text(
                    text = "برنامه فقط به فایلی که خودت انتخاب می‌کنی دسترسی دارد.",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    semanticLabel: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    DarsYarSurface(
        modifier = modifier
            .fillMaxWidth()
            .darsYarPressFeedback(interactionSource, pressedScale = 0.985f)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics(mergeDescendants = true) {
                semanticLabel?.takeIf { it.isNotBlank() }?.let {
                    contentDescription = it
                }
            },
        cornerRadius = 26.dp,
        containerColor = scheme.surfaceContainerLow,
        depth = DarsYarClayDepth.Raised,
        elevation = DarsYarTokens.clayCardElevation,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DarsYarTokens.cardContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
        ) {
            DarsYarClayIconWell(
                icon = DarsYarClayIcon.Sparkle,
                size = 42.dp,
                containerColor = if (checked) {
                    scheme.primaryContainer
                } else {
                    scheme.surfaceContainerHigh
                },
                tint = if (checked) scheme.primary else scheme.onSurfaceVariant,
                accent = if (checked) scheme.secondary else scheme.onSurfaceVariant,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(DarsYarTokens.tightContentSpacing))
            SettingsClaySwitch(checked = checked)
        }
    }
}

/** Clay toggle thumb that shares the selection spring and snaps when motion is off. */
@Composable
private fun SettingsClaySwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalDarsYarAnimationsEnabled.current
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (animationsEnabled) DarsYarMotion.selectionSpec() else snap(),
        label = "settings-clay-switch",
    )
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier = modifier
            .size(width = 56.dp, height = 34.dp)
            .darsYarClaySurface(
                shape = RoundedCornerShape(999.dp),
                containerColor = lerp(scheme.surfaceContainerHighest, scheme.primary, progress),
                depth = DarsYarClayDepth.Recessed,
            )
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .graphicsLayer {
                    val travel = 22.dp.toPx()
                    translationX = (if (rtl) -travel else travel) * progress
                }
                .darsYarClaySurface(
                    shape = RoundedCornerShape(999.dp),
                    containerColor = lerp(scheme.onSurfaceVariant, scheme.onPrimary, progress),
                    depth = DarsYarClayDepth.Raised,
                    elevation = DarsYarTokens.clayCardElevation,
                ),
        )
    }
}

@Composable
private fun SettingsClayActionButton(
    text: String,
    icon: DarsYarClayIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val container = if (primary) scheme.primary else scheme.surfaceContainerHigh
    val content = if (primary) scheme.onPrimary else scheme.onSurface
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = DarsYarTokens.minimumTouchTarget)
            .darsYarPressFeedback(interactionSource)
            .darsYarClaySurface(
                shape = RoundedCornerShape(DarsYarTokens.controlCornerRadius),
                containerColor = container.copy(alpha = if (enabled) 1f else 0.55f),
                depth = DarsYarClayDepth.Raised,
                elevation = if (primary) {
                    DarsYarTokens.clayCardElevation
                } else {
                    DarsYarTokens.clayControlElevation
                },
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 14.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            DarsYarClayIcon(
                icon = icon,
                contentDescription = null,
                size = 22.dp,
                tint = if (enabled) content else content.copy(alpha = 0.5f),
                accent = if (primary) scheme.secondary else scheme.primary,
            )
            Spacer(Modifier.width(DarsYarTokens.smallContentSpacing))
            Text(
                text = text,
                color = if (enabled) content else content.copy(alpha = 0.5f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SettingsDialogTitle(
    icon: DarsYarClayIcon,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.compactContentSpacing),
    ) {
        DarsYarClayIconWell(
            icon = icon,
            size = 42.dp,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        )
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
