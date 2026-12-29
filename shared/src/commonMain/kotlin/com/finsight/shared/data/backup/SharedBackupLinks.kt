package com.finsight.shared.data.backup

import com.finsight.shared.data.local.entity.SharedTransactionEntity
import com.finsight.shared.domain.money.LinkedMovementKind
import com.finsight.shared.domain.money.LinkedMovements

/** Maps backup positions to local IDs while reserving each ledger share only once. */
internal class SharedBackupLinks(
    private val sources: Map<Int, SharedTransactionEntity>,
    allocated: Map<Long, List<Long>> = emptyMap(),
    private val onUnlinked: (() -> Unit)? = null
) {
    private val available = sources.values.associate { row ->
        row.id to LinkedMovements.availableMinor(row.amountMinor, allocated[row.id].orEmpty())
    }.toMutableMap()

    fun sourceId(position: Int?, kind: LinkedMovementKind, currency: String, amountMinor: Long): Long? {
        if (position == null) return null
        val row = sources[position]
        val remaining = row?.let { available[it.id] } ?: 0L
        if (row != null && !row.isDeleted && amountMinor > 0 && amountMinor <= remaining &&
            LinkedMovements.eligible(kind, row.transactionType, row.isRefund, row.currency, currency)
        ) {
            available[row.id] = remaining - amountMinor
            return row.id
        }
        if (onUnlinked == null) {
            throw IllegalArgumentException("A goal contribution or loan repayment in this backup is linked to an invalid transaction share.")
        }
        onUnlinked.invoke()
        return null
    }
}
