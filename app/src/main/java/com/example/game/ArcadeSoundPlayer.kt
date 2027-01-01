package com.example.game

import android.media.AudioManager
import android.media.ToneGenerator

class ArcadeSoundPlayer {
  private val toneGenerator: ToneGenerator? = try {
    ToneGenerator(AudioManager.STREAM_MUSIC, 55)
  } catch (_: Throwable) {
    null
  }

  fun playCorrect(streak: Int) {
    val tone = when {
      streak >= 6 -> ToneGenerator.TONE_PROP_ACK
      streak >= 3 -> ToneGenerator.TONE_PROP_BEEP2
      else -> ToneGenerator.TONE_PROP_BEEP
    }
    try {
      toneGenerator?.startTone(tone, 90)
    } catch (_: Throwable) {
    }
  }

  fun playWrong() {
    try {
      toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 160)
    } catch (_: Throwable) {
    }
  }

  fun playFanfare() {
    try {
      toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220)
    } catch (_: Throwable) {
    }
  }

  fun release() {
    try {
      toneGenerator?.release()
    } catch (_: Throwable) {
    }
  }
}
