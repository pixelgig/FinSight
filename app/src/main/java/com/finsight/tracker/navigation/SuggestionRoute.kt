package com.finsight.tracker.navigation

import com.finsight.tracker.domain.model.SuggestionDraft

/** The pre-filled Add form a suggestion opens (#994). */
fun SuggestionDraft.toRoute() = AddTransaction(
    amount = amount,
    merchant = merchant,
    bankName = bankName,
    accountLast4 = accountLast4,
    currency = currency,
    type = type,
    dateTime = dateTime,
    unrecognizedSmsId = unrecognizedSmsId,
)
