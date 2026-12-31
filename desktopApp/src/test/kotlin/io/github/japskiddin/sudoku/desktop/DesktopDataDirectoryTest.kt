package io.github.japskiddin.sudoku.desktop

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DesktopDataDirectoryTest {
    @Test
    fun movesWindowsDataTogetherBeforeOpeningIt() = withHome { home ->
        val local = Files.createDirectories(home.resolve("Local"))
        val previous = Files.createDirectories(home.resolve(".sudoku"))
        val files = listOf("settings.preferences_pb", "sudoku", "sudoku-wal")
        files.forEach { Files.writeString(previous.resolve(it), it) }

        val directory = prepareDesktopDataDirectory("Windows 11", home, local.toString()).toPath()

        assertEquals(local.resolve("Japskiddin/Sudoku"), directory)
        assertFalse(Files.exists(previous))
        files.forEach { assertEquals(it, Files.readString(directory.resolve(it))) }
        assertEquals(directory, prepareDesktopDataDirectory("Windows 11", home, local.toString()).toPath())
    }

    @Test
    fun keepsAnExistingTargetAndUsesLocalAppDataFallback() = withHome { home ->
        val previous = Files.createDirectories(home.resolve(".sudoku"))
        val target = Files.createDirectories(home.resolve("AppData/Local/Japskiddin/Sudoku"))
        Files.writeString(previous.resolve("settings.preferences_pb"), "old")
        Files.writeString(target.resolve("settings.preferences_pb"), "new")

        assertEquals(target, prepareDesktopDataDirectory("Windows 11", home, null).toPath())
        assertEquals("new", Files.readString(target.resolve("settings.preferences_pb")))
        assertEquals("old", Files.readString(previous.resolve("settings.preferences_pb")))
    }

    private fun withHome(test: (Path) -> Unit) {
        val home = Files.createTempDirectory("sudoku-data-directory-test")
        try {
            test(home)
        } finally {
            home.toFile().deleteRecursively()
        }
    }
}
