package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.Curve25519PublicKeyFactory

object LibOlmCurve25519PublicKeyFactory : Curve25519PublicKeyFactory {
    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey
        = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey(base64)
}