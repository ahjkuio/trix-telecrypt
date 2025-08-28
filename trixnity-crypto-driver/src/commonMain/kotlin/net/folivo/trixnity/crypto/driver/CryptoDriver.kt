package net.folivo.trixnity.crypto.driver

import net.folivo.trixnity.crypto.driver.keys.KeyFactory
import net.folivo.trixnity.crypto.driver.megolm.MegolmFactory
import net.folivo.trixnity.crypto.driver.olm.AccountFactory
import net.folivo.trixnity.crypto.driver.olm.OlmFactory
import net.folivo.trixnity.crypto.driver.olm.SessionFactory
import net.folivo.trixnity.crypto.driver.pkencryption.PkDecryptionFactory
import net.folivo.trixnity.crypto.driver.pkencryption.PkEncryptionFactory
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessageFactory
import net.folivo.trixnity.crypto.driver.sas.MacFactory
import net.folivo.trixnity.crypto.driver.sas.SasFactory
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.reflect.KClass


interface CryptoDriver {

    val keyFactory : KeyFactory

    val olmFactory : OlmFactory

    val megolmFactory : MegolmFactory

    val pkEncryption: PkEncryptionFactory
    val pkDecryption: PkDecryptionFactory
    val pkMessage : PkMessageFactory

    val sasFactory : SasFactory
    val macFactory : MacFactory
}

class Bytes(val value: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as Bytes

        return value.contentEquals(other.value)
    }

    override fun hashCode(): Int {
        return value.contentHashCode()
    }
}

open class CryptoDriverException(throwable: Throwable) : RuntimeException(throwable.message, throwable)

inline fun <A: AutoCloseable, R> useAll(a: () -> A, block: (A) -> R): R =
    a().use { block(it) }

inline fun <A: AutoCloseable, B: AutoCloseable, R> useAll(a: () -> A, b: (A) -> B, block: (A, B) -> R): R =
    a().use { a -> b(a).use { b -> block(a, b) } }