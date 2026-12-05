package io.github.japskiddin.sudoku.feature.game.ui.logic

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import io.github.japskiddin.sudoku.core.common.BoardNotFoundException
import io.github.japskiddin.sudoku.core.common.SudokuNotGeneratedException
import io.github.japskiddin.sudoku.core.domain.SavedGameRepository
import io.github.japskiddin.sudoku.core.domain.SettingsRepository
import io.github.japskiddin.sudoku.core.feature.utils.toGameError
import io.github.japskiddin.sudoku.core.game.utils.isSudokuFilled
import io.github.japskiddin.sudoku.core.game.utils.isValidCell
import io.github.japskiddin.sudoku.core.game.utils.isValidCellDynamic
import io.github.japskiddin.sudoku.core.model.Board
import io.github.japskiddin.sudoku.core.model.BoardCell
import io.github.japskiddin.sudoku.core.model.BoardList
import io.github.japskiddin.sudoku.core.model.GameError
import io.github.japskiddin.sudoku.core.model.GameStatus
import io.github.japskiddin.sudoku.core.model.MistakesMethod
import io.github.japskiddin.sudoku.core.model.convertToString
import io.github.japskiddin.sudoku.core.model.initiate
import io.github.japskiddin.sudoku.core.model.isEmpty
import io.github.japskiddin.sudoku.core.model.toBoardList
import io.github.japskiddin.sudoku.feature.game.domain.usecase.AddToHistoryUseCase
import io.github.japskiddin.sudoku.feature.game.domain.usecase.CheckGameStatusUseCase
import io.github.japskiddin.sudoku.feature.game.domain.usecase.GetBoardUseCase
import io.github.japskiddin.sudoku.feature.game.domain.usecase.RestoreGameUseCase
import io.github.japskiddin.sudoku.feature.game.domain.usecase.SaveGameUseCase
import io.github.japskiddin.sudoku.feature.game.domain.usecase.SolveBoardUseCase
import io.github.japskiddin.sudoku.feature.game.ui.logic.utils.combine
import io.github.japskiddin.sudoku.feature.game.ui.logic.utils.copyBoard
import io.github.japskiddin.sudoku.feature.game.ui.logic.utils.toGameState
import io.github.japskiddin.sudoku.feature.game.ui.logic.utils.toGameUiState
import io.github.japskiddin.sudoku.navigation.AppNavigator
import io.github.japskiddin.sudoku.navigation.Destination
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.milliseconds

@Suppress("TooManyFunctions", "LongParameterList")
@AssistedInject
public class GameViewModel(
    private val appNavigator: AppNavigator,
    @Assisted private val savedStateHandle: SavedStateHandle,
    settingsRepository: SettingsRepository,
    private val savedGameRepository: SavedGameRepository,
    private val getBoardUseCase: GetBoardUseCase,
    private val saveGameUseCase: SaveGameUseCase,
    private val restoreGameUseCase: RestoreGameUseCase,
    private val solveBoardUseCase: SolveBoardUseCase,
    private val checkGameStatusUseCase: CheckGameStatusUseCase,
    private val addToHistoryUseCase: AddToHistoryUseCase,
) : ViewModel() {
    private lateinit var gameHistoryManager: GameHistoryManager

    private val preferencesUiState: StateFlow<PreferencesUiState> = combine(
        settingsRepository.isMistakesLimit(),
        settingsRepository.isShowTimer(),
        settingsRepository.isResetTimer(),
        settingsRepository.isHighlightErrorCells(),
        settingsRepository.isHighlightSimilarCells(),
        settingsRepository.isHighlightSelectedCell(),
        settingsRepository.isKeepScreenOn(),
        settingsRepository.isShowRemainingNumbers(),
    ) {
            isMistakesLimit,
            isShowTimer,
            isResetTimer,
            isHighlightErrorCells,
            isHighlightSimilarCells,
            isHighlightSelectedCell,
            isKeepScreenOn,
            isShowRemainingNumbers,
        ->
        PreferencesUiState(
            isMistakesLimit = isMistakesLimit,
            isShowTimer = isShowTimer,
            isResetTimer = isResetTimer,
            isHighlightErrorCells = isHighlightErrorCells,
            isHighlightSimilarCells = isHighlightSimilarCells,
            isHighlightSelectedCell = isHighlightSelectedCell,
            isKeepScreenOn = isKeepScreenOn,
            isShowRemainingNumbers = isShowRemainingNumbers,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PreferencesUiState.Initial
    )
    private val gameState = MutableStateFlow(GameState.Initial)

    private val progressMutex = Mutex()
    private var timerJob: Job? = null
    private var isScreenResumed = false
    private var isExiting = false
    private var boardUid: Long = -1L

    public val elapsedTime: StateFlow<Long> = gameState
        .map { it.time }
        .stateIn(viewModelScope, SharingStarted.Eagerly, gameState.value.time)

    // The timer text observes elapsedTime. Results still use the final time from GameState.
    private val screenGameState = gameState
        .map { state ->
            if (state.status == GameState.Status.PLAYING && state.time != 0L) state.copy(time = 0L) else state
        }
        .distinctUntilChanged()

    public val uiState: StateFlow<UiState> = combine(
        screenGameState,
        preferencesUiState
    ) { gameState, preferencesUiState ->
        when {
            gameState.error != GameError.NONE -> UiState.Error(gameState.error)

            gameState.status == GameState.Status.LOADING -> UiState.Loading

            gameState.status == GameState.Status.COMPLETED -> UiState.Result(
                actions = gameState.actions,
                mistakes = gameState.mistakes,
                mistakesLimit = gameState.difficulty.mistakesLimit,
                time = gameState.time,
                status = GameStatus.COMPLETED
            )

            gameState.status == GameState.Status.FAILED -> UiState.Result(
                actions = gameState.actions,
                mistakes = gameState.mistakes,
                mistakesLimit = gameState.difficulty.mistakesLimit,
                time = gameState.time,
                status = GameStatus.FAILED
            )

            else -> UiState.Game(
                gameState = gameState.toGameUiState(),
                preferencesState = preferencesUiState,
                isMenuOpen = gameState.isMenuOpen,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Initial
    )

    init {
        generateGameLevel()
    }

    public fun onAction(action: UiAction) {
        when (action) {
            is UiAction.InputCell -> inputValueToCell(action.value)
            is UiAction.SelectBoardCell -> selectBoardCell(action.cell)
            is UiAction.EraseBoardCell -> inputValueToCell(0)
            is UiAction.ResetBoard -> resetBoard()
            is UiAction.Undo -> undoBoardHistory()
            is UiAction.Redo -> redoBoardHistory()
            is UiAction.Note -> notesBoard()
            is UiAction.ScreenResumed -> onScreenResumed()
            is UiAction.ScreenPaused -> onScreenPaused()
            is UiAction.ShowMenu -> showMenu()
            is UiAction.DismissMenu -> dismissMenu()
            is UiAction.ShowSettings -> showSettings()
            is UiAction.Exit -> exitGame()
        }
    }

    @Suppress("LongMethod")
    private fun generateGameLevel() {
        gameState.update { it.copy(status = GameState.Status.LOADING) }

        boardUid = (savedStateHandle.get<String>(Destination.KEY_BOARD_UID) ?: Board.ID_EMPTY.toString()).toLong()
        if (boardUid == Board.ID_EMPTY) {
            gameState.update { it.copy(error = GameError.BOARD_NOT_FOUND) }
            return
        }

        viewModelScope.launch {
            val boardEntity = try {
                getBoardUseCase.invoke(boardUid)
            } catch (ex: BoardNotFoundException) {
                gameState.update { it.copy(error = ex.toGameError()) }
                return@launch
            }

            val boardType = boardEntity.type
            val boardDifficulty = boardEntity.difficulty
            val board = boardEntity.board

            val initialBoard: BoardList = board
                .toBoardList(boardType)
                .apply {
                    initiate()
                }

            val solvedBoard = if (boardEntity.solvedBoard.isSudokuFilled()) {
                boardEntity.solvedBoard.toBoardList(boardType)
            } else {
                try {
                    solveBoardUseCase.invoke(board, boardType, initialBoard)
                } catch (e: SudokuNotGeneratedException) {
                    gameState.update { it.copy(error = e.toGameError()) }
                    return@launch
                }
            }

            val savedGame = savedGameRepository.get(boardUid)
            if (savedGame != null) {
                val savedBoard = savedGame.board.toBoardList(boardType)
                val restoredBoard = restoreGameUseCase.invoke(
                    savedBoard,
                    boardType,
                    initialBoard,
                    solvedBoard
                )
                gameState.update {
                    it.copy(
                        board = restoredBoard,
                        actions = savedGame.actions,
                        mistakes = savedGame.mistakes,
                        time = savedGame.time
                    )
                }
            } else {
                gameState.update { it.copy(board = initialBoard) }
            }

            gameState.update {
                it.copy(
                    status = GameState.Status.PLAYING,
                    type = boardType,
                    difficulty = boardDifficulty,
                    initialBoard = initialBoard,
                    solvedBoard = solvedBoard
                )
            }

            saveGame()
            gameHistoryManager = GameHistoryManager(gameState.value.toGameHistory())
            updateTimer()
        }
    }

    private fun updateTimer() {
        val state = gameState.value
        val isPaused = !isScreenResumed || state.isMenuOpen
        if (isPaused || state.status != GameState.Status.PLAYING || isExiting) {
            stopTimer()
            return
        }
        if (timerJob != null) return

        timerJob = viewModelScope.launch {
            while (true) {
                delay(TIMER_DELAY.milliseconds)
                gameState.update { it.copy(time = it.time + 1) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun inputValueToCell(value: Int, mistakesMethod: MistakesMethod = MistakesMethod.CLASSIC) {
        if (gameState.value.selectedCell.isEmpty()) return

        gameState.update { state ->
            val selectedCell = state.selectedCell.copy()
            val newBoard = copyBoard(state.board)
            val cell = newBoard[selectedCell.row][selectedCell.col]
            if (cell.isLocked) return
            cell.value = value
            selectedCell.value = value

            if (value == 0) {
                cell.isError = false
                selectedCell.isError = false
            } else {
                when (mistakesMethod) {
                    MistakesMethod.MODERN -> {
                        newBoard[cell.row][cell.col].isError =
                            !isValidCellDynamic(newBoard, newBoard[cell.row][cell.col], state.type)
                        newBoard.forEach { cells ->
                            cells.forEach { cell ->
                                if (cell.value != 0 && cell.isError) {
                                    cell.isError = !isValidCellDynamic(newBoard, cell, state.type)
                                }
                            }
                        }
                    }

                    MistakesMethod.CLASSIC -> cell.isError = isValidCell(newBoard, gameState.value.solvedBoard, cell)
                }

                selectedCell.isError = cell.isError
            }

            val mistakes = if (preferencesUiState.value.isMistakesLimit) {
                if (selectedCell.isError) {
                    state.mistakes + 1
                } else {
                    state.mistakes
                }
            } else {
                0
            }

            state.copy(
                board = newBoard,
                selectedCell = selectedCell,
                actions = state.actions + 1,
                mistakes = mistakes
            )
        }
        addToGameHistory()
        checkGameStatus()
    }

    private fun resetBoard() {
        gameState.update { it.resetProgress(preferencesUiState.value.isResetTimer) }
        gameHistoryManager = GameHistoryManager(gameState.value.toGameHistory())
        saveGame()
    }

    private fun undoBoardHistory() {
        val gameHistory = gameHistoryManager.undo()
        updateBoardFromHistory(gameHistory)
    }

    private fun redoBoardHistory() {
        gameHistoryManager.redo()?.let { gameHistory -> updateBoardFromHistory(gameHistory) }
    }

    private fun updateBoardFromHistory(gameHistory: GameHistory) {
        gameState.update { it.restoreFromHistory(gameHistory) }
    }

    private fun addToGameHistory() {
        gameHistoryManager.addState(gameState.value.toGameHistory())
    }

    private fun notesBoard() = Unit

    private fun selectBoardCell(cell: BoardCell) {
        gameState.update { it.copy(selectedCell = cell) }
    }

    private fun checkGameStatus() {
        val state = gameState.value
        viewModelScope.launch {
            val status = checkGameStatusUseCase.invoke(
                board = gameState.value.board,
                solvedBoard = gameState.value.solvedBoard,
                mistakes = state.mistakes,
                difficulty = state.difficulty
            )

            if (status == GameStatus.FAILED || status == GameStatus.COMPLETED) {
                gameState.update { it.copy(status = status.toGameState()) }
                stopTimer()
                addToHistory(status)
            }
        }
    }

    private fun onScreenResumed() {
        isScreenResumed = true
        updateTimer()
    }

    private fun onScreenPaused() {
        isScreenResumed = false
        updateTimer()

        val state = gameState.value
        if (state.status == GameState.Status.PLAYING && !state.isMenuOpen && !isExiting) {
            selectBoardCell(BoardCell.Empty)
            saveGame()
        }
    }

    private fun showMenu() {
        val state = gameState.value
        if (state.status != GameState.Status.PLAYING || state.isMenuOpen || isExiting) return

        gameState.update { it.copy(isMenuOpen = true) }
        updateTimer()
        saveGame()
    }

    private fun dismissMenu() {
        gameState.update { it.copy(isMenuOpen = false) }
        updateTimer()
    }

    private fun showSettings() {
        if (!gameState.value.isMenuOpen || isExiting) return

        isScreenResumed = false
        dismissMenu()
        appNavigator.tryNavigateTo(Destination.Settings())
    }

    private fun exitGame() {
        if (isExiting) return

        isExiting = true
        stopTimer()
        val state = gameState.value
        gameState.update { it.copy(isMenuOpen = false) }
        viewModelScope.launch {
            if (state.status == GameState.Status.PLAYING) {
                persistGame(state)
            }
            appNavigator.navigateBack()
        }
    }

    private fun addToHistory(status: GameStatus) {
        val state = gameState.value
        viewModelScope.launch {
            progressMutex.withLock {
                addToHistoryUseCase.invoke(
                    uid = boardUid,
                    board = state.board.convertToString(),
                    notes = state.notes.convertToString(),
                    time = state.time,
                    actions = state.actions,
                    mistakes = state.mistakes,
                    status = status,
                )
            }
        }
    }

    private fun saveGame() {
        val state = gameState.value
        viewModelScope.launch {
            persistGame(state)
        }
    }

    private suspend fun persistGame(state: GameState) {
        progressMutex.withLock {
            saveGameUseCase.invoke(
                uid = boardUid,
                board = state.board.convertToString(),
                notes = state.notes.convertToString(),
                time = state.time,
                actions = state.actions,
                mistakes = state.mistakes,
            )
        }
    }

    @AssistedFactory
    @ViewModelAssistedFactoryKey(GameViewModel::class)
    @ContributesIntoMap(AppScope::class)
    public fun interface Factory : ViewModelAssistedFactory {
        override fun create(extras: CreationExtras): GameViewModel =
            create(extras.createSavedStateHandle())

        public fun create(@Assisted savedStateHandle: SavedStateHandle): GameViewModel
    }

    private companion object {
        private const val TIMER_DELAY = 1000L
    }
}
