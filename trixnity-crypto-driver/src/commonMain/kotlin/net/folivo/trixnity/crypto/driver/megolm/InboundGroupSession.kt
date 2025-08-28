package net.folivo.trixnity.crypto.driver.megolm

import net.folivo.trixnity.crypto.driver.keys.PickleKey

interface InboundGroupSession : AutoCloseable {

    val sessionId: String

    val firstKnownIndex: Int

//    fun connected(other: InboundGroupSession): Boolean
//
//    fun compare(other: InboundGroupSession): SessionOrdering
//
//    fun merge(other: InboundGroupSession): InboundGroupSession?
//
//    fun advanceTo(index: Int): Int

    fun decrypt(message: MegolmMessage): DecryptedMessage

    fun exportAt(index: Int): ExportedSessionKey?

    fun exportAtFirstKnownIndex(): ExportedSessionKey

    fun pickle(pickleKey: PickleKey? = null): String

    enum class SessionOrdering {
        EQUAL,
        BETTER,
        WORSE,
        UNCONNECTED
    }

    data class DecryptedMessage (
        val plaintext: String,
        val messageIndex: Int,
    )
}

