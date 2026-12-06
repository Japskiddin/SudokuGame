plugins {
    alias(libs.plugins.app.multiplatform)
    alias(libs.plugins.app.compose)
    alias(libs.plugins.app.test)
    alias(libs.plugins.app.detekt)
    alias(libs.plugins.compose.stability.analyzer)
}

kotlin {
    android {
        namespace = "io.github.japskiddin.sudoku.core.designsystem"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.collection)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "io.github.japskiddin.sudoku.core.designsystem.resources"
}
