package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.TrackBadge
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.HotBerry
import com.example.ui.theme.LemonSpark
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyTangerine
import com.example.ui.viewmodel.QuizSessionSummary

@Composable
fun ResultsScreen(
  summary: QuizSessionSummary,
  confettiTrigger: Int,
  onPlayAgain: () -> Unit,
  onDrillMissed: () -> Unit,
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  var targetSweep by remember { mutableFloatStateOf(0f) }
  LaunchedEffect(summary.accuracyPercent) {
    targetSweep = (summary.accuracyPercent / 100f).coerceIn(0f, 1f) * 360f
  }
  val animatedSweep by animateFloatAsState(
    targetValue = targetSweep,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
    label = "accuracy_ring",
  )

  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_trophy_arcade)
  } else {
    null
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Trophy & Score Card
      item {
        ArcadeCard(
          cornerRadius = 28.dp,
          shadowOffset = 5.dp,
          contentPadding = PaddingValues(20.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = if (summary.isNewHighScore) LemonSpark else MaterialTheme.colorScheme.primaryContainer,
              border = BorderStroke(1.5.dp, arcade.inkBorder),
            ) {
              Text(
                text = if (summary.isNewHighScore) {
                  stringResource(R.string.results_new_best)
                } else {
                  stringResource(R.string.results_round_complete)
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (summary.isNewHighScore) Color(0xFF1B1B3A) else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }

            Box(
              modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFF9EE))
                .border(2.5.dp, arcade.inkBorder, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              AsyncImage(
                model = R.drawable.img_trophy_arcade,
                contentDescription = stringResource(R.string.cd_trophy),
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
              )
            }

            Text(
              text = summary.rank.title,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Text(
              text = summary.rank.subtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            Text(
              text = "${summary.finalScore}",
              style = MaterialTheme.typography.displayLarge,
              color = ElectricCobalt,
            )
            Text(
              text = "${stringResource(R.string.results_score_label)} • ${summary.mode.title} (${summary.track.label})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Accuracy ring + mini metrics
      item {
        ArcadeCard(
          cornerRadius = 22.dp,
          shadowOffset = 4.dp,
          contentPadding = PaddingValues(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            Box(
              modifier = Modifier.size(96.dp),
              contentAlignment = Alignment.Center,
            ) {
              val trackBg = MaterialTheme.colorScheme.surfaceVariant
              val ringColor = when {
                summary.accuracyPercent >= 80 -> MintPop
                summary.accuracyPercent >= 50 -> SunnyTangerine
                else -> HotBerry
              }
              Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 11.dp.toPx()
                drawArc(
                  color = trackBg,
                  startAngle = 0f,
                  sweepAngle = 360f,
                  useCenter = false,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                  color = ringColor,
                  startAngle = -90f,
                  sweepAngle = animatedSweep,
                  useCenter = false,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
              }
              Text(
                text = "${summary.accuracyPercent}%",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              SummaryMetricRow(
                label = stringResource(R.string.results_correct),
                value = "${summary.correctCount} / ${summary.totalAnswered}",
              )
              SummaryMetricRow(
                label = stringResource(R.string.results_best_streak),
                value = "${summary.bestStreak} 🔥",
              )
              SummaryMetricRow(
                label = stringResource(R.string.results_accuracy),
                value = "${summary.accuracyPercent}%",
              )
            }
          }
        }
      }

      // Action Buttons
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          ArcadeButton(
            onClick = onPlayAgain,
            containerColor = SunnyTangerine,
            contentColor = Color.White,
            modifier = Modifier.testTag("results_play_again_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Replay,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.results_play_again),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (summary.missedWords.isNotEmpty()) {
              ArcadeButton(
                onClick = onDrillMissed,
                containerColor = ElectricCobalt,
                contentColor = Color.White,
                modifier = Modifier
                  .weight(1f)
                  .testTag("results_drill_missed_button"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = stringResource(R.string.results_drill_missed),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                  )
                }
              }
            }

            ArcadeButton(
              onClick = onBackHome,
              containerColor = MaterialTheme.colorScheme.surface,
              contentColor = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier
                .weight(1f)
                .testTag("results_home_button"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Home,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.results_home),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Missed words breakdown
      item {
        Text(
          text = stringResource(R.string.results_missed_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      if (summary.missedWords.isEmpty()) {
        item {
          ArcadeCard(
            cornerRadius = 18.dp,
            shadowOffset = 3.dp,
            containerColor = arcade.correctContainer,
            borderColor = MintPop,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MintPop,
                modifier = Modifier.size(24.dp),
              )
              Text(
                text = stringResource(R.string.results_perfect_run),
                style = MaterialTheme.typography.titleMedium,
                color = arcade.correctContent,
              )
            }
          }
        }
      } else {
        items(summary.missedWords, key = { it.id }) { word ->
          ArcadeCard(
            cornerRadius = 18.dp,
            shadowOffset = 3.dp,
            contentPadding = PaddingValues(14.dp),
          ) {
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
                  Text(
                    text = word.word.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = word.phonetic,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                TrackBadge(track = word.examTrack)
              }
              Text(
                text = word.definition,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "\"${word.exampleSentence}\"",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    ConfettiBurstOverlay(triggerKey = if (summary.isNewHighScore) maxOf(1, confettiTrigger) else confettiTrigger)
  }
}

@Composable
private fun SummaryMetricRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
