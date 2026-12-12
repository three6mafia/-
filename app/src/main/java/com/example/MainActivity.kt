package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.ShiftViewModel
import com.example.ui.components.ProfileSwitcherSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.JumysKestesiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JumysKestesiApp()
        }
    }
}

private data class NavItemMeta(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navItems = listOf(
    NavItemMeta(MainTab.CALENDAR, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavItemMeta(MainTab.TEMPLATES, Icons.Filled.GridView, Icons.Outlined.GridView),
    NavItemMeta(MainTab.STATS, Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavItemMeta(MainTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings),
)

@Composable
fun JumysKestesiApp(
    viewModel: ShiftViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileSwitcher by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (state.selectedTab != MainTab.CALENDAR) {
        BackHandler {
            viewModel.selectTab(MainTab.CALENDAR)
        }
    }

    val shareScheduleAction = {
        val shareText = viewModel.buildMonthlyShareText()
        if (shareText.isNotBlank()) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Жұмыс кестесі")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Жұмыс кестесімен бөлісу"))
        }
    }

    JumysKestesiTheme(
        themePreference = state.themePreference,
        accentTheme = state.accentTheme,
        shiftTypeConfigs = state.shiftTypeConfigs,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            navItems.forEach { item ->
                                val selected = state.selectedTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.tab.titleKk,
                                        )
                                    },
                                    label = { Text(item.tab.titleKk, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${item.tab.name}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail {
                            navItems.forEach { item ->
                                val selected = state.selectedTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.tab.titleKk,
                                        )
                                    },
                                    label = { Text(item.tab.titleKk) },
                                    modifier = Modifier.testTag("nav_rail_${item.tab.name}"),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                            )
                        } else {
                            when (state.selectedTab) {
                                MainTab.CALENDAR -> CalendarScreen(
                                    state = state,
                                    onOpenProfileSwitcher = { showProfileSwitcher = true },
                                    onShareSchedule = shareScheduleAction,
                                    onTogglePaintMode = viewModel::togglePaintMode,
                                    onSelectPaintBrush = viewModel::selectPaintBrush,
                                    onPreviousMonth = viewModel::previousMonth,
                                    onNextMonth = viewModel::nextMonth,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onDayClick = viewModel::onDayClicked,
                                    onDismissDaySheet = viewModel::dismissDaySheet,
                                    onSaveDayOverride = viewModel::saveDayOverride,
                                    onResetDayToTemplate = viewModel::resetDayToTemplate,
                                    onUpdateShiftTypeConfig = viewModel::updateShiftTypeConfig,
                                )
                                MainTab.TEMPLATES -> TemplatesScreen(
                                    state = state,
                                    onApplyPreset = viewModel::applyPresetTemplate,
                                    onApplyCustom = viewModel::applyCustomTemplate,
                                )
                                MainTab.STATS -> StatsScreen(
                                    state = state,
                                    onPreviousMonth = viewModel::previousMonth,
                                    onNextMonth = viewModel::nextMonth,
                                    onUpdateSalaryConfig = viewModel::updateSalaryConfig,
                                )
                                MainTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onOpenProfileSwitcher = { showProfileSwitcher = true },
                                    onRenameActiveProfile = viewModel::renameActiveProfile,
                                    onUpdateShiftTypeConfig = viewModel::updateShiftTypeConfig,
                                    onUpdateThemePreference = viewModel::updateThemePreference,
                                    onUpdateAccentTheme = viewModel::updateAccentTheme,
                                    onUpdateShowHoursInCalendar = viewModel::updateShowHoursInCalendar,
                                    onUpdateReminder = viewModel::updateReminderSettings,
                                    onOpenNoteDate = { noteDate ->
                                        viewModel.selectTab(MainTab.CALENDAR)
                                        viewModel.onDayClicked(noteDate)
                                    },
                                    onShareSchedule = shareScheduleAction,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showProfileSwitcher) {
            ProfileSwitcherSheet(
                profiles = state.profiles,
                activeProfileId = state.activeProfile?.id,
                onSelectProfile = viewModel::switchProfile,
                onDeleteProfile = viewModel::deleteProfile,
                onCreateNewFromTemplates = { viewModel.selectTab(MainTab.TEMPLATES) },
                onDismiss = { showProfileSwitcher = false },
            )
        }
    }
}
