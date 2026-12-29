package com.finsight.tracker.data.ledger

import com.finsight.tracker.data.database.entity.AccountBalanceEntity
import com.finsight.tracker.utils.CurrencyFormatter

/** The account's currency, read from this (newest) row: see [CurrencyFormatter.resolveAccountCurrency]. */
val AccountBalanceEntity.resolvedCurrency: String
    get() = CurrencyFormatter.resolveAccountCurrency(sourceType, currency, bankName, currencyChosen)
