@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.queue.usecase

import ru.astrainteractive.aspekt.module.duel.fake.FakeDuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.fake.FakeFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.firstPlayerId
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.duel.secondPlayerId
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testFighterTicket
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.thirdPlayerId
import ru.astrainteractive.aspekt.module.duel.ticket.fake.FakeTicketRepository
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class SelectNextPairUseCaseTest {
    private val queueCache = InMemoryQueueCache()
    private val fightCache = InMemoryFightCache()
    private val ticketRepository = FakeTicketRepository()
    private val fighterGateway = FakeFighterGateway()
    private val duelNotifier = FakeDuelNotifier()
    private val pair = PlayerPair(first = firstPlayerId, second = secondPlayerId)
    private val useCase = SelectNextPairUseCase(
        queueCache = queueCache,
        fightCache = fightCache,
        ticketRepository = ticketRepository,
        fighterGateway = fighterGateway,
        duelNotifier = duelNotifier
    )

    private fun joinFirstTwo() {
        queueCache.add(firstPlayerId)
        queueCache.add(secondPlayerId)
    }

    @Test
    fun GIVEN_fight_in_cache_WHEN_next_pair_is_selected_THEN_no_pair_is_returned_and_queue_is_unchanged() {
        joinFirstTwo()
        fightCache.save(testFight(stage = FightStage.Active(endsAt = testInstant + 300.seconds)))

        val selected = useCase.invoke()

        assertNull(selected)
        assertEquals(listOf(firstPlayerId, secondPlayerId), queueCache.queue.waiting)
    }

    @Test
    fun GIVEN_player_still_holds_a_ticket_WHEN_next_pair_is_selected_THEN_no_pair_is_returned() {
        joinFirstTwo()
        ticketRepository.save(thirdPlayerId, testFighterTicket())

        val selected = useCase.invoke()

        assertNull(selected)
        assertEquals(listOf(firstPlayerId, secondPlayerId), queueCache.queue.waiting)
    }

    @Test
    fun GIVEN_obstacle_on_first_player_WHEN_next_pair_is_selected_THEN_he_is_refused_and_second_stays_first() {
        joinFirstTwo()
        fighterGateway.obstacles[firstPlayerId] = JoinObstacle.NOT_SURVIVAL

        val selected = useCase.invoke()

        assertNull(selected)
        assertEquals(listOf(secondPlayerId), queueCache.queue.waiting)
        assertEquals(
            listOf(
                FakeDuelNotifier.SentNotice(
                    id = firstPlayerId,
                    notice = DuelNotice.Refused(JoinObstacle.NOT_SURVIVAL)
                )
            ),
            duelNotifier.sent
        )
    }

    @Test
    fun GIVEN_no_obstacles_WHEN_next_pair_is_selected_THEN_the_pair_is_returned_and_queue_is_unchanged() {
        joinFirstTwo()

        val selected = useCase.invoke()

        assertEquals(pair, selected)
        assertEquals(listOf(firstPlayerId, secondPlayerId), queueCache.queue.waiting)
        assertEquals(emptyList(), duelNotifier.sent)
    }

    @Test
    fun GIVEN_unreadable_ticket_WHEN_next_pair_is_selected_THEN_that_player_is_refused_and_second_stays_first() {
        joinFirstTwo()
        ticketRepository.unreadableIds += firstPlayerId

        val selected = useCase.invoke()

        assertNull(selected)
        assertEquals(listOf(secondPlayerId), queueCache.queue.waiting)
        assertEquals(
            listOf(
                FakeDuelNotifier.SentNotice(
                    id = firstPlayerId,
                    notice = DuelNotice.Refused(JoinObstacle.UNREADABLE_TICKET)
                )
            ),
            duelNotifier.sent
        )
    }
}
