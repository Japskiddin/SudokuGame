package io.github.japskiddin.sudoku.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.zacsweers.metro.createGraphFactory
import io.github.japskiddin.sudoku.core.ui.resources.Res
import io.github.japskiddin.sudoku.core.ui.resources.app_name
import io.github.japskiddin.sudoku.database.SudokuDatabase
import io.github.japskiddin.sudoku.datastore.SettingsDatastore
import io.github.japskiddin.sudoku.game.SudokuApp
import io.github.japskiddin.sudoku.game.di.AppGraph
import org.jetbrains.compose.resources.stringResource
import java.io.File

fun main() {
    val dataDirectory = File(System.getProperty("user.home"), ".sudoku").apply {
        check(isDirectory || mkdirs()) { "Cannot create Sudoku data directory: $this" }
    }
    val graph = createGraphFactory<AppGraph.Factory>().create(
        database = SudokuDatabase(File(dataDirectory, "sudoku").absolutePath),
        settingsDatastore = SettingsDatastore(File(dataDirectory, "settings.preferences_pb")),
    )
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = stringResource(Res.string.app_name),
            icon = DesktopResources.icon,
        ) {
            SudokuApp(graph = graph, version = DesktopResources.version)
        }
    }
}
