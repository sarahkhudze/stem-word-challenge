package com.example.stem_word_challenge.ui.screens


import androidx.hilt.navigation.compose.hiltViewModel
import com.example.stem_word_challenge.ui.components.CustomButton
import com.example.stem_word_challenge.data.models.GameSession
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.stem_word_challenge.ui.components.CustomButton
import com.example.stem_word_challenge.viewmodels.GameViewModel
import com.example.stem_word_challenge.data.models.Difficulty
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectionScreen(
    navController: NavController,
    viewModel: GameViewModel = hiltViewModel()

) {
    val categories = listOf(
        "Science",
        "Technology",
        "Engineering",
        "Mathematics",
        "Mixed"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Category") },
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
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(categories) { category ->
                CustomButton(
                    onClick = {
                        viewModel.updateGameSettings(
                            totalRounds = viewModel.gameSession.value.totalRounds,
                            timerSeconds = viewModel.gameSession.value.timerSeconds,
                            category = category,
                            difficulty = com.example.stem_word_challenge.data.models.Difficulty.MEDIUM,
                        )
                        navController.navigate("gameplay")
                    },
                    text = category,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}