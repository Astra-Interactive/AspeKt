package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.potion.PotionEffect
import ru.astrainteractive.aspekt.module.duel.ticket.model.RemovedEffect

internal fun PotionEffect.toRemovedEffect(): RemovedEffect {
    return RemovedEffect(
        type = type.key.toString(),
        durationTicks = duration,
        amplifier = amplifier,
        isAmbient = isAmbient,
        hasParticles = hasParticles(),
        hasIcon = hasIcon(),
        hidden = hiddenPotionEffect?.toRemovedEffect()
    )
}
