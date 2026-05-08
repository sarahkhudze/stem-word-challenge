package com.example.stem_word_challenge.data.repositories

import android.content.Context
import com.example.stem_word_challenge.data.database.WordDao
import com.example.stem_word_challenge.data.database.entities.WordEntity
import com.example.stem_word_challenge.data.models.Difficulty
import com.example.stem_word_challenge.data.models.Word
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val wordDao: WordDao,
    @ApplicationContext private val context: Context
) {

    suspend fun getRandomWord(category: String, difficulty: Difficulty): Word? {
        val wordEntity = when (category.lowercase()) {
            "mixed" -> wordDao.getRandomWord()
            else -> wordDao.getRandomWordByCategory(category)
        }

        return wordEntity?.let {
            Word(
                id = it.id,
                word = it.word,
                category = it.category,
                difficulty = when(it.difficulty.lowercase()) {
                    "easy" -> Difficulty.EASY
                    "hard" -> Difficulty.HARD
                    else -> Difficulty.MEDIUM
                },
                hint = it.hint
            )
        }
    }

    suspend fun insertWords(words: List<Word>) {
        val wordEntities = words.map { word ->
            WordEntity(
                word = word.word,
                category = word.category,
                difficulty = word.difficulty.name,
                hint = word.hint
            )
        }
        wordDao.insertWords(wordEntities)
    }

    suspend fun initializeWordsIfNeeded() {
        // Check if database already has words
        val existingWord = wordDao.getRandomWord()
        if (existingWord != null) {
            android.util.Log.d("GameRepository", "✅ Database already has ${wordDao.getCount()} words")
            return
        }

        android.util.Log.d("GameRepository", "🔄 Database empty - loading sample words...")

        try {
            withContext(Dispatchers.IO) {
                // Try loading from JSON asset first
                val jsonString = context.assets.open("stem_words.json")
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(jsonString)
                val allWords = mutableListOf<WordEntity>()

                // Parse each category in JSON
                val categories = json.keys()
                while (categories.hasNext()) {
                    val category = categories.next()
                    val categoryArray = json.getJSONArray(category)

                    for (i in 0 until categoryArray.length()) {
                        val wordObj = categoryArray.getJSONObject(i)
                        allWords.add(
                            WordEntity(
                                word = wordObj.getString("word"),
                                category = category,
                                difficulty = "MEDIUM",
                                hint = wordObj.optString("hint", "")
                            )
                        )
                    }
                }

                // Insert all words into database
                if (allWords.isNotEmpty()) {
                    wordDao.insertWords(allWords)
                    android.util.Log.d("GameRepository", "✅ Successfully inserted ${allWords.size} words from JSON")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("GameRepository", "❌ JSON load failed: ${e.message}")
            android.util.Log.d("GameRepository", "🔄 Falling back to hardcoded words...")

            // Fallback: Insert hardcoded sample words
            insertFallbackWords()
        }
    }

    // Fallback method if JSON loading fails
    private suspend fun insertFallbackWords() {
        val fallbackWords = listOf(
            // Science (10 words)
            WordEntity(word = "atom", category = "Science", difficulty = "MEDIUM", hint = "Basic unit of matter"),
            WordEntity(word = "gravity", category = "Science", difficulty = "MEDIUM", hint = "Force that pulls objects"),
            WordEntity(word = "molecule", category = "Science", difficulty = "MEDIUM", hint = "Two or more atoms bonded"),
            WordEntity(word = "photosynthesis", category = "Science", difficulty = "HARD", hint = "How plants make food"),
            WordEntity(word = "volcano", category = "Science", difficulty = "EASY", hint = "Mountain that erupts"),
            WordEntity(word = "cell", category = "Science", difficulty = "EASY", hint = "Basic unit of life"),
            WordEntity(word = "enzyme", category = "Science", difficulty = "HARD", hint = "Protein catalyst"),
            WordEntity(word = "bacteria", category = "Science", difficulty = "MEDIUM", hint = "Single-celled organism"),
            WordEntity(word = "nucleus", category = "Science", difficulty = "MEDIUM", hint = "Cell control center"),
            WordEntity(word = "electron", category = "Science", difficulty = "MEDIUM", hint = "Negatively charged particle"),

            // Technology (10 words)
            WordEntity(word = "algorithm", category = "Technology", difficulty = "MEDIUM", hint = "Step-by-step procedure"),
            WordEntity(word = "database", category = "Technology", difficulty = "MEDIUM", hint = "Structured data collection"),
            WordEntity(word = "cybersecurity", category = "Technology", difficulty = "HARD", hint = "Protecting computer systems"),
            WordEntity(word = "cloud", category = "Technology", difficulty = "EASY", hint = "Internet-based storage"),
            WordEntity(word = "app", category = "Technology", difficulty = "EASY", hint = "Application software"),
            WordEntity(word = "software", category = "Technology", difficulty = "EASY", hint = "Computer programs"),
            WordEntity(word = "hardware", category = "Technology", difficulty = "EASY", hint = "Physical components"),
            WordEntity(word = "internet", category = "Technology", difficulty = "EASY", hint = "Global network"),
            WordEntity(word = "programming", category = "Technology", difficulty = "MEDIUM", hint = "Writing code"),
            WordEntity(word = "debugging", category = "Technology", difficulty = "MEDIUM", hint = "Finding errors"),

            // Engineering (10 words)
            WordEntity(word = "circuit", category = "Engineering", difficulty = "MEDIUM", hint = "Path for electric current"),
            WordEntity(word = "sensor", category = "Engineering", difficulty = "MEDIUM", hint = "Device that detects changes"),
            WordEntity(word = "robot", category = "Engineering", difficulty = "EASY", hint = "Automated mechanical device"),
            WordEntity(word = "turbine", category = "Engineering", difficulty = "HARD", hint = "Rotating energy converter"),
            WordEntity(word = "drone", category = "Engineering", difficulty = "EASY", hint = "Unmanned flying vehicle"),
            WordEntity(word = "battery", category = "Engineering", difficulty = "EASY", hint = "Stores electrical energy"),
            WordEntity(word = "bridge", category = "Engineering", difficulty = "MEDIUM", hint = "Structure spanning gap"),
            WordEntity(word = "satellite", category = "Engineering", difficulty = "MEDIUM", hint = "Object orbiting Earth"),
            WordEntity(word = "microchip", category = "Engineering", difficulty = "MEDIUM", hint = "Small electronic circuit"),
            WordEntity(word = "antenna", category = "Engineering", difficulty = "MEDIUM", hint = "Transmits signals"),

            // Mathematics (10 words)
            WordEntity(word = "matrix", category = "Mathematics", difficulty = "MEDIUM", hint = "Rectangular array of numbers"),
            WordEntity(word = "vector", category = "Mathematics", difficulty = "MEDIUM", hint = "Magnitude and direction"),
            WordEntity(word = "calculus", category = "Mathematics", difficulty = "HARD", hint = "Branch dealing with rates"),
            WordEntity(word = "probability", category = "Mathematics", difficulty = "MEDIUM", hint = "Likelihood of events"),
            WordEntity(word = "geometry", category = "Mathematics", difficulty = "EASY", hint = "Study of shapes"),
            WordEntity(word = "equation", category = "Mathematics", difficulty = "EASY", hint = "Mathematical equality"),
            WordEntity(word = "function", category = "Mathematics", difficulty = "MEDIUM", hint = "Input-output relation"),
            WordEntity(word = "theorem", category = "Mathematics", difficulty = "HARD", hint = "Proven mathematical statement"),
            WordEntity(word = "variable", category = "Mathematics", difficulty = "EASY", hint = "Symbol for unknown value"),
            WordEntity(word = "derivative", category = "Mathematics", difficulty = "HARD", hint = "Rate of change")
        )

        wordDao.insertWords(fallbackWords)
        android.util.Log.d("GameRepository", "✅ Inserted ${fallbackWords.size} fallback words")
    }
}