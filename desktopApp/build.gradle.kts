import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.app.jvm)
    alias(libs.plugins.app.compose)
    alias(libs.plugins.app.di)
    alias(libs.plugins.app.detekt)
    alias(libs.plugins.compose.stability.analyzer)
}

dependencies {
    implementation(projects.shared)
    implementation(projects.core.ui)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    testImplementation(kotlin("test"))
}

val appVersion = libs.versions.app.versionName.get()

tasks.processResources {
    val version = appVersion
    inputs.property("appVersion", version)
    filesMatching("sudoku-version.txt") {
        expand("appVersion" to version)
    }
}

compose.desktop {
    application {
        mainClass = "io.github.japskiddin.sudoku.desktop.MainKt"
        nativeDistributions {
            packageName = "Sudoku"
            packageVersion = appVersion
            targetFormats(
                TargetFormat.Msi,
                TargetFormat.Exe,
                TargetFormat.Dmg,
                TargetFormat.Deb
            )
            // DataStore's protobuf serializer uses sun.misc.Unsafe on the JVM.
            modules("jdk.unsupported")
            windows { iconFile.set(layout.projectDirectory.file("icons/icon.ico")) }
            macOS { iconFile.set(layout.projectDirectory.file("icons/icon.icns")) }
            linux { iconFile.set(layout.projectDirectory.file("icons/icon.png")) }
        }
    }
}
