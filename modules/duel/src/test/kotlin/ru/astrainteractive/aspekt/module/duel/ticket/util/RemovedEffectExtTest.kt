@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.util

import ru.astrainteractive.aspekt.module.duel.testRemovedEffect
import kotlin.test.Test
import kotlin.test.assertEquals

class RemovedEffectExtTest {
    @Test
    fun GIVEN_effect_with_two_hidden_effects_WHEN_unfolded_THEN_deepest_comes_first_and_visible_last() {
        val deepest = testRemovedEffect(
            type = "speed",
            durationTicks = 30,
            amplifier = 3
        )
        val middle = testRemovedEffect(
            type = "regeneration",
            durationTicks = 200,
            amplifier = 1,
            hidden = deepest
        )
        val visible = testRemovedEffect(
            type = "strength",
            durationTicks = 100,
            amplifier = 0,
            hidden = middle
        )

        val unfolded = visible.unfoldFromDeepest()

        assertEquals(
            listOf(
                deepest,
                middle.copy(hidden = null),
                visible.copy(hidden = null)
            ),
            unfolded
        )
    }
}
