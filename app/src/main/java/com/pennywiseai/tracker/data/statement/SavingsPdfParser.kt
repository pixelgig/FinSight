package com.pennywiseai.tracker.data.statement

import com.pennywiseai.parser.core.ParsedTransaction
import com.pennywiseai.parser.core.TransactionType

class SavingsPdfParser : PdfStatementParser {
    override fun canHandle(text: String) = SavingsRows.accepts(text)

    override fun parse(text: String) = SavingsRows.parse(text).map { row ->
        ParsedTransaction(
            amount = row.delta.abs(),
            type = if (row.delta.signum() < 0) TransactionType.EXPENSE else TransactionType.INCOME,
            merchant = row.details.take(80),
            reference = row.ref,
            accountLast4 = row.suffix,
            balance = row.balance,
            smsBody = row.details,
            sender = row.bank + " PDF",
            timestamp = row.timestamp,
            bankName = row.bank
        )
    }
}
