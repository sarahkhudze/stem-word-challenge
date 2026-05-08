package com.example.stem_word_challenge



import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stem_word_challenge.ui.screens.CategorySelectionScreen
import com.example.stem_word_challenge.ui.screens.GameplayScreen
import com.example.stem_word_challenge.ui.screens.HomeScreen
import com.example.stem_word_challenge.ui.screens.ScoreboardScreen
import com.example.stem_word_challenge.ui.screens.SplashScreen
import com.example.stem_word_challenge.ui.screens.TeamSetupScreen
import com.example.stem_word_challenge.ui.screens.WinnerScreen
import com.example.stem_word_challenge.ui.theme.STEMWordChallengeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            STEMWordChallengeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(navController)
                        }
                        composable("home") {
                            HomeScreen(navController)
                        }
                        composable("team_setup") {
                            TeamSetupScreen(navController)
                        }
                        composable("category_selection") {
                            CategorySelectionScreen(navController)
                        }
                        composable("gameplay") {
                            GameplayScreen(navController)
                        }
                        composable("scoreboard") {
                            ScoreboardScreen(navController)
                        }
                        composable("winner") {
                            WinnerScreen(navController)
                        }
                    }
                }
            }
        }
    }
}