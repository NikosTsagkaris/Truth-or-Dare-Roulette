package com.example.truthordareroulette

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.example.truthordareroulette.ui.screens.GameScreen
import com.example.truthordareroulette.ui.screens.HomeScreen
import com.example.truthordareroulette.ui.theme.TruthOrDareRouletteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TruthOrDareRouletteTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TruthOrDareApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TruthOrDareApp(modifier: Modifier = Modifier) {
    var isPlaying by rememberSaveable { mutableStateOf(false) }

    if (isPlaying) {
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

@Preview(showBackground = true)
@Composable
fun TruthOrDareAppPreview() {
    TruthOrDareRouletteTheme {
        TruthOrDareApp()
    }
}
