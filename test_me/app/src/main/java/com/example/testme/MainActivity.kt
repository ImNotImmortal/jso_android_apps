package com.example.testme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppSettings
import com.example.testme.data.TestRepository
import com.example.testme.data.ThemeMode
import com.example.testme.model.TestFolder
import com.example.testme.ui.screens.*
import com.example.testme.ui.theme.TestMeTheme

sealed interface Screen {
    object Home : Screen
    data class FolderDetail(val folder: TestFolder) : Screen
    data class ActiveQuiz(val folder: TestFolder, val questionCount: Int) : Screen
    data class QuizResult(val folder: TestFolder, val results: List<QuestionResult>, val questionCount: Int) : Screen
}

class MainActivity : ComponentActivity() {

    private lateinit var repository: TestRepository
    private lateinit var appSettings: AppSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = TestRepository(applicationContext)
        appSettings = AppSettings(applicationContext)

        appSettings.applyTheme()
        appSettings.applyLanguage(appSettings.appLanguage)

        enableEdgeToEdge()
        setContent {
            var languageState by remember { mutableStateOf(appSettings.appLanguage) }
            var themeState by remember { mutableStateOf(appSettings.themeMode) }

            val darkTheme = when (themeState) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            TestMeTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

                    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                        when (screen) {
                            is Screen.Home -> {
                                HomeScreen(
                                    repository = repository,
                                    appSettings = appSettings,
                                    currentLanguage = languageState,
                                    onSettingsChanged = {
                                        languageState = appSettings.appLanguage
                                        themeState = appSettings.themeMode
                                    },
                                    onSelectFolder = { folder ->
                                        currentScreen = Screen.FolderDetail(folder)
                                    }
                                )
                            }
                            is Screen.FolderDetail -> {
                                FolderDetailScreen(
                                    folder = screen.folder,
                                    repository = repository,
                                    currentLanguage = languageState,
                                    onBack = {
                                        currentScreen = Screen.Home
                                    },
                                    onStartTest = { count ->
                                        currentScreen = Screen.ActiveQuiz(screen.folder, count)
                                    }
                                )
                            }
                            is Screen.ActiveQuiz -> {
                                QuizScreen(
                                    folder = screen.folder,
                                    questionCount = screen.questionCount,
                                    currentLanguage = languageState,
                                    onCancel = {
                                        currentScreen = Screen.FolderDetail(screen.folder)
                                    },
                                    onFinishQuiz = { results ->
                                        currentScreen = Screen.QuizResult(screen.folder, results, screen.questionCount)
                                    }
                                )
                            }
                            is Screen.QuizResult -> {
                                QuizResultScreen(
                                    results = screen.results,
                                    currentLanguage = languageState,
                                    onRepeat = {
                                        currentScreen = Screen.ActiveQuiz(screen.folder, screen.questionCount)
                                    },
                                    onBackToFolder = {
                                        currentScreen = Screen.FolderDetail(screen.folder)
                                    },
                                    onBackHome = {
                                        currentScreen = Screen.Home
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
