package net.folivo.trixnity.crypto.driver.libolm

import net.folivo.trixnity.crypto.driver.CryptoDriver
import net.folivo.trixnity.crypto.driver.CryptoDriverException
import net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmKeyFactory
import net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmMegolmFactory
import net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmAccountFactory
import net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmOlmFactory
import net.folivo.trixnity.crypto.driver.libolm.olm.LibOlmSessionFactory
import net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkDecryptionFactory
import net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkEncryptionFactory
import net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkMessageFactory
import net.folivo.trixnity.crypto.driver.libolm.sas.LibOlmMacFactory
import net.folivo.trixnity.crypto.driver.libolm.sas.LibOlmSasFactory
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessageFactory
import net.folivo.trixnity.crypto.driver.sas.MacFactory
import net.folivo.trixnity.olm.OlmLibraryException
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

object LibOlmCryptoDriver : CryptoDriver {

    override val keyFactory: LibOlmKeyFactory = LibOlmKeyFactory

    override val olmFactory: LibOlmOlmFactory = LibOlmOlmFactory
    override val megolmFactory: LibOlmMegolmFactory = LibOlmMegolmFactory
    
    override val pkEncryption: LibOlmPkEncryptionFactory = LibOlmPkEncryptionFactory
    override val pkDecryption: LibOlmPkDecryptionFactory = LibOlmPkDecryptionFactory
    override val pkMessage: LibOlmPkMessageFactory = LibOlmPkMessageFactory

    override val sasFactory: LibOlmSasFactory = LibOlmSasFactory
    override val macFactory: LibOlmMacFactory = LibOlmMacFactory

}

@OptIn(ExperimentalContracts::class)
internal inline fun <T> rethrow(crossinline block: () -> T): T {
    contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }

    return try {
        block()
    } catch (e: OlmLibraryException) {
        throw CryptoDriverException(e)
    }
}