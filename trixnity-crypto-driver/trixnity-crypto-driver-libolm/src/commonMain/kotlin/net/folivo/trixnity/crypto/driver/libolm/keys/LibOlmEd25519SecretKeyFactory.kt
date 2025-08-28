package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.Ed25519SecretKeyFactory
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.olm.OlmPkSigning

object LibOlmEd25519SecretKeyFactory : Ed25519SecretKeyFactory {
    override fun invoke(): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKey
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKey(OlmPkSigning.create())

    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKey
        = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKey
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKey(
        OlmPkSigning.create(base64)
    )
}