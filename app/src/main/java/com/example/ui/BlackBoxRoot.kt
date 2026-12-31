package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.di.AppContainer
import com.example.ui.components.BottomNavDestination
import com.example.ui.components.GlidingBottomNavBar
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.dashboard.DashboardViewModel
import com.example.ui.screens.logs.LogsScreen
import com.example.ui.screens.logs.LogsViewModel
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_LOGS = "logs"
const val ROUTE_SETTINGS = "settings"

@Composable
fun BlackBoxRoot(container: AppContainer) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val dashboardVm: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(
            syncRepository = container.locketSyncRepository,
            settingsDataStore = container.settingsDataStore,
        ),
    )
    val logsVm: LogsViewModel = viewModel(
        factory = LogsViewModel.Factory(container.lifelogRepository),
    )
    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            settingsDataStore = container.settingsDataStore,
            syncRepository = container.locketSyncRepository,
        ),
    )

    val dashboardState by dashboardVm.uiState.collectAsStateWithLifecycle()
    val logsState by logsVm.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()

    // Runtime permissions for BLE Nearby Devices (Android 12+) & Notifications (Android 13+)
    val requiredPermissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    var permissionsGranted by remember {
        mutableStateOf(
            requiredPermissions.all { perm ->
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            },
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        permissionsGranted = results.values.all { it }
    }

    LaunchedEffect(logsState.statusMessage) {
        val msg = logsState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        logsVm.onClearMessage()
    }

    LaunchedEffect(settingsState.feedbackMessage) {
        val msg = settingsState.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        settingsVm.onClearFeedback()
    }

    val destinations = listOf(
        BottomNavDestination(
            route = ROUTE_DASHBOARD,
            label = stringResource(R.string.nav_dashboard),
            selectedIcon = Icons.Rounded.Dashboard,
            unselectedIcon = Icons.Outlined.Dashboard,
            testTag = "nav_tab_dashboard",
        ),
        BottomNavDestination(
            route = ROUTE_LOGS,
            label = stringResource(R.string.nav_logs),
            selectedIcon = Icons.Rounded.GraphicEq,
            unselectedIcon = Icons.Outlined.GraphicEq,
            testTag = "nav_tab_logs",
        ),
        BottomNavDestination(
            route = ROUTE_SETTINGS,
            label = stringResource(R.string.nav_settings),
            selectedIcon = Icons.Rounded.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_tab_settings",
        ),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 86.dp, start = 16.dp, end = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_DASHBOARD,
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(180)) },
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                composable(ROUTE_DASHBOARD) {
                    DashboardScreen(
                        uiState = dashboardState,
                        needsRuntimePermissions = requiredPermissions.isNotEmpty() && !permissionsGranted,
                        onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
                        onRefresh = dashboardVm::onRefresh,
                        onSyncNow = dashboardVm::onSyncNow,
                        onSelectDemoRecordingState = dashboardVm::onSelectDemoRecordingState,
                        onSelectDemoConnectionState = dashboardVm::onSelectDemoConnectionState,
                        onAcknowledgeSos = dashboardVm::onAcknowledgeSos,
                    )
                }

                composable(ROUTE_LOGS) {
                    LogsScreen(
                        uiState = logsState,
                        onToggleSearch = logsVm::onToggleSearch,
                        onSearchQueryChange = logsVm::onSearchQueryChange,
                        onSelectFilter = logsVm::onSelectFilter,
                        onToggleBookmark = logsVm::onToggleBookmark,
                        onDeleteEntry = logsVm::onDeleteEntry,
                        onToggleExpand = logsVm::onToggleExpand,
                        onTogglePlay = logsVm::onTogglePlay,
                        onSummarizeLocally = logsVm::onSummarizeLocally,
                        onActionFeedback = logsVm::onActionFeedback,
                        onRefresh = logsVm::onRefresh,
                        onRestoreSamples = logsVm::onRestoreSamples,
                    )
                }

                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        uiState = settingsState,
                        onBleAddressSave = settingsVm::onBleAddressSave,
                        onWifiIpSave = settingsVm::onWifiIpSave,
                        onAutoReconnectChange = settingsVm::onAutoReconnectChange,
                        onSampleRateSelect = settingsVm::onSampleRateSelect,
                        onAutoSyncChange = settingsVm::onAutoSyncChange,
                        onStorageLimitChange = settingsVm::onStorageLimitChange,
                        onClearCache = settingsVm::onClearCache,
                        onSosContactSave = settingsVm::onSosContactSave,
                        onSosActionSelect = settingsVm::onSosActionSelect,
                        onVoiceTriggerEnabledChange = settingsVm::onVoiceTriggerEnabledChange,
                        onVoiceTriggerKeywordSave = settingsVm::onVoiceTriggerKeywordSave,
                        onTriggerSensitivitySelect = settingsVm::onTriggerSensitivitySelect,
                        onOnDeviceTranscriptionChange = settingsVm::onOnDeviceTranscriptionChange,
                        onAutoSummarizeChange = settingsVm::onAutoSummarizeChange,
                        onLocalModelSelect = settingsVm::onLocalModelSelect,
                        onCustomAiEndpointSave = settingsVm::onCustomAiEndpointSave,
                    )
                }
            }

            // Floating gliding pill bottom navigation bar respecting system nav bar insets
            GlidingBottomNavBar(
                destinations = destinations,
                currentRoute = currentRoute,
                onSelect = { dest ->
                    if (currentRoute != dest.route) {
                        navController.navigate(dest.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
