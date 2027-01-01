package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ExamTrack
import com.example.data.model.GameMode
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeCard
import com.example.ui.components.trackAccentColor
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.HotBerry
import com.example.ui.theme.LemonSpark
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyTangerine
import com.example.ui.theme.TrackGreColor
import com.example.ui.theme.TrackIeltsColor
import com.example.ui.viewmodel.StatsUiState

@Composable
fun HomeScreen(
  selectedTrack: ExamTrack,
  stats: StatsUiState,
  onSelectTrack: (ExamTrack) -> Unit,
  onStartMode: (GameMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_hero_arcade)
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
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top arcade brand header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ElectricCobalt)
                .border(2.dp, arcade.inkBorder, RoundedCornerShape(14.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = LemonSpark,
                modifier = Modifier.size(26.dp),
              )
            }
            Column {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(50),
            border = BorderStroke(2.dp, arcade.inkBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = SunnyTangerine,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "${stats.bestStreak} best",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }

      // Hero arcade illustration card
      item {
        ArcadeCard(
          cornerRadius = 26.dp,
          shadowOffset = 5.dp,
          containerColor = ElectricCobalt,
          contentPadding = PaddingValues(0.dp),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 9f),
          ) {
            AsyncImage(
              model = R.drawable.img_hero_arcade,
              contentDescription = stringResource(R.string.cd_hero_banner),
              placeholder = previewPainter,
              error = previewPainter,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color(0xFF1F38CC).copy(alpha = 0.92f),
                      Color(0xFF2846E8).copy(alpha = 0.65f),
                      Color.Transparent,
                    ),
                  ),
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Surface(
                color = LemonSpark,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, arcade.inkBorder),
              ) {
                Text(
                  text = stringResource(R.string.hero_kicker),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF1B1B3A),
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
              }

              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = stringResource(R.string.hero_title),
                  style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
                ArcadeButton(
                  onClick = { onStartMode(GameMode.RUSH) },
                  modifier = Modifier
                    .width(166.dp)
                    .testTag("hero_play_button"),
                  containerColor = SunnyTangerine,
                  contentColor = Color.White,
                  borderColor = Color(0xFF1B1B3A),
                  shadowColor = Color(0xFF1B1B3A),
                  shadowDepth = 3.dp,
                  minHeight = 48.dp,
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.PlayArrow,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(20.dp),
                    )
                    Text(
                      text = stringResource(R.string.hero_play_cta),
                      style = MaterialTheme.typography.labelLarge,
                      color = Color.White,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Quick stats strip
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HomeStatPill(
            icon = Icons.Rounded.EmojiEvents,
            iconTint = Color(0xFFD4A000),
            value = stats.bestScore.toString(),
            label = stringResource(R.string.stat_best_score),
            modifier = Modifier.weight(1f),
          )
          HomeStatPill(
            icon = Icons.Rounded.LocalFireDepartment,
            iconTint = SunnyTangerine,
            value = stats.bestStreak.toString(),
            label = stringResource(R.string.stat_best_streak),
            modifier = Modifier.weight(1f),
          )
          HomeStatPill(
            icon = Icons.Rounded.AutoAwesome,
            iconTint = MintPop,
            value = "${stats.masteredWords}/${stats.totalWords.coerceAtLeast(120)}",
            label = stringResource(R.string.stat_mastered),
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Exam track selector chips
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = stringResource(R.string.section_exam_track),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ExamTrack.entries.forEach { track ->
              val isSelected = selectedTrack == track
              val activeBg = trackAccentColor(track.dbKey)
              Box(
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(
                    if (isSelected) activeBg else MaterialTheme.colorScheme.surface,
                  )
                  .border(
                    width = 2.dp,
                    color = arcade.inkBorder,
                    shape = RoundedCornerShape(16.dp),
                  )
                  .clickable(
                    role = Role.Button,
                    onClick = { onSelectTrack(track) },
                  )
                  .testTag("track_chip_${track.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = track.label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Game Modes 2x2 grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = stringResource(R.string.section_game_modes),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ModeLaunchCard(
              title = stringResource(R.string.mode_rush_title),
              description = stringResource(R.string.mode_rush_desc),
              icon = Icons.Rounded.Bolt,
              accentColor = SunnyTangerine,
              badgeText = "3 ♥",
              onClick = { onStartMode(GameMode.RUSH) },
              modifier = Modifier
                .weight(1f)
                .testTag("mode_rush_card"),
            )
            ModeLaunchCard(
              title = stringResource(R.string.mode_blitz_title),
              description = stringResource(R.string.mode_blitz_desc),
              icon = Icons.Rounded.Timer,
              accentColor = HotBerry,
              badgeText = "60s",
              onClick = { onStartMode(GameMode.BLITZ_60) },
              modifier = Modifier
                .weight(1f)
                .testTag("mode_blitz_card"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ModeLaunchCard(
              title = stringResource(R.string.mode_drill_title),
              description = stringResource(R.string.mode_drill_desc),
              icon = Icons.Rounded.School,
              accentColor = TrackGreColor,
              badgeText = "15 Q",
              onClick = { onStartMode(GameMode.DRILL_15) },
              modifier = Modifier
                .weight(1f)
                .testTag("mode_drill_card"),
            )
            ModeLaunchCard(
              title = stringResource(R.string.mode_review_title),
              description = stringResource(R.string.mode_review_desc),
              icon = Icons.Rounded.HistoryEdu,
              accentColor = TrackIeltsColor,
              badgeText = if (stats.reviewCount > 0) "${stats.reviewCount}" else "ALL",
              onClick = { onStartMode(GameMode.REVIEW_MISSED) },
              modifier = Modifier
                .weight(1f)
                .testTag("mode_review_card"),
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }
}

@Composable
private fun HomeStatPill(
  icon: ImageVector,
  iconTint: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  ArcadeCard(
    modifier = modifier,
    cornerRadius = 18.dp,
    shadowOffset = 3.dp,
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ModeLaunchCard(
  title: String,
  description: String,
  icon: ImageVector,
  accentColor: Color,
  badgeText: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  ArcadeCard(
    modifier = modifier,
    cornerRadius = 22.dp,
    shadowOffset = 4.dp,
    onClick = onClick,
    contentPadding = PaddingValues(14.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(accentColor)
            .border(1.5.dp, arcade.inkBorder, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.5.dp, arcade.inkBorder),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
          )
        }
      }

      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        minLines = 2,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
