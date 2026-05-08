package com.example.stem_word_challenge.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect  // ✅ Required import
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.stem_word_challenge.ui.components.CircularTimer
import com.example.stem_word_challenge.ui.components.CustomButton
import com.example.stem_word_challenge.ui.components.TeamCard
import com.example.stem_word_challenge.viewmodels.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameplayScreen(
    navController: NavController,
    viewModel: GameViewModel = hiltViewModel()
) {
    // ✅ Observe StateFlow properly with collectAsState
    val gameState by viewModel.gameSession.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val isTimerRunning by viewModel.isTimerRunning.collectAsState()

    // ✅ FIX: Re-trigger startNewRound() when round number changes
    LaunchedEffect(gameState.roundNumber) {
        viewModel.startNewRound()
    }

    // 🔍 DEBUG: Log state changes for troubleshooting
    Log.d(
        "GameplayScreen",
        "Render: revealed=${gameState.revealed}, word='${gameState.currentWord}', length=${gameState.currentWord.length}, round=${gameState.roundNumber}"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Round ${gameState.roundNumber}/${gameState.totalRounds}",
                        style = MaterialTheme.typography.titleMedium
                    )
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 🎯 Turn Indicator Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (gameState.currentTeam.name == gameState.teamA.name)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎯 ${gameState.currentTeam.name}'s Turn",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (gameState.revealed) "🗣️ Describe the word to your teammate!"
                        else "👆 Tap 'Reveal Word' to start",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Team Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TeamCard(
                    teamName = gameState.teamA.name,
                    score = gameState.teamA.score,
                    isActive = gameState.currentTeam.name == gameState.teamA.name,
                    modifier = Modifier.weight(1f)
                )

                TeamCard(
                    teamName = gameState.teamB.name,
                    score = gameState.teamB.score,
                    isActive = gameState.currentTeam.name == gameState.teamB.name,
                    modifier = Modifier.weight(1f)
                )
            }

            // Timer
            Spacer(modifier = Modifier.height(16.dp))
            CircularTimer(
                timeLeft = timeLeft,
                totalTime = gameState.timerSeconds,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Word Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (gameState.revealed) {
                        if (gameState.currentWord.isNotBlank()) {
                            Text(
                                text = gameState.currentWord.uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "⏳ Loading word...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "STEM WORD",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Tap 'Reveal Word' to see the word",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomButton(
                    onClick = {
                        if (isTimerRunning) {
                            viewModel.pauseTimer()
                        } else {
                            viewModel.resumeTimer()
                        }
                    },
                    text = if (isTimerRunning) "Pause" else "Resume",
                    modifier = Modifier.weight(1f),
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                )

                CustomButton(
                    onClick = { viewModel.revealWord() },
                    text = "Reveal Word",
                    modifier = Modifier.weight(1f),
                    backgroundColor = MaterialTheme.colorScheme.tertiary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomButton(
                    onClick = { viewModel.markCorrect() },
                    text = "Correct",
                    modifier = Modifier.weight(1f),
                    backgroundColor = MaterialTheme.colorScheme.primary
                )

                CustomButton(
                    onClick = { viewModel.skipWord() },
                    text = "Skip",
                    modifier = Modifier.weight(1f),
                    backgroundColor = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}