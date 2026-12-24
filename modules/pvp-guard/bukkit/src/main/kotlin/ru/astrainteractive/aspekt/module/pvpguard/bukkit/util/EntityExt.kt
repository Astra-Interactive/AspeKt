package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.entity.AreaEffectCloud
import org.bukkit.entity.Creeper
import org.bukkit.entity.Entity
import org.bukkit.entity.LightningStrike
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.entity.TNTPrimed
import org.bukkit.entity.Tameable
import org.bukkit.projectiles.ProjectileSource
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.EntityId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import java.util.UUID

private fun ProjectileSource.findOwnerUuid(): UUID? {
    return tryCast<Entity>()?.findOwnerUuid()
}

internal fun Entity.findOwnerUuid(): UUID? {
    return when (this) {
        is Player -> uniqueId
        is Tameable -> ownerUniqueId
        is LightningStrike -> causingPlayer?.uniqueId
        is TNTPrimed -> source?.findOwnerUuid()
        is Creeper -> igniter?.findOwnerUuid()
        is Projectile -> when (val shooter = shooter) {
            null -> ownerUniqueId
            else -> shooter.findOwnerUuid()
        }

        is AreaEffectCloud -> when (val source = source) {
            null -> ownerUniqueId
            else -> source.findOwnerUuid()
        }

        else -> null
    }
}

internal fun Entity.toHarmOrigin(): HarmOrigin {
    return HarmOrigin.Damager(id = EntityId(uniqueId), ownerId = findOwnerUuid()?.let(::PlayerId))
}

internal fun Entity.selectPlayersAboard(): List<Player> {
    return listOfNotNull(tryCast<Player>()) + passengers.flatMap(Entity::selectPlayersAboard)
}
