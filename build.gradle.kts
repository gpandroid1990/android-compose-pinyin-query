buildscript {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://maven.aliyun.com/repository/central")
        maven(url = "https://jitpack.io")
    }
    dependencies {
        classpath(libs.jetbrains.kotlin.gradle.plugin)
        classpath("io.objectbox:objectbox-gradle-plugin:4.3.1")
    }
}
// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Google / Firebase
    id("com.google.gms.google-services") version "4.4.2" apply false
    id("com.google.firebase.crashlytics") version "3.0.2" apply false
}