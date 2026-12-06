package io.github.japskiddin.sudoku.feature.home.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.japskiddin.sudoku.core.designsystem.theme.SudokuTheme
import io.github.japskiddin.sudoku.core.feature.utils.getName
import io.github.japskiddin.sudoku.core.model.GameDifficulty
import io.github.japskiddin.sudoku.core.model.GameMode
import io.github.japskiddin.sudoku.core.model.GameType
import io.github.japskiddin.sudoku.core.ui.component.GameButton
import io.github.japskiddin.sudoku.core.ui.resources.Res
import io.github.japskiddin.sudoku.core.ui.resources.ic_start
import io.github.japskiddin.sudoku.core.ui.resources.start
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
@Suppress("LongMethod")
internal fun DifficultyDialogContent(
    gameMode: GameMode,
    onConfirm: (GameMode) -> Unit,
) {
    val difficulties = persistentListOf(
        GameDifficulty.EASY,
        GameDifficulty.INTERMEDIATE,
        GameDifficulty.HARD,
        GameDifficulty.EXPERT
    )
    val types = persistentListOf(
        GameType.DEFAULT6X6,
        GameType.DEFAULT9X9,
        GameType.DEFAULT12X12
    )

    var difficulty by rememberSaveable { mutableStateOf(gameMode.difficulty) }
    var type by rememberSaveable { mutableStateOf(gameMode.type) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ItemSelector(
            items = difficulties.map { stringResource(it.getName()) },
            itemPos = difficulties.indexOf(difficulty),
            onSwipeLeft = {
                val index = difficulties.indexOf(difficulty)
                difficulty = if (index <= 0) {
                    difficulties.last()
                } else {
                    difficulties[index - 1]
                }
            },
            onSwipeRight = {
                val index = difficulties.indexOf(difficulty)
                difficulty = if (index >= difficulties.lastIndex) {
                    difficulties.first()
                } else {
                    difficulties[index + 1]
                }
            }
        )
        Spacer(modifier = Modifier.height(12.dp))
        ItemSelector(
            items = types.map { it.title },
            itemPos = types.indexOf(type),
            onSwipeLeft = {
                val index = types.indexOf(type)
                type = if (index <= 0) {
                    types.last()
                } else {
                    types[index - 1]
                }
            },
            onSwipeRight = {
                val index = types.indexOf(type)
                type = if (index >= types.lastIndex) {
                    types.first()
                } else {
                    types[index + 1]
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        GameButton(
            text = stringResource(resource = Res.string.start),
            icon = painterResource(resource = Res.drawable.ic_start)
        ) {
            onConfirm(
                GameMode(
                    difficulty = difficulty,
                    type = type
                )
            )
        }
    }
}

@Preview(
    name = "Difficulty Dialog",
)
@Composable
private fun DifficultyDialogPreview() {
    SudokuTheme {
        DifficultyDialogContent(
            gameMode = GameMode.Initial,
            onConfirm = { _ -> }
        )
    }
}
