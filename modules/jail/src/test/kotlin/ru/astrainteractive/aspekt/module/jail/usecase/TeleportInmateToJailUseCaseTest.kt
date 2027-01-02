@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.jail.usecase

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.astrainteractive.aspekt.module.jail.fake.FakeJailRepository
import ru.astrainteractive.astralibs.server.annotation.InternalPlatformApi
import ru.astrainteractive.astralibs.server.location.KLocation
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astralibs.testing.player.FakeOnlineKPlayer
import ru.astrainteractive.astralibs.testing.server.FakePlatformServer
import ru.astrainteractive.klibs.mikro.core.dispatchers.DefaultKotlinDispatchers
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class, InternalPlatformApi::class)
class TeleportInmateToJailUseCaseTest {
    private val player = FakeOnlineKPlayer(uuid = JailTestData.inmateUuid, name = "Prisoner")

    private fun useCase(
        repository: FakeJailRepository,
        onlinePlayers: List<OnlineKPlayer>
    ): TeleportInmateToJailUseCase {
        return TeleportInmateToJailUseCase(
            jailRepository = repository,
            platformServer = FakePlatformServer(onlinePlayers = onlinePlayers),
            dispatchers = DefaultKotlinDispatchers
        )
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun GIVEN_online_inmate_WHEN_teleported_to_jail_THEN_player_is_in_the_jail(): TestResult {
        return runTest {
            val repository = FakeJailRepository(
                jails = listOf(JailTestData.jail),
                inmates = listOf(JailTestData.inmate)
            )

            useCase(repository, onlinePlayers = listOf(player)).invoke(JailTestData.inmate)

            assertEquals(
                listOf(
                    KLocation(
                        x = 1.0,
                        y = 2.0,
                        z = 3.0,
                        worldName = "world"
                    )
                ),
                player.teleportedTo
            )
        }
    }

    @Test
    fun GIVEN_missing_jail_WHEN_teleported_to_jail_THEN_player_stays(): TestResult {
        return runTest {
            val repository = FakeJailRepository(jails = emptyList(), inmates = listOf(JailTestData.inmate))

            useCase(repository, onlinePlayers = listOf(player)).invoke(JailTestData.inmate)

            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    @Test
    fun GIVEN_offline_inmate_WHEN_teleported_to_jail_THEN_nothing_happens(): TestResult {
        return runTest {
            val repository = FakeJailRepository(
                jails = listOf(JailTestData.jail),
                inmates = listOf(JailTestData.inmate)
            )

            useCase(repository, onlinePlayers = emptyList()).invoke(JailTestData.inmate)

            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    @Test
    fun GIVEN_non_uuid_inmate_WHEN_teleported_to_jail_THEN_no_exception_and_no_teleport(): TestResult {
        return runTest {
            val inmate = JailTestData.inmate.copy(uuid = NOT_A_UUID)
            val repository = FakeJailRepository(jails = listOf(JailTestData.jail), inmates = listOf(inmate))

            useCase(repository, onlinePlayers = listOf(player)).invoke(inmate)

            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    @Test
    fun GIVEN_teleport_fails_WHEN_teleported_to_jail_THEN_no_exception_and_no_teleport(): TestResult {
        return runTest {
            val failingPlayer = object : OnlineKPlayer by player {
                override fun teleport(kLocation: KLocation) = error("Teleport failed")
            }
            val repository = FakeJailRepository(
                jails = listOf(JailTestData.jail),
                inmates = listOf(JailTestData.inmate)
            )

            useCase(repository, onlinePlayers = listOf(failingPlayer)).invoke(JailTestData.inmate)

            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    private companion object {
        const val NOT_A_UUID = "not-a-uuid"
    }
}
