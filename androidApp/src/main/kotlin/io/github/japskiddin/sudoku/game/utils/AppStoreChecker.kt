package io.github.japskiddin.sudoku.game.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

private const val GooglePlay = "com.android.vending"
private const val RuStore = "ru.vk.store"

private val Context.googlePlayUrl: String
    get() = "https://play.google.com/store/apps/details?id=$packageName"
private val Context.ruStoreUrl: String
    get() = "https://www.rustore.ru/catalog/app/$packageName"

fun Context.getAppShareUrl(): String {
    val installerPackageName = getInstallerPackageName()
    return when {
        installerPackageName == GooglePlay -> googlePlayUrl
        installerPackageName == RuStore -> ruStoreUrl
        isGooglePlayInstalled() -> googlePlayUrl
        isRuStoreInstalled() -> ruStoreUrl
        else -> googlePlayUrl
    }
}

private fun Context.isGooglePlayInstalled(): Boolean = isPackageInstalled(GooglePlay)

private fun Context.isRuStoreInstalled(): Boolean = isPackageInstalled(RuStore)

private fun Context.getInstallerPackageName(): String? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        packageManager.getInstallSourceInfo(packageName).installingPackageName
    } else {
        @Suppress("DEPRECATION")
        packageManager.getInstallerPackageName(packageName)
    }
} catch (_: PackageManager.NameNotFoundException) {
    null
}

private fun Context.isPackageInstalled(packageName: String): Boolean = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(
            packageName,
            PackageManager.PackageInfoFlags.of(0)
        )
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }
    true
} catch (_: PackageManager.NameNotFoundException) {
    false
}
