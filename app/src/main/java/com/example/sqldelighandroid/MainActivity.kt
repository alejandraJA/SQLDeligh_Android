package com.example.sqldelighandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import com.example.sqldelighandroid.ui.movies.MoviesRoute
import com.example.sqldelighandroid.ui.theme.SQLDelighAndroidTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SQLDelighAndroidTheme {
                MoviesRoute()
            }
        }
    }
}
