package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [VocabularyWordEntity::class, GameSessionEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class LexiRushDatabase : RoomDatabase() {
  abstract fun vocabularyWordDao(): VocabularyWordDao
  abstract fun gameSessionDao(): GameSessionDao

  companion object {
    @Volatile
    private var instance: LexiRushDatabase? = null

    fun getInstance(context: Context): LexiRushDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          LexiRushDatabase::class.java,
          "lexirush.db",
        ).fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { instance = it }
      }
  }
}
