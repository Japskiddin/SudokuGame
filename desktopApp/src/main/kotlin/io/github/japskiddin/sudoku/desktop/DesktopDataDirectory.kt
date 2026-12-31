package io.github.japskiddin.sudoku.desktop

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

internal fun prepareDesktopDataDirectory(
    osName: String = System.getProperty("os.name"),
    home: Path = Path.of(System.getProperty("user.home")),
    localAppData: String? = System.getenv("LOCALAPPDATA"),
): File {
    val previous = home.resolve(".sudoku")
    if (!osName.startsWith("Windows", ignoreCase = true)) {
        return Files.createDirectories(previous).toFile()
    }

    val local = localAppData?.takeIf(String::isNotBlank)?.let { Path.of(it) } ?: home.resolve("AppData/Local")
    val target = local.resolve("Japskiddin/Sudoku")
    if (Files.isDirectory(previous) && Files.notExists(target)) {
        Files.createDirectories(target.parent)
        try {
            // Keep the database and its WAL together during the move.
            Files.move(previous, target)
        } catch (error: IOException) {
            // Another instance may have finished the move first.
            if (!Files.isDirectory(target) || !Files.notExists(previous)) throw error
        }
    }
    return Files.createDirectories(target).toFile()
}
