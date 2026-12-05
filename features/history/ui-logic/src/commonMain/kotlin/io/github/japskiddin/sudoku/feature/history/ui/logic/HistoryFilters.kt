package io.github.japskiddin.sudoku.feature.history.ui.logic

import io.github.japskiddin.sudoku.core.model.GameDifficulty
import io.github.japskiddin.sudoku.core.model.GameStatus
import io.github.japskiddin.sudoku.core.model.GameType

private const val FiveMinutesInSeconds = 300L
private const val FifteenMinutesInSeconds = 900L

public data class HistoryFilters(
    val type: GameType? = null,
    val duration: HistoryDuration? = null,
    val difficulty: GameDifficulty? = null,
    val completed: Boolean? = null,
) {
    public fun matches(entry: HistoryUI): Boolean =
        (type == null || type == entry.type) &&
            (duration == null || duration.includes(entry.playTime)) &&
            (difficulty == null || difficulty == entry.difficulty) &&
            (completed == null || completed == (entry.status == GameStatus.COMPLETED))
}

public enum class HistoryDuration(private val seconds: LongRange) {
    UNDER_FIVE_MINUTES(0L..<FiveMinutesInSeconds),
    FROM_FIVE_TO_FOURTEEN_MINUTES(FiveMinutesInSeconds..<FifteenMinutesInSeconds),
    FIFTEEN_MINUTES_OR_MORE(FifteenMinutesInSeconds..Long.MAX_VALUE);

    internal fun includes(playTime: Long): Boolean = playTime in seconds
}
