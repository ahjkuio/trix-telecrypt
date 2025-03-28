package net.folivo.trixnity.olm

import net.folivo.trixnity.utils.decodeUnpaddedBase64Bytes
import net.folivo.trixnity.utils.encodeUnpaddedBase64
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.toUint8Array

private fun newOlmPkDecryption(): OlmPkDecryptionPointer
    = js("(new Olm.PkDecryption())")

actual class OlmPkDecryption private constructor(
    internal actual val ptr: OlmPkDecryptionPointer,
    actual val publicKey: String
) : WantsToBeFree {
    actual companion object {
        actual suspend fun create(privateKey: String?): OlmPkDecryption {
            initOlm()
            val ptr: PkDecryption = rethrow { newOlmPkDecryption() }
            val publicKey = rethrow {
                privateKey?.let { ptr.init_with_private_key(it.decodeUnpaddedBase64Bytes().toUint8Array()) }
                    ?: ptr.generate_key()
            }
            return OlmPkDecryption(ptr, publicKey)
        }

        actual suspend fun unpickle(key: String, pickle: String): OlmPkDecryption {
            initOlm()
            val ptr: PkDecryption = rethrow { newOlmPkDecryption() }
            return OlmPkDecryption(ptr, rethrow { ptr.unpickle(key, pickle) })
        }
    }

    actual val privateKey: String = rethrow { ptr.get_private_key() }.toByteArray().encodeUnpaddedBase64()

    actual override fun free() = ptr.free()

    actual fun pickle(key: String): String = rethrow { ptr.pickle(key) }

    actual fun decrypt(message: OlmPkMessage): String =
        rethrow { ptr.decrypt(message.ephemeralKey, message.mac, message.cipherText) }
}