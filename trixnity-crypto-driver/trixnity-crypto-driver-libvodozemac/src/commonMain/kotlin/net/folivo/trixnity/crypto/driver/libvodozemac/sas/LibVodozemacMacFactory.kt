package net.folivo.trixnity.crypto.driver.libvodozemac.sas

import net.folivo.trixnity.crypto.driver.sas.MacFactory
import net.folivo.trixnity.vodozemac.sas.Mac


object LibVodozemacMacFactory : MacFactory {

    override fun create(bytes: ByteArray): LibVodozemacMac
        = LibVodozemacMac(Mac(bytes))

    override fun create(base64: String): LibVodozemacMac
        = LibVodozemacMac(Mac(base64))
}