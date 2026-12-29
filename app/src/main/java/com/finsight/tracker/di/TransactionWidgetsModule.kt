package com.finsight.tracker.di

import com.finsight.tracker.core.TransactionWidgets
import com.finsight.tracker.widget.WorkManagerTransactionWidgets
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TransactionWidgetsModule {

    @Binds
    abstract fun bindTransactionWidgets(impl: WorkManagerTransactionWidgets): TransactionWidgets
}
