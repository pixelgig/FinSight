package com.finsight.tracker.data.manager

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SelfTransferMatcherTest {

    @Test
    fun matchesWhenUserNameEqualsMerchant() {
        assertTrue(SelfTransferMatcher.isSelfTransfer("Aarav Sharma", null, "Aarav Sharma"))
        assertTrue(SelfTransferMatcher.isSelfTransfer("Mr. Aarav Sharma", null, "aarav sharma"))
    }

    @Test
    fun matchesWhenSenderAndReceiverMatchInSms() {
        val sms = "Rs 5000 transferred from Aarav Sharma to Aarav Sharma via IMPS."
        assertTrue(SelfTransferMatcher.isSelfTransfer("IMPS Transfer", sms, null))
    }

    @Test
    fun matchesExplicitSelfTransferPhrase() {
        val sms = "Your self transfer of Rs 1200 to own account is successful."
        assertTrue(SelfTransferMatcher.isSelfTransfer("HDFC Bank", sms, null))
    }

    @Test
    fun doesNotMatchDifferentPeopleOrShortNames() {
        assertFalse(SelfTransferMatcher.isSelfTransfer("Swiggy", "Paid Rs 350 to Swiggy", "Aarav Sharma"))
        assertFalse(SelfTransferMatcher.isSelfTransfer("Rahul Verma", "from Aarav Sharma to Rahul Verma", "Aarav Sharma"))
        assertFalse(SelfTransferMatcher.isSelfTransfer("A", null, "A"))
    }
}
