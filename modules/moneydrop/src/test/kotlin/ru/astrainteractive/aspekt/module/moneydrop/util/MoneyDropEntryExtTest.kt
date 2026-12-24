@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.moneydrop.util

import ru.astrainteractive.aspekt.module.moneydrop.model.MoneyDropConfiguration
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MoneyDropEntryExtTest {

    private fun buildEntry(min: Double, max: Double): MoneyDropConfiguration.MoneyDropEntry {
        return MoneyDropConfiguration.MoneyDropEntry(
            from = FROM,
            chance = CHANCE,
            min = min,
            max = max
        )
    }

    @Test
    fun GIVEN_min_below_max_WHEN_amount_is_drawn_THEN_amount_is_in_half_open_range() {
        val amount = buildEntry(min = 1.0, max = 5.0).randomAmountOrNull(Random(SEED))

        assertNotNull(amount)
        assertTrue(amount >= 1.0 && amount < 5.0)
    }

    @Test
    fun GIVEN_equal_bounds_WHEN_amount_is_drawn_THEN_bound_value_is_returned() {
        val amount = buildEntry(min = 2.0, max = 2.0).randomAmountOrNull(Random(SEED))

        assertEquals(2.0, amount)
    }

    @Test
    fun GIVEN_min_above_max_WHEN_amount_is_drawn_THEN_null_is_returned() {
        val amount = buildEntry(min = 5.0, max = 1.0).randomAmountOrNull(Random(SEED))

        assertNull(amount)
    }

    @Test
    fun GIVEN_nan_max_WHEN_amount_is_drawn_THEN_null_is_returned() {
        val amount = buildEntry(min = 1.0, max = Double.NaN).randomAmountOrNull(Random(SEED))

        assertNull(amount)
    }

    @Test
    fun GIVEN_infinite_max_WHEN_amount_is_drawn_THEN_null_is_returned() {
        val amount = buildEntry(min = 1.0, max = Double.POSITIVE_INFINITY).randomAmountOrNull(Random(SEED))

        assertNull(amount)
    }

    private companion object {
        const val FROM = "zombie"
        const val CHANCE = 1.0
        const val SEED = 42
    }
}
