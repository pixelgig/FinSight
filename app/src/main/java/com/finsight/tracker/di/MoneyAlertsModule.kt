package com.finsight.tracker.di

import com.finsight.tracker.data.manager.MoneyAlerts
import com.finsight.tracker.data.trip.TripNudges
import com.finsight.tracker.worker.TripNudgeChecker
import com.finsight.tracker.worker.WorkManagerMoneyAlerts
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class MoneyAlertsModule {

    @Binds
    abstract fun bindMoneyAlerts(impl: WorkManagerMoneyAlerts): MoneyAlerts

    @Binds
    abstract fun bindTripNudges(impl: TripNudgeChecker): TripNudges
}
