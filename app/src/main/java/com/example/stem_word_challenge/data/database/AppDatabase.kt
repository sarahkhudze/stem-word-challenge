package com.example.stem_word_challenge.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.stem_word_challenge.data.database.entities.WordEntity

@Database(
    entities = [WordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    // ❌ DELETE any companion object with getDatabase() - Hilt handles this now
}