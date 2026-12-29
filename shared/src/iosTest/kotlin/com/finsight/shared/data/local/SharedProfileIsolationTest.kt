package com.finsight.shared.data.local

import com.finsight.shared.FinSightSharedFacade
import com.finsight.shared.data.SharedDataGraph
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSHomeDirectory
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Creates and removes only two disposable profile files with synthetic records. */
class SharedProfileIsolationTest {
    @Test
    @OptIn(ExperimentalForeignApi::class)
    fun ledgerPathCreatesMissingDocumentsAndKeepsItsLocation() {
        val home = NSTemporaryDirectory() + NSUUID.UUID().UUIDString
        val documents = "$home/Documents"
        val files = NSFileManager.defaultManager
        try {
            assertEquals("$documents/finsight_fixture.db", documentsDatabasePath("finsight_fixture.db", home))
            assertTrue(files.fileExistsAtPath(documents))
            assertEquals("$documents/finsight_fixture.db", documentsDatabasePath("finsight_fixture.db", home))
        } finally {
            files.removeItemAtPath(home, error = null)
        }
    }

    @Test
    @OptIn(ExperimentalForeignApi::class)
    fun selectedFacadeChangesButAnAlreadyCapturedFacadeKeepsItsLedger() = runTest {
        val previous = FinSightSharedFacade.shared.profileId
        val firstId = NSUUID.UUID().UUIDString.lowercase()
        val secondId = NSUUID.UUID().UUIDString.lowercase()
        try {
            FinSightSharedFacade.selectProfile(firstId)
            val first = FinSightSharedFacade.shared
            val dormant = FinSightSharedFacade()
            first.prepareProfile()
            assertNull(first.addExpenseAndLoadHome(
                merchantName = "Test First", category = "Others", amountMinor = 130, note = null, currency = "USD"
            ).lastError)

            FinSightSharedFacade.selectProfile(secondId)
            val second = FinSightSharedFacade.shared
            second.prepareProfile()
            assertEquals(emptyList(), second.getAllTransactions())
            assertNull(second.addExpenseAndLoadHome(
                merchantName = "Test Second", category = "Others", amountMinor = 235, note = null, currency = "JOD"
            ).lastError)

            // This facade was captured before the switch, as an editor or backup would capture it.
            assertNull(first.addExpenseAndLoadHome(
                merchantName = "Test Original Scope", category = "Others", amountMinor = 71, note = null, currency = "USD"
            ).lastError)
            assertEquals(setOf("Test First", "Test Original Scope"), first.getAllTransactions().map { it.merchantName }.toSet())
            assertEquals(listOf("Test Second"), second.getAllTransactions().map { it.merchantName })
            assertEquals(listOf("JOD"), second.exportBackupWithIds()?.snapshot?.transactions?.map { it.currency })
            assertEquals(listOf("USD", "USD"), first.exportBackupWithIds()?.snapshot?.transactions?.map { it.currency })

            // A reset touches this disposable ledger only. Old or deferred operations
            // cannot export or repopulate it before or after reopening the scope.
            FinSightSharedFacade.fenceProfile(firstId)
            first.clearProfileLedger()
            assertNull(first.exportBackupWithIds())
            first.reopenClearedProfile()
            val reopened = FinSightSharedFacade.facadeForProfile(firstId)
            reopened.prepareProfile()
            assertEquals(emptyList(), reopened.getAllTransactions())
            assertNotNull(dormant.addExpenseAndLoadHome(
                merchantName = "Test Deferred Write", category = "Others", amountMinor = 99, note = null, currency = "USD"
            ).lastError)
            assertFailsWith<IllegalStateException> { first.clearProfileLedger() }
            assertEquals(emptyList(), reopened.getAllTransactions())
            assertEquals(listOf("Test Second"), second.getAllTransactions().map { it.merchantName })
        } finally {
            FinSightSharedFacade.selectProfile(previous)
            for (id in listOf(firstId, secondId)) {
                SharedDataGraph.forProfile(id).database.close()
                val file = "${NSHomeDirectory()}/Documents/finsight_profile_$id.db"
                for (suffix in listOf("", "-shm", "-wal")) {
                    NSFileManager.defaultManager.removeItemAtPath(file + suffix, error = null)
                }
            }
        }
    }

    @Test
    fun invalidProfileNamesCannotBecomeDatabasePaths() {
        assertFailsWith<IllegalArgumentException> { FinSightSharedFacade.facadeForProfile("../pennywise_shared.db") }
    }
}
