package net.folivo.trixnity.loggingutils

import kotlin.reflect.KClass

actual val KClass<*>.qualifiedOrSimpleName: String?
    get() = qualifiedName

actual val supportsQualifiedName: Boolean
    get() = true