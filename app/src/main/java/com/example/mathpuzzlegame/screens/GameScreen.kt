package com.example.mathpuzzlegame.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathpuzzlegame.PuzzleGenerator
import com.example.mathpuzzlegame.model.Cell
import com.example.mathpuzzlegame.model.CellType
import com.example.mathpuzzlegame.model.HighlightState
import kotlinx.coroutines.delay
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
@Composable
fun GameScreen(isAdvanced: Boolean, equationCount: Int = 5) {

    val title = if (isAdvanced) "Advanced Level" else "New Game"
    val context = LocalContext.current // Gets the current screen context so we can close it

    // Check if the phone is horizontal (landscape)
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // ensures the puzzle doesn't reset when the phone is rotated
    var grid by rememberSaveable {
        mutableStateOf(PuzzleGenerator.generateGrid(equationCount))
    }

    // game states
    var score by rememberSaveable { mutableStateOf(0) }
    var isGameComplete by rememberSaveable { mutableStateOf(false) }
    var isGameOver by rememberSaveable { mutableStateOf(false) }

    // timer states
    var timerEnabled by rememberSaveable { mutableStateOf(false) }
    var timeLeft by rememberSaveable { mutableStateOf(60) }

    // dialog states
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var selectedRow by rememberSaveable { mutableStateOf(-1) }
    var selectedCol by rememberSaveable { mutableStateOf(-1) }

    // countdown timer runs when switch is turned on
    //https://developer.android.com/jetpack/compose/side-effects#launchedeffect
    LaunchedEffect(timerEnabled, isGameComplete, isGameOver) {
        if (timerEnabled && !isGameComplete && !isGameOver) {
            while (timeLeft > 0 && timerEnabled) {
                delay(1000L) // Wait 1 second
                timeLeft--
            }
            if (timeLeft == 0) {
                isGameOver = true
                timerEnabled = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {

        // top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                //timer switch
                //https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary#Switch(kotlin.Boolean,kotlin.Function1,androidx.compose.ui.Modifier,kotlin.Function0,kotlin.Boolean,androidx.compose.material3.SwitchColors,androidx.compose.foundation.interaction.MutableInteractionSource)
                Switch(
                    checked = timerEnabled,
                    onCheckedChange = { isChecked ->
                        if (!isGameOver && !isGameComplete) {
                            timerEnabled = isChecked
                            if (isChecked) timeLeft = 60
                        }
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                // if time is running low it becomes red in the last 10 mins
                Text(
                    text = "${timeLeft}s",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (timeLeft <= 10) Color.Red else Color.Black
                )
            }
            //score on right
            Text(
                text = "Score: $score",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // game title
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        // puzzle complete message
        if (isGameComplete) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = "Puzzle Complete!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        // game over message
        if (isGameOver) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE53935)
                )
            ) {
                Text(
                    text = "GAME OVER!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        // the puzzle grid
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // Pushes the back button to the bottom
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLandscape) {
                // horizontal mode with scrolling
                Box(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .verticalScroll(rememberScrollState())
                ) {
                    Column {
                        grid.forEachIndexed { rowIndex, row ->
                            Row {
                                row.forEachIndexed { colIndex, cell ->
                                    PuzzleCell(
                                        cell = cell,
                                        modifier = Modifier.size(56.dp),
                                        isSelected = selectedRow == rowIndex && selectedCol == colIndex,
                                        onClick = {
                                            // Only opens if it's a blank space and the game is active
                                            if (!isGameComplete && !isGameOver && cell.type == CellType.BLANK) {
                                                selectedRow = rowIndex
                                                selectedCol = colIndex
                                                showDialog = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // vertical mode without scrolling
                Column(modifier = Modifier.fillMaxWidth()) {
                    grid.forEachIndexed { rowIndex, row ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            row.forEachIndexed { colIndex, cell ->
                                PuzzleCell(
                                    cell = cell,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f), // Keeps them perfect squares
                                    isSelected = selectedRow == rowIndex && selectedCol == colIndex,
                                    onClick = {
                                        if (!isGameComplete && !isGameOver && cell.type == CellType.BLANK) {
                                            selectedRow = rowIndex
                                            selectedCol = colIndex
                                            showDialog = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        // go back button
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                (context as? Activity)?.finish() // closes the screen and goes back to the home screen
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))

        ) {
            Text(
                text = "Go Back",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }

    // number input dialog shown when a blank cell is tapped
    if (showDialog && selectedRow >= 0 && selectedCol >= 0) {
        NumberInputDialog(
            onConfirm = { value ->
                // Creates a deep copy of the grid to update the UI safely
                val newGrid = grid.map { r -> r.map { c -> c }.toMutableList() }.toMutableList()

                // Put the user's typed number into the selected cell
                newGrid[selectedRow][selectedCol] =
                    newGrid[selectedRow][selectedCol].copy(
                        value = value,
                        isUserInput = true,
                        highlightState = HighlightState.NONE
                    )
                // Sends the updated board to the math engine to check answers and apply colors
                val checkedGrid = PuzzleGenerator.checkEquations(newGrid)
                grid = checkedGrid

                // Updates the live score based on how many equations are green
                val (correct, total) = PuzzleGenerator.countEquations(checkedGrid)
                score = correct

                // Checks the win condition
                if (total > 0 && correct == total) {
                    isGameComplete = true
                    timerEnabled = false // Stop timer if win
                }

                showDialog = false
                selectedRow = -1
                selectedCol = -1
            },
            onDismiss = {
                showDialog = false
                selectedRow = -1
                selectedCol = -1
            }
        )
    }
}

@Composable
fun NumberInputDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var isError by rememberSaveable { mutableStateOf(false) }
    // https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary#AlertDialog(kotlin.Function0,kotlin.Function0,androidx.compose.ui.Modifier,kotlin.Function0,kotlin.Function0,kotlin.Function0,kotlin.Function0,androidx.compose.ui.graphics.Shape,androidx.compose.ui.graphics.Color,androidx.compose.ui.graphics.Color,androidx.compose.ui.graphics.Color,androidx.compose.ui.graphics.Color,androidx.compose.ui.unit.Dp,androidx.compose.ui.window.DialogProperties)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Enter Number", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Text(
                    text = "Type a number for this cell:",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { newValue ->
                        // Only allow standard numbers (prevents crashes from symbols like '-')
                        if (newValue.all { it.isDigit() }) {
                            inputText = newValue
                            isError = false
                        }
                    },
                    label = { Text("Number") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Please enter a valid number", color = Color.Red) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (inputText.isNotBlank()) {
                    onConfirm(inputText)
                    inputText = ""
                } else {
                    isError = true
                }
            }) {
                Text(text = "OK", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PuzzleCell(
    cell: Cell,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    val backgroundColor = when {
        isSelected -> Color(0xFF90CAF9)
        cell.highlightState == HighlightState.GREEN -> Color(0xFF4CAF50)
        cell.highlightState == HighlightState.RED -> Color(0xFFE53935)
        cell.type == CellType.BLOCKED -> Color(0xFF212121)
        cell.type == CellType.BLANK -> Color(0xFFFFF9C4)
        else -> Color.White
    }

    val textColor = when {
        cell.highlightState == HighlightState.GREEN -> Color.White
        cell.highlightState == HighlightState.RED -> Color.White
        cell.type == CellType.OPERATOR -> Color(0xFF1565C0)
        cell.type == CellType.EQUALS -> Color(0xFF1565C0)
        cell.type == CellType.BLANK -> Color(0xFF388E3C)
        else -> Color.Black
    }

    Box(
        modifier = modifier
            .background(backgroundColor)
            .border(0.5.dp, Color(0xFF616161))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (cell.type != CellType.BLOCKED) {
            Text(
                text = cell.value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}