package net.folivo.trixnity.loggingutils.test

import io.github.oshai.kotlinlogging.*
import net.folivo.trixnity.loggingutils.supportsQualifiedName

fun isClassName(input: String): Boolean {
    // Remove potential package part (e.g., com.example.MyClass -> MyClass)
    val lastPart = input.substringAfterLast('.')

    // Check if the last part starts with an uppercase letter
    return lastPart.isNotEmpty() && lastPart[0].isUpperCase()
}

private val defaultAppender = KotlinLoggingConfiguration.appender

private class FilteringAppender(
    val defaultLogLevel: Level,
    val packageLogLevels: List<Map.Entry<String, Level>>,
    val fallbackLogLevel: Level,
) : Appender {

    fun fallbackLogLevelFor(loggerName: String): Level {
        // JS does not support qualifiedName, so some loggerNames are different for that
        // platform and are only named after the class
        if (!supportsQualifiedName && isClassName(loggerName)) return fallbackLogLevel

        return defaultLogLevel
    }

    override fun log(loggingEvent: KLoggingEvent) {
        val loggerName = loggingEvent.loggerName

        val level =
            packageLogLevels
                .firstOrNull { loggerName.startsWith(it.key) }?.value
                ?: fallbackLogLevelFor(loggerName)

        if (loggingEvent.level.ordinal >= level.ordinal) {
            defaultAppender.log(loggingEvent)
        }
    }
}

internal actual fun setupTestLogging(
    defaultLogLevel: Level,
    packageLogLevels: Map<String, Level>,
    fallback: Level,
) {
    // pass through all logs to our filter
    KotlinLoggingConfiguration.logLevel = Level.TRACE

    KotlinLoggingConfiguration.appender = FilteringAppender(
        defaultLogLevel = defaultLogLevel,
        packageLogLevels = packageLogLevels.entries.sortedByDescending { it.key.length },
        fallbackLogLevel = fallback,
    )
}