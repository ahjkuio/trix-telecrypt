package net.folivo.trixnity.loggingutils.test

import io.github.oshai.kotlinlogging.Level

internal actual fun setupTestLogging(
    defaultLogLevel: Level,
    packageLogLevels: Map<String, Level>,
    fallback: Level,
) = setupLogback(defaultLogLevel, packageLogLevels)
