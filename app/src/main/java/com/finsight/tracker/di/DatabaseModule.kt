package com.finsight.tracker.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.finsight.tracker.data.database.DatabaseCallback
import com.finsight.tracker.data.database.FinSightDatabase
import com.finsight.tracker.data.database.FinSightMigrations
import com.finsight.tracker.data.database.dao.AccountBalanceDao
import com.finsight.tracker.data.database.dao.BankNotificationDao
import com.finsight.tracker.data.database.dao.BudgetDao
import com.finsight.tracker.data.database.dao.BudgetSnapshotDao
import com.finsight.tracker.data.database.dao.CardDao
import com.finsight.tracker.data.database.dao.CategoryDao
import com.finsight.tracker.data.database.dao.ChatDao
import com.finsight.tracker.data.database.dao.ExchangeRateDao
import com.finsight.tracker.data.database.dao.GoalDao
import com.finsight.tracker.data.database.dao.LoanDao
import com.finsight.tracker.data.database.dao.MerchantAliasDao
import com.finsight.tracker.data.database.dao.MerchantMappingDao
import com.finsight.tracker.data.database.dao.ProfileDao
import com.finsight.tracker.data.database.dao.RecurringTransactionDao
import com.finsight.tracker.data.database.dao.RefundLinkDao
import com.finsight.tracker.data.database.dao.RuleApplicationDao
import com.finsight.tracker.data.database.dao.RuleDao
import com.finsight.tracker.data.database.dao.SubscriptionDao
import com.finsight.tracker.data.database.dao.TagDao
import com.finsight.tracker.data.database.dao.TransactionDao
import com.finsight.tracker.data.database.dao.TransactionGroupDao
import com.finsight.tracker.data.database.dao.TransactionSplitDao
import com.finsight.tracker.data.database.dao.UnrecognizedSmsDao
import com.finsight.tracker.data.database.dao.WebhookCursorDao
import com.finsight.tracker.data.database.dao.WebhookLogDao
import com.finsight.tracker.data.database.dao.WebhookProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides database-related dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides the singleton instance of FinSightDatabase.
     *
     * @param context Application context
     * @return Configured Room database instance
     */
    @Provides
    @Singleton
    fun provideFinSightDatabase(
        @ApplicationContext context: Context
    ): FinSightDatabase {
        val database = Room.databaseBuilder(
            context,
            FinSightDatabase::class.java,
            FinSightDatabase.DATABASE_NAME
        )
            // Single source of truth lives in FinSightMigrations.ALL_MIGRATIONS.
            .addMigrations(*FinSightMigrations.ALL_MIGRATIONS)
            // System SQLite, the engine Room 2 used on this file. Keeps
            // migrations on the phone's own SQLite (docs/database-migrations.md)
            // rather than switching existing users' databases to a bundled build.
            .setDriver(AndroidSQLiteDriver())

            // Enable auto-migrations
            // Room will automatically detect schema changes between versions

            // Add callback to seed default data on first creation
            .addCallback(DatabaseCallback())

            .build()

        return database
    }

    /**
     * Provides the TransactionDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return TransactionDao for accessing transaction data
     */
    @Provides
    @Singleton
    fun provideTransactionDao(database: FinSightDatabase): TransactionDao {
        return database.transactionDao()
    }

    /**
     * Provides the SubscriptionDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return SubscriptionDao for accessing subscription data
     */
    @Provides
    @Singleton
    fun provideSubscriptionDao(database: FinSightDatabase): SubscriptionDao {
        return database.subscriptionDao()
    }

    /**
     * Provides the ChatDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return ChatDao for accessing chat message data
     */
    @Provides
    @Singleton
    fun provideChatDao(database: FinSightDatabase): ChatDao {
        return database.chatDao()
    }

    /**
     * Provides the MerchantMappingDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return MerchantMappingDao for accessing merchant mapping data
     */
    @Provides
    @Singleton
    fun provideMerchantMappingDao(database: FinSightDatabase): MerchantMappingDao {
        return database.merchantMappingDao()
    }

    /**
     * Provides the MerchantAliasDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return MerchantAliasDao for accessing merchant alias data
     */
    @Provides
    @Singleton
    fun provideMerchantAliasDao(database: FinSightDatabase): MerchantAliasDao {
        return database.merchantAliasDao()
    }

    /**
     * Provides the CategoryDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return CategoryDao for accessing category data
     */
    @Provides
    @Singleton
    fun provideCategoryDao(database: FinSightDatabase): CategoryDao {
        return database.categoryDao()
    }

    /**
     * Provides the AccountBalanceDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return AccountBalanceDao for accessing account balance data
     */
    @Provides
    @Singleton
    fun provideAccountBalanceDao(database: FinSightDatabase): AccountBalanceDao {
        return database.accountBalanceDao()
    }

    /**
     * Provides the UnrecognizedSmsDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return UnrecognizedSmsDao for accessing unrecognized SMS data
     */
    @Provides
    @Singleton
    fun provideUnrecognizedSmsDao(database: FinSightDatabase): UnrecognizedSmsDao {
        return database.unrecognizedSmsDao()
    }

    /**
     * Provides the CardDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return CardDao for accessing card data
     */
    @Provides
    @Singleton
    fun provideCardDao(database: FinSightDatabase): CardDao {
        return database.cardDao()
    }

    /**
     * Provides the RuleDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return RuleDao for accessing rule data
     */
    @Provides
    @Singleton
    fun provideRuleDao(database: FinSightDatabase): RuleDao {
        return database.ruleDao()
    }

    /**
     * Provides the RuleApplicationDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return RuleApplicationDao for accessing rule application data
     */
    @Provides
    @Singleton
    fun provideRuleApplicationDao(database: FinSightDatabase): RuleApplicationDao {
        return database.ruleApplicationDao()
    }

    /**
     * Provides the ExchangeRateDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return ExchangeRateDao for accessing exchange rate data
     */
    @Provides
    @Singleton
    fun provideExchangeRateDao(database: FinSightDatabase): ExchangeRateDao {
        return database.exchangeRateDao()
    }

    /**
     * Provides the BudgetDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return BudgetDao for accessing budget data
     */
    @Provides
    @Singleton
    fun provideBudgetDao(database: FinSightDatabase): BudgetDao {
        return database.budgetDao()
    }

    /**
     * Provides the TransactionSplitDao from the database.
     *
     * @param database The FinSightDatabase instance
     * @return TransactionSplitDao for accessing transaction split data
     */
    @Provides
    @Singleton
    fun provideTransactionSplitDao(database: FinSightDatabase): TransactionSplitDao {
        return database.transactionSplitDao()
    }

    @Provides
    @Singleton
    fun provideBankNotificationDao(database: FinSightDatabase): BankNotificationDao {
        return database.bankNotificationDao()
    }

    @Provides
    @Singleton
    fun provideLoanDao(database: FinSightDatabase): LoanDao {
        return database.loanDao()
    }

    @Provides
    @Singleton
    fun provideTransactionGroupDao(database: FinSightDatabase): TransactionGroupDao {
        return database.transactionGroupDao()
    }

    @Provides
    @Singleton
    fun provideBudgetSnapshotDao(database: FinSightDatabase): BudgetSnapshotDao {
        return database.budgetSnapshotDao()
    }

    @Provides
    @Singleton
    fun provideProfileDao(database: FinSightDatabase): ProfileDao {
        return database.profileDao()
    }

    @Provides
    @Singleton
    fun provideTagDao(database: FinSightDatabase): TagDao {
        return database.tagDao()
    }

    @Provides
    @Singleton
    fun provideRecurringTransactionDao(database: FinSightDatabase): RecurringTransactionDao {
        return database.recurringTransactionDao()
    }

    @Provides @Singleton fun provideWebhookProfileDao(database: FinSightDatabase): WebhookProfileDao = database.webhookProfileDao()
    @Provides @Singleton fun provideWebhookLogDao(database: FinSightDatabase): WebhookLogDao = database.webhookLogDao()
    @Provides @Singleton fun provideWebhookCursorDao(database: FinSightDatabase): WebhookCursorDao = database.webhookCursorDao()
    @Provides @Singleton fun provideGoalDao(database: FinSightDatabase): GoalDao = database.goalDao()

    @Provides @Singleton fun provideRefundLinkDao(database: FinSightDatabase): RefundLinkDao = database.refundLinkDao()
}
