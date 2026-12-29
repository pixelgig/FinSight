package com.finsight.tracker.domain.usecase

import com.finsight.tracker.data.database.FinSightDatabase
import com.finsight.tracker.data.database.entity.TransactionEntity
import com.finsight.tracker.data.database.withTransaction
import com.finsight.tracker.data.manager.SmsTransferLinker
import com.finsight.tracker.data.repository.AccountBalanceRepository
import com.finsight.tracker.data.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Domain Use Case for restoring soft-deleted financial transactions.
 * Atomically un-deletes transactions and reapplies account balance effects.
 * Idempotent: safe against repeated invocation / duplicate undo actions.
 */
@Singleton
open class RestoreTransactionUseCase @Inject constructor(
    private val database: FinSightDatabase,
    private val transactionRepository: TransactionRepository,
    private val accountBalanceRepository: AccountBalanceRepository,
    /** Re-pairs transfers with receiving SMS around the rows restored; null in tests that don't need it. */
    private val transferLinker: SmsTransferLinker? = null
) {
    internal open suspend fun <R> runInTransaction(block: suspend () -> R): R =
        database.withTransaction(block)

    /**
     * Restores a single soft-deleted [transaction] entity and updates the account balance.
     * No-op if transaction is not soft-deleted.
     */
    suspend operator fun invoke(transaction: TransactionEntity) {
        if (!transaction.isDeleted) return
        val restored = runInTransaction {
            val current = transactionRepository.getTransactionById(transaction.id) ?: transaction
            if (!current.isDeleted) return@runInTransaction false
            accountBalanceRepository.restoreWithBalanceShift(current) { transactionRepository.undoDeleteTransaction(current) }
            true
        }
        if (restored) transferLinker?.settleChanged(listOf(transaction.id))
    }

    /**
     * Bulk restores a collection of soft-deleted [transactions] within a single database transaction.
     */
    suspend operator fun invoke(transactions: List<TransactionEntity>) {
        val targets = transactions.filter { it.isDeleted }
        if (targets.isEmpty()) return
        val restored = runInTransaction {
            targets.mapNotNull { transaction ->
                val current = transactionRepository.getTransactionById(transaction.id) ?: transaction
                if (!current.isDeleted) return@mapNotNull null
                accountBalanceRepository.restoreWithBalanceShift(current) { transactionRepository.undoDeleteTransaction(current) }
                current.id
            }
        }
        if (restored.isNotEmpty()) transferLinker?.settleChanged(restored)
    }
}
