package com.example.release

data class AppVersionInfo(
    val version: String = "v2.4.0-COMMERCIAL",
    val buildNumber: Int = 1042,
    val releaseChannel: String = "STABLE COMMERCIAL RELEASE",
    val buildDate: String = "2026-08-06",
    val publisher: String = "Genus POS Bangladesh Ltd.",
    val targetOs: String = "Windows 10/11 x64 & Android 8.0+",
    val installerFormat: String = "MSI / Setup.exe / APK"
)

object ReleaseConfig {
    val currentVersion = AppVersionInfo()
}
