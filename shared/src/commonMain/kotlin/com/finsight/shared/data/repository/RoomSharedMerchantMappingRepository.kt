package com.finsight.shared.data.repository

import com.finsight.shared.data.local.dao.SharedMerchantMappingDao
import com.finsight.shared.data.local.entity.SharedMerchantMappingEntity

class RoomSharedMerchantMappingRepository(
    private val dao: SharedMerchantMappingDao
) : SharedMerchantMappingRepository {
    override suspend fun getByMerchant(merchantName: String): SharedMerchantMappingEntity? = dao.getByMerchant(merchantName)
}
