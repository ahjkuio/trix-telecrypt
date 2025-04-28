package net.folivo.trixnity.client.verification

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.client.TestClock
import net.folivo.trixnity.core.model.events.m.key.verification.*
import net.folivo.trixnity.core.model.events.m.key.verification.VerificationCancelEventContent.Code
import net.folivo.trixnity.core.serialization.createMatrixEventJson
import net.folivo.trixnity.loggingutils.test.TrixnityBaseTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class UtilsTest : TrixnityBaseTest() {
    
    private val testScope = TestScope().apply { 
        advanceTimeBy(10.days)
    }
    private val clock = testScope.TestClock()

    @Test
    fun `isVerificationRequestActive » return false when older then 10 minutes`() = runTest {
        isVerificationRequestActive(
            (clock.now() - 11.minutes).toEpochMilliseconds(),
            clock
        ) shouldBe false
    }

    @Test
    fun `isVerificationRequestActive » return false when older newer 10 minutes`() = runTest {
        isVerificationRequestActive(
            (clock.now() + 6.minutes).toEpochMilliseconds(),
            clock
        ) shouldBe false
    }

    @Test
    fun `isVerificationRequestActive » return false when state is cancel`() = runTest {
        isVerificationRequestActive(
            clock.now().toEpochMilliseconds(),
            clock,
            ActiveVerificationState.Cancel(VerificationCancelEventContent(Code.User, "", null, null), false)
        ) shouldBe false
    }

    @Test
    fun `isVerificationRequestActive » return false when state is done`() = runTest {
        isVerificationRequestActive(
            clock.now().toEpochMilliseconds(),
            clock,
            ActiveVerificationState.Done
        ) shouldBe false
    }

    @Test
    fun `isVerificationRequestActive » return true when active`() = runTest {
        isVerificationRequestActive(
            clock.now().toEpochMilliseconds(),
            clock,
            ActiveVerificationState.Ready("", setOf(), null, "t") {}
        ) shouldBe true
    }

    @Test
    fun `createSasCommitment » create sas commitment`() = runTest {
        createSasCommitment(
            "publicKey",
            VerificationStartEventContent.SasStartEventContent(
                "AAAAAA",
                hashes = setOf(SasHash.Sha256),
                keyAgreementProtocols = setOf(SasKeyAgreementProtocol.Curve25519HkdfSha256),
                messageAuthenticationCodes = setOf(
                    SasMessageAuthenticationCode.HkdfHmacSha256,
                ),
                shortAuthenticationString = setOf(SasMethod.Decimal, SasMethod.Emoji),
                transactionId = "transaction",
                relatesTo = null
            ),
            createMatrixEventJson()
        ) shouldBe "+w/v2hp3vXNFmn3RKqUKzq/BzSRwE8WzX5fNC83LFLE"
    }
}