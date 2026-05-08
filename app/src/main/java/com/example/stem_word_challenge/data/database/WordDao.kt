package com.example.stem_word_challenge.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.stem_word_challenge.data.database.entities.WordEntity

@Dao
interface WordDao {

    // 🎯 Get random word by category AND difficulty
    @Query("SELECT * FROM words WHERE category = :category AND difficulty = :difficulty ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomWordByCategoryAndDifficulty(category: String, difficulty: String): WordEntity?

    // 🎯 Get random word by category only
    @Query("SELECT * FROM words WHERE category = :category ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomWordByCategory(category: String): WordEntity?

    // 🎯 Get random word by difficulty only
    @Query("SELECT * FROM words WHERE difficulty = :difficulty ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomWordByDifficulty(difficulty: String): WordEntity?

    // 🎯 Get any random word (for "Mixed" mode)
    @Query("SELECT * FROM words ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomWord(): WordEntity?

    // ✅ ADD THIS: Count total words in database (for initialization check)
    @Query("SELECT COUNT(*) FROM words")
    suspend fun getCount(): Int

    // 🎯 Insert multiple words at once
    @Insert
    suspend fun insertWords(words: List<WordEntity>)

    // 🎯 Delete all words (useful for testing/resetting)
    @Query("DELETE FROM words")
    suspend fun deleteAllWords()
}