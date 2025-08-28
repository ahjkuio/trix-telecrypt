package net.folivo.trixnity.crypto.driver.libolm.pkencryption

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessage
import net.folivo.trixnity.olm.OlmPkMessage
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmPkMessage(val inner: OlmPkMessage) : PkMessage {

    override val ciphertext: Bytes
        get() = Bytes(UnpaddedBase64.decode(inner.cipherText))

    override val mac: Bytes
        get() = Bytes(UnpaddedBase64.decode(inner.mac))

    override val ephemeralKey: LibOlmCurve25519PublicKey
        get() = LibOlmCurve25519PublicKey(inner.ephemeralKey)

    override fun close() {}

}