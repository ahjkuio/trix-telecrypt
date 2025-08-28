package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.Ed25519PublicKeyFactory
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64

object LibOlmEd25519PublicKeyFactory : Ed25519PublicKeyFactory {
    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519PublicKey
        = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519PublicKey
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519PublicKey(base64)
}