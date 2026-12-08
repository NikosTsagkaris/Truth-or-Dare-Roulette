package com.ntvelop.truthordareroulette.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ntvelop.truthordareroulette.model.CommandType
import com.ntvelop.truthordareroulette.model.GameCommand
import com.ntvelop.truthordareroulette.ui.localization.LocalAppStrings
import com.ntvelop.truthordareroulette.ui.theme.CharcoalBorder
import com.ntvelop.truthordareroulette.ui.theme.CharcoalSurface
import com.ntvelop.truthordareroulette.ui.theme.MutedGray
import com.ntvelop.truthordareroulette.ui.theme.PureWhite
import com.ntvelop.truthordareroulette.ui.theme.SoftRed
import com.ntvelop.truthordareroulette.ui.theme.TrueBlack
import com.ntvelop.truthordareroulette.ui.theme.TruthOrDareRouletteTheme
import com.ntvelop.truthordareroulette.ui.theme.VividRed
import kotlinx.coroutines.delay
import java.security.SecureRandom

private val NeonFingerColors = listOf(
    Color(0xFF00FFFF), // Neon Cyan
    Color(0xFFFF00FF), // Neon Magenta
    Color(0xFF39FF14), // Neon Lime
    Color(0xFFFFFF00), // Neon Yellow
    Color(0xFFFF5F1F), // Neon Orange
    Color(0xFFFF1493), // Neon Pink
    Color(0xFF0080FF), // Neon Electric Blue
    Color(0xFFBF00FF), // Neon Purple
    Color(0xFF00FF9F), // Neon Mint
    Color(0xFFFF1726), // Neon Red
    Color(0xFFFF3864), // Neon Coral
    Color(0xFFBFFF00)  // Neon Chartreuse
)

private data class FingerPoint(
    val position: Offset,
    val color: Color
)

private enum class GamePhase {
    COUNTDOWN,
    DETECTING,
    ROULETTE,
    WINNER_LOCKED,
    PROMPT_REVEAL,
    GAME_OVER
}

/**
 * Screen shown after pressing Begin Game.
 * 1. Announces "Place your fingers" with a 3-2-1 countdown.
 * 2. Detects every finger touching the true black screen with a neon circle.
 * 3. Once the finger count stays stable for 2 seconds, triggers a short vibration
 *    and randomly traverses the fingers with a blinking highlight for 2.5 seconds.
 * 4. Keeps only the chosen finger lit until lifted, then reveals a random unused prompt.
 * 5. Once all prompts have been used, asks whether to play again with new prompts or exit home.
 */
@Composable
fun GameScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    commands: List<GameCommand> = emptyList(),
    onPlayAgainClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val secureRandom = remember { SecureRandom() }

    var phase by remember { mutableStateOf(GamePhase.COUNTDOWN) }

    BackHandler {
        if (phase == GamePhase.PROMPT_REVEAL || phase == GamePhase.GAME_OVER) {
            onBackClick()
        }
    }
    var countdown by remember { mutableIntStateOf(3) }
    val activeFingers = remember { mutableStateMapOf<Long, FingerPoint>() }
    var nextColorIndex by remember { mutableIntStateOf(0) }

    var remainingCommands by remember(commands) { mutableStateOf(commands.toList()) }
    var highlightedFingerId by remember { mutableStateOf<Long?>(null) }
    var blinkOn by remember { mutableStateOf(true) }
    var winnerFingerId by remember { mutableStateOf<Long?>(null) }
    var selectedCommand by remember { mutableStateOf<GameCommand?>(null) }

    // 3 -> 2 -> 1 countdown before detection starts
    LaunchedEffect(phase) {
        if (phase == GamePhase.COUNTDOWN) {
            countdown = 3
            while (countdown > 0) {
                delay(1000L)
                countdown -= 1
            }
            phase = GamePhase.DETECTING
        }
    }

    // Wait for finger count to remain stable for 2 seconds, then vibrate & start roulette
    LaunchedEffect(phase, activeFingers.size) {
        if (phase == GamePhase.DETECTING && activeFingers.isNotEmpty()) {
            delay(2000L)
            triggerShortVibration(context)
            phase = GamePhase.ROULETTE
        }
    }

    // Traverse active fingers randomly with blinking for 2.5 seconds, then lock winner
    LaunchedEffect(phase) {
        if (phase == GamePhase.ROULETTE) {
            val totalDurationMs = 2500L
            val stepDelayMs = 125L
            val blinkHalfStepMs = 62L
            var elapsedMs = 0L

            while (elapsedMs < totalDurationMs) {
                val fingerIds = activeFingers.keys.toList()
                if (fingerIds.isEmpty()) {
                    highlightedFingerId = null
                    phase = GamePhase.DETECTING
                    return@LaunchedEffect
                }

                val candidates = if (fingerIds.size > 1) {
                    fingerIds.filter { it != highlightedFingerId }.ifEmpty { fingerIds }
                } else {
                    fingerIds
                }

                highlightedFingerId = candidates[secureRandom.nextInt(candidates.size)]
                blinkOn = true
                delay(blinkHalfStepMs)
                blinkOn = false
                delay(stepDelayMs - blinkHalfStepMs)
                elapsedMs += stepDelayMs
            }

            val finalWinner = highlightedFingerId?.takeIf { it in activeFingers }
                ?: activeFingers.keys.firstOrNull()

            if (finalWinner != null) {
                winnerFingerId = finalWinner
                highlightedFingerId = null
                blinkOn = true
                phase = GamePhase.WINNER_LOCKED
            } else {
                highlightedFingerId = null
                phase = GamePhase.DETECTING
            }
        }
    }

    // Once the winning finger is lifted, pick a random unused prompt and remove it from the pool
    LaunchedEffect(phase, activeFingers.keys.toSet()) {
        if (phase == GamePhase.WINNER_LOCKED) {
            val winnerId = winnerFingerId
            if (winnerId == null || winnerId !in activeFingers) {
                if (remainingCommands.isNotEmpty()) {
                    val chosenIndex = secureRandom.nextInt(remainingCommands.size)
                    selectedCommand = remainingCommands[chosenIndex]
                    remainingCommands = remainingCommands.toMutableList().apply {
                        removeAt(chosenIndex)
                    }
                    phase = GamePhase.PROMPT_REVEAL
                } else {
                    selectedCommand = null
                    phase = GamePhase.GAME_OVER
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TrueBlack)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressedChanges = event.changes.filter { it.pressed }
                        val pressedIds = pressedChanges.map { it.id.value }.toSet()

                        val keysToRemove = activeFingers.keys.filter { it !in pressedIds }
                        keysToRemove.forEach { activeFingers.remove(it) }

                        pressedChanges.forEach { change ->
                            val id = change.id.value
                            val existing = activeFingers[id]
                            if (existing != null) {
                                activeFingers[id] = existing.copy(position = change.position)
                            } else {
                                val usedColors = activeFingers.values.map { it.color }.toSet()
                                val availableColor = (0 until NeonFingerColors.size)
                                    .map { offset ->
                                        NeonFingerColors[(nextColorIndex + offset) % NeonFingerColors.size]
                                    }
                                    .firstOrNull { it !in usedColors }
                                    ?: NeonFingerColors[nextColorIndex % NeonFingerColors.size]

                                nextColorIndex = (nextColorIndex + 1) % NeonFingerColors.size
                                activeFingers[id] = FingerPoint(
                                    position = change.position,
                                    color = availableColor
                                )
                            }
                        }
                    }
                }
            }
    ) {
        if (phase == GamePhase.DETECTING || phase == GamePhase.ROULETTE || phase == GamePhase.WINNER_LOCKED) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseGlowRadius = 92.dp.toPx()
                val baseRingRadius = 52.dp.toPx()
                val baseRingStroke = 5.dp.toPx()
                val innerHighlightStroke = 1.5.dp.toPx()

                activeFingers.forEach { (id, finger) ->
                    if (phase == GamePhase.WINNER_LOCKED && id != winnerFingerId) {
                        return@forEach
                    }

                    val isRouletteTarget = phase == GamePhase.ROULETTE && id == highlightedFingerId
                    val isWinner = phase == GamePhase.WINNER_LOCKED && id == winnerFingerId

                    val alphaMultiplier = when {
                        phase == GamePhase.ROULETTE && isRouletteTarget -> if (blinkOn) 1f else 0.25f
                        phase == GamePhase.ROULETTE -> 0.22f
                        else -> 1f
                    }
                    val radiusScale = when {
                        isRouletteTarget && blinkOn -> 1.18f
                        isWinner -> 1.15f
                        else -> 1f
                    }

                    val glowRadius = baseGlowRadius * radiusScale
                    val ringRadius = baseRingRadius * radiusScale
                    val ringStroke = if (isRouletteTarget || isWinner) baseRingStroke * 1.4f else baseRingStroke

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                finger.color.copy(alpha = 0.6f * alphaMultiplier),
                                Color.Transparent
                            ),
                            center = finger.position,
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = finger.position
                    )
                    drawCircle(
                        color = finger.color.copy(alpha = 0.18f * alphaMultiplier),
                        radius = ringRadius,
                        center = finger.position
                    )
                    drawCircle(
                        color = finger.color.copy(alpha = alphaMultiplier),
                        radius = ringRadius,
                        center = finger.position,
                        style = Stroke(width = ringStroke)
                    )
                    drawCircle(
                        color = PureWhite.copy(alpha = 0.85f * alphaMultiplier),
                        radius = ringRadius,
                        center = finger.position,
                        style = Stroke(width = innerHighlightStroke)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = phase == GamePhase.COUNTDOWN,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = strings.placeYourFingers,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))
                AnimatedContent(
                    targetState = countdown,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.6f) + fadeIn()) togetherWith
                            (scaleOut(targetScale = 1.3f) + fadeOut())
                    },
                    label = "finger_countdown"
                ) { number ->
                    Text(
                        text = if (number > 0) number.toString() else "",
                        fontSize = 84.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = VividRed
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = phase == GamePhase.PROMPT_REVEAL,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
        ) {
            PromptRevealCard(
                command = selectedCommand,
                hasRemainingPrompts = remainingCommands.isNotEmpty(),
                onNextRound = {
                    activeFingers.clear()
                    highlightedFingerId = null
                    winnerFingerId = null
                    selectedCommand = null
                    blinkOn = true
                    phase = if (remainingCommands.isNotEmpty()) {
                        GamePhase.COUNTDOWN
                    } else {
                        GamePhase.GAME_OVER
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = phase == GamePhase.GAME_OVER,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
        ) {
            GameOverCard(
                onPlayAgainClick = onPlayAgainClick,
                onExitClick = onBackClick
            )
        }

        if (phase == GamePhase.PROMPT_REVEAL) {
            TextButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = strings.back,
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedGray
                )
            }
        }
    }
}

@Composable
private fun PromptRevealCard(
    command: GameCommand?,
    hasRemainingPrompts: Boolean,
    onNextRound: () -> Unit
) {
    val strings = LocalAppStrings.current

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, CharcoalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (command != null) {
                val isTruth = command.type == CommandType.TRUTH
                Text(
                    text = if (isTruth) strings.truthLabel else strings.dareLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isTruth) SoftRed else VividRed
                )
                Text(
                    text = command.text,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = strings.noPromptsFallback,
                    style = MaterialTheme.typography.titleMedium,
                    color = MutedGray,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onNextRound,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (hasRemainingPrompts) strings.nextRound else strings.finishRound,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun GameOverCard(
    onPlayAgainClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val strings = LocalAppStrings.current

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, CharcoalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = strings.gameOverTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.gameOverMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = MutedGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onPlayAgainClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = strings.playAgain,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onExitClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(1.dp, CharcoalBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = TrueBlack,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = strings.exitToHome,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerShortVibration(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
    vibrator?.vibrate(VibrationEffect.createOneShot(80L, VibrationEffect.DEFAULT_AMPLITUDE))
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    TruthOrDareRouletteTheme {
        GameScreen(
            commands = listOf(
                GameCommand(CommandType.TRUTH, "you ever lied to your best friend?"),
                GameCommand(CommandType.DARE, "to sing a song out loud?")
            ),
            onBackClick = {}
        )
    }
}
