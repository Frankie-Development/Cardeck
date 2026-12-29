plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
}

val appVersionCode = rootProject.extra["appVersionCode"] as Int
val appVersionName = rootProject.extra["appVersionName"] as String
val appPreReleaseSuffix = rootProject.extra["appPreReleaseSuffix"] as String
val appBuildId = rootProject.extra["appBuildId"] as String
val relayBaseUrl = (providers.gradleProperty("cardeck.relayBaseUrl").orNull
    ?: System.getenv("CARDECK_RELAY_BASE_URL")
    ?: "").trim()

android {
    namespace = "com.frankie.dev.cardeck"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.frankie.dev.cardeck"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName

        buildConfigField("String", "BUILD_ID", "\"$appBuildId\"")
        buildConfigField("String", "BASE_VERSION_NAME", "\"$appVersionName\"")
        buildConfigField("String", "RELAY_BASE_URL", "\"$relayBaseUrl\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    val hasReleaseSigning = rootProject.extra["appHasReleaseSigning"] as Boolean
    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(rootProject.extra["appKeystoreFile"] as String)
                storePassword = rootProject.extra["appKeystorePassword"] as String
                keyAlias = rootProject.extra["appKeyAlias"] as String
                keyPassword = rootProject.extra["appKeyPassword"] as String
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            if (appPreReleaseSuffix.isNotEmpty()) versionNameSuffix = "-$appPreReleaseSuffix"
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = if (appPreReleaseSuffix.isNotEmpty()) {
                "-$appPreReleaseSuffix+$appBuildId"
            } else {
                "+$appBuildId"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Configuración de versión única y nombre de APK (Cardeck-<version>[-<abi>][-debug].apk) para cada split ABI
val abiCodes = mapOf("armeabi-v7a" to 1, "arm64-v8a" to 2, "x86_64" to 3)
@Suppress("UNCHECKED_CAST")
val formatCardeckApkFileName = rootProject.extra["formatCardeckApkFileName"] as (String, String, String?, String) -> String
android.applicationVariants.all {
    val variantBuildType = buildType.name
    outputs.map { it as com.android.build.gradle.internal.api.ApkVariantOutputImpl }.forEach { output ->
        val abi = output.getFilter(com.android.build.OutputFile.ABI)
        val abiMultiplier = abiCodes[abi] ?: 0
        output.versionCodeOverride = (android.defaultConfig.versionCode ?: 1) * 10 + abiMultiplier
        output.outputFileName = formatCardeckApkFileName("Cardeck", appVersionName, abi, variantBuildType)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.exifinterface)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.mlkit.text.recognition)
    implementation(libs.mlkit.barcode.scanning)
    implementation(libs.mlkit.document.scanner)
    implementation(libs.play.services.code.scanner)
    implementation(libs.play.services.nearby)
    implementation(libs.zxing.core)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
