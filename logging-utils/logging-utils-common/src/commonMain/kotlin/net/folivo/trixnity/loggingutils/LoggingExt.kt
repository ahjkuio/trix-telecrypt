@file:Suppress("FunctionName")

package net.folivo.trixnity.loggingutils

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.reflect.KClass

expect val KClass<*>.qualifiedOrSimpleName: String?
expect val supportsQualifiedName: Boolean

inline fun <reified T : Any> Logger(clazz: KClass<T>): KLogger {
    val loggerName = clazz.qualifiedOrSimpleName

    requireNotNull(loggerName) {
        "Creating a logger without either qualified or simple name not supported"
    }

    return Logger(loggerName)
}
inline fun <reified T : Any> T.Logger(): KLogger = Logger(T::class)
fun Logger(name: String): KLogger = KotlinLogging.logger(name)

inline fun <reified T : Any> LazyLogger(clazz: KClass<T>): Lazy<KLogger> = lazy { Logger(clazz) }
inline fun <reified T : Any> T.LazyLogger(): Lazy<KLogger> = lazy { Logger() }
fun LazyLogger(name: String): Lazy<KLogger> = lazy { Logger(name) }