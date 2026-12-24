package ru.astrainteractive.aspekt.module.autocrop.util

import ru.astrainteractive.aspekt.module.autocrop.model.AutoCropConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoCropConfigurationExtTest {

    @Test
    fun GIVEN_min_below_max_WHEN_drop_amounts_are_computed_THEN_max_is_exclusive() {
        val amounts = AutoCropConfiguration(min = 1, max = 4).dropAmountsOrNull()

        assertEquals(1..3, amounts)
    }

    @Test
    fun GIVEN_equal_min_and_max_WHEN_drop_amounts_are_computed_THEN_range_holds_only_that_amount() {
        val amounts = AutoCropConfiguration(min = 2, max = 2).dropAmountsOrNull()

        assertEquals(2..2, amounts)
    }

    @Test
    fun GIVEN_default_zero_bounds_WHEN_drop_amounts_are_computed_THEN_null_is_returned() {
        val amounts = AutoCropConfiguration().dropAmountsOrNull()

        assertNull(amounts)
    }

    @Test
    fun GIVEN_min_above_max_WHEN_drop_amounts_are_computed_THEN_null_is_returned() {
        val amounts = AutoCropConfiguration(min = 5, max = 2).dropAmountsOrNull()

        assertNull(amounts)
    }

    @Test
    fun GIVEN_negative_min_WHEN_drop_amounts_are_computed_THEN_null_is_returned() {
        val amounts = AutoCropConfiguration(min = -1, max = 3).dropAmountsOrNull()

        assertNull(amounts)
    }
}
