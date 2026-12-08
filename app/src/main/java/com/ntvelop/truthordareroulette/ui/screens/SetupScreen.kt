package com.ntvelop.truthordareroulette.ui.screens


import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ntvelop.truthordareroulette.model.CommandType
import com.ntvelop.truthordareroulette.model.GameCommand
import com.ntvelop.truthordareroulette.ui.localization.LocalAppStrings
import com.ntvelop.truthordareroulette.ui.theme.MutedGray

@Composable
fun SetupScreen(
    onBeginGame: (List<GameCommand>) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    val strings = LocalAppStrings.current

    BackHandler {
        onBackClick()
    }

    var selectedType by rememberSaveable {
        mutableStateOf(CommandType.TRUTH)
    }

    var command by rememberSaveable {
        mutableStateOf("")
    }

    var commands by rememberSaveable {
        mutableStateOf(arrayListOf<GameCommand>())
    }

    val prefix = if (selectedType == CommandType.TRUTH) {
        strings.truthPrefix
    } else {
        strings.darePrefix
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = strings.setupTitle,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Truth and Dare selection
            Row(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommandTypeButton(
                    text = strings.truth,
                    color = Color.Black,
                    selected = selectedType == CommandType.TRUTH,
                    onClick = {
                        selectedType = CommandType.TRUTH
                    }
                )

                CommandTypeButton(
                    text = strings.dare,
                    color = Color.Red,
                    selected = selectedType == CommandType.DARE,
                    onClick = {
                        selectedType = CommandType.DARE
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Command input box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 130.dp)
                    .border(
                        width = 1.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = prefix,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                BasicTextField(
                    value = command,
                    onValueChange = { command = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 70.dp),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 16.sp
                    ),
                    cursorBrush = SolidColor(Color.White),
                    decorationBox = { innerTextField ->
                        Box {
                            if (command.isEmpty()) {
                                Text(
                                    text = strings.continueHere,
                                    color = Color.Gray,
                                    fontSize = 16.sp
                                )
                            }

                            innerTextField()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save command and clear input
            OutlinedButton(
                onClick = {
                    commands = ArrayList(commands).apply {
                        add(
                            GameCommand(
                                type = selectedType,
                                text = "$prefix ${command.trim()}"
                            )
                        )
                    }

                    command = ""
                },
                enabled = command.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White,
                    disabledContentColor = Color.DarkGray
                )
            ) {
                Text(strings.addAnother)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Begin game
            Button(
                onClick = {
                    onBeginGame(commands.toList())
                },
                enabled = commands.size >= 2,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF222222),
                    disabledContentColor = Color.Gray
                )
            ) {
                Text(strings.beginGame)
            }
        }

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

@Composable
private fun CommandTypeButton(
    text: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(82.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color.White else Color.Gray,
                shape = CircleShape
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            if (selected) {
                Text(
                    text = "✓",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SetupScreenPreview() {
    SetupScreen(onBeginGame = {})
}
