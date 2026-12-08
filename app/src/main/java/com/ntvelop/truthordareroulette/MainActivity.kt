package com.ntvelop.truthordareroulette

import android.graphics.Color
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ntvelop.truthordareroulette.ui.screens.GameScreen
import com.ntvelop.truthordareroulette.ui.screens.HomeScreen
import com.ntvelop.truthordareroulette.ui.screens.SplashScreen
import com.ntvelop.truthordareroulette.ui.theme.TrueBlack
import com.ntvelop.truthordareroulette.ui.theme.TruthOrDareRouletteTheme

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
    var isPlaying by rememberSaveable { mutableStateOf(false) }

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
        } else if (isPlaying) {
            GameScreen(
                onBackClick = { isPlaying = false },
                modifier = modifier
            )
        } else {
            HomeScreen(
                onPlayClick = { isPlaying = true },
                modifier = modifier
            )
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
