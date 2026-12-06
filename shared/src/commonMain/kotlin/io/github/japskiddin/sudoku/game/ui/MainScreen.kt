package io.github.japskiddin.sudoku.game.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.japskiddin.sudoku.feature.about.ui.AboutScreen
import io.github.japskiddin.sudoku.feature.game.ui.GameScreen
import io.github.japskiddin.sudoku.feature.history.ui.HistoryScreen
import io.github.japskiddin.sudoku.feature.home.ui.HomeScreen
import io.github.japskiddin.sudoku.feature.onboarding.ui.OnboardingScreen
import io.github.japskiddin.sudoku.feature.settings.ui.SettingsScreen
import io.github.japskiddin.sudoku.game.ui.navigation.NavHost
import io.github.japskiddin.sudoku.game.ui.navigation.NavigationEffect
import io.github.japskiddin.sudoku.game.ui.navigation.composable
import io.github.japskiddin.sudoku.navigation.Destination

@Composable
public fun MainScreen(
    modifier: Modifier = Modifier,
    onRateApp: (() -> Boolean)? = null,
    onShareApp: (() -> Unit)? = null,
) {
    MainNavigation(onRateApp = onRateApp, onShareApp = onShareApp, modifier = modifier)
}

@Composable
private fun MainNavigation(
    onRateApp: (() -> Boolean)?,
    onShareApp: (() -> Unit)?,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = metroViewModel(),
) {
    val navController = rememberNavController()

    NavigationEffect(
        navigationChannel = viewModel.navigationChannel,
        navHostController = navController
    )

    NavHost(
        navController = navController,
        startDestination = Destination.Onboarding,
        modifier = modifier.fillMaxSize(),
    ) {
        composable(destination = Destination.Onboarding) { OnboardingScreen() }
        composable(destination = Destination.Home) { HomeScreen() }
        composable(destination = Destination.Game) { GameScreen() }
        composable(destination = Destination.Settings) { SettingsScreen() }
        composable(destination = Destination.About) {
            AboutScreen(onRateApp = onRateApp, onShareApp = onShareApp)
        }
        composable(destination = Destination.History) { HistoryScreen() }
    }
}
