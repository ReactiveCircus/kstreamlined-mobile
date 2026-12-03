package io.github.reactivecircus.kstreamlined.android

import android.app.UiModeManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.web.startUpWebViewAsync
import io.github.reactivecircus.kstreamlined.android.feature.talkingkotlinepisode.impl.component.LocalPodcastPlayerFactory
import io.github.reactivecircus.kstreamlined.android.navigation.BottomSheetSceneStrategy
import io.github.reactivecircus.kstreamlined.android.navigation.rememberRetainedNavEntryDecorator
import io.github.reactivecircus.kstreamlined.kmp.capsule.inject.LocalPresenterFactory
import io.github.reactivecircus.kstreamlined.kmp.settings.model.AppSettings

class KSActivity : ComponentActivity() {
    private val appGraph by lazy { (application as KSApp).appGraph }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)

        fullyDrawnReporter.addOnReportDrawnListener {
            startUpWebViewAsync()
        }

        setContent {
            var theme by rememberSaveable { mutableStateOf(AppSettings.Theme.System) }
            LaunchedEffect(Unit) {
                appGraph.settingsDataSource.appSettings.collect { settings ->
                    theme = settings.theme
                    syncApplicationNightMode(settings.theme)
                }
            }

            val isDarkTheme = theme.isDarkEffectively
            KSTheme(
                darkTheme = isDarkTheme,
            ) {
                SystemBarAppearanceEffect(isDarkTheme)

                CompositionLocalProvider(
                    LocalPresenterFactory provides appGraph.presenterFactory,
                    LocalPodcastPlayerFactory provides appGraph.podcastPlayerFactory,
                ) {
                    val backStack = rememberNavBackStack(MainRoute)
                    val bottomSheetStrategy = remember { BottomSheetSceneStrategy<NavKey>() }

                    SharedTransitionLayout {
                        NavDisplay(
                            backStack = backStack,
                            modifier = Modifier.fillMaxSize()
                                .background(KSTheme.colorScheme.background)
                                .semantics { testTagsAsResourceId = true },
                            contentAlignment = Alignment.Center,
                            entryDecorators = listOf(
                                rememberSaveableStateHolderNavEntryDecorator(),
                                rememberRetainedNavEntryDecorator(),
                            ),
                            sceneStrategies = listOf(bottomSheetStrategy),
                            sharedTransitionScope = this,
                            entryProvider = entryProvider {
                                appGraph.navEntryInstallers.forEach { it.install(backStack) }
                            },
                        )
                    }
                }
            }
        }
    }
}

private val AppSettings.Theme.isDarkEffectively: Boolean
    @Composable
    @ReadOnlyComposable
    get() = when (this) {
        AppSettings.Theme.System -> isSystemInDarkTheme()
        AppSettings.Theme.Light -> false
        AppSettings.Theme.Dark -> true
    }

@Composable
private fun ComponentActivity.SystemBarAppearanceEffect(isDarkTheme: Boolean) {
    SideEffect(isDarkTheme) {
        WindowCompat.getInsetsController(window, window.decorView).run {
            isAppearanceLightStatusBars = !isDarkTheme
            isAppearanceLightNavigationBars = !isDarkTheme
        }
    }
}

private fun ComponentActivity.syncApplicationNightMode(theme: AppSettings.Theme) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val uiModeManager = getSystemService(UiModeManager::class.java)
        val nightMode = when (theme) {
            AppSettings.Theme.System -> UiModeManager.MODE_NIGHT_AUTO
            AppSettings.Theme.Light -> UiModeManager.MODE_NIGHT_NO
            AppSettings.Theme.Dark -> UiModeManager.MODE_NIGHT_YES
        }
        uiModeManager.setApplicationNightMode(nightMode)
    }
}
