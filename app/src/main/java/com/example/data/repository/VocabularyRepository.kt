package com.example.data.repository

import com.example.data.local.BundledWordSeed
import com.example.data.local.GameSessionDao
import com.example.data.local.GameSessionEntity
import com.example.data.local.VocabularyWordDao
import com.example.data.local.VocabularyWordEntity
import kotlinx.coroutines.flow.Flow

class VocabularyRepository(
  private val wordDao: VocabularyWordDao,
  private val sessionDao: GameSessionDao,
) {
  val allWords: Flow<List<VocabularyWordEntity>> = wordDao.observeAllWords()
  val reviewWords: Flow<List<VocabularyWordEntity>> = wordDao.observeReviewWords()
  val topSessions: Flow<List<GameSessionEntity>> = sessionDao.observeTopSessions()
  val allSessions: Flow<List<GameSessionEntity>> = sessionDao.observeAllSessions()

  suspend fun ensureSeeded() {
    if (wordDao.countWords() < BundledWordSeed.words.size) {
      wordDao.insertAll(BundledWordSeed.words)
    }
  }

  suspend fun getWordsSnapshot(): List<VocabularyWordEntity> {
    ensureSeeded()
    return wordDao.getAllWordsOnce()
  }

  suspend fun recordWordAttempt(wordId: Int, isCorrect: Boolean) {
    wordDao.recordAttempt(
      wordId = wordId,
      isCorrect = isCorrect,
      timestamp = System.currentTimeMillis(),
    )
  }

  suspend fun saveSession(session: GameSessionEntity) {
    sessionDao.insertSession(session)
  }

  suspend fun resetAllProgress() {
    wordDao.resetAllMastery()
    sessionDao.clearAllSessions()
  }
}
