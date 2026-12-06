package io.github.japskiddin.sudoku.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.japskiddin.sudoku.core.designsystem.theme.SudokuTheme
import io.github.japskiddin.sudoku.core.feature.utils.toStringRes
import io.github.japskiddin.sudoku.core.model.GameError
import io.github.japskiddin.sudoku.core.model.GameMode
import io.github.japskiddin.sudoku.core.ui.component.GameButton
import io.github.japskiddin.sudoku.core.ui.component.GameDialog
import io.github.japskiddin.sudoku.core.ui.component.Loading
import io.github.japskiddin.sudoku.core.ui.component.OutlineText
import io.github.japskiddin.sudoku.core.ui.resources.about
import io.github.japskiddin.sudoku.core.ui.resources.app_name
import io.github.japskiddin.sudoku.core.ui.resources.close
import io.github.japskiddin.sudoku.core.ui.resources.continue_game
import io.github.japskiddin.sudoku.core.ui.resources.history
import io.github.japskiddin.sudoku.core.ui.resources.ic_close
import io.github.japskiddin.sudoku.core.ui.resources.ic_continue
import io.github.japskiddin.sudoku.core.ui.resources.ic_settings
import io.github.japskiddin.sudoku.core.ui.resources.ic_start
import io.github.japskiddin.sudoku.core.ui.resources.preparing_game_please_wait
import io.github.japskiddin.sudoku.core.ui.resources.settings
import io.github.japskiddin.sudoku.core.ui.resources.start_game
import io.github.japskiddin.sudoku.core.ui.utils.LocalAppVersion
import io.github.japskiddin.sudoku.core.ui.utils.PreviewSudoku
import io.github.japskiddin.sudoku.core.ui.utils.panelBackground
import io.github.japskiddin.sudoku.feature.home.ui.components.ContinueDialogContent
import io.github.japskiddin.sudoku.feature.home.ui.components.DifficultyDialogContent
import io.github.japskiddin.sudoku.feature.home.ui.logic.HomeViewModel
import io.github.japskiddin.sudoku.feature.home.ui.logic.UiAction
import io.github.japskiddin.sudoku.feature.home.ui.logic.UiState
import io.github.japskiddin.sudoku.feature.home.ui.resources.Res
import io.github.japskiddin.sudoku.feature.home.ui.resources.home_background
import io.github.japskiddin.sudoku.feature.home.ui.resources.ic_about
import io.github.japskiddin.sudoku.feature.home.ui.resources.ic_history
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.github.japskiddin.sudoku.core.ui.resources.Res as CoreUiRes

@Composable
public fun HomeScreen() {
    HomeScreen(viewModel = metroViewModel())
}

@Composable
private fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        state = state,
        currentYear = viewModel.currentYear,
        onContinueButtonClick = { viewModel.onAction(UiAction.ContinueGame) },
        onSettingsButtonClick = { viewModel.onAction(UiAction.ShowSettings) },
        onHistoryButtonClick = { viewModel.onAction(UiAction.ShowHistory) },
        onAboutButtonClick = { viewModel.onAction(UiAction.ShowAbout) },
        onPrepareGame = { mode ->
            viewModel.onAction(
                UiAction.PrepareNewGame(mode)
            )
        },
        onErrorClose = { viewModel.onAction(UiAction.CloseError) }
    )
}

@Suppress("LongParameterList")
@Composable
private fun HomeScreenContent(
    state: UiState,
    currentYear: String,
    onContinueButtonClick: () -> Unit,
    onHistoryButtonClick: () -> Unit,
    onSettingsButtonClick: () -> Unit,
    onAboutButtonClick: () -> Unit,
    onPrepareGame: (GameMode) -> Unit,
    onErrorClose: () -> Unit,
) {
    val screenModifier = Modifier.fillMaxSize()

    when (state) {
        is UiState.Menu -> Menu(
            modifier = screenModifier,
            currentYear = currentYear,
            isShowContinueButton = state.isShowContinueButton,
            gameMode = state.gameMode,
            onPrepareGame = onPrepareGame,
            onContinueButtonClick = onContinueButtonClick,
            onHistoryButtonClick = onHistoryButtonClick,
            onSettingsButtonClick = onSettingsButtonClick,
            onAboutButtonClick = onAboutButtonClick
        )

        is UiState.Error -> Error(
            modifier = screenModifier,
            errorCode = state.code,
            onClose = onErrorClose
        )

        is UiState.Loading -> Loading(
            modifier = screenModifier,
            resId = CoreUiRes.string.preparing_game_please_wait
        )
    }
}

@Suppress("LongParameterList", "LongMethod")
@Composable
private fun Menu(
    gameMode: GameMode,
    currentYear: String,
    isShowContinueButton: Boolean,
    onContinueButtonClick: () -> Unit,
    onSettingsButtonClick: () -> Unit,
    onHistoryButtonClick: () -> Unit,
    onAboutButtonClick: () -> Unit,
    onPrepareGame: (GameMode) -> Unit,
    modifier: Modifier = Modifier,
    screenWidthPercent: Float = .8f,
) {
    var showContinueDialog by rememberSaveable { mutableStateOf(false) }
    var showDifficultyDialog by rememberSaveable { mutableStateOf(false) }

    if (showContinueDialog) {
        GameDialog(
            showDialog = showContinueDialog,
            onDismiss = { showContinueDialog = false }
        ) {
            ContinueDialogContent(
                onConfirm = {
                    showContinueDialog = false
                    showDifficultyDialog = true
                }
            )
        }
    }

    if (showDifficultyDialog) {
        GameDialog(
            showDialog = showDifficultyDialog,
            onDismiss = { showDifficultyDialog = false }
        ) {
            DifficultyDialogContent(
                gameMode = gameMode,
                onConfirm = { mode ->
                    showDifficultyDialog = false
                    onPrepareGame(mode)
                }
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .then(modifier)
            .paint(
                painter = painterResource(resource = Res.drawable.home_background),
                contentScale = ContentScale.Crop
            )
            .safeDrawingPadding()
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        val sideBySide = maxWidth >= 540.dp && (maxWidth >= maxHeight || maxWidth >= 640.dp)
        Column(
            modifier = Modifier
                .widthIn(max = if (sideBySide) 880.dp else 460.dp)
                .fillMaxWidth(screenWidthPercent)
        ) {
            val menuModifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .wrapContentHeight()
            val onStartButtonClick: () -> Unit = {
                if (isShowContinueButton) {
                    showContinueDialog = true
                } else {
                    showDifficultyDialog = true
                }
            }

            if (sideBySide) {
                MenuLandscape(
                    modifier = menuModifier,
                    isShowContinueButton = isShowContinueButton,
                    onStartButtonClick = onStartButtonClick,
                    onContinueButtonClick = onContinueButtonClick,
                    onSettingsButtonClick = onSettingsButtonClick,
                    onHistoryButtonClick = onHistoryButtonClick,
                    onAboutButtonClick = onAboutButtonClick
                )
            } else {
                MenuPortrait(
                    modifier = menuModifier,
                    isShowContinueButton = isShowContinueButton,
                    onStartButtonClick = onStartButtonClick,
                    onContinueButtonClick = onContinueButtonClick,
                    onSettingsButtonClick = onSettingsButtonClick,
                    onHistoryButtonClick = onHistoryButtonClick,
                    onAboutButtonClick = onAboutButtonClick
                )
            }

            val versionName = LocalAppVersion.current
            OutlineText(
                text = versionName,
                textStyle = SudokuTheme.typography.info,
                fillColor = Color.White,
                outlineColor = Color.Black
            )
            OutlineText(
                text = currentYear,
                textStyle = SudokuTheme.typography.info,
                fillColor = Color.White,
                outlineColor = Color.Black
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun MenuLandscape(
    isShowContinueButton: Boolean,
    onStartButtonClick: () -> Unit,
    onContinueButtonClick: () -> Unit,
    onSettingsButtonClick: () -> Unit,
    onHistoryButtonClick: () -> Unit,
    onAboutButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
        ) {
            OutlineText(
                text = stringResource(resource = CoreUiRes.string.app_name),
                textStyle = SudokuTheme.typography.appTitle,
                fillColor = Color.White,
                outlineColor = Color.Black,
                outlineWidth = 6.dp
            )
            if (isShowContinueButton) {
                Spacer(modifier = Modifier.height(12.dp))
                GameButton(
                    icon = painterResource(resource = CoreUiRes.drawable.ic_continue),
                    text = stringResource(resource = CoreUiRes.string.continue_game)
                ) { onContinueButtonClick() }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
        ) {
            GameButton(
                icon = painterResource(resource = CoreUiRes.drawable.ic_start),
                text = stringResource(resource = CoreUiRes.string.start_game)
            ) { onStartButtonClick() }
            Spacer(modifier = Modifier.height(12.dp))
            GameButton(
                icon = painterResource(resource = Res.drawable.ic_history),
                text = stringResource(resource = CoreUiRes.string.history)
            ) { onHistoryButtonClick() }
            Spacer(modifier = Modifier.height(12.dp))
            GameButton(
                icon = painterResource(resource = CoreUiRes.drawable.ic_settings),
                text = stringResource(resource = CoreUiRes.string.settings)
            ) { onSettingsButtonClick() }
            Spacer(modifier = Modifier.height(12.dp))
            GameButton(
                icon = painterResource(resource = Res.drawable.ic_about),
                text = stringResource(resource = CoreUiRes.string.about),
                onClick = onAboutButtonClick
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun MenuPortrait(
    isShowContinueButton: Boolean,
    onStartButtonClick: () -> Unit,
    onContinueButtonClick: () -> Unit,
    onSettingsButtonClick: () -> Unit,
    onHistoryButtonClick: () -> Unit,
    onAboutButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        OutlineText(
            text = stringResource(resource = CoreUiRes.string.app_name),
            textStyle = SudokuTheme.typography.appTitle,
            fillColor = Color.White,
            outlineColor = Color.Black,
            outlineWidth = 4.dp
        )
        Spacer(modifier = Modifier.height(36.dp))
        if (isShowContinueButton) {
            GameButton(
                icon = painterResource(resource = CoreUiRes.drawable.ic_continue),
                text = stringResource(resource = CoreUiRes.string.continue_game)
            ) { onContinueButtonClick() }
            Spacer(modifier = Modifier.height(36.dp))
        }
        GameButton(
            icon = painterResource(resource = CoreUiRes.drawable.ic_start),
            text = stringResource(resource = CoreUiRes.string.start_game)
        ) { onStartButtonClick() }
        Spacer(modifier = Modifier.height(12.dp))
        GameButton(
            icon = painterResource(resource = Res.drawable.ic_history),
            text = stringResource(resource = CoreUiRes.string.history)
        ) { onHistoryButtonClick() }
        Spacer(modifier = Modifier.height(12.dp))
        GameButton(
            icon = painterResource(resource = CoreUiRes.drawable.ic_settings),
            text = stringResource(resource = CoreUiRes.string.settings)
        ) { onSettingsButtonClick() }
        Spacer(modifier = Modifier.height(12.dp))
        GameButton(
            icon = painterResource(resource = Res.drawable.ic_about),
            text = stringResource(resource = CoreUiRes.string.about),
            onClick = onAboutButtonClick
        )
    }
}

@Composable
private fun Error(
    errorCode: GameError,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .then(modifier)
            .background(SudokuTheme.colors.primary)
            .safeDrawingPadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.panelBackground()
        ) {
            BasicText(
                text = stringResource(resource = errorCode.toStringRes()),
                style = SudokuTheme.typography.panel.copy(
                    color = SudokuTheme.colors.primary,
                    textAlign = TextAlign.Center
                ),
            )
            Spacer(modifier = Modifier.height(24.dp))
            GameButton(
                icon = painterResource(resource = CoreUiRes.drawable.ic_close),
                text = stringResource(resource = CoreUiRes.string.close)
            ) { onClose() }
        }
    }
}

@PreviewSudoku
@Composable
private fun HomeContentPreview(
    @PreviewParameter(HomeStateProvider::class) state: UiState
) {
    SudokuTheme {
        HomeScreenContent(
            state = state,
            currentYear = "2024",
            onContinueButtonClick = {},
            onHistoryButtonClick = {},
            onSettingsButtonClick = {},
            onAboutButtonClick = {},
            onPrepareGame = { _ -> },
            onErrorClose = {}
        )
    }
}

private class HomeStateProvider : PreviewParameterProvider<UiState> {
    override val values: Sequence<UiState>
        get() = sequenceOf(
            UiState.Menu(),
            UiState.Loading,
            UiState.Error(code = GameError.SUDOKU_NOT_GENERATED)
        )
}
