package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmSource
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PvpGuardConfiguration

internal fun PvpGuardConfiguration.Protection.isProtectedFrom(source: HarmSource): Boolean {
    return when (source) {
        HarmSource.MELEE -> melee
        HarmSource.PROJECTILE -> projectile
        HarmSource.POTION -> potion
        HarmSource.PET -> pet
        HarmSource.EXPLOSION -> explosion
        HarmSource.FIRE -> fire
        HarmSource.LIGHTNING -> lightning
        HarmSource.FISHING_ROD -> fishingRod
        HarmSource.WIND_CHARGE -> windCharge
        HarmSource.BED_AND_ANCHOR -> bedAndAnchor
        HarmSource.MACE_SMASH -> maceSmash
    }
}
