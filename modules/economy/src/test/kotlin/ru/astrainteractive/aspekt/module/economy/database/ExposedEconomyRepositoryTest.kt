package ru.astrainteractive.aspekt.module.economy.database

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import ru.astrainteractive.aspekt.core.economy.model.CurrencyId
import ru.astrainteractive.aspekt.module.economy.database.di.EconomyDatabaseModule
import ru.astrainteractive.aspekt.module.economy.model.Currency
import ru.astrainteractive.aspekt.module.economy.model.EconomyPlayer
import ru.astrainteractive.aspekt.module.economy.model.PlayerCurrency
import ru.astrainteractive.klibs.kstorage.api.StateFlowMutableKrate
import ru.astrainteractive.klibs.kstorage.api.asStateFlowMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.dispatchers.DefaultKotlinDispatchers
import ru.astrainteractive.klibs.mikro.exposed.model.DatabaseConfiguration
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExposedEconomyRepositoryTest {
    private val scheduler = TestCoroutineScheduler()
    private var _folder: File? = null
    private val requireFolder: File
        get() = _folder ?: error("Folder not set")

    private var _module: EconomyDatabaseModule? = null
    private val requireModule: EconomyDatabaseModule
        get() = _module ?: error("Module not set")

    private var _dbConfig: StateFlowMutableKrate<DatabaseConfiguration>? = null
    val dbConfig: StateFlowMutableKrate<DatabaseConfiguration>
        get() = _dbConfig ?: error("Module not set")

    @BeforeTest
    fun setup() {
        _folder = Files.createTempDirectory("eco_test").toFile()
        requireFolder.mkdirs()
        _dbConfig = DefaultMutableKrate<DatabaseConfiguration>(
            factory = { DatabaseConfiguration.H2(requireFolder.resolve("test").path) },
            loader = { DatabaseConfiguration.H2(requireFolder.resolve("test").path) }
        ).asStateFlowMutableKrate()
        _module = EconomyDatabaseModule(
            dbConfig = dbConfig,
            ioScope = CoroutineScope(scheduler),
            dispatchers = DefaultKotlinDispatchers
        )
    }

    @AfterTest
    fun tearDown() {
        requireFolder.deleteRecursively()
    }

    @Test
    fun `GIVEN_different_db_configs_WHEN_try_THEN_db_changed`(): TestResult {
        return runTest {
            val initialUrl = requireModule.databaseFlow.first().url
            dbConfig.save { DatabaseConfiguration.H2(requireFolder.resolve("test1").path) }
            requireModule.databaseFlow
                .filter { database -> database.url != initialUrl }
                .first()
            val test1Url = requireModule.databaseFlow.first().url

            val currencies = listOf(
                Currency(
                    id = CurrencyId("0"),
                    name = "name",
                    priority = 0
                )
            )
            requireModule.economyRepository.updateCurrencies(currencies)
            assertEquals(1, requireModule.economyRepository.loadAllCurrencies().size)

            dbConfig.save { DatabaseConfiguration.H2(requireFolder.resolve("test2").path) }
            requireModule.databaseFlow
                .filter { database -> database.url != test1Url }
                .first()

            assertEquals(0, requireModule.economyRepository.loadAllCurrencies().size)
            dbConfig.save { DatabaseConfiguration.H2(requireFolder.resolve("test1").path) }
            requireModule.databaseFlow
                .filter { database -> database.url == test1Url }
                .first()
            assertEquals(1, requireModule.economyRepository.loadAllCurrencies().size)
        }
    }

    @Test
    fun `GIVEN_currency_WHEN_try_find_THEN_found`(): TestResult {
        return runTest(scheduler) {
            val currencies = listOf(
                Currency(
                    id = CurrencyId("0"),
                    name = "name",
                    priority = 0
                )
            )
            requireModule.economyRepository.updateCurrencies(currencies)
            assertEquals(1, requireModule.economyRepository.loadAllCurrencies().size)
            assertEquals(currencies.first(), requireModule.economyRepository.findCurrency(currencies.first().id.value))
        }
    }

    @Test
    fun `GIVEN_multiple_currencies_WHEN_change_list_THEN_changed`(): TestResult {
        return runTest(scheduler) {
            val currencies = listOf(
                Currency(
                    id = CurrencyId("0"),
                    name = "name",
                    priority = 0
                )
            )
            requireModule.economyRepository.updateCurrencies(currencies)
            val newCurrencies = List(2) { index ->
                Currency(
                    id = CurrencyId("$index"),
                    name = "name$index",
                    priority = 0
                )
            }
            requireModule.economyRepository.updateCurrencies(newCurrencies)
            assertContentEquals(newCurrencies, requireModule.economyRepository.loadAllCurrencies())
            newCurrencies.forEach { currency ->
                assertEquals(currency, requireModule.economyRepository.findCurrency(currency.id.value))
            }
        }
    }

    @Test
    fun `GIVEN_currency_WHEN_add_to_player_THEN_added`(): TestResult {
        return runTest(scheduler) {
            val currencies = List(2) { index ->
                Currency(
                    id = CurrencyId("$index"),
                    name = "name$index",
                    priority = 0
                )
            }
            requireModule.economyRepository.updateCurrencies(currencies)
            val playerCurrency = PlayerCurrency(
                playerModel = EconomyPlayer(name = "player1", uuid = "uuid1"),
                balance = 0.0,
                currencyModel = currencies.first()
            )
            assertEquals(0, requireModule.economyRepository.playerCurrencies(playerCurrency.playerModel.uuid).size)
            requireModule.economyRepository.updatePlayerCurrency(playerCurrency)
            assertEquals(
                playerCurrency,
                requireModule.economyRepository.findPlayerCurrency(
                    playerCurrency.playerModel.uuid,
                    playerCurrency.currencyModel.id.value
                )
            )
            assertEquals(1, requireModule.economyRepository.playerCurrencies(playerCurrency.playerModel.uuid).size)
            assertEquals(
                1,
                requireModule.economyRepository.topCurrency(
                    id = playerCurrency.currencyModel.id.value,
                    page = 0,
                    size = 10
                ).size
            )
        }
    }

    @Test
    fun `GIVEN_currency_WHEN_transfer_to_player_THEN_transfered`(): TestResult {
        return runTest(scheduler) {
            val currencies = List(2) { index ->
                Currency(
                    id = CurrencyId("$index"),
                    name = "name$index",
                    priority = 0
                )
            }
            requireModule.economyRepository.updateCurrencies(currencies)
            val playerCurrency = PlayerCurrency(
                playerModel = EconomyPlayer(name = "player1", uuid = "uuid1"),
                balance = 100.0,
                currencyModel = currencies.first()
            )
            val otherPlayerModel = EconomyPlayer(name = "player2", uuid = "uuid2")
            requireModule.economyRepository.updatePlayerCurrency(playerCurrency)
            assertTrue(
                requireModule.economyRepository.transfer(
                    from = playerCurrency.playerModel,
                    to = otherPlayerModel,
                    amount = playerCurrency.balance,
                    currencyId = playerCurrency.currencyModel.id.value
                )
            )
            assertEquals(
                0.0,
                requireModule.economyRepository.findPlayerCurrency(
                    playerCurrency.playerModel.uuid,
                    currencies.first().id.value
                )?.balance
            )
            assertNull(
                requireModule.economyRepository.findPlayerCurrency(
                    playerCurrency.playerModel.uuid,
                    currencies.last().id.value
                )
            )

            assertEquals(
                100.0,
                requireModule.economyRepository.findPlayerCurrency(
                    otherPlayerModel.uuid,
                    currencies.first().id.value
                )?.balance
            )
            assertNull(
                requireModule.economyRepository.findPlayerCurrency(otherPlayerModel.uuid, currencies.last().id.value)
            )
        }
    }

    @Test
    fun `GIVEN_currencies_with_repeated_id_WHEN_update_THEN_first_of_each_id_is_kept`(): TestResult {
        return runTest(scheduler) {
            val currencies = listOf(
                Currency(
                    id = CurrencyId("0"),
                    name = "first",
                    priority = 0
                ),
                Currency(
                    id = CurrencyId("0"),
                    name = "second",
                    priority = 0
                ),
                Currency(
                    id = CurrencyId("1"),
                    name = "third",
                    priority = 0
                )
            )

            requireModule.economyRepository.updateCurrencies(currencies)

            val loadedCurrencies = requireModule.economyRepository.loadAllCurrencies()
            assertEquals(2, loadedCurrencies.size)
            assertEquals(setOf(CurrencyId("0"), CurrencyId("1")), loadedCurrencies.map(Currency::id).toSet())
            assertEquals("first", loadedCurrencies.single { currency -> currency.id == CurrencyId("0") }.name)
        }
    }
}
