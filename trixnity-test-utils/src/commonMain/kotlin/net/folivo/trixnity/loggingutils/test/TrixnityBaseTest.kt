package net.folivo.trixnity.loggingutils.test

open class TrixnityBaseTest: TrixnityLoggedTest, CoroutineTest {
    override val testScope = CoroutineTestScope()
}