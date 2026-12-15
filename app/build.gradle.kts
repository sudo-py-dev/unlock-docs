@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)

import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlinx.kover")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    sourceSets {
        val desktopTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation(kotlin("test-junit"))
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
            }
        }

        val androidInstrumentedTest by getting {
            dependencies {
                implementation("androidx.compose.ui:ui-test-junit4:1.7.0")
                implementation("androidx.test.ext:junit:1.2.1")
                implementation("androidx.test.espresso:espresso-core:3.6.1")
                implementation("androidx.test.espresso:espresso-intents:3.6.1")
                implementation("androidx.test:runner:1.6.2")
                implementation("androidx.test:rules:1.6.1")
                implementation("androidx.test.uiautomator:uiautomator:2.3.0")
            }
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.0")
        }
        val androidMain by getting {
            kotlin.srcDir("src/jvmMain/kotlin")
            dependencies {
                implementation("net.lingala.zip4j:zip4j:2.11.5")
                implementation("org.apache.poi:poi-ooxml:5.4.1")
                implementation(compose.uiTooling)
                implementation("androidx.activity:activity-compose:1.8.2")
                implementation("androidx.compose.ui:ui-test-manifest:1.7.0")
            }
        }
        val desktopMain by getting {
            kotlin.srcDir("src/jvmMain/kotlin")
            dependencies {
                implementation("net.lingala.zip4j:zip4j:2.11.5")
                implementation("org.apache.poi:poi-ooxml:5.4.1")
                implementation(compose.desktop.currentOs)
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.8.0")
            }
        }
    }
}

android {
    namespace = "com.unlock.docs.unlockdocs"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.unlock.docs.unlockdocs"
        minSdk = 26
        targetSdk = 35
        versionCode = (rootProject.findProperty("app.versionCode") as String?)?.toIntOrNull() ?: 130
        versionName = (rootProject.findProperty("app.version") as String?) ?: "1.3.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    val keystorePropertiesFile = rootProject.file("local.properties")
    val keystoreProperties = Properties()
    if (keystorePropertiesFile.exists()) {
        keystoreProperties.load(FileInputStream(keystorePropertiesFile))
    }

    signingConfigs {
        create("release") {
            val storeFilePath = (keystoreProperties["KEYSTORE_FILE"] as String?) ?: System.getenv("KEYSTORE_FILE")
            val storePasswordStr = (keystoreProperties["KEYSTORE_PASSWORD"] as String?) ?: System.getenv("KEYSTORE_PASSWORD")
            val keyAliasStr = (keystoreProperties["KEY_ALIAS"] as String?) ?: System.getenv("KEY_ALIAS")
            val keyPasswordStr = (keystoreProperties["KEY_PASSWORD"] as String?) ?: System.getenv("KEY_PASSWORD")

            if (!storeFilePath.isNullOrBlank() && !keyAliasStr.isNullOrBlank()) {
                storeFile = rootProject.file(storeFilePath)
                storePassword = storePasswordStr
                keyAlias = keyAliasStr
                keyPassword = keyPasswordStr
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Prefer the release keystore when CI provides it; otherwise debug-sign
            // so a local release APK is installable for testing.
            signingConfig = if (signingConfigs.getByName("release").storeFile != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.unlock.docs.MainKt"
        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb,
            )
            packageName = "UnlockDocs"
            packageVersion = (rootProject.findProperty("app.version") as String?) ?: "1.3.0"
            linux {
                iconFile.set(project.file("src/commonMain/composeResources/drawable/icon.png"))
            }
        }
        buildTypes.release.proguard {
            isEnabled = false
        }
    }
}

kover {
    reports {
        total {
            xml {
                onCheck = false
            }
            html {
                onCheck = false
            }
        }
    }
}
