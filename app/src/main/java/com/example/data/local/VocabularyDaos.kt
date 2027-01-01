package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabularyWordDao {
  @Query("SELECT * FROM vocabulary_words ORDER BY word ASC")
  fun observeAllWords(): Flow<List<VocabularyWordEntity>>

  @Query("SELECT * FROM vocabulary_words ORDER BY word ASC")
  suspend fun getAllWordsOnce(): List<VocabularyWordEntity>

  @Query("SELECT * FROM vocabulary_words WHERE needsReview = 1 ORDER BY lastSeenAt ASC")
  fun observeReviewWords(): Flow<List<VocabularyWordEntity>>

  @Query("SELECT COUNT(*) FROM vocabulary_words")
  suspend fun countWords(): Int

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(words: List<VocabularyWordEntity>)

  @Query(
    """
    UPDATE vocabulary_words
    SET timesSeen = timesSeen + 1,
        timesCorrect = timesCorrect + CASE WHEN :isCorrect THEN 1 ELSE 0 END,
        currentStreak = CASE WHEN :isCorrect THEN currentStreak + 1 ELSE 0 END,
        needsReview = CASE WHEN :isCorrect AND currentStreak >= 1 THEN 0 WHEN :isCorrect THEN needsReview ELSE 1 END,
        lastSeenAt = :timestamp
    WHERE id = :wordId
    """
  )
  suspend fun recordAttempt(wordId: Int, isCorrect: Boolean, timestamp: Long)

  @Query(
    """
    UPDATE vocabulary_words
    SET timesSeen = 0,
        timesCorrect = 0,
        currentStreak = 0,
        needsReview = 0,
        lastSeenAt = 0
    """
  )
  suspend fun resetAllMastery()
}

@Dao
interface GameSessionDao {
  @Query("SELECT * FROM game_sessions ORDER BY score DESC, playedAt DESC LIMIT 15")
  fun observeTopSessions(): Flow<List<GameSessionEntity>>

  @Query("SELECT * FROM game_sessions ORDER BY playedAt DESC")
  fun observeAllSessions(): Flow<List<GameSessionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSession(session: GameSessionEntity): Long

  @Query("DELETE FROM game_sessions")
  suspend fun clearAllSessions()
}
