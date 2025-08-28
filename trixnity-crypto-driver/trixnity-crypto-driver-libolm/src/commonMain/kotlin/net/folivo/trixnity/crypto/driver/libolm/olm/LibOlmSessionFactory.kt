package net.folivo.trixnity.crypto.driver.libolm.olm

import net.folivo.trixnity.crypto.driver.keys.PickleKey
import net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmPickleKey
import net.folivo.trixnity.crypto.driver.olm.SessionFactory
import net.folivo.trixnity.olm.OlmSession

object LibOlmSessionFactory : SessionFactory {
    override fun fromPickle(pickle: String, pickleKey: PickleKey?): net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmSession {
        require((pickleKey is net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmPickleKey))

        return _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmSession(
            OlmSession.unpickle(
                pickleKey.inner,
                pickle
            )
        )
    }
}