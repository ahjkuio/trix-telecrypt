package net.folivo.trixnity.crypto.core

import io.ktor.util.*
import js.typedarrays.Uint8Array
import kotlinx.coroutines.await
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.toInt8Array
import net.folivo.trixnity.utils.toUint8Array
import pbkdf2
import web.crypto.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.js.Promise

val pbkdf2Params: Pbkdf2Params = js("""({name: "PBKDF2"})""")
fun pbkdf2Algorithm(salt: Uint8Array<*>, iterations: Int): Pbkdf2Params
    = js("""({name: "PBKDF2", salt: salt, iterations: iterations, hash: "SHA-512"})""")

private suspend fun browserPbkdf2Sha512(
    password: String,
    salt: ByteArray,
    iterations: Int,
    length: Int
): ByteArray
    = browserPbkdf2Sha512Async(
        password.encodeToByteArray().toUint8Array(),
        salt.toUint8Array(),
        iterations,
        length
    )
    .await<Uint8Array<*>>()
    .toByteArray()

private fun browserPbkdf2Sha512Async(
    password: Uint8Array<*>,
    salt: Uint8Array<*>,
    iterations: Int,
    length: Int
): Promise<Uint8Array<*>>
    = js("""((async function () {
        const key = await crypto.subtle.importKey(
            "raw",
            password,
            "PBKDF2",
            false,
            ["deriveBits"],
        );
        
        const bits = await crypto.subtle.deriveBits(
            { name: "PBKDF2", salt: salt, iterations: iterations, hash: "SHA-512" },
            key,
            length,
        );
        
        return new Uint8Array(bits)
    })())""")

actual suspend fun generatePbkdf2Sha512(
    password: String,
    salt: ByteArray,
    iterationCount: Int,
    keyBitLength: Int
): ByteArray {
    return if (PlatformUtils.IS_BROWSER) {
        browserPbkdf2Sha512(
            password,
            salt,
            iterationCount,
            keyBitLength
        )
    } else {
        suspendCoroutine { continuation ->
            pbkdf2(
                password = password,
                salt = salt.toUint8Array(),
                iterations = iterationCount,
                keylen = keyBitLength / 8,
                digest = "sha512"
            ) { err, key ->
                if (err != null) continuation.resumeWithException(Exception(err.message))
                continuation.resume(key.toByteArray())
            }
        }
    }
}