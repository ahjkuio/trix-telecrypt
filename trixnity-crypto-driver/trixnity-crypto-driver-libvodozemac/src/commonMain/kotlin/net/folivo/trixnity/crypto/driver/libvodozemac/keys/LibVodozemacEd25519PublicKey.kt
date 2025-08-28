package net.folivo.trixnity.crypto.driver.libvodozemac.keys

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Ed25519PublicKey
import net.folivo.trixnity.crypto.driver.keys.Ed25519Signature
import net.folivo.trixnity.vodozemac.Ed25519PublicKey as Inner
import kotlin.jvm.JvmInline

@JvmInline
value class LibVodozemacEd25519PublicKey(val inner: Inner) : Ed25519PublicKey {

    override val base64: String
        get() = inner.base64

    override val bytes: Bytes
        get() = Bytes(inner.bytes)

    override fun verify(message: String, signature: Ed25519Signature) {
        check(signature is LibVodozemacEd25519Signature)

        inner.verify(message, signature.inner)
    }

    override fun close()
        = inner.close()
}