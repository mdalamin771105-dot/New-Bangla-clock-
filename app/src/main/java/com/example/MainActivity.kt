package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.ui.screens.AlwaysOnDisplayScreen
import com.example.ui.screens.ClockHomeScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VoiceWallpaperScreen
import com.example.ui.theme.SmartClockTheme
import com.example.viewmodel.MainViewModel

private data class NavTab(
    val labelBn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val appNavTabs = listOf(
    NavTab("ঘড়ি", "Clock", Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_clock"),
    NavTab("কাস্টমাইজ", "Customize", Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_customize"),
    NavTab("টুলস", "Tools", Icons.Rounded.Timer, Icons.Outlined.Timer, "nav_tools"),
    NavTab("ভয়েস ও ওয়াল", "More", Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver, "nav_voice_wall"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartAnalogClockApp()
        }
    }
}

@Composable
fun SmartAnalogClockApp(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val savedDesigns by viewModel.savedDesigns.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val dialBitmap by viewModel.dialBitmap.collectAsStateWithLifecycle()
    val battery by viewModel.batteryStatus.collectAsStateWithLifecycle()
    val ttsNote by viewModel.ttsNote.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var isAodMode by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(settings.screenBrightness, isAodMode) {
        if (!isAodMode) {
            val activity = context as? android.app.Activity
            activity?.window?.attributes = activity?.window?.attributes?.apply {
                screenBrightness = if (settings.screenBrightness >= 0.05f) {
                    settings.screenBrightness.coerceIn(0.05f, 1.0f)
                } else {
                    android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                }
            }
        }
    }

    val isDark = settings.appThemeMode == AppThemeMode.DARK
    val isBn = settings.language == AppLanguage.BENGALI

    SmartClockTheme(darkTheme = isDark) {
        if (isAodMode) {
            AlwaysOnDisplayScreen(
                settings = settings,
                dialBitmap = dialBitmap,
                battery = battery,
                onBrightnessChange = { b -> viewModel.updateSettings { it.copy(aodBrightness = b) } },
                onExit = { isAodMode = false }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar {
                                appNavTabs.forEachIndexed { idx, tab ->
                                    NavigationBarItem(
                                        selected = currentTab == idx,
                                        onClick = { currentTab = idx },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = if (isBn) tab.labelBn else tab.labelEn
                                            )
                                        },
                                        label = { Text(if (isBn) tab.labelBn else tab.labelEn) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail {
                                appNavTabs.forEachIndexed { idx, tab ->
                                    NavigationRailItem(
                                        selected = currentTab == idx,
                                        onClick = { currentTab = idx },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = if (isBn) tab.labelBn else tab.labelEn
                                            )
                                        },
                                        label = { Text(if (isBn) tab.labelBn else tab.labelEn) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (currentTab) {
                                0 -> ClockHomeScreen(
                                    settings = settings,
                                    dialBitmap = dialBitmap,
                                    battery = battery,
                                    onSpeakTime = { viewModel.speakTimeNow() },
                                    onOpenCustomize = { currentTab = 1 },
                                    onOpenTools = { currentTab = 2 },
                                    onOpenVoiceWallpaper = { currentTab = 3 },
                                    onEnterAod = { isAodMode = true },
                                    onApplyPreset = { viewModel.applyThemePreset(it) },
                                    onToggleLanguage = {
                                        viewModel.updateSettings {
                                            it.copy(
                                                language = if (it.language == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
                                            )
                                        }
                                    }
                                )
                                1 -> CustomizeScreen(
                                    settings = settings,
                                    dialBitmap = dialBitmap,
                                    savedDesigns = savedDesigns,
                                    onUpdateSettings = { viewModel.updateSettings(it) },
                                    onApplyPreset = { viewModel.applyThemePreset(it) },
                                    onPhotoPicked = { viewModel.onPhotoPicked(it) },
                                    onClearPhoto = { viewModel.clearCustomPhoto() },
                                    onSaveDesign = { viewModel.saveCurrentDesign(it) },
                                    onToggleFavorite = { viewModel.toggleFavoriteDesign(it) },
                                    onRestoreDesign = { viewModel.restoreDesign(it) },
                                    onDeleteDesign = { viewModel.deleteDesign(it) },
                                    onResetDefault = { viewModel.resetToDefault() }
                                )
                                2 -> ToolsScreen(
                                    settings = settings,
                                    dialBitmap = dialBitmap,
                                    battery = battery,
                                    alarms = alarms,
                                    onAddAlarm = { viewModel.addOrUpdateAlarm(it) },
                                    onToggleAlarm = { id, en -> viewModel.toggleAlarm(id, en) },
                                    onDeleteAlarm = { viewModel.deleteAlarm(it) }
                                )
                                3 -> VoiceWallpaperScreen(
                                    settings = settings,
                                    dialBitmap = dialBitmap,
                                    ttsNote = ttsNote,
                                    onUpdateSettings = { viewModel.updateSettings(it) },
                                    onSpeakTimeNow = { viewModel.speakTimeNow() },
                                    onStopSpeaking = { viewModel.stopSpeaking() },
                                    onApplyStaticWallpaper = { viewModel.applyStaticWallpaper(it) },
                                    onOpenLiveWallpaperPicker = { viewModel.openLiveWallpaperPicker(context) },
                                    onPinWidget = { viewModel.requestPinWidget(it) },
                                    onRefreshWidgets = { viewModel.refreshAllWidgets() },
                                    onEnterAod = { isAodMode = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
