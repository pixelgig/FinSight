package com.finsight.tracker.presentation.chat

import com.finsight.tracker.data.repository.QuickAction

/**
 * Deterministic fast-path router for common personal-finance questions.
 *
 * When a user's question maps cleanly to one of FinSight's built-in [QuickAction]s
 * (and doesn't ask for a specific merchant, custom date, or write action like adding
 * or deleting a transaction), it is answered immediately from the local database
 * with zero model RAM, zero latency, and full offline support.
 */
object HybridAskRouter {

    private val WRITE_OR_SPECIFIC_HINTS = listOf(
        "add ", "added", "log ", "record ", "spent ", "paid ", "bought ",
        "delete", "remove", "edit", "update", "change", "split", "yesterday",
        "last week", "today", "jan", "feb", "mar", "apr", "may", "jun",
        "jul", "aug", "sep", "oct", "nov", "dec", "202", "₹", "$", "€", "£"
    )

    fun match(rawMessage: String): QuickAction? {
        val text = rawMessage.trim().lowercase()
        if (text.isEmpty() || text.length > 80) return null
        if (WRITE_OR_SPECIFIC_HINTS.any { text.contains(it) }) return null

        return when {
            isBillsQuery(text) -> QuickAction.BILLS
            isBudgetsQuery(text) -> QuickAction.BUDGETS
            isCompareMonthQuery(text) -> QuickAction.COMPARE_MONTH
            isTopCategoriesQuery(text) -> QuickAction.TOP_CATEGORIES
            isMonthSpendQuery(text) -> QuickAction.MONTH_SPEND
            else -> null
        }
    }

    private fun isBillsQuery(text: String): Boolean =
        text.contains("bill") ||
            text.contains("subscription") ||
            text.contains("upcoming payment") ||
            text.contains("due soon") ||
            text.contains("what's due") ||
            text.contains("whats due") ||
            text.contains("payments due")

    private fun isBudgetsQuery(text: String): Boolean =
        text.contains("budget") ||
            text.contains("spending limit") ||
            text.contains("how much left") ||
            text.contains("over budget")

    private fun isCompareMonthQuery(text: String): Boolean =
        text.contains("compare") ||
            text.contains("vs last month") ||
            text.contains("versus last month") ||
            text.contains("more than last month") ||
            text.contains("less than last month") ||
            (text.contains("last month") && text.contains("this month"))

    private fun isTopCategoriesQuery(text: String): Boolean =
        text.contains("top categor") ||
            text.contains("biggest categor") ||
            text.contains("where did my money go") ||
            text.contains("most on") ||
            text.contains("spending breakdown")

    private fun isMonthSpendQuery(text: String): Boolean =
        text.contains("spend this month") ||
            text.contains("spent this month") ||
            text.contains("monthly spend") ||
            text.contains("month spend") ||
            text.contains("total this month") ||
            text == "this month" ||
            text == "month"
}
