package io.github.japskiddin.sudoku.game.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

fun Context.rateApp(): Boolean {
    val intent = Intent(Intent.ACTION_VIEW, getAppShareUrl().toUri())
    return try {
        startActivity(Intent(intent))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

fun Context.shareApp() {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, getAppShareUrl())
    }

    val chooser = Intent.createChooser(intent, null).apply {
        if (this@shareApp !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    startActivity(chooser)
}
