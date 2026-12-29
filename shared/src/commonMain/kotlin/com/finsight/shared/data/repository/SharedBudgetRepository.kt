package com.finsight.shared.data.repository

import com.finsight.shared.data.local.entity.SharedBudgetCategoryEntity
import com.finsight.shared.data.local.entity.SharedBudgetEntity
import kotlinx.coroutines.flow.Flow

interface SharedBudgetRepository {
    fun observeBudgets(): Flow<List<SharedBudgetEntity>>
    fun observeBudgetCategories(budgetId: Long): Flow<List<SharedBudgetCategoryEntity>>
    suspend fun upsertBudget(budget: SharedBudgetEntity): Long
    suspend fun replaceBudgetCategories(budgetId: Long, categories: List<SharedBudgetCategoryEntity>)
    suspend fun deleteBudget(id: Long)
}
