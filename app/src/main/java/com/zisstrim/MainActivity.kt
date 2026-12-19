package com.zisstrim.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zisstrim.app.ui.screens.*
import com.zisstrim.app.ui.theme.ZissTrimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }
            val navController = rememberNavController()
            val editorViewModel: EditorViewModel = viewModel()

            ZissTrimTheme(darkTheme = isDarkTheme) {
                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(onFinished = {
                            navController.navigate("home") {
                                popUpTo("splash") { inclusive = true }
                            }
                        })
                    }
                    composable("home") {
                        HomeDashboardScreen(
                            onNewProject = { navController.navigate("new_project") },
                            onOpenProject = { id ->
                                editorViewModel.loadProject(id)
                                navController.navigate("editor")
                            },
                            onOpenLibrary = { navController.navigate("library") },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }
                    composable("new_project") {
                        NewProjectScreen(
                            onBack = { navController.popBackStack() },
                            onCreateAndSelectMedia = { title, ratio ->
                                editorViewModel.createDraft(title, ratio)
                                navController.navigate("media_picker")
                            }
                        )
                    }
                    composable("media_picker") {
                        MediaSelectionScreen(
                            onBack = { navController.popBackStack() },
                            onMediaImported = { uris ->
                                editorViewModel.importMediaUris(uris)
                                navController.navigate("editor") {
                                    popUpTo("home")
                                }
                            }
                        )
                    }
                    composable("editor") {
                        EditorStudioScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenAudio = { navController.navigate("audio_studio") },
                            onOpenText = { navController.navigate("text_editor") },
                            onOpenEffects = { navController.navigate("effects_library") },
                            onOpenAiTools = { navController.navigate("ai_tools") },
                            onOpenExport = { navController.navigate("export_settings") }
                        )
                    }
                    composable("audio_studio") {
                        AudioStudioScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("text_editor") {
                        TextEditorScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("effects_library") {
                        EffectsLibraryScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("ai_tools") {
                        AiToolsScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("export_settings") {
                        ExportSettingsScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() },
                            onStartExport = { config ->
                                editorViewModel.startExport(config)
                                navController.navigate("export_progress")
                            }
                        )
                    }
                    composable("export_progress") {
                        ExportProgressScreen(
                            viewModel = editorViewModel,
                            onDone = {
                                navController.popBackStack("editor", inclusive = false)
                            }
                        )
                    }
                    composable("library") {
                        ProjectLibraryScreen(
                            onBack = { navController.popBackStack() },
                            onOpenProject = { id ->
                                editorViewModel.loadProject(id)
                                navController.navigate("editor")
                            }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { isDarkTheme = it },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
