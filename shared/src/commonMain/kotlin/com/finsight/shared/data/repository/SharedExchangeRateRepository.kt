package com.finsight.shared.data.repository

import com.finsight.shared.data.local.entity.SharedExchangeRateEntity
import kotlinx.coroutines.flow.Flow

interface SharedExchangeRateRepository {
    fun observeAll(): Flow<List<SharedExchangeRateEntity>>
}
