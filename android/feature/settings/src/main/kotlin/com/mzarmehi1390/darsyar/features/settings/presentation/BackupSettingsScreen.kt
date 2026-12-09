package com.mzarmehi1390.darsyar.features.settings.presentation

import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarPageHeader
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSectionTitle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferences
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material.icons.Icons

@Composable
fun BackupSettingsScreen(
    gateway: BackupSettingsGateway,
    preferencesRepository: DarsYarPreferencesRepository,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences by preferencesRepository.preferences.collectAsStateWithLifecycle(
        initialValue = DarsYarPreferences(),
    )
    var busy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingBackup by remember { mutableStateOf<ValidatedBackup?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true
            statusMessage = null
            try {
                withContext(Dispatchers.IO) {
                    val json = gateway.exportBackup()
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("Unable to open selected destination.")
                    output.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
                }
                statusMessage = "نسخهٔ پشتیبان با موفقیت ذخیره شد."
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                statusMessage = "ذخیرهٔ نسخهٔ پشتیبان انجام نشد."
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
            statusMessage = null
            try {
                val validated = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        gateway.readAndValidateBackup(input)
                    } ?: throw IllegalStateException("Unable to open selected backup.")
                }
                pendingBackup = validated
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                statusMessage = "فایل انتخاب‌شده معتبر نیست یا خواندن آن ممکن نشد."
            } finally {
                busy = false
            }
        }
    }

    pendingBackup?.let { backup ->
        DarsYarAlertDialog(
            onDismissRequest = { if (!busy) pendingBackup = null },
            title = { Text("بازیابی نسخهٔ پشتیبان؟") },
            text = {
                Text(
                    "این فایل شامل ${backup.summary.taskCount} کار، " +
                        "${backup.summary.studySessionCount} جلسهٔ برنامه‌ریزی‌شده، " +
                        "${backup.summary.studyRecordCount} سابقهٔ مطالعهٔ واقعی، " +
                        "${backup.summary.examCount} آزمون و " +
                        "${backup.summary.resultCount} نتیجه است. " +
                        "با ادامه، اطلاعات فعلی برنامه با اطلاعات این فایل جایگزین می‌شود.",
                )
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    scope.launch {
                        busy = true
                        statusMessage = null
                        try {
                            withContext(Dispatchers.IO) {
                                gateway.restoreBackup(backup.json)
                            }
                            pendingBackup = null
                            statusMessage = "اطلاعات با موفقیت بازیابی شد."
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            // Keep the validated backup available so the user can retry.
                            statusMessage = "بازیابی نسخهٔ پشتیبان انجام نشد. می‌توانی دوباره تلاش کنی."
                        } finally {
                            busy = false
                        }
                    }
                }) { Text("جایگزینی و بازیابی") }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { pendingBackup = null }) {
                    Text("انصراف")
                }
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
            ).padding(bottom = DarsYarTokens.pageBottomClearance),
        verticalArrangement = Arrangement.spacedBy(DarsYarTokens.pageContentSpacing),
    ) {
        DarsYarPageHeader(
            title = "تنظیمات",
            subtitle = "ظاهر و نگهداری اطلاعات برنامه را مدیریت کن.",
            icon = Icons.Rounded.Tune,
        )

        DarsYarSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DarsYarTokens.cardContentPadding),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.formFieldSpacing),
            ) {
                DarsYarSectionTitle("پوسته برنامه")
                // Matches Flutter's three-part segmented control instead of
                // three independent buttons.
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf("system" to "سیستم", "light" to "روشن", "dark" to "تیره")
                    modes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = preferences.themeMode == mode,
                            onClick = {
                                scope.launch { preferencesRepository.setThemeMode(mode) }
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                            label = { Text(label) },
                        )
                    }
                }

                Text(
                    "اطلاعات درس‌یار به‌صورت محلی روی همین دستگاه ذخیره می‌شود. فایل پشتیبان را خودتان انتخاب و مدیریت می‌کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Motion preference as its own card with an icon well, as in Flutter.
        DarsYarSurface(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = preferences.animationsEnabled,
                        role = Role.Switch,
                        onValueChange = { enabled ->
                            scope.launch { preferencesRepository.setAnimationsEnabled(enabled) }
                        },
                    )
                    .padding(DarsYarTokens.compactCardContentPadding),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (preferences.animationsEnabled) Icons.Rounded.MotionPhotosOn else Icons.Rounded.MotionPhotosOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text("انیمیشن‌های برنامه", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (preferences.animationsEnabled) {
                            "حرکت‌ها و جابه‌جایی‌های نرم فعال هستند."
                        } else {
                            "حالت سبک: حرکت‌های کوتاه و کم‌جلوه اجرا می‌شوند."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = preferences.animationsEnabled,
                    onCheckedChange = null,
                )
            }
        }

        DarsYarSurface(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DarsYarTokens.cardContentPadding),
                horizontalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = "ذخیره‌سازی محلی",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DarsYarTokens.microContentSpacing),
                ) {
                    Text(
                        "ذخیره‌سازی محلی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "وظایف، برنامه‌ها، سوابق مطالعه و پاسخ‌ها روی همین دستگاه ذخیره می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        DarsYarSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DarsYarTokens.cardContentPadding),
                verticalArrangement = Arrangement.spacedBy(DarsYarTokens.cardContentSpacing),
            ) {
                DarsYarSectionTitle("پشتیبان‌گیری و بازیابی")
                Text(
                    "از کارها، برنامهٔ مطالعه، سوابق واقعی تایمر، آزمون‌ها و نتایج خود یک فایل JSON بسازید. " +
                        "برای انتقال اطلاعات به دستگاه دیگر، همین فایل را بازیابی کنید.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { exportLauncher.launch("darsyar-backup.json") },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("ذخیرهٔ نسخهٔ پشتیبان") }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json")) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("انتخاب فایل برای بازیابی") }

                if (busy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator()
                        Text("در حال پردازش…", modifier = Modifier.padding(start = 8.dp))
                    }
                }
                statusMessage?.let { message ->
                    Text(
                        message,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    "فایل فقط با انتخاب خودتان از طریق پنجرهٔ امن اندروید خوانده یا ذخیره می‌شود؛ " +
                        "برنامه به مجوز دسترسی گسترده به حافظه نیاز ندارد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
