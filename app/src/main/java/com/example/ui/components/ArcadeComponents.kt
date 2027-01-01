package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HotBerry
import com.example.ui.theme.LemonSpark
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyTangerine
import com.example.ui.theme.TrackGreColor
import com.example.ui.theme.TrackIeltsColor
import com.example.ui.theme.TrackSatColor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Chunky neo-brutalist arcade card with crisp border and solid bottom shadow lip.
 */
@Composable
fun ArcadeCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = LexiRushThemeTokens.arcade.inkBorder,
  shadowColor: Color = LexiRushThemeTokens.arcade.shadowLip,
  cornerRadius: Dp = 22.dp,
  shadowOffset: Dp = 4.dp,
  borderWidth: Dp = 2.dp,
  onClick: (() -> Unit)? = null,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressOffset by animateDpAsState(
    targetValue = if (onClick != null && isPressed) shadowOffset else 0.dp,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "arcade_card_press",
  )

  Box(
    modifier = modifier.padding(bottom = shadowOffset),
  ) {
    // Bottom solid shadow lip
    Box(
      modifier = Modifier
        .matchParentSize()
        .offset(y = shadowOffset)
        .background(shadowColor, shape),
    )

    val surfaceModifier = Modifier
      .fillMaxWidth()
      .offset(y = pressOffset)
      .clip(shape)
      .background(containerColor, shape)
      .border(BorderStroke(borderWidth, borderColor), shape)
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            role = Role.Button,
            onClick = onClick,
          )
        } else {
          Modifier
        },
      )
      .padding(contentPadding)

    Box(modifier = surfaceModifier, content = content)
  }
}

/**
 * Chunky tactile arcade button that depresses cleanly into its bottom lip when pressed.
 */
@Composable
fun ArcadeButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.primary,
  contentColor: Color = MaterialTheme.colorScheme.onPrimary,
  shadowColor: Color = LexiRushThemeTokens.arcade.shadowLip,
  borderColor: Color = LexiRushThemeTokens.arcade.inkBorder,
  shape: Shape = RoundedCornerShape(18.dp),
  shadowDepth: Dp = 4.dp,
  enabled: Boolean = true,
  minHeight: Dp = 52.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val activeColor = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
  val pressOffset by animateDpAsState(
    targetValue = if (enabled && isPressed) shadowDepth else 0.dp,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "arcade_btn_press",
  )

  Box(modifier = modifier.padding(bottom = shadowDepth)) {
    Box(
      modifier = Modifier
        .matchParentSize()
        .offset(y = shadowDepth)
        .background(if (enabled) shadowColor else borderColor.copy(alpha = 0.25f), shape),
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = minHeight)
        .offset(y = pressOffset)
        .clip(shape)
        .background(activeColor, shape)
        .border(2.dp, if (enabled) borderColor else borderColor.copy(alpha = 0.4f), shape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(color = contentColor.copy(alpha = 0.25f)),
          role = Role.Button,
          onClick = onClick,
        )
        .padding(contentPadding),
      contentAlignment = Alignment.Center,
    ) {
      content()
    }
  }
}

@Composable
fun TrackBadge(
  track: String,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  val bg = when (track.uppercase()) {
    "SAT" -> arcade.satBadge
    "GRE" -> arcade.greBadge
    "IELTS" -> arcade.ieltsBadge
    else -> MaterialTheme.colorScheme.primary
  }
  Surface(
    modifier = modifier,
    color = bg,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.5.dp, arcade.inkBorder),
  ) {
    Text(
      text = track.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = Color.White,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun trackAccentColor(track: String): Color = when (track.uppercase()) {
  "SAT" -> TrackSatColor
  "GRE" -> TrackGreColor
  "IELTS" -> TrackIeltsColor
  else -> MaterialTheme.colorScheme.primary
}

@Composable
fun StreakFlameBadge(
  streak: Int,
  multiplier: Int,
  modifier: Modifier = Modifier,
) {
  val active = streak >= 2
  val infinite = rememberInfiniteTransition(label = "flame_pulse")
  val pulse by infinite.animateFloat(
    initialValue = 1f,
    targetValue = if (streak >= 6) 1.14f else if (active) 1.07f else 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = if (streak >= 6) 360 else 580, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "flame_scale",
  )

  val badgeBg = when {
    multiplier >= 4 -> HotBerry
    multiplier >= 2 -> SunnyTangerine
    else -> MaterialTheme.colorScheme.surface
  }
  val contentTint = if (multiplier >= 2) Color.White else MaterialTheme.colorScheme.onSurface

  Surface(
    modifier = modifier.scale(if (active) pulse else 1f),
    shape = RoundedCornerShape(50),
    color = badgeBg,
    border = BorderStroke(2.dp, LexiRushThemeTokens.arcade.inkBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = null,
        tint = if (multiplier >= 2) LemonSpark else SunnyTangerine,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = "$streak",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = contentTint,
      )
      if (multiplier > 1) {
        Text(
          text = "×$multiplier",
          style = MaterialTheme.typography.labelSmall,
          color = LemonSpark,
        )
      }
    }
  }
}

/**
 * Subtle arcade polka-dot background canvas matching the Daylight or Neon Night theme.
 */
@Composable
fun DotGridBackground(
  modifier: Modifier = Modifier,
) {
  val bgColor = MaterialTheme.colorScheme.background
  val dotColor = if (LexiRushThemeTokens.arcade.isDark) {
    Color(0xFF282555).copy(alpha = 0.7f)
  } else {
    Color(0xFFE7DFCB).copy(alpha = 0.85f)
  }

  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(bgColor),
  ) {
    val spacing = 26.dp.toPx()
    val radius = 2.dp.toPx()
    var y = spacing * 0.5f
    var row = 0
    while (y < size.height + spacing) {
      var x = if (row % 2 == 0) spacing * 0.5f else spacing
      while (x < size.width + spacing) {
        drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
        x += spacing
      }
      y += spacing
      row++
    }
  }
}

private data class ConfettiParticle(
  val angle: Float,
  val speed: Float,
  val size: Float,
  val color: Color,
  val spin: Float,
  val isCircle: Boolean,
)

@Composable
fun ConfettiBurstOverlay(
  triggerKey: Int,
  modifier: Modifier = Modifier,
) {
  if (triggerKey <= 0) return

  val particles = remember(triggerKey) {
    val palette = listOf(LemonSpark, SunnyTangerine, MintPop, HotBerry, TrackSatColor, TrackGreColor)
    val rng = Random(triggerKey * 997)
    List(42) {
      ConfettiParticle(
        angle = rng.nextFloat() * (2f * Math.PI.toFloat()),
        speed = 260f + rng.nextFloat() * 520f,
        size = 7f + rng.nextFloat() * 9f,
        color = palette[rng.nextInt(palette.size)],
        spin = (rng.nextFloat() - 0.5f) * 540f,
        isCircle = rng.nextBoolean(),
      )
    }
  }

  var progress by remember(triggerKey) { mutableFloatStateOf(0f) }

  LaunchedEffect(triggerKey) {
    val startNanos = withFrameNanos { it }
    val durationNanos = 1_350_000_000L
    while (true) {
      val now = withFrameNanos { it }
      val p = ((now - startNanos).toFloat() / durationNanos).coerceIn(0f, 1f)
      progress = p
      if (p >= 1f) break
    }
  }

  if (progress >= 1f) return

  Canvas(modifier = modifier.fillMaxSize()) {
    val originX = size.width * 0.5f
    val originY = size.height * 0.34f
    val gravity = 640f * progress * progress
    val alpha = (1f - progress * progress).coerceIn(0f, 1f)

    particles.forEach { p ->
      val dist = p.speed * progress
      val x = originX + cos(p.angle) * dist
      val y = originY + sin(p.angle) * dist * 0.78f + gravity
      val c = p.color.copy(alpha = alpha)
      if (p.isCircle) {
        drawCircle(color = c, radius = p.size * 0.5f, center = Offset(x, y))
      } else {
        rotate(degrees = p.spin * progress, pivot = Offset(x, y)) {
          drawRect(
            color = c,
            topLeft = Offset(x - p.size * 0.5f, y - p.size * 0.3f),
            size = Size(p.size, p.size * 0.6f),
          )
        }
      }
    }
  }
}
