package ru.astrainteractive.aspekt.module.pvpguard.bukkit.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PvpGuardConfiguration(
    @SerialName("is_enabled")
    val isEnabled: Boolean = false,
    @SerialName("protection")
    val protection: Protection = Protection()
) {
    @Serializable
    data class Protection(
        @SerialName("melee")
        val melee: Boolean = true,
        @SerialName("projectile")
        val projectile: Boolean = true,
        @SerialName("potion")
        val potion: Boolean = true,
        @SerialName("pet")
        val pet: Boolean = true,
        @SerialName("explosion")
        val explosion: Boolean = true,
        @SerialName("fire")
        val fire: Boolean = true,
        @SerialName("lightning")
        val lightning: Boolean = true,
        @SerialName("fishing_rod")
        val fishingRod: Boolean = true,
        @SerialName("wind_charge")
        val windCharge: Boolean = true,
        @SerialName("bed_and_anchor")
        val bedAndAnchor: Boolean = true,
        @SerialName("mace_smash")
        val maceSmash: Boolean = true
    )
}
