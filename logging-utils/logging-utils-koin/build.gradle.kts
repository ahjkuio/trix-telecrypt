plugins {
    kotlin("multiplatform")
    trixnity.general
    trixnity.publish
}

kotlin {
    jvmToolchain()
    addJvmTarget()
    addJsTarget(rootDir)
    addNativeTargets()

    sourceSets {
        commonMain {
            dependencies {
                api(projects.loggingUtils.loggingUtilsCommon)
                implementation(libs.koin.core)
            }
        }
    }
}