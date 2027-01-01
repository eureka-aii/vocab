package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VocabularyWordEntity
import com.example.data.model.ExamTrack
import com.example.data.model.MasteryLevel
import com.example.data.model.WordFilter
import com.example.ui.components.ArcadeCard
import com.example.ui.components.TrackBadge
import com.example.ui.components.trackAccentColor
import com.example.ui.theme.HotBerry
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.theme.MintPop
import com.example.ui.theme.SunnyTangerine
import com.example.ui.viewmodel.LibraryUiState

@Composable
fun WordBankScreen(
  state: LibraryUiState,
  onQueryChange: (String) -> Unit,
  onTrackFilterChange: (ExamTrack) -> Unit,
  onStatusFilterChange: (WordFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  val arcade = LexiRushThemeTokens.arcade
  var expandedWordId by remember { mutableStateOf<Int?>(null) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.words_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, arcade.inkBorder),
          ) {
            Text(
              text = "${state.words.size} words",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Search Bar
      item {
        OutlinedTextField(
          value = state.query,
          onValueChange = onQueryChange,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("words_search_input"),
          singleLine = true,
          shape = RoundedCornerShape(18.dp),
          placeholder = {
            Text(
              text = stringResource(R.string.words_search_hint),
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          trailingIcon = {
            if (state.query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                )
              }
            }
          },
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = arcade.inkBorder,
          ),
        )
      }

      // Track Filter Chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(ExamTrack.entries) { track ->
            val selected = state.trackFilter == track
            FilterPill(
              label = track.label,
              selected = selected,
              selectedColor = trackAccentColor(track.dbKey),
              onClick = { onTrackFilterChange(track) },
            )
          }
        }
      }

      // Status Filter Chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val itemsList = listOf(
            WordFilter.ALL to R.string.words_filter_all,
            WordFilter.MASTERED to R.string.words_filter_mastered,
            WordFilter.LEARNING to R.string.words_filter_learning,
            WordFilter.NEEDS_REVIEW to R.string.words_filter_review,
          )
          items(itemsList) { (filter, labelRes) ->
            val selected = state.statusFilter == filter
            val activeBg = when (filter) {
              WordFilter.MASTERED -> MintPop
              WordFilter.LEARNING -> SunnyTangerine
              WordFilter.NEEDS_REVIEW -> HotBerry
              WordFilter.ALL -> MaterialTheme.colorScheme.primary
            }
            FilterPill(
              label = stringResource(labelRes),
              selected = selected,
              selectedColor = activeBg,
              onClick = { onStatusFilterChange(filter) },
            )
          }
        }
      }

      if (state.words.isEmpty()) {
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
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
              )
              Text(
                text = stringResource(R.string.words_empty),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.words_empty_tip),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(state.words, key = { it.id }) { word ->
          WordBankItemCard(
            word = word,
            expanded = expandedWordId == word.id,
            onToggle = {
              expandedWordId = if (expandedWordId == word.id) null else word.id
            },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }
}

@Composable
private fun FilterPill(
  label: String,
  selected: Boolean,
  selectedColor: Color,
  onClick: () -> Unit,
) {
  val arcade = LexiRushThemeTokens.arcade
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .heightIn(min = 42.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(if (selected) selectedColor else MaterialTheme.colorScheme.surface)
      .border(1.5.dp, arcade.inkBorder, RoundedCornerShape(14.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun WordBankItemCard(
  word: VocabularyWordEntity,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  val arcade = LexiRushThemeTokens.arcade
  ArcadeCard(
    cornerRadius = 18.dp,
    shadowOffset = 3.dp,
    onClick = onToggle,
    contentPadding = PaddingValues(14.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = word.word.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = word.partOfSpeech,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (word.masteryLevel == MasteryLevel.MASTERED) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MintPop,
              modifier = Modifier.size(18.dp),
            )
          } else if (word.needsReview) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = arcade.wrongContainer,
              border = BorderStroke(1.dp, HotBerry),
            ) {
              Text(
                text = "Review",
                style = MaterialTheme.typography.labelSmall,
                color = arcade.wrongContent,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
          TrackBadge(track = word.examTrack)
          Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = stringResource(R.string.cd_expand_word),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Text(
        text = word.definition,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = word.phonetic,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.words_synonym_label).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MintPop,
              )
              Text(
                text = word.synonym.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.words_antonym_label).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = HotBerry,
              )
              Text(
                text = word.antonym.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.words_example_label).uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "\"${word.exampleSentence}\"",
              style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          if (word.timesSeen > 0) {
            Text(
              text = "Seen ${word.timesSeen}×  •  ${word.accuracyPercent}% accuracy",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
