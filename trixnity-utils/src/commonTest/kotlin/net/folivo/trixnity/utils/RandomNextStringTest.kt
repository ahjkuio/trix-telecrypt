package net.folivo.trixnity.utils

import io.kotest.matchers.string.shouldHaveLength
import net.folivo.trixnity.loggingutils.test.Logged
import kotlin.random.Random
import kotlin.test.Test

class RandomNextStringTest : Logged {
    @Test
    fun shouldCreateRandomString() {
        repeat(1_000) { i ->
            Random.nextString(i) shouldHaveLength i
        }
    }
}