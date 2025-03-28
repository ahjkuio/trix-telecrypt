package net.folivo.trixnity.crypto.core

import createCipheriv
import io.ktor.util.*
import js.buffer.ArrayBuffer
import js.buffer.BufferSource
import js.typedarrays.Uint8Array
import kotlinx.coroutines.await
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import net.folivo.trixnity.utils.ByteArrayFlow
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.toUint8Array
import web.crypto.*
import kotlin.js.Promise

actual fun ByteArrayFlow.encryptAes256Ctr(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArrayFlow {
    return if (PlatformUtils.IS_BROWSER) {
        flow {
            aesOperation(
                this,
                key,
                initialisationVector
            ) { counter: BufferSource, cryptoKey: CryptoKey, data: BufferSource ->
                aesDecryptAsync(cryptoKey, counter, data).await()
            }
        }.filterNotEmpty()
    } else {
        flow {
            val cipher =
                createCipheriv(
                    algorithm = "aes-256-ctr",
                    key = key.toUint8Array(),
                    iv = initialisationVector.toUint8Array()
                )
            filterNotEmpty().collect { input ->
                emit(Uint8Array(cipher.update(input.toUint8Array())).toByteArray())
            }
            emit(Uint8Array(cipher.final()).toByteArray())
        }.filterNotEmpty()
    }
}

actual fun ByteArrayFlow.decryptAes256Ctr(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArrayFlow {
    return if (PlatformUtils.IS_BROWSER) {
        flow {
            val crypto = crypto.subtle
            try {
                aesOperation(
                    this,
                    key,
                    initialisationVector
                ) { counter: BufferSource, cryptoKey: CryptoKey, data: BufferSource ->
                    aesDecryptAsync(cryptoKey, counter, data).await()
                }
            } catch (exception: Throwable) {
                throw AesDecryptionException(exception)
            }
        }.filterNotEmpty()
    } else {
        flow {
            try {
                val decipher =
                    createCipheriv(
                        algorithm = "aes-256-ctr",
                        key = key.toUint8Array(),
                        iv = initialisationVector.toUint8Array()
                    )
                filterNotEmpty().collect { input ->
                    emit(Uint8Array(decipher.update(input.toUint8Array())).toByteArray())
                }
                emit(Uint8Array(decipher.final()).toByteArray())
            } catch (exception: Throwable) {
                throw AesDecryptionException(exception)
            }
        }.filterNotEmpty()
    }
}

fun aesEncryptAsync(
    key: CryptoKey,
    counter: BufferSource,
    data: BufferSource,
): Promise<ArrayBuffer> = js("""((async function() {
        return await crypto.subtle.encrypt(
            { name: "AES-CTR", counter: counter, length: 64 },
            key,
            data
        );
    })())""")

fun aesDecryptAsync(
    key: CryptoKey,
    counter: BufferSource,
    data: BufferSource,
): Promise<ArrayBuffer> = js("""((async function() {
        return await crypto.subtle.decrypt(
            { name: "AES-CTR", counter: counter, length: 64 },
            key,
            data
        );
    })())""")

fun aesKeyAsync(key: Uint8Array<*>): Promise<CryptoKey>
    = js("""((async function() {
        return await crypto.subtle.importKey(
            "raw",
            key,
            { name: "AES-CTR", length: 256 },
            false,
            ["encrypt", "decrypt"]
        );
    })())""")

private suspend fun ByteArrayFlow.aesOperation(
    flowCollector: FlowCollector<ByteArray>,
    key: ByteArray,
    initialisationVector: ByteArray,
    operation: suspend (counter: BufferSource, key: CryptoKey, data: BufferSource) -> ArrayBuffer,
) {
    val aesKey = aesKeyAsync(key.toUint8Array())
        .await<CryptoKey>()

    // iv is composed of a nonce and counter in AES-CTR
    val nonce = initialisationVector.copyOf(8)
    val currentCounter = initialisationVector.copyOfRange(8, 16)
    var previousInput = ByteArray(0)
    filterNotEmpty().collect { nextInput ->
        val input = previousInput + nextInput
        val output = Uint8Array(
            operation(
                (nonce + currentCounter).toUint8Array(),
                aesKey,
                input.toUint8Array(),
            )
        ).toByteArray()
        val nextOutput = output.copyOfRange(previousInput.size, output.size)
        flowCollector.emit(nextOutput)
        // the counter needs to be increased after a complete block is decrypted
        // a block is 128 bits (= 16 bytes) long
        val inputSize = input.size / 16
        // increase counter
        repeat(inputSize) {
            currentCounter.increment()
        }
        // as long as the block is not completely "used", we need to cache the previous part of the block
        previousInput = input.copyOfRange(inputSize * 16, input.size)
    }
}

private fun ByteArray.increment() {
    for (i in (size - 1) downTo 0) {
        if ((++this[i]).toInt() != 0) {
            break
        }
    }
}