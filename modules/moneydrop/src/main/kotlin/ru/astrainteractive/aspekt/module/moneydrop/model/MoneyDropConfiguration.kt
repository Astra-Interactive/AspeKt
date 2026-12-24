package ru.astrainteractive.aspekt.module.moneydrop.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.core.economy.model.CurrencyId

@Serializable
internal data class MoneyDropConfiguration(
    @SerialName("is_enabled")
    val isEnabled: Boolean = false,
    @SerialName("money_drop")
    val moneyDrop: Map<String, MoneyDropEntry> = emptyMap(),
) {
    @Serializable
    data class MoneyDropEntry(
        @SerialName("from")
        val from: String,
        @SerialName("chance")
        val chance: Double,
        @SerialName("min")
        val min: Double,
        @SerialName("max")
        val max: Double,
        @SerialName("currencyId")
        val currencyId: CurrencyId? = null
    )
}
