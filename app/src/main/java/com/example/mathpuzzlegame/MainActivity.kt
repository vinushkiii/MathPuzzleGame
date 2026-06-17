package com.example.mathpuzzlegame

//Demo Video - https://drive.google.com/file/d/18PgKRRmsYbT0ly5OxTimMsWmxoa60EGZ/view?usp=sharing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.mathpuzzlegame.screens.HomeScreen
import com.example.mathpuzzlegame.ui.theme.MathPuzzleGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setContent is the bridge between the Android OS and Jetpack Compose.
        setContent {
            MathPuzzleGameTheme {
                // A Surface is basically a blank canvas. We tell it to fill the whole screen.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    //loads the home screen main menu
                    HomeScreen()
                }
            }
        }
    }
}