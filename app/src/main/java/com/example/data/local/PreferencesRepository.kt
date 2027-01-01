package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ExamTrack
import com.example.data.model.GameSettings
import com.example.data.model.TimerPace
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lexiRushDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "lexirush_preferences",
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val TIMER_SECONDS = intPreferencesKey("timer_seconds")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val AUTO_ADVANCE = booleanPreferencesKey("auto_advance")
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val SELECTED_TRACK = stringPreferencesKey("selected_track")
  }

  val settings: Flow<GameSettings> = context.lexiRushDataStore.data.map { prefs ->
    val paceSeconds = prefs[Keys.TIMER_SECONDS] ?: TimerPace.STANDARD.seconds
    val pace = TimerPace.entries.firstOrNull { it.seconds == paceSeconds } ?: TimerPace.STANDARD
    val trackName = prefs[Keys.SELECTED_TRACK] ?: ExamTrack.ALL.name
    val track = ExamTrack.entries.firstOrNull { it.name == trackName } ?: ExamTrack.ALL

    GameSettings(
      timerPace = pace,
      hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      autoAdvance = prefs[Keys.AUTO_ADVANCE] ?: true,
      darkMode = prefs[Keys.DARK_MODE] ?: false,
      selectedTrack = track,
    )
  }

  suspend fun setTimerPace(pace: TimerPace) {
    context.lexiRushDataStore.edit { it[Keys.TIMER_SECONDS] = pace.seconds }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.lexiRushDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.lexiRushDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setAutoAdvance(enabled: Boolean) {
    context.lexiRushDataStore.edit { it[Keys.AUTO_ADVANCE] = enabled }
  }

  suspend fun setDarkMode(enabled: Boolean) {
    context.lexiRushDataStore.edit { it[Keys.DARK_MODE] = enabled }
  }

  suspend fun setSelectedTrack(track: ExamTrack) {
    context.lexiRushDataStore.edit { it[Keys.SELECTED_TRACK] = track.name }
  }
}
