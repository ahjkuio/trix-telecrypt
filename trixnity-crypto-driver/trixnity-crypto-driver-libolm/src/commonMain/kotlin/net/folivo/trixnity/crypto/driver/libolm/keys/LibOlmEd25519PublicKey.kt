package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Ed25519PublicKey
import net.folivo.trixnity.crypto.driver.keys.Ed25519Signature
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.olm.OlmUtility
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmEd25519PublicKey(val inner: String) : Ed25519PublicKey {

    override val base64: String
        get() = inner

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(base64))

    override fun verify(message: String, signature: Ed25519Signature) {
        check(signature is net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519Signature)

        val utility = OlmUtility.create()
        try {
            utility.verifyEd25519(inner, message, signature.inner)
        } finally {
            utility.free()
        }
    }

    override fun close() {}
}