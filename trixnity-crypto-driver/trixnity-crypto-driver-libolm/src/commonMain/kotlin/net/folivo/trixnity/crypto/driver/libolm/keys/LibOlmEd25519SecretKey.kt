package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Ed25519PublicKey
import net.folivo.trixnity.crypto.driver.keys.Ed25519SecretKey
import net.folivo.trixnity.crypto.driver.keys.Ed25519Signature
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.olm.OlmPkSigning
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmEd25519SecretKey(val inner: OlmPkSigning) : Ed25519SecretKey {

    override val base64: String
        get() = inner.privateKey

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(base64))

    override val publicKey: Ed25519PublicKey
        get() = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519PublicKey(inner.publicKey)

    override fun sign(message: String): Ed25519Signature
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519Signature(inner.sign(message))

    override fun close()
        = inner.free()
}