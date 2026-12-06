package io.github.japskiddin.sudoku.desktop

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import javax.imageio.ImageIO

object DesktopResources {
    val version: String = open("/sudoku-version.txt")
        .bufferedReader().use { it.readText().trim() }

    val icon = open("/sudoku-icon.png").use {
        BitmapPainter(ImageIO.read(it).toComposeImageBitmap())
    }

    private fun open(path: String) = checkNotNull(javaClass.getResourceAsStream(path)) {
        "Missing desktop resource $path"
    }
}
