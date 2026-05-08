package com.example.stem_word_challenge.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.stem_word_challenge.ui.components.CustomButton
import com.example.stem_word_challenge.viewmodels.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamSetupScreen(
    navController: NavController,
    viewModel: GameViewModel = hiltViewModel()
) {
    var teamAName by remember { mutableStateOf("Team A") }
    var teamBName by remember { mutableStateOf("Team B") }
    var totalRounds by remember { mutableIntStateOf(5) }
    var timerSeconds by remember { mutableIntStateOf(30) }
    var expanded by remember { mutableStateOf(false) }
    var selectedTimer by remember { mutableStateOf("30 seconds") }

    val timerOptions = listOf("30 seconds", "60 seconds", "90 seconds")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team Setup") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = teamAName,
                onValueChange = { teamAName = it },
                label = { Text("Team A Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = teamBName,
                onValueChange = { teamBName = it },
                label = { Text("Team B Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = totalRounds.toString(),
                onValueChange = {
                    if (it.isNotEmpty()) {
                        val num = it.toIntOrNull()
                        if (num != null && num > 0) totalRounds = num
                    }
                },
                label = { Text("Number of Rounds") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedTimer,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Timer Duration") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    timerOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedTimer = option
                                timerSeconds = when(option) {
                                    "30 seconds" -> 30
                                    "60 seconds" -> 60
                                    "90 seconds" -> 90
                                    else -> 30
                                }
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            CustomButton(
                onClick = {
                    viewModel.updateTeamNames(teamAName, teamBName)
                    viewModel.updateGameSettings(totalRounds, timerSeconds, "Mixed", com.example.stem_word_challenge.data.models.Difficulty.MEDIUM)
                    navController.navigate("category_selection")
                },
                text = "Start Game",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}