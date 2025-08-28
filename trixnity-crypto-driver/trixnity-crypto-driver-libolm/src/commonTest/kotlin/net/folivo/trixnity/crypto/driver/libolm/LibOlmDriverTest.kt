package net.folivo.trixnity.crypto.driver.libolm

import net.folivo.trixnity.crypto.driver.test.AccountTest
import net.folivo.trixnity.crypto.driver.test.GroupSessionTest
import net.folivo.trixnity.crypto.driver.test.PkDecryptionTest
import net.folivo.trixnity.crypto.driver.test.PkEncryptionTest
import net.folivo.trixnity.crypto.driver.test.PkSigningTest
import net.folivo.trixnity.crypto.driver.test.SasTest
import net.folivo.trixnity.crypto.driver.test.SessionTest
import net.folivo.trixnity.crypto.driver.test.UtilityTest

class LibOlmAccountTest : AccountTest(LibOlmCryptoDriver)
class LibOlmGroupSessionText : GroupSessionTest(LibOlmCryptoDriver)
class LibOlmInboundGroupSessionTest : GroupSessionTest(LibOlmCryptoDriver)
class LibOlmPkEncryptionTest : PkEncryptionTest(LibOlmCryptoDriver)
class LibOlmPkDecryptionTest : PkDecryptionTest(LibOlmCryptoDriver)
class LibOlmPkSigningTest : PkSigningTest(LibOlmCryptoDriver)
class LibOlmSasTest : SasTest(LibOlmCryptoDriver)
class LibOlmSessionsTest : SessionTest(LibOlmCryptoDriver)
class LibOlmUtilityTest : UtilityTest(LibOlmCryptoDriver)