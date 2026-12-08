package com.ntvelop.truthordareroulette

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ntvelop.truthordareroulette.ui.localization.AppLanguage
import com.ntvelop.truthordareroulette.ui.localization.LocalAppStrings
import com.ntvelop.truthordareroulette.ui.localization.stringsFor
import com.ntvelop.truthordareroulette.ui.screens.GameScreen
import com.ntvelop.truthordareroulette.ui.screens.HomeScreen
import com.ntvelop.truthordareroulette.ui.screens.SplashScreen
import com.ntvelop.truthordareroulette.ui.theme.TrueBlack
import com.ntvelop.truthordareroulette.ui.theme.TruthOrDareRouletteTheme
import com.ntvelop.truthordareroulette.ui.screens.SetupScreen
import com.ntvelop.truthordareroulette.model.GameCommand
import android.graphics.Color


enum class AppScreen {
    HOME,
    SETUP,
    GAME
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            TruthOrDareRouletteTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = TrueBlack
                ) { innerPadding ->
                    TruthOrDareApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TruthOrDareApp(modifier: Modifier = Modifier) {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    var currentScreen by rememberSaveable {
        mutableStateOf(AppScreen.HOME)
    }

    var savedCommands by rememberSaveable {
        mutableStateOf(arrayListOf<GameCommand>())
    }

    var selectedLanguage by rememberSaveable {
        mutableStateOf(AppLanguage.EN)
    }

    CompositionLocalProvider(LocalAppStrings provides stringsFor(selectedLanguage)) {
        Crossfade(
            targetState = showSplash,
            animationSpec = tween(durationMillis = 350),
            label = "splash_crossfade"
        ) { splashVisible ->
            if (splashVisible) {
                SplashScreen(
                    onFinished = { showSplash = false },
                    modifier = modifier
                )
            } else {
                when (currentScreen) {
                    AppScreen.HOME -> {
                        HomeScreen(
                            onPlayClick = {
                                currentScreen = AppScreen.SETUP
                            },
                            selectedLanguage = selectedLanguage,
                            onLanguageChange = { selectedLanguage = it },
                            modifier = modifier
                        )
                    }

                    AppScreen.SETUP -> {
                        SetupScreen(
                            onBeginGame = { commands ->
                                savedCommands = ArrayList(commands)
                                currentScreen = AppScreen.GAME
                            },
                            onBackClick = {
                                currentScreen = AppScreen.HOME
                            },
                            modifier = modifier
                        )
                    }

                    AppScreen.GAME -> {
                        GameScreen(
                            commands = savedCommands,
                            onPlayAgainClick = {
                                savedCommands = arrayListOf()
                                currentScreen = AppScreen.SETUP
                            },
                            onBackClick = {
                                currentScreen = AppScreen.HOME
                            },
                            modifier = modifier
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TruthOrDareAppPreview() {
    TruthOrDareRouletteTheme {
        TruthOrDareApp()
    }
}
