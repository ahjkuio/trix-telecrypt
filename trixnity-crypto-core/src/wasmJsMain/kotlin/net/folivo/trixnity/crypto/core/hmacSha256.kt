package net.folivo.trixnity.crypto.core

import createHmac
import io.ktor.util.*
import js.typedarrays.Uint8Array
import kotlinx.coroutines.await
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.toUint8Array
import web.crypto.crypto
import kotlin.js.Promise

private suspend fun browserHmacSha256(key: ByteArray, data: ByteArray): ByteArray
    = browserHmacSha256Async(
        key.toUint8Array(),
        data.toUint8Array()
    )
    .await<Uint8Array<*>>()
    .toByteArray()

private fun browserHmacSha256Async(key: Uint8Array<*>, data: Uint8Array<*>): Promise<Uint8Array<*>>
    = js("""((async function () {
        const hmacKey = await crypto.subtle.importKey(
            "raw",
            key,
            { name: "HMAC", hash: "SHA-256" },
            false,
            ["sign"]
        );
        
        const signatureBuffer = await crypto.subtle.sign(
            "HMAC",
            hmacKey,
            data
        );
        
        return new Uint8Array(signatureBuffer);
    })())""")

actual suspend fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray {
    return if (PlatformUtils.IS_BROWSER) {
        browserHmacSha256(key, data)
    } else {
        val hmac = createHmac(algorithm = "sha256", key = key.toUint8Array())
        hmac.update(data.toUint8Array())
        Uint8Array(hmac.digest()).toByteArray()
    }
}