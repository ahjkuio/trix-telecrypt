package net.folivo.trixnity.crypto.driver.libolm.megolm

import net.folivo.trixnity.crypto.driver.megolm.MegolmFactory

object LibOlmMegolmFactory : MegolmFactory {

    override val sessionKey : net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmSessionKeyFactory =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmSessionKeyFactory
    override val exportedSessionKey : net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmExportedSessionKeyFactory =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmExportedSessionKeyFactory

    override val groupSession : net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmGroupSessionFactory =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmGroupSessionFactory
    override val inboundGroupSession : net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmInboundGroupSessionFactory =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmInboundGroupSessionFactory

    override val messageFactory : net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmMegolmMessageFactory =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmMegolmMessageFactory
}