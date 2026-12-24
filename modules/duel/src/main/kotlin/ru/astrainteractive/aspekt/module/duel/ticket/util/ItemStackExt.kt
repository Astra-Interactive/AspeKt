package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import java.util.Base64
import java.util.UUID

internal fun ItemStack.toStrayItem(entityUuid: UUID?): StrayItem {
    return StrayItem(
        entityUuid = entityUuid?.toString(),
        encodedItem = Base64.getEncoder().encodeToString(serializeAsBytes())
    )
}
