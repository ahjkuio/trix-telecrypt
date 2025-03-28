package net.folivo.trixnity.olm

private fun newOlmPkEncryption(): OlmPkEncryptionPointer
    = js("(new Olm.PkEncryption())")

actual class OlmPkEncryption private constructor() : WantsToBeFree {
    internal actual val ptr: OlmPkEncryptionPointer =
        rethrow { newOlmPkEncryption() }

    actual companion object {
        actual suspend fun create(recipientKey: String): OlmPkEncryption {
            initOlm()
            return OlmPkEncryption().apply {
                rethrow { ptr.set_recipient_key(recipientKey) }
            }
        }
    }

    actual override fun free() = ptr.free()

    actual fun encrypt(plainText: String): OlmPkMessage {
        val message = rethrow { ptr.encrypt(plainText) }
        return OlmPkMessage(message.ciphertext, message.mac, message.ephemeral)
    }

}