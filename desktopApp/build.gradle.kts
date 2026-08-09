import org.jetbrains.compose.desktop.application.dsl.TargetFormat

val appVersionName: String by rootProject.extra
val appVersionCode: Int by rootProject.extra

plugins {
    kotlin("jvm")
    alias(libs.plugins.kotlinCompose)
    alias(libs.plugins.jetbrainsCompose)
}

dependencies {
    implementation(project(path = ":shared", configuration = "releaseRuntimeElements"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(compose.desktop.currentOs)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

compose.desktop {
    application {
        mainClass = "com.example.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "GenusPOS"
            packageVersion = "${appVersionName.substringBeforeLast(".")}.$appVersionCode"
            description = "GENUS POS - Commercial Pharmacy & Retail Management System"
            copyright = "© 2026 GENUS POS. All rights reserved."
            vendor = "GENUS Software Solutions"

            windows {
                iconFile.set(project.file("src/main/resources/icon.ico"))
                menuGroup = "GENUS POS"
                upgradeUuid = "a2d1f450-8b3e-4d2a-9e12-789a01c34567"
                dirChooser = true
                perUserInstall = false
                shortcut = true
                menu = true
            }
        }
    }
}

