import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties
import java.util.concurrent.TimeUnit

val versionProps = Properties().apply {
    val file = rootProject.file("version.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val appVersionName: String = (versionProps.getProperty("VERSION_NAME") ?: "0.1.0").trim()
val appVersionCode: Int = (versionProps.getProperty("VERSION_CODE") ?: "1").trim().toIntOrNull() ?: 1
val appPreReleaseSuffix: String = (versionProps.getProperty("PRE_RELEASE_SUFFIX") ?: "").trim()

val appGitSha: String = try {
    val proc = ProcessBuilder("git", "rev-parse", "--short", "HEAD")
        .directory(rootProject.projectDir)
        .redirectErrorStream(true)
        .start()
    proc.waitFor(2, TimeUnit.SECONDS)
    proc.inputStream.bufferedReader().readText().trim()
        .takeIf { it.isNotEmpty() && !it.contains(" ") } ?: "nogit"
} catch (_: Exception) {
    "nogit"
}

val appBuildTimestamp: String = SimpleDateFormat("yyMMddHHmmss", Locale.US).format(Date())
val appBuildId: String = "b$appVersionCode-$appGitSha-$appBuildTimestamp"

extra["appVersionName"] = appVersionName
extra["appVersionCode"] = appVersionCode
extra["appPreReleaseSuffix"] = appPreReleaseSuffix
extra["appBuildId"] = appBuildId

extra["formatTarjeteroApkFileName"] = { appSlug: String, appVersion: String, abi: String?, buildTypeName: String ->
    val suffix = if (buildTypeName == "release") "" else "-$buildTypeName"
    if (abi.isNullOrBlank()) {
        "$appSlug-$appVersion$suffix.apk"
    } else {
        "$appSlug-$appVersion-$abi$suffix.apk"
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.ksp) apply false
}
