package net.folivo.trixnity.crypto.driver.libolm.sas

import net.folivo.trixnity.crypto.driver.sas.SasFactory
import net.folivo.trixnity.olm.OlmSAS

object LibOlmSasFactory : SasFactory {
    override fun invoke(): net.folivo.trixnity.crypto.driver.libolm.sas.LibOlmSas =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.sas.LibOlmSas(OlmSAS.create())
}