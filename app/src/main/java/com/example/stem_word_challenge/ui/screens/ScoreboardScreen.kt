package com.example.stem_word_challenge.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.stem_word_challenge.ui.components.CustomButton
import com.example.stem_word_challenge.ui.components.TeamCard
import com.example.stem_word_challenge.viewmodels.GameViewModel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue  // ✅ ADD THIS for `by` delegate to work
import androidx.compose.runtime.collectAsState

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun ScoreboardScreen(
    navController: NavController,
    viewModel: GameViewModel = hiltViewModel()
) {
    val gameState = viewModel.gameSession.collectAsState().value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scoreboard") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Final Score",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress indicator
            LinearProgressIndicator(
                progress = gameState.roundNumber.toFloat() / gameState.totalRounds,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Round ${gameState.roundNumber} of ${gameState.totalRounds}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            TeamCard(
                teamName = gameState.teamA.name,
                score = gameState.teamA.score,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            TeamCard(
                teamName = gameState.teamB.name,
                score = gameState.teamB.score,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            CustomButton(
                onClick = {
                    if (gameState.roundNumber < gameState.totalRounds) {
                        viewModel.startNewRound()
                        navController.navigate("gameplay")
                    } else {
                        navController.navigate("winner")
                    }
                },
                text = if (gameState.roundNumber < gameState.totalRounds) "Next Round" else "See Winner",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}