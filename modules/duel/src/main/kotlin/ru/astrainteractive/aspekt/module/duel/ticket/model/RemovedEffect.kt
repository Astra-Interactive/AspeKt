package ru.astrainteractive.aspekt.module.duel.ticket.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RemovedEffect(
    @SerialName("type")
    val type: String,
    @SerialName("duration_ticks")
    val durationTicks: Int,
    @SerialName("amplifier")
    val amplifier: Int,
    @SerialName("ambient")
    val isAmbient: Boolean,
    @SerialName("particles")
    val hasParticles: Boolean,
    @SerialName("icon")
    val hasIcon: Boolean,
    @SerialName("hidden")
    val hidden: RemovedEffect? = null
)
