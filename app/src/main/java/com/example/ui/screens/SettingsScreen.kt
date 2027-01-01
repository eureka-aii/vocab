package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameSettings
import com.example.data.model.TimerPace
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeCard
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.HotBerry
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop

@Composable
fun SettingsScreen(
  settings: GameSettings,
  onTimerPaceChange: (TimerPace) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onSoundChange: (Boolean) -> Unit,
  onAutoAdvanceChange: (Boolean) -> Unit,
  onDarkModeChange: (Boolean) -> Unit,
  onResetProgress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  var showResetDialog by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      // Timer Pace
      item {
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = ElectricCobalt,
                modifier = Modifier.size(22.dp),
              )
              Text(
                text = stringResource(R.string.settings_timer_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              TimerPace.entries.forEach { pace ->
                val selected = settings.timerPace == pace
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                      if (selected) ElectricCobalt else MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .border(1.5.dp, arcade.inkBorder, RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) { onTimerPaceChange(pace) }
                    .testTag("timer_pace_${pace.seconds}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "${pace.seconds}s",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // Gameplay Feel
      item {
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.settings_feedback_section),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            SettingsToggleRow(
              icon = Icons.Rounded.Vibration,
              title = stringResource(R.string.settings_haptics_title),
              description = stringResource(R.string.settings_haptics_desc),
              checked = settings.hapticsEnabled,
              onCheckedChange = onHapticsChange,
            )
            SettingsToggleRow(
              icon = Icons.Rounded.VolumeUp,
              title = stringResource(R.string.settings_sound_title),
              description = stringResource(R.string.settings_sound_desc),
              checked = settings.soundEnabled,
              onCheckedChange = onSoundChange,
            )
            SettingsToggleRow(
              icon = Icons.Rounded.FastForward,
              title = stringResource(R.string.settings_auto_next_title),
              description = stringResource(R.string.settings_auto_next_desc),
              checked = settings.autoAdvance,
              onCheckedChange = onAutoAdvanceChange,
            )
          }
        }
      }

      // Appearance
      item {
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.settings_appearance_section),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            SettingsToggleRow(
              icon = Icons.Rounded.DarkMode,
              title = stringResource(R.string.settings_dark_mode_title),
              description = stringResource(R.string.settings_dark_mode_desc),
              checked = settings.darkMode,
              onCheckedChange = onDarkModeChange,
            )
          }
        }
      }

      // Local Data & Reset
      item {
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.settings_data_section),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.OfflinePin,
                contentDescription = null,
                tint = MintPop,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.settings_offline_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            ArcadeButton(
              onClick = { showResetDialog = true },
              containerColor = HotBerry,
              contentColor = Color.White,
              minHeight = 48.dp,
              shadowDepth = 3.dp,
              modifier = Modifier.testTag("settings_reset_button"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteForever,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = stringResource(R.string.settings_reset_title),
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                )
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      shape = RoundedCornerShape(24.dp),
      title = {
        Text(
          text = stringResource(R.string.settings_reset_confirm_title),
          style = MaterialTheme.typography.headlineSmall,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.settings_reset_confirm_body),
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        ArcadeButton(
          onClick = {
            onResetProgress()
            showResetDialog = false
          },
          containerColor = HotBerry,
          contentColor = Color.White,
          minHeight = 48.dp,
          shadowDepth = 3.dp,
        ) {
          Text(
            text = stringResource(R.string.settings_reset_action),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showResetDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(text = stringResource(R.string.settings_cancel))
        }
      },
    )
  }
}

@Composable
private fun SettingsToggleRow(
  icon: ImageVector,
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 52.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
    )
  }
}
