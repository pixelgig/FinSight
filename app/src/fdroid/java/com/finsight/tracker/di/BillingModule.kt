package com.finsight.tracker.di

import com.finsight.tracker.billing.EntitlementSource
import com.finsight.tracker.billing.FdroidBillingGateway
import com.finsight.tracker.billing.PurchaseGateway
import com.finsight.tracker.billing.PurchaseLauncher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt bindings for the F-Droid flavor. The always-Pro stub satisfies all
 * three billing interfaces so the shared `main` code compiles unchanged.
 * Standard flavor has a sibling module wiring the real Play impl.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {

    @Binds
    @Singleton
    abstract fun bindPurchaseGateway(impl: FdroidBillingGateway): PurchaseGateway

    @Binds
    @Singleton
    abstract fun bindEntitlementSource(impl: FdroidBillingGateway): EntitlementSource

    @Binds
    @Singleton
    abstract fun bindPurchaseLauncher(impl: FdroidBillingGateway): PurchaseLauncher
}
