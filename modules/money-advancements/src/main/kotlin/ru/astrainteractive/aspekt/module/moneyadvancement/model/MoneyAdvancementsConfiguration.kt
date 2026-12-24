package ru.astrainteractive.aspekt.module.moneyadvancement.model

import com.charleskorn.kaml.YamlComment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.core.economy.model.CurrencyId

@Serializable
internal data class MoneyAdvancementsConfiguration(
    @SerialName("is_enabled")
    val isEnabled: Boolean = false,
    @SerialName("challenge")
    @YamlComment("Money given for challenge advancemetn")
    val challenge: Int = 5000,
    @SerialName("goal")
    @YamlComment("Money given long-road advancement")
    val goal: Int = 1000,
    @SerialName("task")
    @YamlComment("Money given for default task")
    val task: Int = 1000,
    @SerialName("currency_id")
    val currencyId: CurrencyId? = null
)
