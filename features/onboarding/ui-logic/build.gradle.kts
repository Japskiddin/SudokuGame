plugins {
    alias(libs.plugins.app.feature.ui.logic)
}

kotlin {
    android {
        namespace = "io.github.japskiddin.sudoku.feature.onboarding.ui.logic"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
        }
        jvmTest.dependencies {
            implementation(projects.core.data)
            implementation(projects.core.datastore)
        }
    }
}
