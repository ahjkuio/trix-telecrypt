package net.folivo.trixnity.crypto.driver.libolm.pkencryption

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.pkencryption.PkDecryptionFactory
import net.folivo.trixnity.olm.OlmPkDecryption

object LibOlmPkDecryptionFactory : PkDecryptionFactory {
    override fun invoke(): LibOlmPkDecryption
        = LibOlmPkDecryption(OlmPkDecryption.create())

    override fun invoke(bytes: ByteArray): LibOlmPkDecryption
        = invoke(UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): LibOlmPkDecryption
        = LibOlmPkDecryption(
        OlmPkDecryption.create(base64)
    )
}