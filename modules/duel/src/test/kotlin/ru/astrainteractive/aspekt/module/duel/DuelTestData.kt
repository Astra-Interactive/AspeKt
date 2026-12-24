package ru.astrainteractive.aspekt.module.duel

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaBounds
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.model.ArenaPoints
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.RemovedEffect
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID
import kotlin.time.Instant

internal val firstPlayerId = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
internal val secondPlayerId = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440002"))
internal val thirdPlayerId = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440003"))
internal val testInstant: Instant = Instant.parse("2026-01-01T00:00:00Z")

internal fun testLocation(world: String = "world", x: Double, y: Double, z: Double): DuelLocation {
    return DuelLocation(
        world = world,
        x = x,
        y = y,
        z = z,
        yaw = 0f,
        pitch = 0f
    )
}

internal fun testArenaBounds(): ArenaBounds {
    return ArenaBounds(
        world = "world",
        minX = 0.0,
        minY = 60.0,
        minZ = 0.0,
        maxX = 11.0,
        maxY = 71.0,
        maxZ = 11.0
    )
}

internal fun testArena(): Arena {
    return Arena(
        bounds = testArenaBounds(),
        firstStart = testLocation(
            x = 2.0,
            y = 61.0,
            z = 5.0
        ),
        secondStart = testLocation(
            x = 8.0,
            y = 61.0,
            z = 5.0
        ),
        exit = testLocation(
            x = 20.0,
            y = 61.0,
            z = 5.0
        )
    )
}

internal fun testArenaPoints(): ArenaPoints {
    return ArenaPoints(
        firstCorner = testLocation(
            x = 0.0,
            y = 60.0,
            z = 0.0
        ),
        secondCorner = testLocation(
            x = 10.0,
            y = 70.0,
            z = 10.0
        ),
        firstStart = testLocation(
            x = 2.0,
            y = 61.0,
            z = 5.0
        ),
        secondStart = testLocation(
            x = 8.0,
            y = 61.0,
            z = 5.0
        ),
        exit = testLocation(
            x = 20.0,
            y = 61.0,
            z = 5.0
        )
    )
}

internal fun testConfiguration(): DuelConfiguration {
    return DuelConfiguration(
        isEnabled = true,
        arena = testArenaPoints()
    )
}

internal fun testFight(
    stage: FightStage,
    arena: Arena = testArena(),
    rules: DuelConfiguration = DuelConfiguration()
): Fight {
    return Fight(
        first = Fighter(id = firstPlayerId, start = arena.firstStart),
        second = Fighter(id = secondPlayerId, start = arena.secondStart),
        arena = arena,
        rules = rules,
        stage = stage
    )
}

internal fun testFighterTicket(): FighterTicket {
    return FighterTicket(
        returnPoint = testLocation(
            x = 20.0,
            y = 61.0,
            z = 5.0
        ),
        exit = testLocation(
            x = 30.0,
            y = 61.0,
            z = 5.0
        ),
        bounds = testArenaBounds()
    )
}

internal fun testRemovedEffect(
    type: String,
    durationTicks: Int,
    amplifier: Int,
    hidden: RemovedEffect? = null
): RemovedEffect {
    return RemovedEffect(
        type = type,
        durationTicks = durationTicks,
        amplifier = amplifier,
        isAmbient = false,
        hasParticles = true,
        hasIcon = true,
        hidden = hidden
    )
}

internal fun testDamage(origin: DuelDamage.Origin, amount: Double): DuelDamage {
    return DuelDamage(
        targetId = firstPlayerId,
        origin = origin,
        amount = amount,
        health = 10.0
    )
}
