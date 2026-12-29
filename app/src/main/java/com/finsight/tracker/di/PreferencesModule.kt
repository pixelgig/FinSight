package com.finsight.tracker.di

import com.finsight.tracker.data.preferences.BackupPreferences
import com.finsight.tracker.data.preferences.BillingPreferences
import com.finsight.tracker.data.preferences.BudgetPreferences
import com.finsight.tracker.data.preferences.CurrencyPreferences
import com.finsight.tracker.data.preferences.InsightPreferences
import com.finsight.tracker.data.preferences.NotificationPreferences
import com.finsight.tracker.data.preferences.PrivacyPreferences
import com.finsight.tracker.data.preferences.RecurringSuggestionPreferences
import com.finsight.tracker.data.preferences.ScanPreferences
import com.finsight.tracker.data.preferences.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Every focused preference contract resolves to the one [UserPreferencesRepository] singleton. */
@Module
@InstallIn(SingletonComponent::class)
abstract class PreferencesModule {

    @Binds
    @Singleton
    abstract fun bindCurrencyPreferences(impl: UserPreferencesRepository): CurrencyPreferences

    @Binds
    @Singleton
    abstract fun bindBudgetPreferences(impl: UserPreferencesRepository): BudgetPreferences

    @Binds
    @Singleton
    abstract fun bindScanPreferences(impl: UserPreferencesRepository): ScanPreferences

    @Binds
    @Singleton
    abstract fun bindPrivacyPreferences(impl: UserPreferencesRepository): PrivacyPreferences

    @Binds
    @Singleton
    abstract fun bindNotificationPreferences(impl: UserPreferencesRepository): NotificationPreferences

    @Binds
    @Singleton
    abstract fun bindBackupPreferences(impl: UserPreferencesRepository): BackupPreferences

    @Binds
    @Singleton
    abstract fun bindBillingPreferences(impl: UserPreferencesRepository): BillingPreferences

    @Binds
    @Singleton
    abstract fun bindRecurringSuggestionPreferences(impl: UserPreferencesRepository): RecurringSuggestionPreferences

    @Binds
    @Singleton
    abstract fun bindInsightPreferences(impl: UserPreferencesRepository): InsightPreferences
}
