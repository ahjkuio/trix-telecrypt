package net.folivo.trixnity.loggingutils.test

import io.github.oshai.kotlinlogging.Level
import kotlin.test.BeforeTest
import kotlin.test.assertTrue

internal expect fun setupTestLogging(
    defaultLogLevel: Level,
    packageLogLevels: Map<String, Level>,
    fallback: Level,
)

/**
 * The precedence works like the following:
 *
 * # On an android device and all apple targets
 *
 * These options are pointless as all filtering happens on the OS level, this is a limitation of KotlinLogging.
 * For tests these are normally configured to not filter anything and are equipped with solid filtering like LogCat.
 *
 * # On JVM and Android Unit tests
 *
 * Fallback is not used as Loggers have proper names.
 * Logback is instructed to use the defaultLogLevel as base and configure each logger in packageLogLevels with the specified Level.
 *
 * # On Linux and Windows Native (and Wasm in the future)
 *
 * Fallback is not used as well as Loggers have proper names.
 * A custom filter is installed which filters all logs according to packagelogLevels, e.g.
 *  - 'net.folivo' would filter all loggers which start with 'net.folivo'
 *
 * # On JavaScript
 *
 * Fallback is used when a Logger has only a single component.
 * This is often the case, because loggers cannot obtain a proper qualifiedName.
 * Please manually name all loggers to keep the names across platforms the same, but until then, the fallback catches those cases and is set to Trace by default.
 * This means that in the good case, the behavior is the same as on other platforms and in the bad case JavaScript only logs more, never less.
 *
 * # In General
 *
 * The three variables are ordered from the least permissive logging to the most permissive logging.
 * While this seems very restrictive, it covers most scenarios and also sidesteps common edge cases, especially because of the different names on JS.
 */
interface Logged {

    val defaultLogLevel: Level
        get() = Level.DEBUG

    val packageLogLevels: Map<String, Level>
        get() = emptyMap()

    val fallback: Level
        get() = Level.TRACE

    @BeforeTest
    fun setupLogged() {
        // Check ordering
        assertTrue { defaultLogLevel.ordinal >= fallback.ordinal }
        packageLogLevels.forEach { (_, level) ->
            assertTrue { defaultLogLevel.ordinal >= level.ordinal && level.ordinal >= fallback.ordinal }
        }

        setupTestLogging(
            defaultLogLevel,
            packageLogLevels,
            fallback,
        )
    }
}

interface TrixnityLogged : Logged {

    val trixnityLogLevel: Level
        get() = Level.TRACE

    override val packageLogLevels: Map<String, Level>
        get() = mapOf("net.folivo.trixnity" to trixnityLogLevel)
}

open class TrixnityBaseTest : TrixnityLogged {

}