package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType

internal fun PotionEffect.isHarmful(): Boolean {
    return type.effectCategory == PotionEffectType.Category.HARMFUL
}
