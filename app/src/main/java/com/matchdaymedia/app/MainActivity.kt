package com.matchdaymedia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.matchdaymedia.app.ui.MatchdayMediaRoot
import com.matchdaymedia.app.ui.theme.MatchdayMediaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MatchdayMediaTheme {
                MatchdayMediaRoot()
            }
        }
    }
}

