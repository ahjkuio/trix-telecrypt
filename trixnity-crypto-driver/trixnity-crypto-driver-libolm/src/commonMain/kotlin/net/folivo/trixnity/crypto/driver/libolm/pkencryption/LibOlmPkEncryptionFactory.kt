package net.folivo.trixnity.crypto.driver.libolm.pkencryption

import net.folivo.trixnity.crypto.driver.pkencryption.PkEncryptionFactory
import net.folivo.trixnity.olm.OlmPkEncryption

object LibOlmPkEncryptionFactory : PkEncryptionFactory {
    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkEncryption
        = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkEncryption
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkEncryption(
        OlmPkEncryption.create(base64)
    )

}