package com.ntvelop.truthordareroulette.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ntvelop.truthordareroulette.R
import com.ntvelop.truthordareroulette.ui.components.PlayButton
import com.ntvelop.truthordareroulette.ui.theme.TruthOrDareRouletteTheme

/**
 * Entry screen hosting the fixed [PlayButton].
 * All post-Play game logic lives in [GameScreen] to avoid merge conflicts.
 */
@Composable
fun HomeScreen(
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))
        PlayButton(onClick = onPlayClick)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    TruthOrDareRouletteTheme {
        HomeScreen(onPlayClick = {})
    }
}
