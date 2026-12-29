package com.finsight.tracker.di

import android.app.Application
import android.content.Context
import com.finsight.tracker.FinSightApplication
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** AppForegroundState reads FinSightApplication's flag on every call, as ConscienceManager's cast did. */
class AppForegroundModuleTest {

    @Test
    fun `reads the application's foreground flag at call time`() {
        val app = mockk<FinSightApplication> { every { isAppInForeground } returnsMany listOf(true, false) }
        val context = mockk<Context> { every { applicationContext } returns app }

        val state = AppForegroundModule.provideAppForegroundState(context)

        assertTrue(state.isInForeground())
        assertFalse(state.isInForeground())
    }

    @Test
    fun `passes on the application's backgrounding`() {
        val left = MutableSharedFlow<Unit>()
        val app = mockk<FinSightApplication> { every { backgrounded } returns left }
        val context = mockk<Context> { every { applicationContext } returns app }

        assertSame(left, AppForegroundModule.provideAppForegroundState(context).backgrounded)
    }

    @Test
    fun `is false under another Application`() {
        val context = mockk<Context> { every { applicationContext } returns mockk<Application>() }

        assertFalse(AppForegroundModule.provideAppForegroundState(context).isInForeground())
    }
}
