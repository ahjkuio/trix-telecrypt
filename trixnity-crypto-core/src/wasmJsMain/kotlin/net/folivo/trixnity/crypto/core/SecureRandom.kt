package net.folivo.trixnity.crypto.core

import io.ktor.util.*
import js.buffer.ArrayBuffer
import js.typedarrays.Uint8Array
import randomFillSync
import web.crypto.crypto

actual fun fillRandomBytes(array: ByteArray) {
    val dest = ArrayBuffer(array.size)
    val uintArray = Uint8Array(dest)

    if (PlatformUtils.IS_BROWSER) {
        crypto.getRandomValues(uintArray)
    } else {
        randomFillSync(uintArray)
    }

    repeat(array.size) { i ->
        array[i] = uintArray[i].toInt().toByte()
    }
}