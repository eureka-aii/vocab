package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.MasteryLevel

@Entity(
  tableName = "vocabulary_words",
  indices = [
    Index(value = ["word"], unique = true),
    Index(value = ["examTrack"]),
    Index(value = ["needsReview"]),
  ],
)
data class VocabularyWordEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val word: String,
  val phonetic: String,
  val partOfSpeech: String,
  val examTrack: String,
  val difficulty: Int,
  val definition: String,
  val synonym: String,
  val antonym: String,
  val exampleSentence: String,
  val clozeSentence: String,
  val timesSeen: Int = 0,
  val timesCorrect: Int = 0,
  val currentStreak: Int = 0,
  val needsReview: Boolean = false,
  val lastSeenAt: Long = 0L,
) {
  val masteryLevel: MasteryLevel
    get() = when {
      timesCorrect >= 3 && currentStreak >= 2 -> MasteryLevel.MASTERED
      timesSeen > 0 -> MasteryLevel.LEARNING
      else -> MasteryLevel.NEW
    }

  val accuracyPercent: Int
    get() = if (timesSeen == 0) 0 else ((timesCorrect * 100f) / timesSeen).toInt()
}

@Entity(
  tableName = "game_sessions",
  indices = [Index(value = ["playedAt"])],
)
data class GameSessionEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val mode: String,
  val examTrack: String,
  val score: Int,
  val bestStreak: Int,
  val correctCount: Int,
  val totalAnswered: Int,
  val accuracyPercent: Int,
  val playedAt: Long = System.currentTimeMillis(),
)
