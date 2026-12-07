package io.github.japskiddin.sudoku.feature.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.japskiddin.sudoku.core.designsystem.theme.SudokuTheme
import io.github.japskiddin.sudoku.core.feature.utils.toStringRes
import io.github.japskiddin.sudoku.core.model.BoardCell
import io.github.japskiddin.sudoku.core.model.GameDifficulty
import io.github.japskiddin.sudoku.core.model.GameError
import io.github.japskiddin.sudoku.core.model.GameStatus
import io.github.japskiddin.sudoku.core.model.GameType
import io.github.japskiddin.sudoku.core.ui.component.BackHandler
import io.github.japskiddin.sudoku.core.ui.component.GameButton
import io.github.japskiddin.sudoku.core.ui.component.GameDialog
import io.github.japskiddin.sudoku.core.ui.component.LifecycleEventListener
import io.github.japskiddin.sudoku.core.ui.component.Loading
import io.github.japskiddin.sudoku.core.ui.resources.app_name
import io.github.japskiddin.sudoku.core.ui.resources.close
import io.github.japskiddin.sudoku.core.ui.resources.congratulations
import io.github.japskiddin.sudoku.core.ui.resources.current_actions
import io.github.japskiddin.sudoku.core.ui.resources.current_mistakes
import io.github.japskiddin.sudoku.core.ui.resources.game_menu
import io.github.japskiddin.sudoku.core.ui.resources.game_over
import io.github.japskiddin.sudoku.core.ui.resources.ic_close
import io.github.japskiddin.sudoku.core.ui.resources.level_creation
import io.github.japskiddin.sudoku.core.ui.resources.logo
import io.github.japskiddin.sudoku.core.ui.resources.play_time
import io.github.japskiddin.sudoku.core.ui.utils.PreviewSudoku
import io.github.japskiddin.sudoku.core.ui.utils.panelBackground
import io.github.japskiddin.sudoku.core.ui.utils.supportsKeepScreenOn
import io.github.japskiddin.sudoku.core.ui.utils.toFormattedTime
import io.github.japskiddin.sudoku.feature.game.ui.component.GameBoard
import io.github.japskiddin.sudoku.feature.game.ui.component.GameMenuContent
import io.github.japskiddin.sudoku.feature.game.ui.component.InfoPanel
import io.github.japskiddin.sudoku.feature.game.ui.component.InputPanel
import io.github.japskiddin.sudoku.feature.game.ui.component.ResetDialogContent
import io.github.japskiddin.sudoku.feature.game.ui.component.ToolPanel
import io.github.japskiddin.sudoku.feature.game.ui.logic.GameUiState
import io.github.japskiddin.sudoku.feature.game.ui.logic.GameViewModel
import io.github.japskiddin.sudoku.feature.game.ui.logic.PreferencesUiState
import io.github.japskiddin.sudoku.feature.game.ui.logic.UiAction
import io.github.japskiddin.sudoku.feature.game.ui.logic.UiState
import io.github.japskiddin.sudoku.feature.game.ui.resources.Res
import io.github.japskiddin.sudoku.feature.game.ui.resources.ic_game_menu
import io.github.japskiddin.sudoku.feature.game.ui.utils.ToolAction
import io.github.japskiddin.sudoku.feature.game.ui.utils.getSampleBoardForPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.github.japskiddin.sudoku.core.ui.resources.Res as CoreUiRes

private val BoardMaxSize = 600.dp
private val SidePanelSpacing = 12.dp

@Composable
public fun GameScreen() {
    GameScreen(viewModel = assistedMetroViewModel())
}

@Composable
private fun GameScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isMenuOpen = (state as? UiState.Game)?.isMenuOpen == true
    val dismissMenu = { viewModel.onAction(UiAction.DismissMenu) }

    BackHandler {
        if (isMenuOpen) dismissMenu() else viewModel.onAction(UiAction.Exit)
    }

    GameScreenContent(
        state = state,
        elapsedTime = viewModel.elapsedTime,
        onSelectBoardCell = { cell -> viewModel.onAction(UiAction.SelectBoardCell(cell)) },
        onInputCell = { value -> viewModel.onAction(UiAction.InputCell(value)) },
        onToolClick = { action ->
            val uiAction = when (action) {
                ToolAction.ERASER -> UiAction.EraseBoardCell
                ToolAction.NOTE -> UiAction.Note
                ToolAction.RESET -> UiAction.ResetBoard
                ToolAction.UNDO -> UiAction.Undo
                ToolAction.REDO -> UiAction.Redo
            }
            viewModel.onAction(uiAction)
        },
        onCloseGame = { viewModel.onAction(UiAction.Exit) },
        onMenuClick = { viewModel.onAction(UiAction.ShowMenu) },
    )

    GameDialog(
        showDialog = isMenuOpen,
        onDismiss = dismissMenu,
    ) {
        GameMenuContent(
            onContinue = dismissMenu,
            onSettings = { viewModel.onAction(UiAction.ShowSettings) },
            onExit = { viewModel.onAction(UiAction.Exit) },
        )
    }

    LifecycleEventListener { event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> viewModel.onAction(UiAction.ScreenResumed)
            Lifecycle.Event.ON_PAUSE -> viewModel.onAction(UiAction.ScreenPaused)
            else -> Unit
        }
    }
}

@Composable
private fun GameScreenContent(
    state: UiState,
    elapsedTime: StateFlow<Long>,
    onSelectBoardCell: (BoardCell) -> Unit,
    onInputCell: (Int) -> Unit,
    onToolClick: (ToolAction) -> Unit,
    onCloseGame: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val screenModifier = Modifier
        .fillMaxSize()
        .background(SudokuTheme.colors.primary)
    when (state) {
        is UiState.Game -> Game(
            state = state,
            elapsedTime = elapsedTime,
            onSelectCell = onSelectBoardCell,
            onInputCell = onInputCell,
            onToolClick = onToolClick,
            onMenuClick = onMenuClick,
            modifier = screenModifier
        )

        is UiState.Result -> Result(
            status = state.status,
            actions = state.actions,
            mistakes = state.mistakes,
            mistakesLimit = state.mistakesLimit,
            time = state.time,
            onClose = onCloseGame,
            modifier = screenModifier
        )

        is UiState.Loading -> Loading(
            modifier = screenModifier,
            resId = CoreUiRes.string.level_creation
        )

        is UiState.Error -> Error(
            errorCode = state.code,
            modifier = screenModifier,
            onClose = onCloseGame
        )
    }
}

@Composable
private fun Game(
    state: UiState.Game,
    elapsedTime: StateFlow<Long>,
    onSelectCell: (BoardCell) -> Unit,
    onInputCell: (Int) -> Unit,
    onToolClick: (ToolAction) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    val onToolSelected: (ToolAction) -> Unit = { action ->
        if (action == ToolAction.RESET) showResetDialog = true else onToolClick(action)
    }

    val shouldKeepScreenOn = supportsKeepScreenOn && state.preferencesState.isKeepScreenOn
    Column(
        modifier = modifier
            .then(if (shouldKeepScreenOn) Modifier.keepScreenOn() else Modifier)
            .pauseOnEscape(onMenuClick)
            .safeDrawingPadding()
            .padding(12.dp),
    ) {
        GameMenuButton(
            modifier = Modifier.align(Alignment.End),
            onMenuClick = onMenuClick,
        )
        Spacer(modifier = Modifier.height(6.dp))
        GameLayout(
            state = state,
            elapsedTime = elapsedTime,
            onSelectCell = onSelectCell,
            onInputCell = onInputCell,
            onToolClick = onToolSelected,
            modifier = Modifier.fillMaxSize(),
        )
    }

    GameDialog(
        showDialog = showResetDialog,
        onDismiss = { showResetDialog = false },
    ) {
        ResetDialogContent(
            onDismiss = { showResetDialog = false },
            onConfirm = {
                showResetDialog = false
                onToolClick(ToolAction.RESET)
            },
        )
    }
}

@Composable
private fun GameLayout(
    state: UiState.Game,
    elapsedTime: StateFlow<Long>,
    onSelectCell: (BoardCell) -> Unit,
    onInputCell: (Int) -> Unit,
    onToolClick: (ToolAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val sideBySide = maxWidth >= 520.dp && (maxWidth >= maxHeight || maxWidth >= 720.dp)
        if (sideBySide) {
            val panelWidth = (maxWidth * 0.42f).coerceIn(240.dp, 420.dp)
            SideBySideGame(
                gameState = state.gameState,
                preferencesState = state.preferencesState,
                elapsedTime = elapsedTime,
                boardSize = minOf(maxWidth - panelWidth - SidePanelSpacing, maxHeight, BoardMaxSize),
                panelWidth = panelWidth,
                onSelectCell = onSelectCell,
                onInputCell = onInputCell,
                onToolClick = onToolClick,
            )
        } else {
            StackedGame(
                gameState = state.gameState,
                preferencesState = state.preferencesState,
                elapsedTime = elapsedTime,
                scrollable = maxHeight < 460.dp,
                showToolLabels = maxWidth >= 300.dp && maxHeight >= 540.dp,
                onSelectCell = onSelectCell,
                onInputCell = onInputCell,
                onToolClick = onToolClick,
            )
        }
    }
}

@Composable
private fun SideBySideGame(
    gameState: GameUiState,
    preferencesState: PreferencesUiState,
    elapsedTime: StateFlow<Long>,
    boardSize: Dp,
    panelWidth: Dp,
    onSelectCell: (BoardCell) -> Unit,
    onInputCell: (Int) -> Unit,
    onToolClick: (ToolAction) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidePanelSpacing),
    ) {
        GameBoard(
            board = gameState.board,
            selectedCell = gameState.selectedCell,
            isErrorsHighlight = preferencesState.isHighlightErrorCells,
            isIdenticalNumbersHighlight = preferencesState.isHighlightSimilarCells,
            isPositionCells = preferencesState.isHighlightSelectedCell,
            modifier = Modifier.size(boardSize),
        ) { boardCell ->
            onSelectCell(boardCell)
        }
        Column(
            modifier = Modifier.width(panelWidth).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InfoPanel(
                type = gameState.type,
                difficulty = gameState.difficulty,
                actions = gameState.actions,
                mistakes = gameState.mistakes,
                elapsedTime = elapsedTime,
                isShowTimer = preferencesState.isShowTimer,
                isMistakesLimit = preferencesState.isMistakesLimit
            )
            InputPanel(
                board = gameState.board,
                showRemainingNumbers = preferencesState.isShowRemainingNumbers,
            ) { value ->
                onInputCell(value)
            }
            ToolPanel(
                showDescription = panelWidth >= 300.dp,
            ) { action ->
                onToolClick(action)
            }
        }
    }
}

@Composable
private fun StackedGame(
    gameState: GameUiState,
    preferencesState: PreferencesUiState,
    elapsedTime: StateFlow<Long>,
    scrollable: Boolean,
    showToolLabels: Boolean,
    onSelectCell: (BoardCell) -> Unit,
    onInputCell: (Int) -> Unit,
    onToolClick: (ToolAction) -> Unit,
) {
    val heightModifier = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier.fillMaxHeight()
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = BoardMaxSize).then(heightModifier),
    ) {
        InfoPanel(
            type = gameState.type,
            difficulty = gameState.difficulty,
            actions = gameState.actions,
            mistakes = gameState.mistakes,
            elapsedTime = elapsedTime,
            isShowTimer = preferencesState.isShowTimer,
            isMistakesLimit = preferencesState.isMistakesLimit
        )
        GameBoard(
            board = gameState.board,
            selectedCell = gameState.selectedCell,
            isErrorsHighlight = preferencesState.isHighlightErrorCells,
            isIdenticalNumbersHighlight = preferencesState.isHighlightSimilarCells,
            isPositionCells = preferencesState.isHighlightSelectedCell,
            modifier = (if (scrollable) Modifier else Modifier.weight(1f, fill = false))
                .padding(vertical = 6.dp),
        ) { boardCell ->
            onSelectCell(boardCell)
        }
        InputPanel(
            board = gameState.board,
            showRemainingNumbers = preferencesState.isShowRemainingNumbers,
        ) { value ->
            onInputCell(value)
        }
        Spacer(modifier = Modifier.height(6.dp))
        ToolPanel(showDescription = showToolLabels) { action ->
            onToolClick(action)
        }
    }
}

@Composable
private fun GameMenuButton(
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit,
) {
    Image(
        modifier = modifier
            .clip(CircleShape)
            .size(48.dp)
            .clickable(role = Role.Button, onClick = onMenuClick)
            .padding(6.dp),
        painter = painterResource(resource = Res.drawable.ic_game_menu),
        contentDescription = stringResource(resource = CoreUiRes.string.game_menu),
    )
}

@Composable
private fun Error(
    errorCode: GameError,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = stringResource(resource = errorCode.toStringRes())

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
                text = message,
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

@Suppress("LongMethod")
@Composable
private fun Result(
    status: GameStatus,
    actions: Int,
    mistakes: Int,
    mistakesLimit: Int,
    time: Long,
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
            Image(
                painter = painterResource(resource = CoreUiRes.drawable.logo),
                contentDescription = stringResource(resource = CoreUiRes.string.app_name),
                modifier = Modifier.size(80.dp)
            )
            BasicText(
                text = stringResource(
                    resource = if (status == GameStatus.COMPLETED) {
                        CoreUiRes.string.congratulations
                    } else {
                        CoreUiRes.string.game_over
                    }
                ),
                style = SudokuTheme.typography.panel.copy(
                    color = SudokuTheme.colors.primary,
                    textAlign = TextAlign.Center
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            BasicText(
                text = stringResource(
                    resource = CoreUiRes.string.current_actions,
                    actions,
                ),
                style = SudokuTheme.typography.dialog.copy(
                    color = SudokuTheme.colors.onDialog,
                    textAlign = TextAlign.Center
                ),
            )
            BasicText(
                text = stringResource(
                    resource = CoreUiRes.string.current_mistakes,
                    mistakes,
                    mistakesLimit,
                ),
                style = SudokuTheme.typography.dialog.copy(
                    color = SudokuTheme.colors.onDialog,
                    textAlign = TextAlign.Center
                ),
            )
            BasicText(
                text = stringResource(
                    resource = CoreUiRes.string.play_time,
                    time.toFormattedTime(),
                ),
                style = SudokuTheme.typography.dialog.copy(
                    color = SudokuTheme.colors.onDialog,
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
private fun GameContentPreview(
    @PreviewParameter(UiStateProvider::class) state: UiState,
) {
    SudokuTheme {
        GameScreenContent(
            state = state,
            elapsedTime = remember { MutableStateFlow(0L) },
            onSelectBoardCell = {},
            onInputCell = { _ -> },
            onToolClick = {},
            onCloseGame = {},
            onMenuClick = {},
        )
    }
}

private class UiStateProvider : PreviewParameterProvider<UiState> {
    private val gameState: GameUiState = GameUiState(
        board = getSampleBoardForPreview(),
        selectedCell = BoardCell(
            row = 3,
            col = 2,
            value = 3
        ),
        type = GameType.DEFAULT9X9,
        difficulty = GameDifficulty.INTERMEDIATE,
        actions = 0,
        mistakes = 0
    )

    override val values: Sequence<UiState>
        get() = sequenceOf(
            UiState.Game(gameState = gameState),
            UiState.Loading,
            UiState.Error(code = GameError.BOARD_NOT_FOUND),
            UiState.Result(
                actions = 2,
                mistakes = 1,
                mistakesLimit = 12,
                time = 100001L,
                status = GameStatus.COMPLETED
            ),
        )
}
