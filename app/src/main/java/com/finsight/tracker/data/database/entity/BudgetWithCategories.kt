package com.finsight.tracker.data.database.entity

import androidx.room3.Embedded
import androidx.room3.Relation
import com.finsight.core.decimal.Decimal
import com.finsight.core.decimal.Decimals
import com.finsight.core.decimal.plus

data class BudgetWithCategories(
    @Embedded val budget: BudgetEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["budget_id"])
    val categories: List<BudgetCategoryEntity>
) {
    val totalBudgetAmount: Decimal
        get() {
            val overallAmount = budget.limitAmount
            return if (overallAmount > Decimals.ZERO) overallAmount
            else categories.fold(Decimals.ZERO) { acc, cat -> acc + cat.budgetAmount }
        }
}
