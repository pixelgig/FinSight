package com.finsight.shared.domain.usecase

import com.finsight.shared.FinSightSharedFacade
import com.finsight.shared.SharedSubscriptionItem
import com.finsight.shared.data.SharedDataGraph
import com.finsight.shared.data.SharedLedgerScope
import com.finsight.shared.data.util.currentTimeMillis
import com.finsight.shared.domain.money.SubscriptionRecognition
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.TimeZone

/** Records a payment the user already made and optionally advances its bill. */
object BillPayments {
    fun forProfile(profileId: String): ScopedBillPayments =
        ScopedBillPayments(SharedDataGraph.scope(profileId))

    fun forLedger(facade: FinSightSharedFacade): ScopedBillPayments =
        ScopedBillPayments(facade.ledgerScope)

    suspend fun complete(subscription: SharedSubscriptionItem, nextDueEpochMillis: Long?, logExpense: Boolean): Boolean =
        forProfile(SharedDataGraph.activeProfileId()).complete(subscription, nextDueEpochMillis, logExpense)
}

class ScopedBillPayments internal constructor(private val scope: SharedLedgerScope) {
    private val graph get() = scope.graph()

    suspend fun complete(subscription: SharedSubscriptionItem, nextDueEpochMillis: Long?, logExpense: Boolean): Boolean {
        val due = subscription.nextPaymentEpochMillis ?: return false
        return try {
            graph.database.ledgerDao().completeBill(
                id = subscription.id,
                expectedDue = due,
                nextDue = nextDueEpochMillis,
                confirmedAmount = subscription.amountMinor,
                confirmedCurrency = subscription.currency,
                logExpense = logExpense,
                now = currentTimeMillis()
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            false
        }
    }

    suspend fun completeReminder(
        subscription: SharedSubscriptionItem,
        nextDueEpochMillis: Long,
        logExpense: Boolean,
        isAuthorized: () -> Boolean
    ): Boolean {
        val due = subscription.nextPaymentEpochMillis ?: return false
        val next = SubscriptionRecognition.nextDue(
            due, subscription.billingCadence, subscription.billingAnchorDay, TimeZone.currentSystemDefault()
        ) ?: return false
        if (next != nextDueEpochMillis) return false
        return authorizedWrite(isAuthorized) { allowed ->
            graph.database.ledgerDao().completeBill(
                id = subscription.id,
                expectedDue = due,
                nextDue = next,
                confirmedAmount = subscription.amountMinor,
                confirmedCurrency = subscription.currency,
                logExpense = logExpense,
                now = null,
                expectedCreated = subscription.createdAtEpochMillis,
                expectedRevision = subscription.updatedAtEpochMillis,
                isAuthorized = allowed
            )
        }
    }

    suspend fun skipReminder(
        subscription: SharedSubscriptionItem,
        nextDueEpochMillis: Long,
        isAuthorized: () -> Boolean
    ): Boolean {
        val due = subscription.nextPaymentEpochMillis ?: return false
        return authorizedWrite(isAuthorized) { allowed ->
            graph.database.ledgerDao().skipBill(
                subscription.id, due, subscription.createdAtEpochMillis, subscription.updatedAtEpochMillis,
                now = null, expectedNext = nextDueEpochMillis, isAuthorized = allowed
            )
        }
    }

    private suspend fun authorizedWrite(isAuthorized: () -> Boolean, write: suspend (() -> Boolean) -> Boolean): Boolean {
        val selection = SharedDataGraph.currentSelection()
        val allowed = {
            scope.available && selection.profileId == scope.profileId &&
                SharedDataGraph.currentSelection() === selection && isAuthorized()
        }
        return try {
            allowed() && write(allowed)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            false
        }
    }
}
