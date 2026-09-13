package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.calculateTimeRemaining
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Countdown", appName)
    }

    @Test
    fun `calculateTimeRemaining works correctly for future events`() {
        val targetFutureTime = System.currentTimeMillis() + 5000L // 5 seconds in future
        val remaining = calculateTimeRemaining(targetFutureTime)
        assertEquals(0, remaining.days)
        assertEquals(0, remaining.hours)
        assertEquals(0, remaining.minutes)
        assertTrue(remaining.seconds >= 4 && remaining.seconds <= 5)
        assertEquals(false, remaining.hasArrived)
    }

    @Test
    fun `calculateTimeRemaining works correctly for past events`() {
        val targetPastTime = System.currentTimeMillis() - 5000L // 5 seconds in past
        val remaining = calculateTimeRemaining(targetPastTime)
        assertEquals(0, remaining.days)
        assertEquals(0, remaining.hours)
        assertEquals(0, remaining.minutes)
        assertEquals(0, remaining.seconds)
        assertEquals(true, remaining.hasArrived)
    }
}
