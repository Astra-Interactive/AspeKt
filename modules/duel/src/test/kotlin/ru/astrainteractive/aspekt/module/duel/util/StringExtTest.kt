@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.util

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StringExtTest {
    @Test
    fun GIVEN_canonical_uuid_text_WHEN_uuid_is_found_THEN_the_uuid_is_returned() {
        assertEquals(UUID.fromString(CANONICAL_UUID), CANONICAL_UUID.findUuid())
    }

    @Test
    fun GIVEN_text_that_is_not_a_canonical_uuid_WHEN_uuid_is_found_THEN_null_is_returned() {
        val texts = listOf(
            "",
            "abc",
            "1-1-1-1-1",
            CANONICAL_UUID.uppercase()
        )
        texts.forEach { text ->
            assertNull(text.findUuid(), text)
        }
    }

    private companion object {
        const val CANONICAL_UUID = "550e8400-e29b-41d4-a716-446655440001"
    }
}
