package com.example.breathing.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.breathing.data.PreferenceManager
import com.example.breathing.data.ReminderDao
import com.example.breathing.data.SessionDao
import com.example.breathing.service.BreathingService
import com.example.breathing.ui.ZenLampScreen

import androidx.navigation.navDeepLink

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Breathing : Screen("breathing?isPanic={isPanic}&pattern={pattern}&name={name}") {
        fun createRoute(isPanic: Boolean, pattern: String? = null, name: String? = null): String {
            var route = "breathing?isPanic=$isPanic"
            if (pattern != null) route += "&pattern=$pattern"
            if (name != null) route += "&name=$name"
            return route
        }
    }
    object History : Screen("history")
    object Alarms : Screen("alarms")
    object Settings : Screen("settings")
    object PPGDiagnostics : Screen("ppg_diagnostics")
    object RFScanner : Screen("rf_scanner")
    object AudioEngine : Screen("audio_engine")
    object HapticProfile : Screen("haptic_profile")
    object ApneaDashboard : Screen("apnea_dashboard")
    object ApneaSession : Screen("apnea_session")
    object SleepRescue : Screen("sleep_rescue")
    object Quests : Screen("quests")
    object PresetEditor : Screen("preset_editor/{presetId}") {
        fun createRoute(id: Long) = "preset_editor/$id"
    }
    object Onboarding : Screen("onboarding")
    object Diagnostic : Screen("diagnostic")
    object DiagnosticReport : Screen("diagnostic_report")
    object ZenLamp : Screen("zen_lamp")
    object WeeklyReport : Screen("weekly_report")
    object SessionSummary : Screen("session_summary/{sessionId}") {
        fun createRoute(id: Long) = "session_summary/$id"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    preferenceManager: PreferenceManager,
    sessionDao: SessionDao,
    reminderDao: ReminderDao,
    questManager: com.example.breathing.logic.QuestManager,
    initialPanic: Boolean = false,
    onPanicReset: () -> Unit
) {
    val hasSeenOnboarding by preferenceManager.hasSeenMainOnboarding.collectAsState(initial = true)
    
    var diagnosticReport by remember { mutableStateOf<com.example.breathing.logic.BreathingGrader.DiagnosticReport?>(null) }

    LaunchedEffect(hasSeenOnboarding) {
        if (!hasSeenOnboarding) {
            navController.navigate(Screen.Onboarding.route) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }
    }

    LaunchedEffect(initialPanic, hasSeenOnboarding) {
        if (hasSeenOnboarding && initialPanic) {
            android.util.Log.d("NavGraph", "Navigating to Panic session with stabilization delay")
            kotlinx.coroutines.delay(300L) 
            navController.navigate(Screen.Breathing.createRoute(true)) {
                launchSingleTop = true
            }
            onPanicReset()
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (!hasSeenOnboarding) Screen.Onboarding.route else Screen.Home.route
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                preferenceManager = preferenceManager,
                onComplete = {
                    navController.navigate(Screen.Diagnostic.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Diagnostic.route) {
            RespiratoryDiagnosticScreen(
                onReportReady = { report ->
                    diagnosticReport = report
                    navController.navigate(Screen.DiagnosticReport.route)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.DiagnosticReport.route) {
            diagnosticReport?.let { report ->
                DiagnosticReportScreen(
                    report = report,
                    onDone = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Diagnostic.route) { inclusive = true }
                        }
                    }
                )
            }
        }
        composable(Screen.Home.route) {
            val database = com.example.breathing.data.AppDatabase.getDatabase(LocalContext.current)
            HomeDashboardScreen(
                preferenceManager = preferenceManager,
                sessionDao = sessionDao,
                presetDao = database.presetDao(),
                questDao = database.questDao(),
                insightDao = database.insightDao(),
                onStartSession = { isPanic, pattern, name ->
                    navController.navigate(Screen.Breathing.createRoute(isPanic, pattern, name))
                },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onStartRFScanner = { navController.navigate(Screen.RFScanner.route) },
                onNavigateToApnea = { navController.navigate(Screen.ApneaDashboard.route) },
                onNavigateToSleep = { navController.navigate(Screen.SleepRescue.route) },
                onNavigateToPresetEditor = { id ->
                    navController.navigate(Screen.PresetEditor.createRoute(id))
                },
                onNavigateToQuests = { navController.navigate(Screen.Quests.route) },
                onNavigateToDiagnostic = { navController.navigate(Screen.Diagnostic.route) },
                onNavigateToZenLamp = { navController.navigate(Screen.ZenLamp.route) },
                onNavigateToWeeklyReport = { navController.navigate(Screen.WeeklyReport.route) }
            )
        }
        composable(Screen.Quests.route) {
            val database = com.example.breathing.data.AppDatabase.getDatabase(LocalContext.current)
            QuestScreen(
                questDao = database.questDao(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ZenLamp.route) {
            ZenLampScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.WeeklyReport.route) {
            val database = com.example.breathing.data.AppDatabase.getDatabase(LocalContext.current)
            WeeklyReportScreen(
                insightDao = database.insightDao(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Breathing.route,
            arguments = listOf(
                navArgument("isPanic") { 
                    type = NavType.StringType
                    defaultValue = "false"
                },
                navArgument("pattern") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("name") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "oxybeat://panic" },
                navDeepLink { uriPattern = "oxybeat://breathe?pattern={pattern}&name={name}" }
            )
        ) { backStackEntry ->
            val isPanic = backStackEntry.arguments?.getString("isPanic")?.toBoolean() ?: (backStackEntry.arguments?.containsKey("android-support-nav:controller:deepLinkIntent") == true)
            val pattern = backStackEntry.arguments?.getString("pattern")
            val name = backStackEntry.arguments?.getString("name")

            BreathingScreen(
                isPanicInitial = isPanic,
                overridePattern = pattern,
                overrideName = name,
                preferenceManager = preferenceManager,
                sessionDao = sessionDao,
                reminderDao = reminderDao,
                onSessionComplete = { id ->
                    navController.navigate(Screen.SessionSummary.createRoute(id)) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }
        composable(
            route = Screen.History.route,
            deepLinks = listOf(navDeepLink { uriPattern = "oxybeat://history" })
        ) {
            HistoryScreen(sessionDao = sessionDao, preferenceManager = preferenceManager)
        }
        composable(Screen.Alarms.route) {
            AlarmsScreen(reminderDao = reminderDao)
        }
        composable(
            route = Screen.Settings.route,
            deepLinks = listOf(navDeepLink { uriPattern = "oxybeat://settings" })
        ) {
            SettingsScreen(
                preferenceManager = preferenceManager,
                onTestPPG = { navController.navigate(Screen.PPGDiagnostics.route) },
                onNavigateToAudio = { navController.navigate(Screen.AudioEngine.route) },
                onNavigateToHaptics = { navController.navigate(Screen.HapticProfile.route) }
            )
        }
        composable(Screen.PPGDiagnostics.route) {
            PPGDiagnosticsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.RFScanner.route) {
            RFScannerScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.AudioEngine.route) {
            AudioEngineScreen(preferenceManager = preferenceManager, onBack = { navController.popBackStack() })
        }
        composable(Screen.HapticProfile.route) {
            HapticProfileScreen(preferenceManager = preferenceManager, onBack = { navController.popBackStack() })
        }
        composable(Screen.ApneaDashboard.route) {
            val context = LocalContext.current
            var breathingService by remember { mutableStateOf<BreathingService?>(null) }
            val connection = remember {
                object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                        breathingService = (service as BreathingService.LocalBinder).getService()
                    }
                    override fun onServiceDisconnected(name: ComponentName?) { breathingService = null }
                }
            }
            DisposableEffect(Unit) {
                context.bindService(Intent(context, BreathingService::class.java), connection, Context.BIND_AUTO_CREATE)
                onDispose { context.unbindService(connection) }
            }

            ApneaDashboardScreen(
                preferenceManager = preferenceManager,
                onBack = { navController.popBackStack() },
                onStartSession = { type, rounds, hold, rest, step ->
                    breathingService?.startApneaSession(type, rounds, hold, rest, step)
                    navController.navigate(Screen.ApneaSession.route)
                }
            )
        }
        composable(Screen.ApneaSession.route) {
            ApneaSessionScreen(
                onBack = { navController.popBackStack() },
                onSessionComplete = { id ->
                    navController.navigate(Screen.SessionSummary.createRoute(id)) {
                        popUpTo(Screen.ApneaSession.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.SleepRescue.route) {
            val context = LocalContext.current
            var breathingService by remember { mutableStateOf<BreathingService?>(null) }
            val connection = remember {
                object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                        breathingService = (service as BreathingService.LocalBinder).getService()
                    }
                    override fun onServiceDisconnected(name: ComponentName?) { breathingService = null }
                }
            }
            DisposableEffect(Unit) {
                context.bindService(Intent(context, BreathingService::class.java), connection, Context.BIND_AUTO_CREATE)
                onDispose { context.unbindService(connection) }
            }
            
            breathingService?.let {
                SleepRescueScreen(service = it, onBack = { navController.popBackStack() })
            }
        }
        composable(
            route = Screen.PresetEditor.route,
            arguments = listOf(navArgument("presetId") { type = NavType.LongType })
        ) { backStackEntry ->
            val presetId = backStackEntry.arguments?.getLong("presetId") ?: 0L
            val database = com.example.breathing.data.AppDatabase.getDatabase(LocalContext.current)
            PresetEditorScreen(
                presetId = presetId,
                presetDao = database.presetDao(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.SessionSummary.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            SessionSummaryScreen(
                sessionId = sessionId,
                sessionDao = sessionDao,
                questManager = questManager,
                onDone = { navController.popBackStack(Screen.Home.route, false) }
            )
        }
    }
}
