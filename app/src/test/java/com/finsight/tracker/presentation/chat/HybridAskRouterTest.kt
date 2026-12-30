package com.finsight.tracker.presentation.chat

import com.finsight.tracker.data.repository.QuickAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HybridAskRouterTest {

    @Test
    fun routesCommonQuestionsToQuickActions() {
        assertEquals(QuickAction.MONTH_SPEND, HybridAskRouter.match("How much did I spend this month?"))
        assertEquals(QuickAction.TOP_CATEGORIES, HybridAskRouter.match("What are my top categories?"))
        assertEquals(QuickAction.COMPARE_MONTH, HybridAskRouter.match("Compare this month vs last month"))
        assertEquals(QuickAction.BILLS, HybridAskRouter.match("What bills are due soon?"))
        assertEquals(QuickAction.BUDGETS, HybridAskRouter.match("How are my budgets looking?"))
    }

    @Test
    fun leavesWritesAndSpecificQueriesForLlm() {
        assertNull(HybridAskRouter.match("Add 250 for coffee"))
        assertNull(HybridAskRouter.match("Delete my last transaction"))
        assertNull(HybridAskRouter.match("How much did I spend at Starbucks yesterday?"))
        assertNull(HybridAskRouter.match("Tell me a tip to save for a vacation"))
    }
}
