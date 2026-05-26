package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.VolkanRepository
import com.example.data.Routine
import com.example.service.VolkanAssistant
import com.example.ui.ActivityLogsScreen
import com.example.ui.DashboardScreen
import com.example.ui.RoutinesScreen
import com.example.ui.CommandsScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: VolkanRepository
    private lateinit var assistant: VolkanAssistant

    // Request permission for speech voice audio access
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            assistant.speak("Sistem erişim izni doğrulandı efendim. Dinleme asistanı hazır.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local-encrypted storage DB
        database = AppDatabase.getDatabase(this)
        repository = VolkanRepository(database.volkanDao())
        assistant = VolkanAssistant(this, repository, lifecycleScope)

        // Prepopulate factory templates for automations if DB has no setups
        lifecycleScope.launch {
            try {
                val current = repository.allRoutines.first()
                if (current.isEmpty()) {
                    repository.insertRoutine(
                        Routine.create(
                            name = "Sabah Rutinim",
                            actionsJson = "[\"say_sabah\",\"torch_on\",\"volume_up\"]",
                            category = "SABAH",
                            timeText = "08:00"
                        )
                    )
                    repository.insertRoutine(
                        Routine.create(
                            name = "Oyun Zamanı",
                            actionsJson = "[\"volume_max\",\"brawl_stars\"]",
                            category = "OYUN",
                            timeText = "16:30"
                        )
                    )
                    repository.insertRoutine(
                        Routine.create(
                            name = "Gece Koruması",
                            actionsJson = "[\"torch_off\",\"say_aksam\"]",
                            category = "AKŞAM",
                            timeText = "23:00"
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Action launch permissions on start
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                // Gather Room DB reactive flows
                val routines by repository.allRoutines.collectAsState(initial = emptyList())
                val logs by repository.allLogs.collectAsState(initial = emptyList())

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color(0xFF050B14)
                ) {
                    NavHost(navController = navController, startDestination = "dashboard") {
                        composable("dashboard") {
                            DashboardScreen(
                                assistant = assistant,
                                routines = routines,
                                onNavigateToRoutines = { navController.navigate("routines") },
                                onNavigateToLogs = { navController.navigate("logs") },
                                onNavigateToCommands = { navController.navigate("commands") }
                            )
                        }

                        composable("commands") {
                            CommandsScreen(
                                assistant = assistant,
                                onNavigateBack = { navController.navigateUp() }
                            )
                        }

                        composable("routines") {
                            RoutinesScreen(
                                assistant = assistant,
                                routines = routines,
                                onAddRoutine = { name, actionsList, category, time ->
                                    lifecycleScope.launch {
                                        // Form solid actions JSON array string
                                        val actionsJson = actionsList.joinToString(
                                            separator = "\",\"",
                                            prefix = "[\"",
                                            postfix = "\"]"
                                        )
                                        repository.insertRoutine(
                                            Routine.create(name, actionsJson, true, category, time)
                                        )
                                    }
                                },
                                onDeleteRoutine = { routine ->
                                    lifecycleScope.launch {
                                        repository.deleteRoutine(routine)
                                    }
                                },
                                onNavigateBack = { navController.navigateUp() }
                            )
                        }

                        composable("logs") {
                            ActivityLogsScreen(
                                logs = logs,
                                onClearLogs = {
                                    lifecycleScope.launch {
                                        repository.clearLogs()
                                    }
                                },
                                onNavigateBack = { navController.navigateUp() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        assistant.destroy()
        super.onDestroy()
    }
}
