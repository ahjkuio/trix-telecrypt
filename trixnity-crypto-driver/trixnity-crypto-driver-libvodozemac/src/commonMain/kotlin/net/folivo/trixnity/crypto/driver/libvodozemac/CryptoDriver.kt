package net.folivo.trixnity.crypto.driver.libvodozemac

import net.folivo.trixnity.crypto.driver.CryptoDriver
import net.folivo.trixnity.crypto.driver.CryptoDriverException
import net.folivo.trixnity.crypto.driver.libvodozemac.keys.LibVodozemacKeyFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.megolm.LibVodozemacMegolmFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.olm.LibVodozemacAccountFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.olm.LibVodozemacOlmFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.olm.LibVodozemacSessionFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.pkencryption.LibVodozemacPkDecryptionFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.pkencryption.LibVodozemacPkEncryptionFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.pkencryption.LibVodozemacPkMessageFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.sas.LibVodozemacMacFactory
import net.folivo.trixnity.crypto.driver.libvodozemac.sas.LibVodozemacSasFactory
import net.folivo.trixnity.crypto.driver.megolm.MegolmFactory
import net.folivo.trixnity.crypto.driver.olm.OlmFactory
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessageFactory
import net.folivo.trixnity.crypto.driver.sas.MacFactory
import net.folivo.trixnity.vodozemac.VodozemacException
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

object LibVodozemacCryptoDriver : CryptoDriver {

    override val keyFactory: LibVodozemacKeyFactory = LibVodozemacKeyFactory

    override val olmFactory: LibVodozemacOlmFactory = LibVodozemacOlmFactory
    override val megolmFactory: LibVodozemacMegolmFactory = LibVodozemacMegolmFactory

    override val pkEncryption: LibVodozemacPkEncryptionFactory = LibVodozemacPkEncryptionFactory
    override val pkDecryption: LibVodozemacPkDecryptionFactory = LibVodozemacPkDecryptionFactory
    override val pkMessage: LibVodozemacPkMessageFactory = LibVodozemacPkMessageFactory

    override val sasFactory: LibVodozemacSasFactory = LibVodozemacSasFactory
    override val macFactory: LibVodozemacMacFactory = LibVodozemacMacFactory

}

@OptIn(ExperimentalContracts::class)
internal inline fun <T> rethrow(crossinline block: () -> T): T {
    contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }

    return try {
        block()
    } catch (e: VodozemacException) {
        throw CryptoDriverException(e)
    }
}