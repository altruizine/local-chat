package com.llamacpp.mobile

import com.llamacpp.mobile.domain.model.ToolCallLimit
import com.llamacpp.mobile.domain.model.parseToolCallRounds
import com.llamacpp.mobile.domain.model.toolCallRoundsError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolCallLimitTest {

    @Test
    fun defaultsToTwelveFiniteRounds() {
        val limit = ToolCallLimit()
        assertFalse(limit.unlimited)
        assertEquals(12, limit.maxRounds)
        assertTrue(limit.allowsAnotherRound(0))
        assertTrue(limit.allowsAnotherRound(11))
        assertFalse(limit.allowsAnotherRound(12))
    }

    @Test
    fun finiteLimitAllowsConfiguredRoundsThenStops() {
        val limit = ToolCallLimit(maxRounds = 30)
        assertTrue(limit.allowsAnotherRound(29))
        assertFalse(limit.allowsAnotherRound(30))
    }

    @Test
    fun unlimitedAllowsRoundsWithoutCap() {
        val limit = ToolCallLimit(unlimited = true, maxRounds = 12)
        assertTrue(limit.allowsAnotherRound(12))
        assertTrue(limit.allowsAnotherRound(100_000))
    }

    @Test
    fun acceptsWholeRoundsBetweenOneAndNineHundredNinetyNine() {
        assertEquals(1, parseToolCallRounds("1"))
        assertEquals(12, parseToolCallRounds(" 12 "))
        assertEquals(999, parseToolCallRounds("999"))
        assertNull(toolCallRoundsError("42"))
    }

    @Test
    fun rejectsInvalidRoundInput() {
        listOf("", "   ", "abc", "0", "-1", "1000", "1.5", "12x").forEach { raw ->
            assertNull(raw, parseToolCallRounds(raw))
            assertNotNull(raw, toolCallRoundsError(raw))
        }
    }

    @Test
    fun reachedMessageNamesRoundsAndPointsToSettings() {
        val message = ToolCallLimit(maxRounds = 25).reachedMessage()
        assertEquals(
            "Stopped after 25 tool-call rounds without a final answer. " +
                "Increase the limit or enable Unlimited in Settings → Tools.",
            message,
        )
    }
}
