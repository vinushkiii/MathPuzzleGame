package com.example.mathpuzzlegame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.mathpuzzlegame.screens.GameScreen
import com.example.mathpuzzlegame.ui.theme.MathPuzzleGameTheme

class GameActivity : ComponentActivity() {
    // onCreate is the very first function Android calls when this screen is opened
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get values passed from HomeScreen via Intent. If the data is missing, we provide safe defaults (false and 5).
        val isAdvanced = intent.getBooleanExtra("IS_ADVANCED", false)
        val equationCount = intent.getIntExtra("EQUATION_COUNT", 5)
        //set content tells android to stop using xml. we are using jetpack compose now
        setContent {
            MathPuzzleGameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // passes the data we unpacked from the Intent directly into the screen.
                    GameScreen(
                        isAdvanced = isAdvanced,
                        equationCount = equationCount
                    )
                }
            }
        }
    }
}