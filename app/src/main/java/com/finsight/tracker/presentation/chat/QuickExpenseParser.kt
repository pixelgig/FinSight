package com.finsight.tracker.presentation.chat

import com.finsight.tracker.data.database.entity.TransactionType
import com.finsight.tracker.data.model.TransactionDraft
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Deterministic, zero-LLM parser for casual English & Hinglish entries like:
 * - "dinner 450"
 * - "spent 80 via credit card for petrol yesterday"
 * - "parso 250 ka pizza khaya"
 * - "kal 120 chai piya"
 * - "received 5000 salary"
 *
 * Returns a [TransactionDraft] for the user's confirmation card (never auto-saved),
 * so quick text logging works instantaneously offline on every phone — even with no
 * on-device AI model downloaded.
 */
object QuickExpenseParser {

    private val INCOME_HINTS = listOf(
        "received", "got paid", "salary", "refund", "cashback", "earned", "income", "freelance",
        "mila", "mile", "aaya", "aayi", "aaye", "salary aayi", "paisa aaya"
    )
    private val EXPENSE_HINTS = listOf(
        "paid", "spent", "bought", "ordered", "add", "logged", "bill", "rent", "dinner",
        "lunch", "breakfast", "coffee", "tea", "chai", "snack", "pizza", "uber", "ola", "cab",
        "auto", "groceries", "grocery", "shopping", "movie", "fuel", "petrol", "diesel", "medicine",
        "khaya", "piya", "liya", "diya", "diye", "bhara", "kharch", "kharida", "kharidi", "karwaya"
    )

    // Matches optional currency symbol/code + amount (e.g. "₹450", "$12.50", "450", "1,200.50")
    private val AMOUNT_REGEX = Regex(
        "(?:(₹|rs\\.?|inr|\\$|usd|€|eur|£|gbp)\\s*)?(\\d{1,3}(?:,\\d{2,3})+|\\d+)(?:\\.(\\d{1,2}))?(?:\\s*(₹|rs\\.?|inr|\\$|usd|€|eur|£|gbp))?",
        RegexOption.IGNORE_CASE
    )

    private val LEADING_VERBS = Regex(
        "^(?:i\\s+)?(?:just\\s+)?(?:paid|spent|bought|ordered|add|log|record|received|got|maine|mene)\\s+",
        RegexOption.IGNORE_CASE
    )
    private val TRAILING_VERBS = Regex(
        "\\b(?:khaya|piya|liya|diya|diye|bhara|kharch|kharida|kharidi|karwaya|mila|mile|aaya|aayi|aaye|kiya|liye|gaya|gaye)\\b",
        RegexOption.IGNORE_CASE
    )
    private val PAYMENT_METHOD_REGEX = Regex(
        "\\b(?:via|using|through|with|by|se)\\s+(credit\\s+card|debit\\s+card|card|upi|gpay|phonepe|paytm|cash|net\\s*banking)\\b",
        RegexOption.IGNORE_CASE
    )
    private val FILLER_WORDS = Regex(
        "\\b(?:for|on|at|to|from|in|by|of|the|a|an|my|via|using|through|with|rs|inr|usd|eur|gbp|today|yesterday|aaj|kal|parso|ka|ki|ke|ko|me|mein|se|par|pe|rupaye|rupees)\\b",
        RegexOption.IGNORE_CASE
    )
    private val MULTI_SPACE = Regex("\\s+")

    fun parse(
        rawMessage: String,
        baseCurrency: String,
        defaultAccountLabel: String = "Cash",
        categoryResolver: (String) -> String = { "Others" },
    ): TransactionDraft? {
        val trimmed = rawMessage.trim()
        if (trimmed.isEmpty() || trimmed.length > 100 || trimmed.contains("?")) return null

        val lower = trimmed.lowercase()
        val amountMatch = AMOUNT_REGEX.find(trimmed) ?: return null
        val whole = amountMatch.groupValues[2].replace(",", "")
        val frac = amountMatch.groupValues[3]
        val amountStr = if (frac.isNotEmpty()) "$whole.$frac" else whole
        val amount = runCatching { BigDecimal(amountStr) }.getOrNull() ?: return null
        if (amount.signum() <= 0) return null

        val rawCurrency = amountMatch.groupValues[1].ifBlank { amountMatch.groupValues[4] }
        val currency = resolveCurrency(rawCurrency) ?: baseCurrency

        val isIncome = INCOME_HINTS.any { lower.contains(it) }
        val hasExpenseHint = EXPENSE_HINTS.any { lower.contains(it) }

        // Require either a clear action/spending word or a very short "<label> <amount>" shape (<= 4 words).
        val words = trimmed.split(MULTI_SPACE).filter { it.isNotBlank() }
        if (!isIncome && !hasExpenseHint && words.size > 4) return null

        val paymentHint = PAYMENT_METHOD_REGEX.find(trimmed)?.groupValues?.get(1)
            ?.replace(MULTI_SPACE, " ")
            ?.trim()
            ?.split(" ")
            ?.joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
        val accountLabel = paymentHint ?: defaultAccountLabel

        val merchantRaw = trimmed.removeRange(amountMatch.range)
            .replace(PAYMENT_METHOD_REGEX, " ")
            .replace(LEADING_VERBS, "")
            .replace(TRAILING_VERBS, " ")
            .replace(FILLER_WORDS, " ")
            .replace(Regex("[^\\p{L}\\p{N}&' .-]+"), " ")
            .replace(MULTI_SPACE, " ")
            .trim()

        val itemText = merchantRaw.ifBlank { if (isIncome) "Income" else "Expense" }
            .split(" ")
            .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
        val merchant = friendlyMerchantFor(itemText, isIncome)

        val type = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE
        val date = when {
            lower.contains("parso") -> LocalDate.now().minusDays(2)
            lower.contains("yesterday") || lower.contains("kal") -> LocalDate.now().minusDays(1)
            else -> LocalDate.now()
        }

        val resolvedCategory = when {
            isIncome && merchantRaw.contains("salary", ignoreCase = true) -> "Salary"
            itemText.equals("Petrol", ignoreCase = true) || itemText.equals("Diesel", ignoreCase = true) || itemText.equals("Fuel", ignoreCase = true) -> "Transportation"
            isFoodItem(itemText) -> "Food & Dining"
            else -> categoryResolver(itemText)
        }

        return TransactionDraft(
            amount = amount,
            currency = currency,
            date = date,
            merchant = merchant,
            category = resolvedCategory,
            type = type,
            bankName = null,
            accountLast4 = null,
            accountLabel = accountLabel,
            sourceText = trimmed,
            amountInMessage = true,
        )
    }

    private fun isFoodItem(item: String): Boolean {
        val k = item.lowercase()
        return listOf("pizza", "burger", "dinner", "lunch", "breakfast", "snack", "biryani", "food", "meal", "coffee", "tea", "chai", "maggi", "dosa", "roti", "sabzi")
            .any { k == it || k.contains(it) }
    }

    private fun friendlyMerchantFor(item: String, isIncome: Boolean): String {
        if (isIncome) return item
        val k = item.lowercase()
        return when {
            k == "petrol" || k == "diesel" || k == "fuel" || k == "cng" -> "Fuel Station"
            k == "coffee" || k == "tea" || k == "chai" -> "Cafe"
            k == "groceries" || k == "grocery" || k == "vegetables" || k == "sabzi" || k == "milk" -> "Grocery Store"
            isFoodItem(item) -> "Food Shop"
            k == "medicine" || k == "medicines" || k == "tablets" || k == "pharmacy" -> "Pharmacy"
            k == "movie" || k == "tickets" -> "Cinema"
            k == "auto" || k == "cab" || k == "taxi" -> "Ride"
            k == "bill" || k == "electricity" || k == "wifi" || k == "internet" -> "Utility Bill"
            else -> item
        }
    }

    private fun resolveCurrency(token: String): String? = when (token.lowercase().trim('.')) {
        "₹", "rs", "inr" -> "INR"
        "$", "usd" -> "USD"
        "€", "eur" -> "EUR"
        "£", "gbp" -> "GBP"
        else -> null
    }
}
