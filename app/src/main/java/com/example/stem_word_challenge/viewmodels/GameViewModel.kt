package com.example.stem_word_challenge.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stem_word_challenge.data.models.GameSession
import com.example.stem_word_challenge.data.models.Team
import com.example.stem_word_challenge.data.models.Word
import com.example.stem_word_challenge.data.repositories.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repository: GameRepository
) : ViewModel() {

    private val _gameSession = MutableStateFlow(GameSession())
    val gameSession: StateFlow<GameSession> = _gameSession

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning

    private val _timeLeft = MutableStateFlow(0)
    val timeLeft: StateFlow<Int> = _timeLeft

    init {
        viewModelScope.launch {
            repository.initializeWordsIfNeeded()
        }
    }

    fun updateTeamNames(teamAName: String, teamBName: String) {
        _gameSession.value = _gameSession.value.copy(
            teamA = _gameSession.value.teamA.copy(name = teamAName),
            teamB = _gameSession.value.teamB.copy(name = teamBName)
        )
    }

    fun updateGameSettings(totalRounds: Int, timerSeconds: Int, category: String, difficulty: com.example.stem_word_challenge.data.models.Difficulty) {
        _gameSession.value = _gameSession.value.copy(
            totalRounds = totalRounds,
            timerSeconds = timerSeconds,
            category = category,
            difficulty = difficulty
        )
    }

    fun startNewRound() {
        viewModelScope.launch {
            val newWord = repository.getRandomWord(_gameSession.value.category, _gameSession.value.difficulty)
            if (newWord != null) {
                val usedWords = _gameSession.value.usedWords + newWord.word
                _gameSession.value = _gameSession.value.copy(
                    currentWord = newWord.word,
                    revealed = false,
                    usedWords = usedWords
                )
                startTimer()
            }
        }
    }

    private fun startTimer() {
        _isTimerRunning.value = true
        _timeLeft.value = _gameSession.value.timerSeconds

        viewModelScope.launch {
            while (_timeLeft.value > 0 && _isTimerRunning.value) {
                delay(1000L)
                _timeLeft.value--
            }

            if (_timeLeft.value == 0) {
                endTurn()
            }
        }
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
    }

    fun resumeTimer() {
        if (_timeLeft.value > 0) {
            _isTimerRunning.value = true
            viewModelScope.launch {
                while (_timeLeft.value > 0 && _isTimerRunning.value) {
                    delay(1000L)
                    _timeLeft.value--
                }

                if (_timeLeft.value == 0) {
                    endTurn()
                }
            }
        }
    }

    fun revealWord() {
        _gameSession.value = _gameSession.value.copy(revealed = true)
    }

    fun markCorrect() {
        val currentSession = _gameSession.value
        val updatedTeam = if (currentSession.currentTeam.name == currentSession.teamA.name) {
            currentSession.teamA.incrementScore()
        } else {
            currentSession.teamB.incrementScore()
        }

        val updatedSession = if (currentSession.currentTeam.name == currentSession.teamA.name) {
            currentSession.copy(
                teamA = updatedTeam,
                currentTeam = currentSession.teamB
            )
        } else {
            currentSession.copy(
                teamB = updatedTeam,
                currentTeam = currentSession.teamA
            )
        }

        _gameSession.value = updatedSession
        endTurn()
    }

    fun skipWord() {
        val currentSession = _gameSession.value
        val updatedSession = if (currentSession.currentTeam.name == currentSession.teamA.name) {
            currentSession.copy(currentTeam = currentSession.teamB)
        } else {
            currentSession.copy(currentTeam = currentSession.teamA)
        }

        _gameSession.value = updatedSession
        endTurn()
    }

    private fun endTurn() {
        _isTimerRunning.value = false
        val currentRound = _gameSession.value.roundNumber
        if (currentRound < _gameSession.value.totalRounds) {
            _gameSession.value = _gameSession.value.copy(roundNumber = currentRound + 1)
        } else {
            // Game finished
        }
    }

    fun resetGame() {
        _gameSession.value = GameSession()
        _isTimerRunning.value = false
        _timeLeft.value = 0
    }

    fun determineWinner(): Team? {
        val session = _gameSession.value
        return if (session.teamA.score > session.teamB.score) {
            session.teamA
        } else if (session.teamB.score > session.teamA.score) {
            session.teamB
        } else {
            null // Tie
        }
    }
}