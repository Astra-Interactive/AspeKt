package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.potion.PotionEffect
import ru.astrainteractive.aspekt.module.duel.ticket.model.RemovedEffect

internal fun RemovedEffect.unfoldFromDeepest(): List<RemovedEffect> {
    return generateSequence(this, RemovedEffect::hidden)
        .map { effect -> effect.copy(hidden = null) }
        .toList()
        .reversed()
}

internal fun RemovedEffect.toPotionEffect(): PotionEffect? {
    val key = NamespacedKey.fromString(type) ?: return null
    val potionEffectType = Registry.MOB_EFFECT.get(key) ?: return null
    return PotionEffect(
        potionEffectType,
        durationTicks,
        amplifier,
        isAmbient,
        hasParticles,
        hasIcon
    )
}
