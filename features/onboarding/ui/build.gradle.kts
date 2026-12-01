plugins {
    alias(libs.plugins.app.feature.ui)
}

kotlin {
    android {
        namespace = "io.github.japskiddin.sudoku.feature.onboarding.ui"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.features.onboarding.uiLogic)
        }
    }
}

compose.resources {
    packageOfResClass = "io.github.japskiddin.sudoku.feature.onboarding.ui.resources"
}
