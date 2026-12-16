package com.example.breathing

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.example.breathing.data.ReminderDao
import com.example.breathing.data.SessionDao
import com.example.breathing.data.PreferenceManager
import com.example.breathing.logic.QuestManager
import com.example.breathing.ui.NavGraph
import com.example.breathing.ui.Screen
import com.example.breathing.ui.theme.BreathingTheme
import com.example.breathing.service.BreathingService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), com.google.android.gms.wearable.MessageClient.OnMessageReceivedListener {

    @Inject lateinit var preferenceManager: PreferenceManager
    @Inject lateinit var sessionDao: SessionDao
    @Inject lateinit var reminderDao: ReminderDao
    @Inject lateinit var questManager: QuestManager
    
    private var breathingService by mutableStateOf<BreathingService?>(null)
    private var startWithPanic by mutableStateOf(value = false)
    private var pendingStopAction by mutableStateOf(value = false)
    private var navController: androidx.navigation.NavHostController? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as BreathingService.LocalBinder
            breathingService = binder.getService()
            if (pendingStopAction) {
                breathingService?.stopSession()
                pendingStopAction = false
            }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            breathingService = null
        }
    }

    override fun onMessageReceived(event: com.google.android.gms.wearable.MessageEvent) {
        if (event.path == "/start_phone_session") {
            navController?.let { nav ->
                lifecycleScope.launch {
                    nav.navigate("breathing?isPanic=false")
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        questManager.initializeQuests()
        
        com.google.android.gms.wearable.Wearable.getMessageClient(this).addListener(this)

        // Bind service to observe session state globally
        Intent(this, BreathingService::class.java).also { intent ->
            bindService(intent, connection, BIND_AUTO_CREATE)
        }

        enableEdgeToEdge()
        
        handleIntent(intent)

        setContent {
            BreathingTheme {
                val nav = rememberNavController()
                navController = nav
                val scope = rememberCoroutineScope()
                
                // Onboarding check
                val hasSeenOnboarding by preferenceManager.hasSeenMainOnboarding.collectAsState(initial = true)
                var showOnboarding by remember { mutableStateOf(value = false) }
                
                LaunchedEffect(hasSeenOnboarding) {
                    if (!hasSeenOnboarding && !DndManager.hasPolicyAccess(this@MainActivity)) {
                        showOnboarding = true
                    }
                }
                
                if (showOnboarding) {
                    AlertDialog(
                        onDismissRequest = { showOnboarding = false },
                        title = { Text(stringResource(R.string.main_dnd_onboarding_title)) },
                        text = { Text(stringResource(R.string.main_dnd_onboarding_desc)) },
                        confirmButton = {
                            Button(onClick = {
                                showOnboarding = false
                                scope.launch { preferenceManager.saveDndOnboardingSeen(true) }
                                val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                startActivity(intent)
                            }) {
                                Text(stringResource(R.string.main_dnd_confirm))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showOnboarding = false
                                scope.launch { preferenceManager.saveDndOnboardingSeen(true) }
                            }) {
                                Text(stringResource(R.string.main_dnd_dismiss))
                            }
                        }
                    )
                }

                val navBackStackEntry by nav.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                // Observe session active state
                val serviceIsActive by (breathingService?.isServiceActive?.collectAsState() ?: remember { mutableStateOf(value = false) })
                val serviceTicksLeft by (breathingService?.ticksLeft?.collectAsState() ?: remember { mutableFloatStateOf(value = 0f) })
                
                val isSessionActive = serviceIsActive && (serviceTicksLeft > 0f)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (!isSessionActive) {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.bottom_nav_home)) },
                                    label = { Text(stringResource(R.string.bottom_nav_home)) },
                                    selected = currentRoute == Screen.Home.route,
                                    onClick = { 
                                        nav.navigate(Screen.Home.route) {
                                            popUpTo(nav.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.History, contentDescription = stringResource(R.string.bottom_nav_history)) },
                                    label = { Text(stringResource(R.string.bottom_nav_history)) },
                                    selected = currentRoute == Screen.History.route,
                                    onClick = { 
                                        nav.navigate(Screen.History.route) {
                                            popUpTo(nav.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Alarm, contentDescription = stringResource(R.string.bottom_nav_alarms)) },
                                    label = { Text(stringResource(R.string.bottom_nav_alarms)) },
                                    selected = currentRoute == Screen.Alarms.route,
                                    onClick = { 
                                        nav.navigate(Screen.Alarms.route) {
                                            popUpTo(nav.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.bottom_nav_settings)) },
                                    label = { Text(stringResource(R.string.bottom_nav_settings)) },
                                    selected = currentRoute == Screen.Settings.route,
                                    onClick = { 
                                        nav.navigate(Screen.Settings.route) {
                                            popUpTo(nav.graph.startDestinationId)
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavGraph(
                            navController = nav,
                            preferenceManager = preferenceManager,
                            sessionDao = sessionDao,
                            reminderDao = reminderDao,
                            questManager = questManager,
                            initialPanic = startWithPanic,
                            onPanicReset = {
                                if (startWithPanic) {
                                    startWithPanic = false
                                }
                                DndManager.setSessionFocusState(this@MainActivity, activate = false)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val action = intent.getStringExtra("action")
        val data = intent.dataString
        
        if ((action == "action_panic") || (data == "oxybeat://panic")) {
            startWithPanic = true
        }

        if (data?.startsWith("oxybeat://stop") == true) {
            if (breathingService != null) {
                breathingService?.stopSession()
            } else {
                pendingStopAction = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unbindService(connection)
        } catch (e: Exception) {}
    }
}
