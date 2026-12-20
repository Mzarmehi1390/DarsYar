package com.mzarmehi1390.darsyar.features.settings.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferences
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarAlertDialog
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarBackAction
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIconWell
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayTextButton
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    fun updateStatus(message: String?, isError: Boolean = false) {
        statusMessage = message
        statusIsError = isError
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true
            updateStatus(null)
            try {
                withContext(Dispatchers.IO) {
                    val json = gateway.exportBackup()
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
                val validated = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        gateway.readAndValidateBackup(input)
                    } ?: throw IllegalStateException("Unable to open selected backup.")
                }
                pendingBackup = validated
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
                DarsYarSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = DarsYarTokens.compactCardCornerRadius,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.68f),
                    depth = DarsYarClayDepth.Recessed,
                    elevation = 0.dp,
                ) {
                    Text(
                        text = "این فایل شامل ${backup.summary.taskCount} کار، " +
                            "${backup.summary.studySessionCount} جلسهٔ برنامه‌ریزی‌شده، " +
                            "${backup.summary.studyRecordCount} سابقهٔ مطالعهٔ واقعی، " +
                            "${backup.summary.examCount} آزمون و " +
                            "${backup.summary.resultCount} نتیجه است. " +
                            "با ادامه، اطلاعات فعلی برنامه با اطلاعات این فایل جایگزین می‌شود.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DarsYarTokens.compactCardContentPadding),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                SettingsClayActionButton(
                    text = "جایگزینی و بازیابی",
                    icon = DarsYarClayIcon.Restore,
                    primary = true,
                    enabled = !busy,
                    onClick = {
                        scope.launch {
                            busy = true
                            updateStatus(null)
                            try {
                                withContext(Dispatchers.IO) {
                                    gateway.restoreBackup(backup.json)
                                }
                                pendingBackup = null
                                updateStatus("اطلاعات با موفقیت بازیابی شد.")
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

        LocalStorageSection()

        BackupSection(
            busy = busy,
            statusMessage = statusMessage,
            statusIsError = statusIsError,
            onExport = { exportLauncher.launch("darsyar-backup.json") },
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
