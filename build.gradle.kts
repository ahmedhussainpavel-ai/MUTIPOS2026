// Top-level build file where you can add configuration options common to all sub-projects/modules.
val appVersionCode by extra(1)
val appVersionName by extra("1.0.0")

plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlinCompose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
  alias(libs.plugins.jetbrainsCompose) apply false
}
