import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import java.util.*

plugins {
    alias(libs.plugins.app.android.application)
    alias(libs.plugins.app.compose)
    alias(libs.plugins.app.di)
    alias(libs.plugins.app.detekt)
    alias(libs.plugins.app.test)
    alias(libs.plugins.tracer)
    alias(libs.plugins.compose.stability.analyzer)
}

android {
    namespace = "io.github.japskiddin.sudoku.game"

    defaultConfig {
        applicationId = "io.github.japskiddin.sudoku.game"
        versionCode = libs.versions.app.versionCode.get().toInt()
        versionName = libs.versions.app.versionName.get()
        base.archivesName = "sudoku-$versionName-$versionCode"
    }

    buildTypes {
        release {
            val keysRepo = providers.gradleProperty("Keys.repo").orNull.orEmpty()
            val keystoreProperties = Properties().apply {
                if (keysRepo.isNotBlank()) {
                    val propertiesFile = file("$keysRepo/google-play-publish.properties")
                    if (propertiesFile.isFile) {
                        propertiesFile.inputStream().use { load(it) }
                    }
                }
            }
            val useLocalKeystore = keystoreProperties.isNotEmpty()
            fun signingValue(property: String, environmentVariable: String): String? =
                if (useLocalKeystore) {
                    keystoreProperties.getProperty(property)
                } else {
                    providers.environmentVariable(environmentVariable).orNull
                }

            val releaseStorePath = if (useLocalKeystore) {
                keystoreProperties.getProperty("RELEASE_STORE_FILE")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { keysRepo + it }
            } else {
                "../keys/android-signing-keystore.jks"
            }
            val releaseStorePassword = signingValue("RELEASE_STORE_PASS", "SIGNING_KEYSTORE_PASSWORD")
            val releaseKeyAlias = signingValue("RELEASE_KEY_ALIAS", "SIGNING_KEY_ALIAS")
            val releaseKeyPassword = signingValue("RELEASE_KEY_PASS", "SIGNING_KEY_PASSWORD")

            val isSigningConfigExists = releaseStorePath != null && !releaseStorePassword.isNullOrBlank() &&
                !releaseKeyAlias.isNullOrBlank() && !releaseKeyPassword.isNullOrBlank()
            if (isSigningConfigExists) {
                signingConfig = signingConfigs.create("release") {
                    storeFile = file(releaseStorePath)
                    storePassword = releaseStorePassword
                    keyAlias = releaseKeyAlias
                    keyPassword = releaseKeyPassword
                }
            }
        }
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
