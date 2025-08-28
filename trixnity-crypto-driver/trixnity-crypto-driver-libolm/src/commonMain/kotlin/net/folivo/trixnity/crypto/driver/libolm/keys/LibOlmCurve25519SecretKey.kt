package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Curve25519PublicKey
import net.folivo.trixnity.crypto.driver.keys.Curve25519SecretKey
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.olm.OlmPkDecryption
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmCurve25519SecretKey(val inner: OlmPkDecryption) : Curve25519SecretKey {

    override val base64: String
        get() = inner.privateKey

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(base64))

    override val publicKey: Curve25519PublicKey
        get() = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey(inner.publicKey)

    override fun close()
        = inner.free()
}