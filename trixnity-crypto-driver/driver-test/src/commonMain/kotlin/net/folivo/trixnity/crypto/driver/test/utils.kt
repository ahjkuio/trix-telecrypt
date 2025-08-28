package net.folivo.trixnity.crypto.driver.test

internal fun <A: AutoCloseable, B: AutoCloseable> useMany(a: A, b: B, block: (A, B) -> Unit) {
    a.use { aa ->
        b.use { bb ->
            block(aa, bb)
        }
    }
}