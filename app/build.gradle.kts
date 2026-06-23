import org.gradle.kotlin.dsl.implementation
import java.text.SimpleDateFormat
import java.util.Date
val simpleDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss")
val buildTime = simpleDateFormat.format(Date())
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    // Apply the kapt plugin
    alias(libs.plugins.kotlin.kapt)
    // Apply the ObjectBox plugin
    alias(libs.plugins.objectbox)
}

android {

    signingConfigs {
        create("release") {
            storeFile = file("./pinyin.keystore")
            storePassword = "18702941907"
            keyAlias = "pinyin"
            keyPassword = "18702941907"
        }
    }
    namespace = "com.tibbytang.chinese.pinyin.query"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tibbytang.chinese.pinyin.query"
        minSdk = 24
        targetSdk = 36
        versionCode = 14
        versionName = "2.0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    base {
        archivesName.set("Android-PinynQuery-${defaultConfig.versionName}-${defaultConfig.versionCode}-${buildTime}")
    }
    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713" // 测试ID
            buildConfigField(
                "String",
                "PINYIN_BANNER_ADS",
                "\"ca-app-pub-3940256099942544/9214589741\""
            )
            buildConfigField(
                "String",
                "PINYIN_INTERSITIAL_ADS",
                "\"ca-app-pub-3940256099942544/1033173712\""
            )
            buildConfigField(
                "String",
                "PINYIN_SCREEN_ADS",
                "\"ca-app-pub-3940256099942544/9257395921\""
            )
            buildConfigField("String", "APP_NAME", "\"pinyin-query\"")
            signingConfig = signingConfigs.getByName("release")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            manifestPlaceholders["admobAppId"] = "ca-app-pub-7840973199977105~3968449490" // 测试ID
            buildConfigField(
                "String",
                "PINYIN_BANNER_ADS",
                "\"ca-app-pub-7840973199977105/3393734429\""
            )
            buildConfigField(
                "String",
                "PINYIN_INTERSITIAL_ADS ",
                "\"ca-app-pub-7840973199977105/6917104511\""
            )
            buildConfigField(
                "String",
                "PINYIN_SCREEN_ADS",
                "\"ca-app-pub-7840973199977105/1297500181\""
            )

            buildConfigField("String", "APP_NAME", "\"pinyin-query\"")
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        abortOnError = false
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.foundation.layout)
    implementation(libs.play.services.ads)
    implementation(libs.xlog)
    // Import the Firebase BoM
    implementation(platform(libs.firebase.bom))
    // When using the BoM, you don't specify versions in Firebase library dependencies

    // Declare the dependency for the Firebase SDK for Google Analytics
//    implementation(libs.firebase.analytics.ktx)
//    implementation(libs.firebase.crashlytics.ktx)
    implementation(libs.drakeet.multitype)
    implementation(libs.hanlp)
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.appcompat)
    implementation(libs.compose.material.icons)
    implementation(libs.androidx.compose.material.icons.extended)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}