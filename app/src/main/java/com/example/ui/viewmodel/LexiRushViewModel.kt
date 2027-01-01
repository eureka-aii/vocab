package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GameSessionEntity
import com.example.data.local.LexiRushDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.VocabularyWordEntity
import com.example.data.model.ExamTrack
import com.example.data.model.GameMode
import com.example.data.model.GameSettings
import com.example.data.model.MasteryLevel
import com.example.data.model.TimerPace
import com.example.data.model.WordFilter
import com.example.data.repository.VocabularyRepository
import com.example.game.AnswerScoreBreakdown
import com.example.game.ArcadeSoundPlayer
import com.example.game.QuizEngine
import com.example.game.QuizQuestion
import com.example.game.QuizRank
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
  HOME,
  QUIZ,
  RESULTS,
  WORDS,
  STATS,
  SETTINGS,
}

enum class FeedbackPhase {
  WAITING,
  CORRECT,
  WRONG,
  TIMEOUT,
}

data class QuizSessionSummary(
  val mode: GameMode,
  val track: ExamTrack,
  val finalScore: Int,
  val bestStreak: Int,
  val correctCount: Int,
  val totalAnswered: Int,
  val accuracyPercent: Int,
  val isNewHighScore: Boolean,
  val rank: QuizRank,
  val missedWords: List<VocabularyWordEntity>,
)

data class QuizUiState(
  val mode: GameMode = GameMode.RUSH,
  val track: ExamTrack = ExamTrack.ALL,
  val currentQuestion: QuizQuestion? = null,
  val questionIndex: Int = 0,
  val totalQuestionsCap: Int? = null,
  val score: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val multiplier: Int = 1,
  val heartsLeft: Int = 3,
  val maxHearts: Int = 3,
  val questionRemainingMs: Long = 12_000L,
  val questionDurationMs: Long = 12_000L,
  val blitzRemainingMs: Long = 60_000L,
  val feedbackPhase: FeedbackPhase = FeedbackPhase.WAITING,
  val selectedChoiceIndex: Int? = null,
  val lastScoreBreakdown: AnswerScoreBreakdown? = null,
  val isPaused: Boolean = false,
  val correctCount: Int = 0,
  val totalAnswered: Int = 0,
  val missedWords: List<VocabularyWordEntity> = emptyList(),
  val confettiTrigger: Int = 0,
  val feedbackPulseKey: Int = 0,
  val summary: QuizSessionSummary? = null,
)

data class TrackAccuracyStat(
  val track: ExamTrack,
  val mastered: Int,
  val total: Int,
  val accuracyPercent: Int,
)

data class StatsUiState(
  val totalWords: Int = 0,
  val masteredWords: Int = 0,
  val reviewCount: Int = 0,
  val bestScore: Int = 0,
  val bestStreak: Int = 0,
  val totalGames: Int = 0,
  val totalAnswered: Int = 0,
  val overallAccuracy: Int = 0,
  val trackStats: List<TrackAccuracyStat> = emptyList(),
  val topRuns: List<GameSessionEntity> = emptyList(),
)

data class LibraryUiState(
  val query: String = "",
  val trackFilter: ExamTrack = ExamTrack.ALL,
  val statusFilter: WordFilter = WordFilter.ALL,
  val words: List<VocabularyWordEntity> = emptyList(),
)

class LexiRushViewModel(application: Application) : AndroidViewModel(application) {
  private val db = LexiRushDatabase.getInstance(application)
  private val repository = VocabularyRepository(db.vocabularyWordDao(), db.gameSessionDao())
  private val prefs = PreferencesRepository(application)
  private val soundPlayer = ArcadeSoundPlayer()

  private val _destination = MutableStateFlow(AppDestination.HOME)
  val destination: StateFlow<AppDestination> = _destination.asStateFlow()

  val settings: StateFlow<GameSettings> = prefs.settings.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = GameSettings(),
  )

  private val _allWords = MutableStateFlow<List<VocabularyWordEntity>>(emptyList())
  private val _allSessions = MutableStateFlow<List<GameSessionEntity>>(emptyList())

  private val _libraryQuery = MutableStateFlow("")
  private val _libraryTrack = MutableStateFlow(ExamTrack.ALL)
  private val _libraryFilter = MutableStateFlow(WordFilter.ALL)

  val libraryState: StateFlow<LibraryUiState> = combine(
    _allWords,
    _libraryQuery,
    _libraryTrack,
    _libraryFilter,
  ) { words, query, track, filter ->
    val q = query.trim().lowercase()
    val filtered = words.filter { word ->
      val matchesTrack = track == ExamTrack.ALL || word.examTrack == track.dbKey
      val matchesFilter = when (filter) {
        WordFilter.ALL -> true
        WordFilter.MASTERED -> word.masteryLevel == MasteryLevel.MASTERED
        WordFilter.LEARNING -> word.masteryLevel == MasteryLevel.LEARNING
        WordFilter.NEEDS_REVIEW -> word.needsReview
      }
      val matchesQuery = q.isEmpty() ||
        word.word.lowercase().contains(q) ||
        word.definition.lowercase().contains(q) ||
        word.synonym.lowercase().contains(q)
      matchesTrack && matchesFilter && matchesQuery
    }
    LibraryUiState(
      query = query,
      trackFilter = track,
      statusFilter = filter,
      words = filtered,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = LibraryUiState(),
  )

  val statsState: StateFlow<StatsUiState> = combine(
    _allWords,
    _allSessions,
  ) { words, sessions ->
    val mastered = words.count { it.masteryLevel == MasteryLevel.MASTERED }
    val review = words.count { it.needsReview }
    val bestScore = sessions.maxOfOrNull { it.score } ?: 0
    val bestStreak = sessions.maxOfOrNull { it.bestStreak } ?: 0
    val totalAnswered = sessions.sumOf { it.totalAnswered }
    val totalCorrect = sessions.sumOf { it.correctCount }
    val overallAcc = if (totalAnswered == 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()
    val topRuns = sessions.sortedWith(compareByDescending<GameSessionEntity> { it.score }.thenByDescending { it.playedAt }).take(10)

    val tracks = listOf(ExamTrack.SAT, ExamTrack.GRE, ExamTrack.IELTS).map { tr ->
      val tw = words.filter { it.examTrack == tr.dbKey }
      val seen = tw.sumOf { it.timesSeen }
      val correct = tw.sumOf { it.timesCorrect }
      TrackAccuracyStat(
        track = tr,
        mastered = tw.count { it.masteryLevel == MasteryLevel.MASTERED },
        total = tw.size,
        accuracyPercent = if (seen == 0) 0 else ((correct * 100f) / seen).toInt(),
      )
    }

    StatsUiState(
      totalWords = words.size,
      masteredWords = mastered,
      reviewCount = review,
      bestScore = bestScore,
      bestStreak = bestStreak,
      totalGames = sessions.size,
      totalAnswered = totalAnswered,
      overallAccuracy = overallAcc,
      trackStats = tracks,
      topRuns = topRuns,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = StatsUiState(),
  )

  private val _quizState = MutableStateFlow(QuizUiState())
  val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

  private var poolWords: List<VocabularyWordEntity> = emptyList()
  private var poolCursor: Int = 0
  private var allWordsCache: List<VocabularyWordEntity> = emptyList()
  private var timerJob: Job? = null
  private var autoAdvanceJob: Job? = null
  private var sessionSaved = false
  private var lastMissedOverride: List<VocabularyWordEntity> = emptyList()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
    viewModelScope.launch {
      repository.allWords.collect { list ->
        _allWords.value = list
        if (allWordsCache.isEmpty() || list.isNotEmpty()) {
          allWordsCache = list
        }
      }
    }
    viewModelScope.launch {
      repository.allSessions.collect { list ->
        _allSessions.value = list
      }
    }
  }

  fun navigateTo(destination: AppDestination) {
    if (_destination.value == AppDestination.QUIZ && destination != AppDestination.RESULTS) {
      stopTimers()
    }
    _destination.value = destination
  }

  fun handleBackPress(): Boolean {
    return when (_destination.value) {
      AppDestination.QUIZ -> {
        togglePause(true)
        true
      }
      AppDestination.RESULTS,
      AppDestination.WORDS,
      AppDestination.STATS,
      AppDestination.SETTINGS,
      -> {
        _destination.value = AppDestination.HOME
        true
      }
      AppDestination.HOME -> false
    }
  }

  fun startGame(
    mode: GameMode,
    track: ExamTrack = settings.value.selectedTrack,
    customWords: List<VocabularyWordEntity>? = null,
  ) {
    stopTimers()
    sessionSaved = false
    viewModelScope.launch {
      val snapshot = if (allWordsCache.isNotEmpty()) allWordsCache else repository.getWordsSnapshot()
      allWordsCache = snapshot
      poolWords = when {
        !customWords.isNullOrEmpty() -> customWords.shuffled()
        else -> QuizEngine.buildWordPool(snapshot, track, mode)
      }
      poolCursor = 0

      val durationMs = settings.value.timerPace.seconds * 1_000L
      val cap = when (mode) {
        GameMode.DRILL_15 -> 15.coerceAtMost(poolWords.size)
        GameMode.REVIEW_MISSED -> poolWords.size.coerceAtMost(15)
        else -> null
      }
      val hearts = when (mode) {
        GameMode.RUSH -> 3
        GameMode.BLITZ_60 -> 99
        GameMode.DRILL_15 -> 99
        GameMode.REVIEW_MISSED -> 99
      }

      val firstQuestion = nextQuestionFromPool()
      _quizState.value = QuizUiState(
        mode = mode,
        track = track,
        currentQuestion = firstQuestion,
        questionIndex = 1,
        totalQuestionsCap = cap,
        score = 0,
        streak = 0,
        bestStreak = 0,
        multiplier = 1,
        heartsLeft = hearts,
        maxHearts = hearts,
        questionRemainingMs = durationMs,
        questionDurationMs = durationMs,
        blitzRemainingMs = 60_000L,
        feedbackPhase = FeedbackPhase.WAITING,
        selectedChoiceIndex = null,
        lastScoreBreakdown = null,
        isPaused = false,
        correctCount = 0,
        totalAnswered = 0,
        missedWords = emptyList(),
        confettiTrigger = 0,
        summary = null,
      )
      _destination.value = AppDestination.QUIZ
      startTimerLoop()
    }
  }

  fun drillMissedFromResults() {
    val missed = lastMissedOverride.ifEmpty { _quizState.value.summary?.missedWords.orEmpty() }
    if (missed.isEmpty()) {
      startGame(mode = GameMode.REVIEW_MISSED)
    } else {
      startGame(mode = GameMode.REVIEW_MISSED, customWords = missed)
    }
  }

  private fun nextQuestionFromPool(): QuizQuestion {
    if (poolWords.isEmpty()) {
      poolWords = allWordsCache.shuffled()
    }
    if (poolCursor >= poolWords.size) {
      poolWords = poolWords.shuffled()
      poolCursor = 0
    }
    val target = poolWords[poolCursor]
    poolCursor++
    return QuizEngine.generateQuestion(target = target, allWords = allWordsCache)
  }

  private fun startTimerLoop() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      val tickMs = 50L
      while (true) {
        delay(tickMs)
        val state = _quizState.value
        if (state.isPaused || _destination.value != AppDestination.QUIZ) continue
        if (state.mode == GameMode.BLITZ_60) {
          val nextBlitz = (state.blitzRemainingMs - tickMs).coerceAtLeast(0L)
          if (nextBlitz == 0L) {
            _quizState.update { it.copy(blitzRemainingMs = 0L) }
            finishSession()
            break
          }
          if (state.feedbackPhase == FeedbackPhase.WAITING) {
            val nextQ = (state.questionRemainingMs - tickMs).coerceAtLeast(0L)
            _quizState.update {
              it.copy(
                blitzRemainingMs = nextBlitz,
                questionRemainingMs = nextQ,
              )
            }
            if (nextQ == 0L) {
              handleTimeout()
            }
          } else {
            _quizState.update { it.copy(blitzRemainingMs = nextBlitz) }
          }
        } else if (state.feedbackPhase == FeedbackPhase.WAITING) {
          val nextQ = (state.questionRemainingMs - tickMs).coerceAtLeast(0L)
          _quizState.update { it.copy(questionRemainingMs = nextQ) }
          if (nextQ == 0L) {
            handleTimeout()
          }
        }
      }
    }
  }

  fun submitAnswer(choiceIndex: Int) {
    val state = _quizState.value
    val question = state.currentQuestion ?: return
    if (state.feedbackPhase != FeedbackPhase.WAITING || state.isPaused) return

    val isCorrect = choiceIndex == question.correctIndex
    val ratio = if (state.questionDurationMs > 0) {
      state.questionRemainingMs.toFloat() / state.questionDurationMs.toFloat()
    } else {
      0f
    }

    if (isCorrect) {
      val newStreak = state.streak + 1
      val breakdown = QuizEngine.calculateScore(
        newStreak = newStreak,
        remainingRatio = ratio,
        difficulty = question.targetWord.difficulty,
      )
      val shouldConfetti = newStreak == 5 || newStreak == 10 || newStreak == 15 || newStreak == 20
      if (settings.value.soundEnabled) {
        soundPlayer.playCorrect(newStreak)
      }
      _quizState.update {
        it.copy(
          score = it.score + breakdown.totalEarned,
          streak = newStreak,
          bestStreak = maxOf(it.bestStreak, newStreak),
          multiplier = breakdown.multiplier,
          correctCount = it.correctCount + 1,
          totalAnswered = it.totalAnswered + 1,
          selectedChoiceIndex = choiceIndex,
          feedbackPhase = FeedbackPhase.CORRECT,
          lastScoreBreakdown = breakdown,
          feedbackPulseKey = it.feedbackPulseKey + 1,
          confettiTrigger = if (shouldConfetti) it.confettiTrigger + 1 else it.confettiTrigger,
        )
      }
    } else {
      if (settings.value.soundEnabled) {
        soundPlayer.playWrong()
      }
      val nextHearts = if (state.mode == GameMode.RUSH) (state.heartsLeft - 1).coerceAtLeast(0) else state.heartsLeft
      val updatedMissed = if (state.missedWords.any { it.id == question.targetWord.id }) {
        state.missedWords
      } else {
        state.missedWords + question.targetWord
      }
      _quizState.update {
        it.copy(
          streak = 0,
          multiplier = 1,
          heartsLeft = nextHearts,
          totalAnswered = it.totalAnswered + 1,
          selectedChoiceIndex = choiceIndex,
          feedbackPhase = FeedbackPhase.WRONG,
          lastScoreBreakdown = null,
          missedWords = updatedMissed,
          feedbackPulseKey = it.feedbackPulseKey + 1,
        )
      }
    }

    viewModelScope.launch {
      repository.recordWordAttempt(question.targetWord.id, isCorrect)
    }

    scheduleAutoAdvanceIfEnabled()
  }

  private fun handleTimeout() {
    val state = _quizState.value
    val question = state.currentQuestion ?: return
    if (state.feedbackPhase != FeedbackPhase.WAITING) return

    if (settings.value.soundEnabled) {
      soundPlayer.playWrong()
    }
    val nextHearts = if (state.mode == GameMode.RUSH) (state.heartsLeft - 1).coerceAtLeast(0) else state.heartsLeft
    val updatedMissed = if (state.missedWords.any { it.id == question.targetWord.id }) {
      state.missedWords
    } else {
      state.missedWords + question.targetWord
    }
    _quizState.update {
      it.copy(
        streak = 0,
        multiplier = 1,
        heartsLeft = nextHearts,
        totalAnswered = it.totalAnswered + 1,
        selectedChoiceIndex = null,
        feedbackPhase = FeedbackPhase.TIMEOUT,
        lastScoreBreakdown = null,
        missedWords = updatedMissed,
        feedbackPulseKey = it.feedbackPulseKey + 1,
      )
    }

    viewModelScope.launch {
      repository.recordWordAttempt(question.targetWord.id, isCorrect = false)
    }

    scheduleAutoAdvanceIfEnabled()
  }

  private fun scheduleAutoAdvanceIfEnabled() {
    autoAdvanceJob?.cancel()
    if (!settings.value.autoAdvance) return
    val delayMs = if (_quizState.value.feedbackPhase == FeedbackPhase.CORRECT) 1_150L else 1_750L
    autoAdvanceJob = viewModelScope.launch {
      delay(delayMs)
      if (!_quizState.value.isPaused && _destination.value == AppDestination.QUIZ) {
        advanceToNext()
      }
    }
  }

  fun advanceToNext() {
    autoAdvanceJob?.cancel()
    val state = _quizState.value
    if (state.feedbackPhase == FeedbackPhase.WAITING) return

    val outOfHearts = state.mode == GameMode.RUSH && state.heartsLeft <= 0
    val reachedCap = state.totalQuestionsCap != null && state.questionIndex >= state.totalQuestionsCap
    val blitzExpired = state.mode == GameMode.BLITZ_60 && state.blitzRemainingMs <= 0L

    if (outOfHearts || reachedCap || blitzExpired) {
      finishSession()
      return
    }

    val durationMs = settings.value.timerPace.seconds * 1_000L
    _quizState.update {
      it.copy(
        currentQuestion = nextQuestionFromPool(),
        questionIndex = it.questionIndex + 1,
        questionRemainingMs = durationMs,
        questionDurationMs = durationMs,
        feedbackPhase = FeedbackPhase.WAITING,
        selectedChoiceIndex = null,
        lastScoreBreakdown = null,
      )
    }
  }

  fun isLastQuestionPendingResults(): Boolean {
    val state = _quizState.value
    val outOfHearts = state.mode == GameMode.RUSH && state.heartsLeft <= 0
    val reachedCap = state.totalQuestionsCap != null && state.questionIndex >= state.totalQuestionsCap
    return outOfHearts || reachedCap
  }

  private fun finishSession() {
    stopTimers()
    val state = _quizState.value
    val accuracy = if (state.totalAnswered == 0) 0 else ((state.correctCount * 100f) / state.totalAnswered).toInt()
    val priorBest = _allSessions.value.maxOfOrNull { it.score } ?: 0
    val isNewBest = state.score > 0 && state.score > priorBest
    val rank = QuizEngine.rankForRun(state.score, accuracy)
    lastMissedOverride = state.missedWords

    if (settings.value.soundEnabled && (isNewBest || accuracy >= 75)) {
      soundPlayer.playFanfare()
    }

    val summary = QuizSessionSummary(
      mode = state.mode,
      track = state.track,
      finalScore = state.score,
      bestStreak = state.bestStreak,
      correctCount = state.correctCount,
      totalAnswered = state.totalAnswered,
      accuracyPercent = accuracy,
      isNewHighScore = isNewBest,
      rank = rank,
      missedWords = state.missedWords,
    )

    _quizState.update {
      it.copy(
        summary = summary,
        confettiTrigger = if (isNewBest) it.confettiTrigger + 1 else it.confettiTrigger,
      )
    }
    _destination.value = AppDestination.RESULTS

    if (!sessionSaved && state.totalAnswered > 0) {
      sessionSaved = true
      viewModelScope.launch {
        repository.saveSession(
          GameSessionEntity(
            mode = state.mode.title,
            examTrack = state.track.label,
            score = state.score,
            bestStreak = state.bestStreak,
            correctCount = state.correctCount,
            totalAnswered = state.totalAnswered,
            accuracyPercent = accuracy,
          ),
        )
      }
    }
  }

  fun togglePause(paused: Boolean) {
    _quizState.update { it.copy(isPaused = paused) }
  }

  fun exitQuizToHome() {
    stopTimers()
    _destination.value = AppDestination.HOME
  }

  private fun stopTimers() {
    timerJob?.cancel()
    timerJob = null
    autoAdvanceJob?.cancel()
    autoAdvanceJob = null
  }

  // Library filters
  fun updateLibraryQuery(query: String) {
    _libraryQuery.value = query
  }

  fun updateLibraryTrack(track: ExamTrack) {
    _libraryTrack.value = track
  }

  fun updateLibraryFilter(filter: WordFilter) {
    _libraryFilter.value = filter
  }

  // Settings
  fun selectExamTrack(track: ExamTrack) {
    viewModelScope.launch { prefs.setSelectedTrack(track) }
  }

  fun setTimerPace(pace: TimerPace) {
    viewModelScope.launch { prefs.setTimerPace(pace) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefs.setSoundEnabled(enabled) }
  }

  fun setAutoAdvance(enabled: Boolean) {
    viewModelScope.launch { prefs.setAutoAdvance(enabled) }
  }

  fun setDarkMode(enabled: Boolean) {
    viewModelScope.launch { prefs.setDarkMode(enabled) }
  }

  fun resetAllProgress() {
    viewModelScope.launch { repository.resetAllProgress() }
  }

  override fun onCleared() {
    stopTimers()
    soundPlayer.release()
    super.onCleared()
  }
}
