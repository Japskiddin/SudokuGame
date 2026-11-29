import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import java.io.FileInputStream
import java.util.*

plugins {
    alias(libs.plugins.app.android.application)
    alias(libs.plugins.app.compose)
    alias(libs.plugins.app.di)
    alias(libs.plugins.app.detekt)
    alias(libs.plugins.app.test)
    alias(libs.plugins.tracer)
}

android {
    namespace = "io.github.japskiddin.sudoku.game"

    defaultConfig {
        applicationId = "io.github.japskiddin.sudoku.game"
        versionCode = libs.versions.app.versionCode.get().toInt()
        versionName = libs.versions.app.versionName.get()
        base.archivesName = "sudoku-$versionName-$versionCode"
    }

    val keysRepo: String = if (project.hasProperty("Keys.repo")) {
        project.property("Keys.repo") as String
    } else {
        ""
    }
    val keystoreProperties = Properties().apply {
        if (keysRepo.isNotBlank()) {
            val projectPropsFile = file("$keysRepo/google-play-publish.properties")
            if (projectPropsFile.exists()) {
                load(FileInputStream(projectPropsFile))
            }
        }
    }
    val secretProperties = Properties().apply {
        when {
            System.getenv("CI").toBoolean() -> {
                setProperty("SIGNING_KEYSTORE_PATH", System.getenv("CM_KEYSTORE_PATH"))
                setProperty("SIGNING_KEYSTORE_PASSWORD", System.getenv("CM_KEYSTORE_PASSWORD"))
                setProperty("SIGNING_KEY_ALIAS", System.getenv("CM_KEY_ALIAS"))
                setProperty("SIGNING_KEY_PASSWORD", System.getenv("CM_KEY_PASSWORD"))
            }

            keystoreProperties.isNotEmpty() -> {
                setProperty(
                    "SIGNING_KEYSTORE_PATH",
                    file(keysRepo + keystoreProperties["RELEASE_STORE_FILE"]).path
                )
                setProperty(
                    "SIGNING_KEYSTORE_PASSWORD",
                    keystoreProperties["RELEASE_STORE_PASS"].toString()
                )
                setProperty("SIGNING_KEY_ALIAS", keystoreProperties["RELEASE_KEY_ALIAS"].toString())
                setProperty("SIGNING_KEY_PASSWORD", keystoreProperties["RELEASE_KEY_PASS"].toString())
            }

            else -> {
                setProperty(
                    "SIGNING_KEYSTORE_PATH",
                    file("../keys/android-signing-keystore.jks").path
                )
                setProperty(
                    "SIGNING_KEYSTORE_PASSWORD",
                    System.getenv("SIGNING_KEYSTORE_PASSWORD")
                )
                setProperty("SIGNING_KEY_ALIAS", System.getenv("SIGNING_KEY_ALIAS"))
                setProperty("SIGNING_KEY_PASSWORD", System.getenv("SIGNING_KEY_PASSWORD"))
            }
        }
    }
    val releaseSigning = signingConfigs.create("release") {
        storeFile = file(secretProperties["SIGNING_KEYSTORE_PATH"] as String)
        keyAlias = secretProperties["SIGNING_KEY_ALIAS"] as String
        storePassword = secretProperties["SIGNING_KEYSTORE_PASSWORD"] as String
        keyPassword = secretProperties["SIGNING_KEY_PASSWORD"] as String
    }
    buildTypes {
        release { signingConfig = releaseSigning }
        debug { signingConfig = releaseSigning }
    }
}

dependencies {
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.tracer))
    implementation(libs.bundles.tracer)

    implementation(libs.metro.runtime)
    implementation(libs.metrox.viewmodel)
    implementation(libs.metrox.viewmodel.compose)

    implementation(projects.shared)
    implementation(projects.core.common)
    implementation(projects.core.datastore)
    implementation(projects.core.database.data)
}

tracer {
    val localProperties = gradleLocalProperties(rootDir, providers)

    create("defaultConfig") {
        val plugin = providers.environmentVariable("TRACER_PLUGIN_TOKEN").orNull
        val isLocalBuild = plugin.isNullOrEmpty()

        pluginToken = plugin ?: localProperties.getProperty("tracer-pluginToken")
        appToken = providers.environmentVariable("TRACER_APP_TOKEN").orNull
            ?: localProperties.getProperty("tracer-appToken")

        uploadMapping = isLocalBuild
        uploadNativeSymbols = false
    }
}
