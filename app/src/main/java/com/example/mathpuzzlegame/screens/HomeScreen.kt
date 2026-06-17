package com.example.mathpuzzlegame.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathpuzzlegame.GameActivity

@Composable
fun HomeScreen() {
    //context is used to tell android o launch new screen activity later
    val context = LocalContext.current

    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showEquationDialog by rememberSaveable { mutableStateOf(false) }
    var showAdvancedDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center, // Centers everything vertically
        horizontalAlignment = Alignment.CenterHorizontally // Centers everything horizontally
    ) {
        //game title
        Text(
            text = "Math Puzzle Game!",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 28.dp)
        )
        //new game button
        Button(
            onClick = { showEquationDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
        ) {
            Text(text = "New Game", fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))
        //advance level button
        Button(
            // When clicke it flips the switch to true for the Advanced dialog
            onClick = { showAdvancedDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
        ) {
            Text(text = "Advanced Level", fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))
        //about button
        //outlined button: https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary#Button(kotlin.Function0,androidx.compose.ui.Modifier,kotlin.Boolean,androidx.compose.ui.graphics.Shape,androidx.compose.material3.ButtonColors,androidx.compose.material3.ButtonElevation,androidx.compose.foundation.BorderStroke,androidx.compose.foundation.layout.PaddingValues,androidx.compose.foundation.interaction.MutableInteractionSource,kotlin.Function1)
        OutlinedButton(
            onClick = { showAbout = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6750A4))
        ) {
            Text(text = "About", fontSize = 20.sp)
        }
    }
    // As soon as the variable becomes true the dialog pops up on the screen.
    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false }) // Passes a function to close itself
    }

    if (showEquationDialog) {
        EquationCountDialog(
            onConfirm = { count ->
                showEquationDialog = false // Hides the dialog
                val intent = Intent(context, GameActivity::class.java)//intent is used to move from one screen to the other
                intent.putExtra("IS_ADVANCED", false)
                intent.putExtra("EQUATION_COUNT", count)
                context.startActivity(intent)//starts the game here
            },
            onDismiss = { showEquationDialog = false }
        )
    }

    if (showAdvancedDialog) {
        EquationCountDialog(
            onConfirm = { count ->
                showAdvancedDialog = false
                val intent = Intent(context, GameActivity::class.java)
                intent.putExtra("IS_ADVANCED", true)
                intent.putExtra("EQUATION_COUNT", count)
                context.startActivity(intent)
            },
            onDismiss = { showAdvancedDialog = false }
        )
    }
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss, // Closes if the user taps outside the box
        title = {
            Text(
                text = "About",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Student ID: w2120303",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Name: Vinushki Fernando",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                HorizontalDivider()
                Text(
                    text = "I confirm that I understand what " +
                            "plagiarism is and have read and understood " +
                            "the section on Assessment Offences in the " +
                            "Essential Information for Students. The work " +
                            "that I have submitted is entirely my own. " +
                            "Any work from other authors is duly " +
                            "referenced and acknowledged.",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Justify,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF6750A4))
            ) {
                Text(
                    text = "Close",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
// Asks the user how many equations they want, and protects the app from crashing on bad inputs.
@Composable
fun EquationCountDialog(
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var input by rememberSaveable { mutableStateOf("5") } //this is the default starting value
    var isError by rememberSaveable { mutableStateOf(false) } // Tracks if they typed something invalid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Number of Equations",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "How many equations? (1-20)",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                       // Only updates the text box if the user is typing numbers.
                        if (it.all { c -> c.isDigit() }) {
                            input = it
                            isError = false
                        }
                    },
                    label = { Text("Count") },
                    isError = isError, // Turns the box red if true
                    supportingText = if (isError) {
                        { Text("Enter number between 1 and 20") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Try to turn the text into an Integer
                    val count = input.toIntOrNull()
                    //Ensure it's not null and fits strictly within our 1 to 20 limit
                    if (count != null && count in 1..20) {
                        onConfirm(count)
                    } else {
                        isError = true
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF6750A4))
            ) {
                Text("Start Game", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF6750A4))
            ) {
                Text("Cancel")
            }
        }
    )
}