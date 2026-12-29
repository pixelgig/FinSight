package com.finsight.shared.data.repository

import com.finsight.shared.data.local.entity.SharedMerchantMappingEntity

interface SharedMerchantMappingRepository {
    suspend fun getByMerchant(merchantName: String): SharedMerchantMappingEntity?
}
