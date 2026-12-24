package ru.astrainteractive.aspekt.module.chatgame.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.core.economy.model.CurrencyId

@Serializable
@SerialName("REWARD")
internal sealed interface Reward {
    @SerialName("MONEY")
    @Serializable
    class Money(
        @SerialName("minAmount")
        val minAmount: Double,
        @SerialName("maxAmount")
        val maxAmount: Double,
        @SerialName("currency_id")
        val currencyId: CurrencyId? = null
    ) : Reward
}
