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
class FreeInmateUseCaseTest {
    private val repository = FakeJailRepository(
        jails = listOf(JailTestData.jail),
        inmates = listOf(JailTestData.inmate)
    )
    private val player = FakeOnlineKPlayer(uuid = JailTestData.inmateUuid, name = "Prisoner")

    private fun useCase(
        onlinePlayers: List<OnlineKPlayer>,
        jailRepository: FakeJailRepository = repository
    ): FreeInmateUseCase {
        return FreeInmateUseCase(
            jailRepository = jailRepository,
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
    fun GIVEN_online_inmate_WHEN_freed_THEN_inmate_is_removed_and_returns_to_last_location(): TestResult {
        return runTest {
            val result = useCase(onlinePlayers = listOf(player)).invoke(JailTestData.inmate)

            assertTrue(result.isSuccess)
            assertTrue(repository.currentInmates.isEmpty())
            assertEquals(
                listOf(
                    KLocation(
                        x = 10.0,
                        y = 20.0,
                        z = 30.0,
                        worldName = "world"
                    )
                ),
                player.teleportedTo
            )
        }
    }

    @Test
    fun GIVEN_offline_inmate_WHEN_freed_THEN_inmate_is_removed_without_teleport(): TestResult {
        return runTest {
            val result = useCase(onlinePlayers = emptyList()).invoke(JailTestData.inmate)

            assertTrue(result.isSuccess)
            assertTrue(repository.currentInmates.isEmpty())
            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    @Test
    fun GIVEN_storage_fails_WHEN_freed_THEN_returns_failure_and_player_stays(): TestResult {
        return runTest {
            repository.isFreeFailing = true

            val result = useCase(onlinePlayers = listOf(player)).invoke(JailTestData.inmate)

            assertTrue(result.isFailure)
            assertEquals(listOf(JailTestData.inmate), repository.currentInmates)
            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    @Test
    fun GIVEN_non_uuid_inmate_WHEN_freed_THEN_inmate_removed_without_teleport(): TestResult {
        return runTest {
            val inmate = JailTestData.inmate.copy(uuid = NOT_A_UUID)
            val nonUuidRepository = FakeJailRepository(jails = listOf(JailTestData.jail), inmates = listOf(inmate))

            val result = useCase(onlinePlayers = listOf(player), jailRepository = nonUuidRepository).invoke(inmate)

            assertTrue(result.isSuccess)
            assertTrue(nonUuidRepository.currentInmates.isEmpty())
            assertTrue(player.teleportedTo.isEmpty())
        }
    }

    @Test
    fun GIVEN_teleport_fails_WHEN_freed_THEN_returns_success_and_inmate_removed(): TestResult {
        return runTest {
            val failingPlayer = object : OnlineKPlayer by player {
                override fun teleport(kLocation: KLocation) = error("Teleport failed")
            }

            val result = useCase(onlinePlayers = listOf(failingPlayer)).invoke(JailTestData.inmate)

            assertTrue(result.isSuccess)
            assertTrue(repository.currentInmates.isEmpty())
        }
    }

    private companion object {
        const val NOT_A_UUID = "not-a-uuid"
    }
}
