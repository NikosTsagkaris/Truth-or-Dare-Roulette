package com.ntvelop.truthordareroulette.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ntvelop.truthordareroulette.ui.localization.LocalAppStrings
import com.ntvelop.truthordareroulette.ui.theme.TruthOrDareRouletteTheme

/**
 * Fixed, standalone Play button.
 * Kept isolated in its own file so game flow changes after pressing Play
 * never affect or conflict with this button.
 */
@Composable
fun PlayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .widthIn(min = 180.dp)
            .height(56.dp)
    ) {
        Text(
            text = LocalAppStrings.current.play,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayButtonPreview() {
    TruthOrDareRouletteTheme {
        PlayButton(onClick = {})
    }
}
