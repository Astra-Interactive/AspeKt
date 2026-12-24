@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.model

import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.testRemovedEffect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class FighterTicketTest {
    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun GIVEN_nested_hidden_effects_and_infinite_duration_WHEN_encoded_and_decoded_THEN_ticket_is_unchanged() {
        val deepest = testRemovedEffect(
            type = "speed",
            durationTicks = -1,
            amplifier = 2
        )
        val nested = testRemovedEffect(
            type = "regeneration",
            durationTicks = 200,
            amplifier = 1,
            hidden = deepest
        )
        val ticket = testFighterTicket().copy(
            removedEffects = listOf(
                testRemovedEffect(
                    type = "strength",
                    durationTicks = 100,
                    amplifier = 0,
                    hidden = nested
                )
            ),
            absorption = 4.0,
            strayItems = listOf(StrayItem(entityUuid = "3f2504e0-4f89-41d3-9a0c-0305e82c3301", encodedItem = "stick"))
        )

        val decoded = Json.decodeFromString<FighterTicket>(Json.encodeToString(ticket))

        assertEquals(ticket, decoded)
    }

    @Test
    fun GIVEN_empty_removed_effects_WHEN_encoded_and_decoded_THEN_list_stays_empty_and_is_not_null() {
        val ticket = testFighterTicket().copy(removedEffects = emptyList())

        val decoded = Json.decodeFromString<FighterTicket>(Json.encodeToString(ticket))

        assertNotNull(decoded.removedEffects)
        assertEquals(ticket, decoded)
    }

    @Test
    fun GIVEN_ticket_text_without_optional_fields_WHEN_decoded_leniently_THEN_defaults_are_used() {
        val text = """{$REQUIRED_FIELDS_JSON}"""

        val decoded = lenientJson.decodeFromString<FighterTicket>(text)

        assertEquals(testFighterTicket(), decoded)
    }

    @Test
    fun GIVEN_ticket_text_with_unknown_field_WHEN_decoded_leniently_THEN_unknown_field_is_ignored() {
        val text = """{$REQUIRED_FIELDS_JSON,"unknown_field":{"a":1}}"""

        val decoded = lenientJson.decodeFromString<FighterTicket>(text)

        assertEquals(testFighterTicket(), decoded)
    }

    private companion object {
        const val RETURN_POINT_JSON = """{"world":"world","x":20.0,"y":61.0,"z":5.0,"yaw":0.0,"pitch":0.0}"""
        const val EXIT_JSON = """{"world":"world","x":30.0,"y":61.0,"z":5.0,"yaw":0.0,"pitch":0.0}"""
        const val BOUNDS_JSON = """{"world":"world","min_x":0,"min_y":60,"min_z":0,"max_x":11,"max_y":71,"max_z":11}"""
        const val REQUIRED_FIELDS_JSON = """"return_point":$RETURN_POINT_JSON,"exit":$EXIT_JSON,"bounds":$BOUNDS_JSON"""
    }
}
