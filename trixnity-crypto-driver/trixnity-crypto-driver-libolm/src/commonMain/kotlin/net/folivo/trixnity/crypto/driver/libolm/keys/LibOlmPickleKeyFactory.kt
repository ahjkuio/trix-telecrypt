package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.PickleKeyFactory
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64

object LibOlmPickleKeyFactory : PickleKeyFactory {
    override fun invoke(value: ByteArray?): LibOlmPickleKey =
        invoke(value?.let(UnpaddedBase64::encode))

    override fun invoke(value: String?): LibOlmPickleKey =
        value?.let(::LibOlmPickleKey) ?: invoke("")

    override fun invoke(): LibOlmPickleKey = invoke("")
}