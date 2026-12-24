@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase

import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmSource
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PlayerHarm
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PvpGuardConfiguration
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CheckHarmForbiddenUseCaseTest {
    private val allowedPairCache = PvpGuardModule().allowedPairCache
    private val attacker = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440011"))
    private val victim = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440012"))
    private val thirdPlayer = PlayerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440013"))
    private val protectionsWithOneSwitchOff: Map<HarmSource, PvpGuardConfiguration.Protection> = buildMap {
        put(HarmSource.MELEE, PvpGuardConfiguration.Protection(melee = false))
        put(HarmSource.PROJECTILE, PvpGuardConfiguration.Protection(projectile = false))
        put(HarmSource.POTION, PvpGuardConfiguration.Protection(potion = false))
        put(HarmSource.PET, PvpGuardConfiguration.Protection(pet = false))
        put(HarmSource.EXPLOSION, PvpGuardConfiguration.Protection(explosion = false))
        put(HarmSource.FIRE, PvpGuardConfiguration.Protection(fire = false))
        put(HarmSource.LIGHTNING, PvpGuardConfiguration.Protection(lightning = false))
        put(HarmSource.FISHING_ROD, PvpGuardConfiguration.Protection(fishingRod = false))
        put(HarmSource.WIND_CHARGE, PvpGuardConfiguration.Protection(windCharge = false))
        put(HarmSource.BED_AND_ANCHOR, PvpGuardConfiguration.Protection(bedAndAnchor = false))
        put(HarmSource.MACE_SMASH, PvpGuardConfiguration.Protection(maceSmash = false))
    }

    private fun createUseCase(configuration: PvpGuardConfiguration): CheckHarmForbiddenUseCase {
        val configKrate = DefaultMutableKrate(factory = { configuration }, loader = { null }).asCachedKrate()
        return CheckHarmForbiddenUseCase(configKrate = configKrate, allowedPairCache = allowedPairCache)
    }

    @Test
    fun GIVEN_default_configuration_WHEN_any_source_harms_another_player_THEN_harm_is_forbidden() {
        val useCase = createUseCase(PvpGuardConfiguration())

        HarmSource.entries.forEach { source ->
            val isForbidden = useCase.invoke(
                PlayerHarm(
                    source,
                    attacker,
                    victim
                )
            )
            assertTrue(isForbidden, "Harm from $source was not forbidden")
        }
    }

    @Test
    fun GIVEN_default_configuration_WHEN_player_harms_himself_THEN_harm_is_never_forbidden() {
        val useCase = createUseCase(PvpGuardConfiguration())

        HarmSource.entries.forEach { source ->
            val isForbidden = useCase.invoke(
                PlayerHarm(
                    source,
                    attacker,
                    attacker
                )
            )
            assertFalse(isForbidden, "Self harm from $source was forbidden")
        }
    }

    @Test
    fun GIVEN_pair_allowed_WHEN_pair_harms_each_other_THEN_harm_is_not_forbidden_in_both_directions() {
        val useCase = createUseCase(PvpGuardConfiguration())
        allowedPairCache.allow(PlayerPair(attacker, victim))

        HarmSource.entries.forEach { source ->
            val attackerToVictim = useCase.invoke(
                PlayerHarm(
                    source,
                    attacker,
                    victim
                )
            )
            val victimToAttacker = useCase.invoke(
                PlayerHarm(
                    source,
                    victim,
                    attacker
                )
            )
            assertFalse(attackerToVictim, "Harm from attacker to victim by $source was forbidden")
            assertFalse(victimToAttacker, "Harm from victim to attacker by $source was forbidden")
        }
    }

    @Test
    fun GIVEN_pair_allowed_WHEN_third_player_harms_pair_or_pair_harms_third_player_THEN_harm_is_forbidden() {
        val useCase = createUseCase(PvpGuardConfiguration())
        allowedPairCache.allow(PlayerPair(attacker, victim))

        HarmSource.entries.forEach { source ->
            val thirdToVictim = useCase.invoke(
                PlayerHarm(
                    source,
                    thirdPlayer,
                    victim
                )
            )
            val thirdToAttacker = useCase.invoke(
                PlayerHarm(
                    source,
                    thirdPlayer,
                    attacker
                )
            )
            val attackerToThird = useCase.invoke(
                PlayerHarm(
                    source,
                    attacker,
                    thirdPlayer
                )
            )
            val victimToThird = useCase.invoke(
                PlayerHarm(
                    source,
                    victim,
                    thirdPlayer
                )
            )
            assertTrue(thirdToVictim, "Harm from third player to victim by $source was not forbidden")
            assertTrue(thirdToAttacker, "Harm from third player to attacker by $source was not forbidden")
            assertTrue(attackerToThird, "Harm from attacker to third player by $source was not forbidden")
            assertTrue(victimToThird, "Harm from victim to third player by $source was not forbidden")
        }
    }

    @Test
    fun GIVEN_pair_allowed_and_forbidden_again_WHEN_pair_harms_each_other_THEN_harm_is_forbidden() {
        val useCase = createUseCase(PvpGuardConfiguration())
        allowedPairCache.allow(PlayerPair(attacker, victim))
        allowedPairCache.forbid(PlayerPair(victim, attacker))

        HarmSource.entries.forEach { source ->
            val attackerToVictim = useCase.invoke(
                PlayerHarm(
                    source,
                    attacker,
                    victim
                )
            )
            val victimToAttacker = useCase.invoke(
                PlayerHarm(
                    source,
                    victim,
                    attacker
                )
            )
            assertTrue(attackerToVictim, "Harm from attacker to victim by $source was not forbidden")
            assertTrue(victimToAttacker, "Harm from victim to attacker by $source was not forbidden")
        }
    }

    @Test
    fun GIVEN_one_switch_off_WHEN_every_source_harms_another_player_THEN_only_that_source_is_not_forbidden() {
        assertEquals(
            HarmSource.entries.toSet(),
            protectionsWithOneSwitchOff.keys,
            "Every HarmSource must have a switch-off case"
        )

        protectionsWithOneSwitchOff.forEach { (source, protection) ->
            val useCase = createUseCase(PvpGuardConfiguration(protection = protection))
            val notForbidden = HarmSource.entries.filterNot { candidate ->
                useCase.invoke(
                    PlayerHarm(
                        candidate,
                        attacker,
                        victim
                    )
                )
            }.toSet()

            assertEquals(
                setOf(source),
                notForbidden,
                "Only $source must be open when its switch is off"
            )
        }
    }
}
