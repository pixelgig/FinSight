package com.finsight.tracker.data.manager

import com.finsight.tracker.data.database.entity.BuiltinCategoryNames
import com.finsight.tracker.data.database.entity.TransactionEntity
import com.finsight.tracker.data.database.entity.TransactionType

/**
 * Automatically identifies likely self-transfers when:
 * 1. The normalized merchant/counterparty name matches the user's own profile name,
 * 2. The SMS body shows the same sender and receiver name (e.g. "from X to X"), or
 * 3. The SMS body explicitly states "self transfer" / "own account".
 *
 * Runs after custom merchant mappings and before user rules so user choices
 * always take precedence and every transaction stays fully editable.
 */
object SelfTransferMatcher {

    const val CATEGORY_KEY = "Self Transfer"

    private val TITLE_PREFIXES = Regex("^(mr|mrs|ms|dr|shri|smt|prof)\\.?\\s+")
    private val NON_ALNUM = Regex("[^a-z0-9 ]+")
    private val MULTI_SPACE = Regex("\\s+")
    private val FROM_TO_PATTERN = Regex(
        "\\b(?:from|by)\\s+([a-z][a-z .]{2,40}?)\\s+to\\s+([a-z][a-z .]{2,40}?)(?:\\s+(?:on|via|ref|upi|imps|neft|rtgs|avl|bal)|[.,;]|$)",
        RegexOption.IGNORE_CASE
    )

    private val EXPLICIT_PHRASES = listOf(
        "self transfer",
        "self-transfer",
        "transfer to self",
        "transfer to own",
        "own account transfer",
        "to your own account"
    )

    fun isSelfTransfer(
        merchantName: String,
        smsBody: String?,
        userName: String?,
    ): Boolean {
        val bodyLower = smsBody.orEmpty().lowercase()
        if (EXPLICIT_PHRASES.any { bodyLower.contains(it) }) return true

        val normalizedUser = normalize(userName.orEmpty())
        val normalizedMerchant = normalize(merchantName)
        if (normalizedUser.length >= 3 && normalizedMerchant.isNotEmpty() && namesMatch(normalizedUser, normalizedMerchant)) {
            return true
        }

        val match = FROM_TO_PATTERN.find(bodyLower)
        if (match != null) {
            val sender = normalize(match.groupValues[1])
            val receiver = normalize(match.groupValues[2])
            if (sender.length >= 3 && receiver.length >= 3 && namesMatch(sender, receiver)) {
                return true
            }
        }
        return false
    }

    fun applyIfSelfTransfer(
        entity: TransactionEntity,
        userName: String?,
        smsBody: String?,
    ): TransactionEntity {
        if (!isSelfTransfer(entity.merchantName, smsBody, userName)) return entity
        return entity.copy(
            category = BuiltinCategoryNames.current(CATEGORY_KEY),
            transactionType = TransactionType.TRANSFER
        )
    }

    internal fun normalize(raw: String): String =
        raw.lowercase()
            .trim()
            .replace(TITLE_PREFIXES, "")
            .replace(NON_ALNUM, " ")
            .replace(MULTI_SPACE, " ")
            .trim()

    private fun namesMatch(a: String, b: String): Boolean {
        if (a == b) return true
        // Require at least two tokens before matching prefix/subset to avoid false positives on short first names.
        val tokensA = a.split(" ").filter { it.length >= 2 }
        val tokensB = b.split(" ").filter { it.length >= 2 }
        if (tokensA.size >= 2 && tokensB.size >= 2) {
            return tokensA.containsAll(tokensB) || tokensB.containsAll(tokensA)
        }
        return false
    }
}
