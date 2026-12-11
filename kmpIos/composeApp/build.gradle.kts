plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    applyDefaultHierarchyTemplate()

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            binaryOption("bundleId", "com.mindrush.compose")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1")
        }

        val iosMain by getting {
            // Compile all 25 shared Kotlin + Compose Multiplatform source files directly from app/src/main/java
            kotlin.srcDir("../../app/src/main/java")
            kotlin.exclude(
                "**/MainActivity.kt",
                "**/PlatformTime.kt",
                "**/PlatformFonts.kt",
                "**/GameSoundEngine.kt",
                "**/AdMobManager.kt",
                "**/PlayUpdateManager.kt",
                "**/MindRushDatabase.kt",
                "**/MindRushCloudManager.kt",
                "**/NetworkMonitor.kt",
                "**/ProfileAvatarPlatform.kt"
            )
        }
    }
}
