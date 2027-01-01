package com.example.data.model

enum class ExamTrack(val label: String, val dbKey: String) {
  ALL("All", "ALL"),
  SAT("SAT", "SAT"),
  GRE("GRE", "GRE"),
  IELTS("IELTS", "IELTS"),
}

enum class GameMode(val title: String) {
  RUSH("Arcade Rush"),
  BLITZ_60("60s Blitz"),
  DRILL_15("Exam Drill"),
  REVIEW_MISSED("Weak Words"),
}

enum class PromptFormat {
  DEFINITION,
  SYNONYM,
  CLOZE,
}

enum class MasteryLevel(val label: String) {
  NEW("New"),
  LEARNING("Learning"),
  MASTERED("Mastered"),
}

enum class TimerPace(val seconds: Int, val label: String) {
  RAPID(10, "Rapid (10s)"),
  STANDARD(12, "Standard (12s)"),
  STEADY(20, "Steady (20s)"),
}

enum class WordFilter {
  ALL,
  MASTERED,
  LEARNING,
  NEEDS_REVIEW,
}

data class GameSettings(
  val timerPace: TimerPace = TimerPace.STANDARD,
  val hapticsEnabled: Boolean = true,
  val soundEnabled: Boolean = true,
  val autoAdvance: Boolean = true,
  val darkMode: Boolean = false,
  val selectedTrack: ExamTrack = ExamTrack.ALL,
)
