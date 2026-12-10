import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "com.example.jetcaster.sharedui"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }

        androidResources {
            enable = true
        }
    }

    jvmToolchain(17)

    // iOS targets
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach {
        it.binaries.framework {
            baseName = "shared"
            isStatic = true
        }
    }

    // Desktop target (JVM)
    jvm()

    // Browser target (WASM)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.sharedLogic.data)
            api(projects.sharedLogic.domain)
            api(projects.sharedLogic.designsystem)
            implementation(projects.sharedLogic.domainTesting)

            implementation(libs.kotlinx.coroutines.core)

            // Dependency injection
            api(libs.koin.core)
            api(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            // Compose Multiplatform dependencies
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            api(libs.compose.material3)
            api(libs.compose.material3.adaptive)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material3.adaptive.navigation)
            implementation(libs.compose.ui)
            // Needed explicitly, otherwise BackHandler does not resolve
            implementation(libs.compose.ui.backhandler)
            implementation(libs.compose.components.ui.tooling.preview)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.navigation)

            // Image loading
            implementation(libs.coil.kt.compose)

            implementation(libs.uri.kmp)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.collections.immutable)

            implementation(libs.androidx.lifecycle.runtime.compose)
        }

        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.activity.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.androidx.window)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.coil.network.ktor3)
        }

        jvmMain.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.compose.ui)
        implementation(libs.compose.foundation)
            implementation(libs.coil.network.okhttp)
        }

        wasmJsMain.dependencies {
            implementation(libs.coil.network.ktor3)
            implementation(libs.ktor.client.js)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.example.jetcaster.shared"
    generateResClass = auto
}
