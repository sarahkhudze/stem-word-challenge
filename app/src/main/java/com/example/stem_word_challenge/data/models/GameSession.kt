package com.example.stem_word_challenge.data.models


import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class GameSession(
    val teamA: Team = Team("Team A", 0),
    val teamB: Team = Team("Team B", 0),
    val currentTeam: Team = Team("Team A", 0),
    val roundNumber: Int = 1,
    val totalRounds: Int = 5,
    val timerSeconds: Int = 30,
    val currentWord: String = "",
    val revealed: Boolean = false,
    val usedWords: List<String> = emptyList(),
    val category: String = "Mixed",
    val difficulty: Difficulty = Difficulty.MEDIUM
) : Parcelable

@Parcelize
enum class Difficulty : Parcelable {
    EASY, MEDIUM, HARD
}