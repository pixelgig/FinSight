package com.finsight.shared.data.repository

import com.finsight.shared.data.local.dao.SharedCategoryDao
import com.finsight.shared.data.model.SharedCategory
import com.finsight.shared.data.repository.mapper.toDomain
import com.finsight.shared.data.repository.mapper.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSharedCategoryRepository(
    private val dao: SharedCategoryDao
) : SharedCategoryRepository {
    override fun observeCategories(): Flow<List<SharedCategory>> =
        dao.observeCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): SharedCategory? =
        dao.getById(id)?.toDomain()

    override suspend fun countCategories(): Int =
        dao.countCategories()

    override suspend fun insertCategories(categories: List<SharedCategory>) {
        dao.insertAll(categories.map { it.toEntity() })
    }

    override suspend fun insertCategory(category: SharedCategory): Long =
        dao.appendCustom(category.toEntity())

    override suspend fun updateCategory(category: SharedCategory) {
        dao.update(category.toEntity())
    }

    override suspend fun deleteCategory(id: Long): Boolean =
        dao.deleteNonSystem(id) > 0
}
