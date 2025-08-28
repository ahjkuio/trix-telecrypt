package net.folivo.trixnity.crypto.driver.libolm.megolm

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.megolm.SessionKeyFactory

object LibOlmSessionKeyFactory : SessionKeyFactory {
    override fun invoke(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmSessionKey
            = invoke(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmSessionKey
            = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmSessionKey(base64)
}