package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.Ed25519SignatureFactory
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64

object LibOlmEd25519SignatureFactory : Ed25519SignatureFactory {
    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519Signature
        = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519Signature
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519Signature(base64)
}