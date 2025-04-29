import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSetTree

plugins {
    id("com.android.library")
    kotlin("multiplatform")
    trixnity.general
    trixnity.publish
}

kotlin {
    jvmToolchain()
    applyDefaultHierarchyTemplate()

    val jsTarget = addJsTarget(rootDir)
    val desktopTargets = addNativeDesktopTargets()

    addJvmTarget()
    addAndroidTarget()
    addNativeAppleTargets()

    sourceSets {
        val commonMain by getting
        val directMain by creating {
            dependsOn(commonMain)
        }
        val logbackMain by creating {
            dependsOn(commonMain)
        }
        val jvmMain by getting {
            dependsOn(logbackMain)
        }
        val androidMain by getting {
            dependsOn(logbackMain)
        }
        val nativeDesktopMain by creating {
            dependsOn(directMain)
        }
        val jsMain by getting {
            dependsOn(directMain)
        }

        desktopTargets.forEach {
            getByName("${it.targetName}Main") {
                dependsOn(nativeDesktopMain)
            }
        }

        commonMain.dependencies {
            implementation(kotlin("test"))
            api(libs.kotlinx.coroutines.test)
            api(libs.kotlinx.datetime)
            api(libs.oshai.logging)
        }

        logbackMain.dependencies {
            implementation("org.slf4j:slf4j-api:2.0.17")
            implementation(libs.logback.classic)
        }

        jvmMain.dependencies {
            implementation(kotlin("test-junit5"))
        }

        androidMain.dependencies {
            implementation(kotlin("test-junit"))
        }
    }
}

android {
    namespace = "net.folivo.trixnity.loggingutils.test"
    compileSdk = libs.versions.androidTargetSdk.get().toInt()
    defaultConfig {
        minSdk = libs.versions.androidMinSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = kotlinJvmTarget
        targetCompatibility = kotlinJvmTarget
    }
    /*
    @Suppress("UnstableApiUsage")
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

     */
    packaging {
      //  resources.excludes.add("META-INF/INDEX.LIST")
    }
}