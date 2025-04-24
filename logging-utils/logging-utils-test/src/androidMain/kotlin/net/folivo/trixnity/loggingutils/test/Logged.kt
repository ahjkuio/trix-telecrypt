package net.folivo.trixnity.loggingutils.test

import android.icu.number.NumberRangeFormatter.RangeIdentityFallback
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.LoggerContext
import io.github.oshai.kotlinlogging.Level
import org.slf4j.LoggerFactory

fun isInstrumentationClassPresent(): Boolean {
    try {
        Class.forName("androidx.test.runner.AndroidJUnitRunner")
        return true
    } catch (e: ClassNotFoundException) {
        return false
    }
}


internal actual fun setupTestLogging(
    defaultLogLevel: Level,
    packageLogLevels: Map<String, Level>,
    fallback: Level
) {
    if (isInstrumentationClassPresent()) {
        System.setProperty("kotlin-logging-to-android-native", "true")
    } else {
        setupLogback(defaultLogLevel, packageLogLevels)
    }
}