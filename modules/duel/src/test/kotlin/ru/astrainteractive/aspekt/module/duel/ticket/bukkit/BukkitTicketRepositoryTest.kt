@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.ticket.bukkit

import kotlinx.serialization.json.Json
import org.bukkit.entity.Player
import ru.astrainteractive.aspekt.core.listener.fake.FakeBukkitObjects
import ru.astrainteractive.aspekt.core.listener.fake.FakeServer
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BukkitTicketRepositoryTest {
    private val fakeServer = FakeServer()
    private val entries = mutableMapOf<String, ByteArray>()
    private val player: Player = fakeServer.createPlayer(
        PLAYER_UUID,
        persistentDataContainer = FakeBukkitObjects().createPersistentDataContainer(entries)
    )
    private val repository = BukkitTicketRepository(stringFormat = Json)

    private fun encode(ticket: FighterTicket): ByteArray {
        return Json.encodeToString(FighterTicket.serializer(), ticket).encodeToByteArray()
    }

    @Test
    fun GIVEN_online_player_with_good_ticket_WHEN_ticket_is_read_THEN_ticket_is_returned() {
        entries[TICKET_KEY] = encode(testFighterTicket())
        fakeServer.addOnlinePlayer(player)

        val result = repository.readTicket(PLAYER_ID)

        assertTrue(result.isSuccess)
        assertEquals(testFighterTicket(), result.getOrNull())
    }

    @Test
    fun GIVEN_online_player_with_negative_absorption_WHEN_read_and_saved_THEN_read_fails_and_bytes_are_kept() {
        val stored = encode(testFighterTicket().copy(absorption = WRONG_ABSORPTION))
        entries[TICKET_KEY] = stored
        fakeServer.addOnlinePlayer(player)

        assertTrue(repository.readTicket(PLAYER_ID).isFailure)
        assertFalse(repository.hasTicket(PLAYER_ID))
        assertFalse(repository.save(PLAYER_ID, testFighterTicket()))
        assertContentEquals(stored, entries[TICKET_KEY])
    }

    @AfterTest
    fun tearDown() {
        fakeServer.clear()
    }

    private companion object {
        val PLAYER_UUID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001")
        val PLAYER_ID = PlayerId(PLAYER_UUID)
        const val TICKET_KEY = "aspekt:duel_ticket"
        const val WRONG_ABSORPTION = -1.0
    }
}
