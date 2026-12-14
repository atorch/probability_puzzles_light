package atorch.statspuzzles

import atorch.statspuzzles.Feedback.Congratulation
import kotlin.test.Test
import kotlin.test.assertEquals

class FeedbackTest {

    @Test
    fun `a level's first puzzle solved gets the level's first congratulation`() {
        assertEquals(Congratulation.FIRST_IN_LEVEL, Feedback.congratulation(emptySet(), 3, 10))
    }

    @Test
    fun `later puzzles get one of the other congratulations`() {
        assertEquals(Congratulation.ANY, Feedback.congratulation(setOf(0), 3, 10))
        // Solving the first puzzle again.
        assertEquals(Congratulation.ANY, Feedback.congratulation(setOf(3), 3, 10))
    }

    @Test
    fun `solving every puzzle in a level finishes it`() {
        assertEquals(Congratulation.LEVEL_DONE, Feedback.congratulation((0..8).toSet(), 9, 10))
        assertEquals(Congratulation.LEVEL_DONE, Feedback.congratulation((1..9).toSet(), 0, 10))
        // And solving one again after that.
        assertEquals(Congratulation.LEVEL_DONE, Feedback.congratulation((0..9).toSet(), 4, 10))
        // As in the Android app, finishing a level beats solving its first puzzle.
        assertEquals(Congratulation.LEVEL_DONE, Feedback.congratulation(emptySet(), 0, 1))
    }

    @Test
    fun `pick turns any choice into one of the messages`() {
        val messages = arrayOf("a", "b", "c")
        assertEquals("a", Feedback.pick(messages, 0))
        assertEquals("c", Feedback.pick(messages, 5))
        assertEquals("c", Feedback.pick(messages, -1))
        assertEquals("b", Feedback.pick(messages, Int.MAX_VALUE))
        assertEquals("b", Feedback.pick(messages, Int.MIN_VALUE))
    }

    @Test
    fun `answers are shown to 4 decimal places`() {
        assertEquals("0.3333", Feedback.approximately(1.0 / 3))
        assertEquals("0.6667", Feedback.approximately(2.0 / 3))
        assertEquals("-0.2500", Feedback.approximately(-0.25))
        assertEquals("120.0000", Feedback.approximately(120.0))
        assertEquals("0.0000", Feedback.approximately(1e-6))
        // Not in scientific notation.
        assertEquals("100000000000000000000.0000", Feedback.approximately(1e20))
    }
}
