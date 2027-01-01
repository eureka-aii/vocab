package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.PromptFormat
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.StreakFlameBadge
import com.example.ui.components.TrackBadge
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.HotBerry
import com.example.ui.theme.LemonSpark
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyTangerine
import com.example.ui.viewmodel.FeedbackPhase
import com.example.ui.viewmodel.QuizUiState
import kotlin.math.roundToInt

private val ChoiceLabels = listOf("A", "B", "C", "D")
private val ChoiceBadgeColors = listOf(
  Color(0xFF3D5AFE),
  Color(0xFF7C4DFF),
  Color(0xFF009FE3),
  Color(0xFFFF7A00),
)

@Composable
fun QuizScreen(
  state: QuizUiState,
  hapticsEnabled: Boolean,
  isLastQuestionPending: Boolean,
  onSelectChoice: (Int) -> Unit,
  onNext: () -> Unit,
  onPauseToggle: (Boolean) -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  val haptics = LocalHapticFeedback.current
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(state.feedbackPulseKey) {
    if (state.feedbackPulseKey == 0) return@LaunchedEffect
    when (state.feedbackPhase) {
      FeedbackPhase.CORRECT -> {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
      FeedbackPhase.WRONG, FeedbackPhase.TIMEOUT -> {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        shakeOffset.snapTo(0f)
        val targets = listOf(-18f, 18f, -12f, 12f, -6f, 0f)
        for (t in targets) {
          shakeOffset.animateTo(t, animationSpec = tween(durationMillis = 45))
        }
      }
      FeedbackPhase.WAITING -> Unit
    }
  }

  val animatedScore by animateIntAsState(
    targetValue = state.score,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "score_ticker",
  )

  val timerRatio = if (state.questionDurationMs > 0) {
    (state.questionRemainingMs.toFloat() / state.questionDurationMs.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }
  val timerColor by animateColorAsState(
    targetValue = when {
      timerRatio > 0.55f -> MintPop
      timerRatio > 0.30f -> LemonSpark
      timerRatio > 0.16f -> SunnyTangerine
      else -> HotBerry
    },
    animationSpec = tween(220),
    label = "timer_color",
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Arcade HUD
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(2.dp, arcade.inkBorder),
        ) {
          IconButton(
            onClick = { onPauseToggle(true) },
            modifier = Modifier.testTag("quiz_pause_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Pause,
              contentDescription = stringResource(R.string.cd_pause),
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        // Mode indicator: Hearts (Rush), 60s Blitz timer, or Q count
        when (state.mode) {
          GameMode.RUSH -> {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              repeat(state.maxHearts) { idx ->
                val full = idx < state.heartsLeft
                Icon(
                  imageVector = if (full) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                  contentDescription = if (full) {
                    stringResource(R.string.cd_heart_full)
                  } else {
                    stringResource(R.string.cd_heart_empty)
                  },
                  tint = if (full) HotBerry else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                  modifier = Modifier.size(24.dp),
                )
              }
            }
          }
          GameMode.BLITZ_60 -> {
            val secondsLeft = ((state.blitzRemainingMs + 999) / 1000).toInt()
            Surface(
              shape = RoundedCornerShape(50),
              color = if (secondsLeft <= 10) HotBerry else MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.dp, arcade.inkBorder),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Timer,
                  contentDescription = null,
                  tint = if (secondsLeft <= 10) Color.White else HotBerry,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "${secondsLeft}s",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (secondsLeft <= 10) Color.White else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
          GameMode.DRILL_15, GameMode.REVIEW_MISSED -> {
            val cap = state.totalQuestionsCap ?: 15
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.dp, arcade.inkBorder),
            ) {
              Text(
                text = "Q ${state.questionIndex}/$cap",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }
          }
        }

        // Live Score
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(2.dp, arcade.inkBorder),
        ) {
          Text(
            text = "$animatedScore",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
              .padding(horizontal = 12.dp, vertical = 5.dp)
              .testTag("quiz_score_text"),
          )
        }

        StreakFlameBadge(
          streak = state.streak,
          multiplier = state.multiplier,
        )
      }

      // Draining timer bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(14.dp)
          .clip(RoundedCornerShape(50))
          .background(MaterialTheme.colorScheme.surface)
          .border(2.dp, arcade.inkBorder, RoundedCornerShape(50)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(timerRatio)
            .height(14.dp)
            .clip(RoundedCornerShape(50))
            .background(timerColor),
        )
      }

      val question = state.currentQuestion
      if (question != null) {
        // Question card with shake + animated content swap
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        ) {
          AnimatedContent(
            targetState = Pair(state.questionIndex, question.targetWord.id),
            transitionSpec = {
              (fadeIn(tween(180)) + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(120))
            },
            label = "question_transition",
          ) { _ ->
            ArcadeCard(
              cornerRadius = 26.dp,
              shadowOffset = 5.dp,
              contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  TrackBadge(track = question.targetWord.examTrack)
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, arcade.inkBorder),
                  ) {
                    Text(
                      text = question.targetWord.partOfSpeech,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }

                val promptInstruction = when (question.format) {
                  PromptFormat.DEFINITION -> stringResource(R.string.quiz_prompt_definition)
                  PromptFormat.SYNONYM -> stringResource(R.string.quiz_prompt_synonym)
                  PromptFormat.CLOZE -> stringResource(R.string.quiz_prompt_cloze)
                }

                Text(
                  text = promptInstruction.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  textAlign = TextAlign.Center,
                )

                if (question.format == PromptFormat.CLOZE) {
                  Text(
                    text = question.promptText,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp),
                  )
                } else {
                  Text(
                    text = question.promptText.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("quiz_target_word"),
                  )
                  Text(
                    text = question.targetWord.phonetic,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                // Inline floating score burst
                AnimatedVisibility(
                  visible = state.feedbackPhase == FeedbackPhase.CORRECT && state.lastScoreBreakdown != null,
                  enter = fadeIn() + scaleIn(initialScale = 0.7f),
                  exit = fadeOut(),
                ) {
                  val earned = state.lastScoreBreakdown
                  if (earned != null) {
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MintPop,
                      border = BorderStroke(1.5.dp, arcade.inkBorder),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Text(
                          text = "+${earned.totalEarned}",
                          style = MaterialTheme.typography.labelLarge,
                          color = Color.White,
                        )
                        if (earned.speedBonus >= 25) {
                          Text(
                            text = stringResource(R.string.quiz_speed_bonus),
                            style = MaterialTheme.typography.labelSmall,
                            color = LemonSpark,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Four chunky A-D answer tiles
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          question.choices.forEachIndexed { index, choiceText ->
            val isWaiting = state.feedbackPhase == FeedbackPhase.WAITING
            val isCorrectChoice = index == question.correctIndex
            val isSelected = index == state.selectedChoiceIndex

            val bgColor = when {
              isWaiting -> MaterialTheme.colorScheme.surface
              isCorrectChoice -> arcade.correctContainer
              isSelected -> arcade.wrongContainer
              else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
            }
            val borderCol = when {
              isWaiting -> arcade.inkBorder
              isCorrectChoice -> MintPop
              isSelected -> HotBerry
              else -> arcade.inkBorder.copy(alpha = 0.4f)
            }
            val badgeBg = when {
              !isWaiting && isCorrectChoice -> MintPop
              !isWaiting && isSelected -> HotBerry
              else -> ChoiceBadgeColors.getOrElse(index) { ElectricCobalt }
            }

            ArcadeButton(
              onClick = { onSelectChoice(index) },
              enabled = isWaiting,
              containerColor = bgColor,
              contentColor = MaterialTheme.colorScheme.onSurface,
              borderColor = borderCol,
              shadowColor = if (!isWaiting && isCorrectChoice) MintPop else if (!isWaiting && isSelected) HotBerry else arcade.shadowLip,
              shadowDepth = 3.dp,
              minHeight = 58.dp,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.testTag("quiz_choice_$index"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
                    .border(1.5.dp, arcade.inkBorder, RoundedCornerShape(10.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = ChoiceLabels.getOrElse(index) { "?" },
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                  )
                }

                Text(
                  text = choiceText,
                  style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = when {
                    !isWaiting && isCorrectChoice -> arcade.correctContent
                    !isWaiting && isSelected -> arcade.wrongContent
                    else -> MaterialTheme.colorScheme.onSurface
                  },
                  modifier = Modifier.weight(1f),
                )

                if (!isWaiting && isCorrectChoice) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MintPop,
                    modifier = Modifier.size(22.dp),
                  )
                } else if (!isWaiting && isSelected) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = HotBerry,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
          }
        }

        // Instant explanation & Next button
        AnimatedVisibility(
          visible = state.feedbackPhase != FeedbackPhase.WAITING,
          enter = slideInVertically { it / 2 } + fadeIn(tween(180)),
          exit = fadeOut(tween(100)),
        ) {
          val isCorrect = state.feedbackPhase == FeedbackPhase.CORRECT
          val headline = when (state.feedbackPhase) {
            FeedbackPhase.CORRECT -> stringResource(R.string.quiz_correct)
            FeedbackPhase.TIMEOUT -> stringResource(R.string.quiz_timeout)
            else -> stringResource(R.string.quiz_wrong)
          }
          ArcadeCard(
            cornerRadius = 20.dp,
            shadowOffset = 3.dp,
            containerColor = if (isCorrect) arcade.correctContainer else arcade.wrongContainer,
            borderColor = if (isCorrect) MintPop else HotBerry,
            contentPadding = PaddingValues(14.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = headline,
                  style = MaterialTheme.typography.titleMedium,
                  color = if (isCorrect) arcade.correctContent else arcade.wrongContent,
                )
                Text(
                  text = question.explanation,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              ArcadeButton(
                onClick = onNext,
                containerColor = if (isCorrect) MintPop else ElectricCobalt,
                contentColor = Color.White,
                minHeight = 48.dp,
                shadowDepth = 3.dp,
                modifier = Modifier.testTag("quiz_next_button"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = if (isLastQuestionPending) {
                      stringResource(R.string.quiz_see_results)
                    } else {
                      stringResource(R.string.quiz_next)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                  )
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }

    // Milestone confetti overlay
    ConfettiBurstOverlay(triggerKey = state.confettiTrigger)
  }

  if (state.isPaused) {
    AlertDialog(
      onDismissRequest = { onPauseToggle(false) },
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text(
          text = stringResource(R.string.quiz_pause_title),
          style = MaterialTheme.typography.headlineSmall,
        )
      },
      text = {
        Text(
          text = "Score: ${state.score}  •  Streak: ${state.streak}  •  ${state.correctCount}/${state.totalAnswered} right",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      confirmButton = {
        ArcadeButton(
          onClick = { onPauseToggle(false) },
          containerColor = ElectricCobalt,
          contentColor = Color.White,
          minHeight = 48.dp,
          shadowDepth = 3.dp,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(
            text = stringResource(R.string.quiz_resume),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = onExit,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(
            text = stringResource(R.string.quiz_quit),
            style = MaterialTheme.typography.labelLarge,
            color = HotBerry,
          )
        }
      },
    )
  }
}
