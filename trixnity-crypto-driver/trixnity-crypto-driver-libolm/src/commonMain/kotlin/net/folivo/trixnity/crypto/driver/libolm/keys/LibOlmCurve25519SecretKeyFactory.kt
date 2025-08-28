package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.Curve25519SecretKeyFactory
import net.folivo.trixnity.olm.OlmPkDecryption

object LibOlmCurve25519SecretKeyFactory : Curve25519SecretKeyFactory {
    override fun invoke(): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKey
        =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKey(OlmPkDecryption.create())

    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKey
        = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKey
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKey(
        OlmPkDecryption.create(base64)
    )
}