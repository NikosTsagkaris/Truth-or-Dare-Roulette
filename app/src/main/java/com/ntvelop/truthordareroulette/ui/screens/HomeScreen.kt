package com.ntvelop.truthordareroulette.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ntvelop.truthordareroulette.billing.BillingManager
import com.ntvelop.truthordareroulette.billing.CoffeePurchaseState
import com.ntvelop.truthordareroulette.ui.components.PlayButton
import com.ntvelop.truthordareroulette.ui.localization.AppLanguage
import com.ntvelop.truthordareroulette.ui.localization.LocalAppStrings
import com.ntvelop.truthordareroulette.ui.theme.CharcoalBorder
import com.ntvelop.truthordareroulette.ui.theme.CharcoalSurface
import com.ntvelop.truthordareroulette.ui.theme.MutedGray
import com.ntvelop.truthordareroulette.ui.theme.PureWhite
import com.ntvelop.truthordareroulette.ui.theme.TruthOrDareRouletteTheme
import com.ntvelop.truthordareroulette.ui.theme.VividRed

/**
 * Entry screen hosting the fixed [PlayButton], language flag selector, and How to Play dialog.
 */
@Composable
fun HomeScreen(
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage = AppLanguage.EN,
    onLanguageChange: (AppLanguage) -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var showHowToPlay by rememberSaveable { mutableStateOf(false) }
    var showSupportDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    val billingManager = remember(context) { BillingManager(context) }
    val purchaseState by billingManager.purchaseState.collectAsState()

    DisposableEffect(billingManager) {
        onDispose { billingManager.destroy() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Surface(
                onClick = { showLanguageMenu = true },
                shape = RoundedCornerShape(12.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, CharcoalBorder)
            ) {
                Text(
                    text = selectedLanguage.flag,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            DropdownMenu(
                expanded = showLanguageMenu,
                onDismissRequest = { showLanguageMenu = false },
                modifier = Modifier.background(CharcoalSurface)
            ) {
                AppLanguage.entries.forEach { language ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${language.flag}  ${language.label}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (language == selectedLanguage) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (language == selectedLanguage) VividRed else PureWhite
                            )
                        },
                        onClick = {
                            onLanguageChange(language)
                            showLanguageMenu = false
                        }
                    )
                }
            }
        }

        Surface(
            onClick = { showSupportDialog = true },
            shape = RoundedCornerShape(12.dp),
            color = CharcoalSurface,
            border = BorderStroke(1.dp, CharcoalBorder),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                GiftIcon(modifier = Modifier.size(22.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))
            PlayButton(onClick = onPlayClick)
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = { showHowToPlay = true },
                modifier = Modifier
                    .widthIn(min = 148.dp)
                    .height(44.dp),
                border = BorderStroke(1.dp, CharcoalBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CharcoalSurface,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = strings.howToPlay,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }

    if (showSupportDialog) {
        SupportDevelopersDialog(
            purchaseState = purchaseState,
            onBuyCoffeeClick = {
                val activity = context as? Activity
                if (activity != null) {
                    billingManager.launchCoffeePurchase(activity)
                }
            },
            onDismiss = {
                billingManager.resetState()
                showSupportDialog = false
            }
        )
    }
}

@Composable
private fun GiftIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        // Bow loops on top
        drawOval(
            color = VividRed,
            topLeft = Offset(w * 0.22f, h * 0.04f),
            size = Size(w * 0.26f, h * 0.20f),
            style = Stroke(width = stroke)
        )
        drawOval(
            color = VividRed,
            topLeft = Offset(w * 0.52f, h * 0.04f),
            size = Size(w * 0.26f, h * 0.20f),
            style = Stroke(width = stroke)
        )

        // Gift lid
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(w * 0.08f, h * 0.24f),
            size = Size(w * 0.84f, h * 0.20f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke)
        )

        // Gift box body
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(w * 0.14f, h * 0.44f),
            size = Size(w * 0.72f, h * 0.50f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke)
        )

        // Vertical ribbon
        drawLine(
            color = VividRed,
            start = Offset(w * 0.50f, h * 0.24f),
            end = Offset(w * 0.50f, h * 0.94f),
            strokeWidth = stroke
        )
    }
}

@Composable
private fun SupportDevelopersDialog(
    purchaseState: CoffeePurchaseState,
    onBuyCoffeeClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CharcoalSurface,
            border = BorderStroke(1.dp, CharcoalBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.supportTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )

                Text(
                    text = strings.supportMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedGray
                )

                if (purchaseState == CoffeePurchaseState.PURCHASED) {
                    Text(
                        text = strings.supportThankYou,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = VividRed
                    )
                } else if (purchaseState == CoffeePurchaseState.UNAVAILABLE) {
                    Text(
                        text = strings.supportUnavailable,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VividRed
                    )
                }

                Button(
                    onClick = onBuyCoffeeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = strings.supportButton,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CharcoalSurface,
                        contentColor = PureWhite
                    )
                ) {
                    Text(
                        text = strings.close,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current
    val phases = listOf(
        strings.phase1Title to strings.phase1Desc,
        strings.phase2Title to strings.phase2Desc,
        strings.phase3Title to strings.phase3Desc
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CharcoalSurface,
            border = BorderStroke(1.dp, CharcoalBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.howToPlay,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )

                phases.forEach { (title, desc) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = VividRed
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedGray
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = strings.gotIt,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    TruthOrDareRouletteTheme {
        HomeScreen(onPlayClick = {})
    }
}
