package io.github.japskiddin.sudoku.feature.history.ui.logic

import io.github.japskiddin.sudoku.core.model.GameDifficulty
import io.github.japskiddin.sudoku.core.model.GameStatus
import io.github.japskiddin.sudoku.core.model.GameType
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryFiltersTest {
    private val game = HistoryUI(
        uid = 1L,
        time = 0L,
        board = persistentListOf(),
        difficulty = GameDifficulty.HARD,
        type = GameType.DEFAULT9X9,
        actions = 0,
        mistakes = 0,
        playTime = 500L,
        lastPlayed = 0L,
        startedAt = 0L,
        finishedAt = 0L,
        status = GameStatus.FAILED,
    )

    @Test
    fun combinesAllSelectedFilters() {
        val filters = HistoryFilters(
            type = GameType.DEFAULT9X9,
            duration = HistoryDuration.FROM_FIVE_TO_FOURTEEN_MINUTES,
            difficulty = GameDifficulty.HARD,
            completed = false,
        )

        assertTrue(filters.matches(game))
        assertFalse(filters.matches(game.copy(type = GameType.DEFAULT6X6)))
        assertFalse(filters.matches(game.copy(playTime = 900L)))
        assertFalse(filters.matches(game.copy(difficulty = GameDifficulty.EASY)))
        assertFalse(filters.matches(game.copy(status = GameStatus.COMPLETED)))
    }

    @Test
    fun putsEachDurationBoundaryInExactlyOneRange() {
        val expectedRanges = mapOf(
            0L to HistoryDuration.UNDER_FIVE_MINUTES,
            299L to HistoryDuration.UNDER_FIVE_MINUTES,
            300L to HistoryDuration.FROM_FIVE_TO_FOURTEEN_MINUTES,
            899L to HistoryDuration.FROM_FIVE_TO_FOURTEEN_MINUTES,
            900L to HistoryDuration.FIFTEEN_MINUTES_OR_MORE,
        )

        expectedRanges.forEach { (seconds, expected) ->
            val entry = game.copy(playTime = seconds)
            val matches = HistoryDuration.entries.filter { HistoryFilters(duration = it).matches(entry) }
            assertEquals(listOf(expected), matches)
        }
    }

    @Test
    fun groupsFailedAndInProgressGamesAsNotCompleted() {
        GameStatus.entries.forEach { status ->
            val entry = game.copy(status = status)

            assertTrue(HistoryFilters().matches(entry))
            assertEquals(status == GameStatus.COMPLETED, HistoryFilters(completed = true).matches(entry))
            assertEquals(status != GameStatus.COMPLETED, HistoryFilters(completed = false).matches(entry))
        }
    }
}
