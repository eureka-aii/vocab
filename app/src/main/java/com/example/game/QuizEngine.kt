package com.example.game

import com.example.data.local.VocabularyWordEntity
import com.example.data.model.ExamTrack
import com.example.data.model.GameMode
import com.example.data.model.PromptFormat
import kotlin.random.Random

data class QuizQuestion(
  val targetWord: VocabularyWordEntity,
  val format: PromptFormat,
  val promptText: String,
  val choices: List<String>,
  val correctIndex: Int,
  val explanation: String,
)

data class AnswerScoreBreakdown(
  val basePoints: Int,
  val speedBonus: Int,
  val multiplier: Int,
  val totalEarned: Int,
)

data class QuizRank(
  val title: String,
  val subtitle: String,
)

object QuizEngine {

  fun multiplierForStreak(streak: Int): Int = when {
    streak >= 15 -> 5
    streak >= 10 -> 4
    streak >= 6 -> 3
    streak >= 3 -> 2
    else -> 1
  }

  fun calculateScore(
    newStreak: Int,
    remainingRatio: Float,
    difficulty: Int,
  ): AnswerScoreBreakdown {
    val base = 100 + (difficulty - 1) * 20
    val clampedRatio = remainingRatio.coerceIn(0f, 1f)
    val speedBonus = (clampedRatio * 50f).toInt()
    val multiplier = multiplierForStreak(newStreak)
    val total = (base + speedBonus) * multiplier
    return AnswerScoreBreakdown(
      basePoints = base,
      speedBonus = speedBonus,
      multiplier = multiplier,
      totalEarned = total,
    )
  }

  fun rankForRun(score: Int, accuracyPercent: Int): QuizRank = when {
    score >= 4500 || (score >= 2500 && accuracyPercent >= 90) ->
      QuizRank("Lexicon Legend", "Exam-ready word mastery at arcade speed!")
    score >= 2600 || (score >= 1600 && accuracyPercent >= 80) ->
      QuizRank("Vocab Virtuoso", "Sharp instincts and blazing combo streaks.")
    score >= 1200 ->
      QuizRank("Scholar Sprinter", "Strong pacing — push for that ×4 streak!")
    else ->
      QuizRank("Word Rookie", "Great warm-up! Review missed words and rush again.")
  }

  fun buildWordPool(
    allWords: List<VocabularyWordEntity>,
    track: ExamTrack,
    mode: GameMode,
  ): List<VocabularyWordEntity> {
    val trackFiltered = if (track == ExamTrack.ALL) {
      allWords
    } else {
      allWords.filter { it.examTrack == track.dbKey }
    }
    val basePool = if (mode == GameMode.REVIEW_MISSED) {
      val review = trackFiltered.filter { it.needsReview }
      review.ifEmpty { trackFiltered }
    } else {
      trackFiltered
    }
    return basePool.shuffled().ifEmpty { allWords.shuffled() }
  }

  fun generateQuestion(
    target: VocabularyWordEntity,
    allWords: List<VocabularyWordEntity>,
    random: Random = Random.Default,
  ): QuizQuestion {
    val formatRoll = random.nextInt(100)
    val format = when {
      formatRoll < 55 -> PromptFormat.DEFINITION
      formatRoll < 80 -> PromptFormat.SYNONYM
      else -> PromptFormat.CLOZE
    }

    val samePosSameTrack = allWords.filter {
      it.id != target.id && it.partOfSpeech == target.partOfSpeech && it.examTrack == target.examTrack
    }
    val samePosAny = allWords.filter {
      it.id != target.id && it.partOfSpeech == target.partOfSpeech
    }
    val fallbackAny = allWords.filter { it.id != target.id }

    val distractorPool = (samePosSameTrack.shuffled(random) +
      samePosAny.shuffled(random) +
      fallbackAny.shuffled(random))
      .distinctBy { it.id }

    return when (format) {
      PromptFormat.DEFINITION -> {
        val correctOption = target.definition
        val wrongOptions = distractorPool
          .map { it.definition }
          .filter { !it.equals(correctOption, ignoreCase = true) }
          .distinct()
          .take(3)
        val combined = (wrongOptions + correctOption).shuffled(random)
        QuizQuestion(
          targetWord = target,
          format = format,
          promptText = target.word,
          choices = combined,
          correctIndex = combined.indexOf(correctOption),
          explanation = target.exampleSentence,
        )
      }

      PromptFormat.SYNONYM -> {
        val correctOption = target.synonym.replaceFirstChar { it.uppercase() }
        val wrongOptions = distractorPool
          .map { it.synonym.replaceFirstChar { c -> c.uppercase() } }
          .filter { !it.equals(correctOption, ignoreCase = true) }
          .distinct()
          .take(3)
        val combined = (wrongOptions + correctOption).shuffled(random)
        QuizQuestion(
          targetWord = target,
          format = format,
          promptText = target.word,
          choices = combined,
          correctIndex = combined.indexOf(correctOption),
          explanation = "${target.definition}.",
        )
      }

      PromptFormat.CLOZE -> {
        val correctOption = target.word.replaceFirstChar { it.uppercase() }
        val wrongOptions = distractorPool
          .map { it.word.replaceFirstChar { c -> c.uppercase() } }
          .filter { !it.equals(correctOption, ignoreCase = true) }
          .distinct()
          .take(3)
        val combined = (wrongOptions + correctOption).shuffled(random)
        QuizQuestion(
          targetWord = target,
          format = format,
          promptText = target.clozeSentence,
          choices = combined,
          correctIndex = combined.indexOf(correctOption),
          explanation = "${target.word.replaceFirstChar { it.uppercase() }}: ${target.definition}.",
        )
      }
    }
  }
}
