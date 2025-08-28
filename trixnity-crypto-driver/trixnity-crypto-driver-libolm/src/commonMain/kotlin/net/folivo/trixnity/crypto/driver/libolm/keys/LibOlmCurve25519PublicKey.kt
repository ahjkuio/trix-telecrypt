package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Curve25519PublicKey
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmCurve25519PublicKey(val inner: String) : Curve25519PublicKey {

    override val base64: String
        get() = inner

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(base64))

    override fun close() {}
}

