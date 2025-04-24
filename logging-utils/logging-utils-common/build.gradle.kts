plugins {
    kotlin("multiplatform")
    trixnity.general
    trixnity.publish
}

kotlin {
    applyDefaultHierarchyTemplate()
    jvmToolchain()
    addJvmTarget()
    addJsTarget(rootDir)
    addNativeTargets()

    sourceSets {
        val commonMain by getting
        val nonJsMain by creating {
            dependsOn(commonMain)
        }
        val jvmMain by getting {
            dependsOn(nonJsMain)
        }
        val nativeMain by getting {
            dependsOn(nonJsMain)
        }

        commonMain.dependencies {
            api(libs.oshai.logging)
        }
    }
}