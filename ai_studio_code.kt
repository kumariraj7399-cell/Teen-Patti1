package com.cardmath.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardProbabilityEngineTest {

    @Test
    fun `presets and reset update remaining card count`() {
        val engine = CardProbabilityEngine()
        assertEquals(52, engine.remainingCards)

        engine.setRemainingCount(35)
        assertEquals(35, engine.remainingCards)

        engine.subtractOneCard()
        assertEquals(34, engine.remainingCards)

        engine.setRemainingCount(33)
        assertEquals(33, engine.remainingCards)

        engine.reset()
        assertEquals(52, engine.remainingCards)
    }

    @Test
    fun `observing low cards increases remaining high card probability`() {
        val engine = CardProbabilityEngine()
        val initialHigh = engine.snapshot().primaryPercent

        repeat(5) { engine.subtractLowCard() }
        val updatedHigh = engine.snapshot().primaryPercent

        assertEquals(47, engine.remainingCards)
        assertTrue(updatedHigh > initialHigh)
    }

    @Test
    fun `teen patti mode calculates non-zero 3-card probabilities and handles zero deck`() {
        val engine = CardProbabilityEngine()
        engine.switchMode(GameMode.TEEN_PATTI)
        engine.setRemainingCount(33)

        val snap = engine.snapshot()
        assertEquals(GameMode.TEEN_PATTI, snap.mode)
        assertTrue(snap.primaryPercent in 50.0..95.0)
        assertTrue(snap.tertiaryPercent > 20.0)

        engine.setRemainingCount(0)
        val emptySnap = engine.snapshot()
        assertEquals(0.0, emptySnap.primaryPercent, 0.001)
    }
}