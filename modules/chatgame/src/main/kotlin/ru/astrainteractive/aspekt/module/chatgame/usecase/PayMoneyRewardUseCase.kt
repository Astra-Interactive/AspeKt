package ru.astrainteractive.aspekt.module.chatgame.usecase

import ru.astrainteractive.aspekt.core.economy.api.CurrencyEconomyProviderFactory
import ru.astrainteractive.aspekt.module.chatgame.model.Reward
import ru.astrainteractive.aspekt.module.chatgame.util.randomAmount
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID
import kotlin.random.Random

internal class PayMoneyRewardUseCase(
    private val currencyEconomyProviderFactory: CurrencyEconomyProviderFactory,
    private val random: Random
) : Logger by JUtiltLogger("AspeKt-PayMoneyRewardUseCase") {

    suspend operator fun invoke(playerUuid: UUID, reward: Reward.Money): Int? {
        if (reward.minAmount.isNaN() || reward.maxAmount.isNaN()) {
            error { "#pay ${reward.minAmount}..${reward.maxAmount} is not an amount, $playerUuid is not paid" }
            return null
        }
        val currencyName = reward.currencyId?.value ?: "default"
        val economy = when (val currencyId = reward.currencyId) {
            null -> currencyEconomyProviderFactory.findDefault()
            else -> currencyEconomyProviderFactory.findByCurrencyId(currencyId.value)
        }
        if (economy == null) {
            error { "#pay no economy serves the $currencyName currency, the reward of $playerUuid is not paid" }
            return null
        }
        val amount = reward.randomAmount(random)
        if (!economy.addMoney(playerUuid, amount.toDouble())) {
            error { "#pay the $currencyName economy refused to pay $amount to $playerUuid" }
            return null
        }
        return amount
    }
}
