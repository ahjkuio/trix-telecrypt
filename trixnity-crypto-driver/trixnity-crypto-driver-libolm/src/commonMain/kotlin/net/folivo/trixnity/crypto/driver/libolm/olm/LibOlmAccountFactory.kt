package net.folivo.trixnity.crypto.driver.libolm.olm

import net.folivo.trixnity.crypto.driver.keys.PickleKey
import net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmPickleKey
import net.folivo.trixnity.crypto.driver.olm.AccountFactory
import net.folivo.trixnity.olm.OlmAccount

object LibOlmAccountFactory : AccountFactory {
    override fun invoke(): net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmAccount
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmAccount(OlmAccount.create())

    override fun fromPickle(pickle: String, pickleKey: PickleKey?): net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmAccount {
        require(pickleKey == null || pickleKey is LibOlmPickleKey)

        return LibOlmAccount(
            OlmAccount.unpickle(
                pickleKey?.inner ?: "",
                pickle
            )
        )
    }
}