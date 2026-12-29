package ru.astrainteractive.aspekt.module.menu.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.menu.inventory.model.InventorySize

@Serializable
internal data class MenuConfiguration(
    @SerialName("update_interval")
    val updateInterval: Long? = null,
    @SerialName("size")
    val size: InventorySize,
    @SerialName("command")
    val command: String,
    @SerialName("title")
    val title: String,
    @SerialName("items")
    val items: Map<String, MenuItem> = emptyMap()
) {
    @Serializable
    data class MenuItem(
        @SerialName("permission")
        val permission: String? = null,
        @SerialName("index")
        val index: Int,
        @SerialName("name")
        val name: String,
        @SerialName("lore")
        val lore: List<String> = emptyList(),
        @SerialName("amount")
        val amount: Int = 1,
        @SerialName("material")
        val material: ItemMaterial,
        @SerialName("price")
        val price: Price = Price.Nothing,
        @SerialName("reward")
        val reward: Reward = Reward.Nothing,
        @SerialName("clickable_conditions")
        val clickableConditions: List<Condition> = emptyList(),
        @SerialName("visibility_conditions")
        val visibilityConditions: List<Condition> = emptyList()
    )

    @Serializable
    sealed interface ItemMaterial {
        @Serializable
        @SerialName("material")
        data class Vanilla(
            @SerialName("material")
            val material: String,
            @SerialName("custom_model_data")
            val customModelData: Int = 0
        ) : ItemMaterial

        @Serializable
        @SerialName("items_adder")
        data class ItemsAdder(
            @SerialName("namespace_id")
            val namespaceId: ItemsAdderId
        ) : ItemMaterial
    }

    @Serializable
    sealed interface Condition {
        @Serializable
        @SerialName("permission")
        data class Permission(
            @SerialName("permission")
            val permission: String,
            @SerialName("is_inverted")
            val isInverted: Boolean = false
        ) : Condition
    }

    @Serializable
    sealed interface Price {
        @Serializable
        @SerialName("money")
        data class Money(
            @SerialName("amount")
            val amount: Double
        ) : Price

        @Serializable
        @SerialName("nothing")
        data object Nothing : Price
    }

    @Serializable
    sealed interface Reward {
        @Serializable
        @SerialName("player_command")
        class PlayerCommands(
            @SerialName("commands")
            val commands: List<String>
        ) : Reward

        @Serializable
        @SerialName("console_command")
        class ConsoleCommands(
            @SerialName("commands")
            val commands: List<String>
        ) : Reward

        @Serializable
        @SerialName("nothing")
        data object Nothing : Reward
    }
}
