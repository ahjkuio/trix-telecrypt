package net.folivo.trixnity.utils

import js.buffer.ArrayBuffer
import js.typedarrays.Int8Array
import js.typedarrays.Uint8Array

fun ByteArray.toInt8Array(): Int8Array<*> = Int8Array(ArrayBuffer(size)).also {
    forEachIndexed { index, t ->
        it[index] = t.toInt().toJsNumber()
    }
}

fun Int8Array<*>.toByteArray(): ByteArray = ByteArray(length).also {
    var index = 0
    forEach { value ->
        it[index++] = value.toInt().toByte()
    }
}

fun Uint8Array<*>.toByteArray(): ByteArray = Int8Array(buffer).toByteArray()
fun ByteArray.toUint8Array() = Uint8Array(toInt8Array().buffer)

