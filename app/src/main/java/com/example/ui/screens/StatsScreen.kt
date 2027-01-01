package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ArcadeCard
import com.example.ui.components.TrackBadge
import com.example.ui.components.trackAccentColor
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.LemonSpark
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyTangerine
import com.example.ui.viewmodel.StatsUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
  stats: StatsUiState,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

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
          text = stringResource(R.string.stats_title),
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      // Summary Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatsMetricCard(
            value = stats.totalGames.toString(),
            label = stringResource(R.string.stats_total_games),
            accent = ElectricCobalt,
            modifier = Modifier.weight(1f),
          )
          StatsMetricCard(
            value = stats.totalAnswered.toString(),
            label = stringResource(R.string.stats_total_answered),
            accent = SunnyTangerine,
            modifier = Modifier.weight(1f),
          )
          StatsMetricCard(
            value = "${stats.overallAccuracy}%",
            label = stringResource(R.string.stats_overall_acc),
            accent = MintPop,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Library Mastery Card
      item {
        val masteryRatio = if (stats.totalWords == 0) {
          0f
        } else {
          (stats.masteredWords.toFloat() / stats.totalWords).coerceIn(0f, 1f)
        }
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.stats_mastery_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${stats.masteredWords} / ${stats.totalWords}",
                style = MaterialTheme.typography.labelLarge,
                color = MintPop,
              )
            }
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, arcade.inkBorder, RoundedCornerShape(50)),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(masteryRatio)
                  .height(16.dp)
                  .clip(RoundedCornerShape(50))
                  .background(MintPop),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Best Score: ${stats.bestScore}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "Best Streak: ${stats.bestStreak}",
                style = MaterialTheme.typography.labelMedium,
                color = SunnyTangerine,
              )
            }
          }
        }
      }

      // Accuracy by Track
      item {
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.stats_by_track),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            stats.trackStats.forEach { ts ->
              val color = trackAccentColor(ts.track.dbKey)
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    TrackBadge(track = ts.track.label)
                    Text(
                      text = "${ts.mastered}/${ts.total} mastered",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text = "${ts.accuracyPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.5.dp, arcade.inkBorder, RoundedCornerShape(50)),
                ) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth((ts.accuracyPercent / 100f).coerceIn(0f, 1f))
                      .height(10.dp)
                      .clip(RoundedCornerShape(50))
                      .background(color),
                  )
                }
              }
            }
          }
        }
      }

      // Top Local Runs
      item {
        Text(
          text = stringResource(R.string.stats_top_runs),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      if (stats.topRuns.isEmpty()) {
        item {
          ArcadeCard(
            cornerRadius = 22.dp,
            shadowOffset = 3.dp,
            contentPadding = PaddingValues(28.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = LemonSpark,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text = stringResource(R.string.stats_no_runs),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.stats_no_runs_tip),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        itemsIndexed(stats.topRuns, key = { _, run -> run.id }) { index, run ->
          val rankBg = when (index) {
            0 -> LemonSpark
            1 -> Color(0xFFDCE3EE)
            2 -> Color(0xFFFFCBA4)
            else -> MaterialTheme.colorScheme.surfaceVariant
          }
          ArcadeCard(
            cornerRadius = 18.dp,
            shadowOffset = 3.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(rankBg)
                  .border(1.5.dp, arcade.inkBorder, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "${index + 1}",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color(0xFF1B1B3A),
                )
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${run.mode} • ${run.examTrack}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${run.accuracyPercent}% acc • ${dateFormat.format(Date(run.playedAt))}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, arcade.inkBorder),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.LocalFireDepartment,
                      contentDescription = null,
                      tint = SunnyTangerine,
                      modifier = Modifier.size(13.dp),
                    )
                    Text(
                      text = "${run.bestStreak}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                  }
                }
                Text(
                  text = "${run.score}",
                  style = MaterialTheme.typography.titleLarge,
                  color = ElectricCobalt,
                )
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }
}

@Composable
private fun StatsMetricCard(
  value: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  ArcadeCard(
    modifier = modifier,
    cornerRadius = 18.dp,
    shadowOffset = 3.dp,
    contentPadding = PaddingValues(12.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
