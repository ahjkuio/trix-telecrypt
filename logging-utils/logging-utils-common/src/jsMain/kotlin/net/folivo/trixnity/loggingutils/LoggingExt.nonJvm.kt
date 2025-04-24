package net.folivo.trixnity.loggingutils

import kotlin.reflect.KClass

actual val KClass<*>.qualifiedOrSimpleName: String?
    get() = simpleName

actual val supportsQualifiedName: Boolean
    get() = false