package ru.astrainteractive.aspekt.module.street.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Serializable
internal data class StreetSettings(
    @SerialName("town")
    val town: String = "Спавн",
    @SerialName("check_interval")
    @Serializable(with = DurationSerializer::class)
    val checkInterval: Duration = 30.seconds,
    @SerialName("shop")
    val shop: Npc = Npc(name = "Магазин", command = "ashop player %owner%"),
    @SerialName("market")
    val market: Npc = Npc(name = "Рынок", command = "amarket player %owner%"),
    @SerialName("orders")
    val orders: Npc = Npc(name = "Заказы", command = "orders player %owner%")
) {
    @Serializable
    data class Npc(
        @SerialName("name")
        val name: String,
        @SerialName("command")
        val command: String
    )
}
