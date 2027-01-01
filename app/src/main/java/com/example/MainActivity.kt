package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DotGridBackground
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WordBankScreen
import com.example.ui.theme.LexiRushTheme
import com.example.ui.theme.LexiRushThemeTokens
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.LexiRushViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      LexiRushApp()
    }
  }
}

private data class NavTabItem(
  val destination: AppDestination,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val BottomNavTabs = listOf(
  NavTabItem(
    destination = AppDestination.HOME,
    labelRes = R.string.nav_play,
    selectedIcon = Icons.Rounded.SportsEsports,
    unselectedIcon = Icons.Outlined.SportsEsports,
    testTag = "nav_tab_play",
  ),
  NavTabItem(
    destination = AppDestination.WORDS,
    labelRes = R.string.nav_words,
    selectedIcon = Icons.Rounded.MenuBook,
    unselectedIcon = Icons.Outlined.MenuBook,
    testTag = "nav_tab_words",
  ),
  NavTabItem(
    destination = AppDestination.STATS,
    labelRes = R.string.nav_stats,
    selectedIcon = Icons.Rounded.BarChart,
    unselectedIcon = Icons.Outlined.BarChart,
    testTag = "nav_tab_stats",
  ),
  NavTabItem(
    destination = AppDestination.SETTINGS,
    labelRes = R.string.nav_settings,
    selectedIcon = Icons.Rounded.Settings,
    unselectedIcon = Icons.Outlined.Settings,
    testTag = "nav_tab_settings",
  ),
)

@Composable
fun LexiRushApp(
  viewModel: LexiRushViewModel = viewModel(),
) {
  val destination by viewModel.destination.collectAsStateWithLifecycle()
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val stats by viewModel.statsState.collectAsStateWithLifecycle()
  val library by viewModel.libraryState.collectAsStateWithLifecycle()
  val quiz by viewModel.quizState.collectAsStateWithLifecycle()

  LexiRushTheme(darkTheme = settings.darkMode) {
    val showBottomBar = destination != AppDestination.QUIZ && destination != AppDestination.RESULTS
    val borderColor = LexiRushThemeTokens.arcade.inkBorder

    BackHandler(enabled = destination != AppDestination.HOME) {
      viewModel.handleBackPress()
    }

    Box(modifier = Modifier.fillMaxSize()) {
      DotGridBackground()

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (showBottomBar) {
            NavigationBar(
              windowInsets = WindowInsets.navigationBars,
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 0.dp,
              modifier = Modifier.drawBehind {
                drawLine(
                  color = borderColor,
                  start = Offset(0f, 0f),
                  end = Offset(size.width, 0f),
                  strokeWidth = 2.dp.toPx(),
                )
              },
            ) {
              BottomNavTabs.forEach { tab ->
                val selected = destination == tab.destination
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.navigateTo(tab.destination) },
                  modifier = Modifier.testTag(tab.testTag),
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(tab.labelRes),
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Crossfade(
          targetState = destination,
          animationSpec = tween(durationMillis = 180),
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          label = "screen_crossfade",
        ) { current ->
          when (current) {
            AppDestination.HOME -> HomeScreen(
              selectedTrack = settings.selectedTrack,
              stats = stats,
              onSelectTrack = viewModel::selectExamTrack,
              onStartMode = { mode -> viewModel.startGame(mode, settings.selectedTrack) },
            )

            AppDestination.QUIZ -> QuizScreen(
              state = quiz,
              hapticsEnabled = settings.hapticsEnabled,
              isLastQuestionPending = viewModel.isLastQuestionPendingResults(),
              onSelectChoice = viewModel::submitAnswer,
              onNext = viewModel::advanceToNext,
              onPauseToggle = viewModel::togglePause,
              onExit = viewModel::exitQuizToHome,
            )

            AppDestination.RESULTS -> {
              val summary = quiz.summary
              if (summary != null) {
                ResultsScreen(
                  summary = summary,
                  confettiTrigger = quiz.confettiTrigger,
                  onPlayAgain = { viewModel.startGame(summary.mode, summary.track) },
                  onDrillMissed = viewModel::drillMissedFromResults,
                  onBackHome = viewModel::exitQuizToHome,
                )
              }
            }

            AppDestination.WORDS -> WordBankScreen(
              state = library,
              onQueryChange = viewModel::updateLibraryQuery,
              onTrackFilterChange = viewModel::updateLibraryTrack,
              onStatusFilterChange = viewModel::updateLibraryFilter,
            )

            AppDestination.STATS -> StatsScreen(stats = stats)

            AppDestination.SETTINGS -> SettingsScreen(
              settings = settings,
              onTimerPaceChange = viewModel::setTimerPace,
              onHapticsChange = viewModel::setHapticsEnabled,
              onSoundChange = viewModel::setSoundEnabled,
              onAutoAdvanceChange = viewModel::setAutoAdvance,
              onDarkModeChange = viewModel::setDarkMode,
              onResetProgress = viewModel::resetAllProgress,
            )
          }
        }
      }
    }
  }
}
