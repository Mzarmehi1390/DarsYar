package com.mzarmehi1390.darsyar

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarActionButton
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayDepth
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarClayIcon
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarSurface
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTheme
import com.mzarmehi1390.darsyar.core.designsystem.DarsYarTokens
import com.mzarmehi1390.darsyar.core.designsystem.darsYarClaySurface
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferences
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import com.mzarmehi1390.darsyar.data.AppBackupSettingsGateway
import com.mzarmehi1390.darsyar.data.AppStartupCoordinator
import com.mzarmehi1390.darsyar.data.AppStartupState
import com.mzarmehi1390.darsyar.features.settings.reminder.StudyReminderScheduler
import com.mzarmehi1390.darsyar.navigation.NativeAppNavigation
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var startupCoordinator: AppStartupCoordinator
    @Inject lateinit var preferencesRepository: DarsYarPreferencesRepository
    @Inject lateinit var backupSettingsGateway: AppBackupSettingsGateway
    private var openPlannerRequest by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureNavigationBar()
        if (consumeOpenPlannerIntent(intent)) {
            openPlannerRequest++
        }
        setContent {
            val preferences by preferencesRepository.preferences.collectAsStateWithLifecycle(initialValue = DarsYarPreferences())
            val darkTheme = when (preferences.themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            // The system bars follow the app's own theme, not the phone's: with
            // the light theme chosen on a dark-mode phone the status icons used
            // to stay pale on a pale bar. Both bars stay transparent, so the
            // app background paints behind the clock, the battery and the
            // notification icons. The effect is keyed on the resolved theme, so
            // the window is configured once per theme instead of on every frame.
            LaunchedEffect(darkTheme) {
                val scrim = android.graphics.Color.TRANSPARENT
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(scrim)
                } else {
                    SystemBarStyle.light(scrim, scrim)
                }
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
                configureNavigationBar()
            }
            // The stored motion preference reaches every clay spring and
            // transition, while Android's animator-duration scale still
            // collapses the remaining timing when the system asks for it.
            DarsYarTheme(
                darkTheme = darkTheme,
                animationsEnabled = preferences.animationsEnabled,
            ) {
                val startupState by startupCoordinator.state.collectAsStateWithLifecycle()
                var retryAttempt by remember { mutableStateOf(0) }
                LaunchedEffect(startupCoordinator, retryAttempt) { startupCoordinator.ensureReady() }
                // The window background, not the card colour: no white strip may
                // show around the edge-to-edge content.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    when (startupState) {
                        AppStartupState.NotStarted, AppStartupState.Migrating -> StartupLoadingContent()
                        AppStartupState.Ready -> NativeAppNavigation(
                            backupSettingsGateway = backupSettingsGateway,
                            preferencesRepository = preferencesRepository,
                            plannerOpenRequest = openPlannerRequest,
                        )
                        is AppStartupState.Failed -> StartupErrorContent(onRetry = { retryAttempt++ })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (consumeOpenPlannerIntent(intent)) {
            openPlannerRequest++
        }
    }

    private fun consumeOpenPlannerIntent(intent: Intent?): Boolean {
        val target = intent ?: return false
        if (!target.getBooleanExtra(StudyReminderScheduler.EXTRA_OPEN_PLANNER, false)) {
            return false
        }
        target.removeExtra(StudyReminderScheduler.EXTRA_OPEN_PLANNER)
        return true
    }

    private fun configureNavigationBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Keep the app background behind the gesture area instead of drawing
            // Android's dark contrast scrim below the floating navigation pill.
            window.isNavigationBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
        }
    }
}

@Composable
private fun StartupLoadingContent() {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(138.dp)
                    .darsYarClaySurface(
                        shape = RoundedCornerShape(46.dp),
                        containerColor = scheme.primaryContainer.copy(alpha = 0.78f),
                        depth = DarsYarClayDepth.Floating,
                        borderColor = scheme.primary.copy(alpha = 0.24f),
                        elevation = 12.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                DarsYarClayIcon(
                    icon = DarsYarClayIcon.Book,
                    contentDescription = null,
                    size = 92.dp,
                    tint = scheme.primary,
                    accent = scheme.secondary,
                )
            }
            Text(
                text = "در حال آماده‌سازی اطلاعات درس‌یار…",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "لحظه‌ای صبر کن تا دفتر مطالعه‌ات آماده شود.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StartupErrorContent(onRetry: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        DarsYarSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 32.dp,
            containerColor = scheme.surfaceContainerLow,
            depth = DarsYarClayDepth.Floating,
            elevation = DarsYarTokens.clayFloatingElevation,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .darsYarClaySurface(
                            shape = RoundedCornerShape(32.dp),
                            containerColor = scheme.errorContainer,
                            depth = DarsYarClayDepth.Recessed,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    DarsYarClayIcon(
                        icon = DarsYarClayIcon.Sparkle,
                        contentDescription = null,
                        size = 66.dp,
                        tint = scheme.error,
                        accent = scheme.error,
                    )
                }
                Text(
                    text = "آماده‌سازی اطلاعات انجام نشد",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "اطلاعات قبلی دست‌نخورده مانده است. دوباره تلاش کن.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                DarsYarActionButton(
                    text = "تلاش دوباره",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
