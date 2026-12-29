package com.finsight.tracker.di

import com.finsight.tracker.core.SmsScanRunning
import com.finsight.tracker.worker.SmsScanManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SmsScanRunningModule {

    @Binds
    abstract fun bindSmsScanRunning(impl: SmsScanManager): SmsScanRunning
}
