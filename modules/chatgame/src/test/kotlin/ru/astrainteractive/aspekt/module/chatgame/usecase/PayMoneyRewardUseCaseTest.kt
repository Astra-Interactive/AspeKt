@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.chatgame.usecase

import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import ru.astrainteractive.aspekt.module.chatgame.model.Reward
import ru.astrainteractive.astralibs.economy.CurrencyId
import ru.astrainteractive.astralibs.economy.EconomyFacade
import ru.astrainteractive.astralibs.economy.EconomyFacadeResolver
import ru.astrainteractive.astralibs.testing.economy.FakeEconomyFacade
import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PayMoneyRewardUseCaseTest {
    private val winnerUuid = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e")
    private val fixedReward = Reward.Money(minAmount = 25.0, maxAmount = 25.0)

    private fun payer(
        defaultEconomy: FakeEconomyFacade?,
        economiesByCurrencyId: Map<CurrencyId, FakeEconomyFacade> = emptyMap()
    ): PayMoneyRewardUseCase {
        val resolver = object : EconomyFacadeResolver {
            override fun findByCurrencyId(currencyId: CurrencyId): EconomyFacade? {
                return economiesByCurrencyId[currencyId]
            }

            override fun findDefault(): EconomyFacade? = defaultEconomy
        }
        return PayMoneyRewardUseCase(economyFacadeResolver = resolver, random = Random(seed = 42))
    }

    @Test
    fun GIVEN_reward_without_currency_WHEN_paid_THEN_default_economy_receives_the_amount(): TestResult {
        return runTest {
            val defaultEconomy = FakeEconomyFacade()

            val paid = payer(defaultEconomy).invoke(winnerUuid, fixedReward)

            assertEquals(25, paid)
            assertEquals(25.0, defaultEconomy.balanceOf(winnerUuid))
        }
    }

    @Test
    fun GIVEN_reward_in_a_currency_WHEN_paid_THEN_only_that_currency_receives_the_amount(): TestResult {
        return runTest {
            val defaultEconomy = FakeEconomyFacade()
            val gemsEconomy = FakeEconomyFacade()
            val gemsCurrencyId = CurrencyId("gems")
            val gemsReward = Reward.Money(
                minAmount = 3.0,
                maxAmount = 3.0,
                currencyId = gemsCurrencyId
            )

            val paid = payer(defaultEconomy, mapOf(gemsCurrencyId to gemsEconomy)).invoke(winnerUuid, gemsReward)

            assertEquals(3, paid)
            assertEquals(3.0, gemsEconomy.balanceOf(winnerUuid))
            assertNull(defaultEconomy.balanceOf(winnerUuid))
        }
    }

    @Test
    fun GIVEN_currency_without_economy_WHEN_paid_THEN_nothing_is_paid(): TestResult {
        return runTest {
            val defaultEconomy = FakeEconomyFacade()
            val unknownCurrencyReward = Reward.Money(
                minAmount = 3.0,
                maxAmount = 3.0,
                currencyId = CurrencyId("gems")
            )

            val paid = payer(defaultEconomy).invoke(winnerUuid, unknownCurrencyReward)

            assertNull(paid)
            assertNull(defaultEconomy.balanceOf(winnerUuid))
        }
    }

    @Test
    fun GIVEN_server_without_default_economy_WHEN_paid_THEN_nothing_is_paid(): TestResult {
        return runTest {
            assertNull(payer(defaultEconomy = null).invoke(winnerUuid, fixedReward))
        }
    }

    @Test
    fun GIVEN_economy_that_refuses_the_deposit_WHEN_paid_THEN_nothing_is_paid(): TestResult {
        return runTest {
            val refusingEconomy = FakeEconomyFacade(shouldFailTransactions = true)

            val paid = payer(refusingEconomy).invoke(winnerUuid, fixedReward)

            assertNull(paid)
            assertNull(refusingEconomy.balanceOf(winnerUuid))
        }
    }

    @Test
    fun GIVEN_reward_amount_that_is_not_a_number_WHEN_paid_THEN_nothing_is_paid(): TestResult {
        return runTest {
            val defaultEconomy = FakeEconomyFacade()
            val nanMinReward = Reward.Money(minAmount = Double.NaN, maxAmount = 5.0)
            val nanMaxReward = Reward.Money(minAmount = 1.0, maxAmount = Double.NaN)

            assertNull(payer(defaultEconomy).invoke(winnerUuid, nanMinReward))
            assertNull(payer(defaultEconomy).invoke(winnerUuid, nanMaxReward))
            assertNull(defaultEconomy.balanceOf(winnerUuid))
        }
    }
}
