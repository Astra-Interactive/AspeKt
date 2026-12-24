package ru.astrainteractive.aspekt.module.newbee.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Serializable
internal data class NewBeeConfiguration(
    @SerialName("is_enabled")
    val isEnabled: Boolean = false,
    @SerialName("newbee_duration")
    @Serializable(DurationSerializer::class)
    val newBeeDuration: Duration = 1.hours,
    @SerialName("permissions")
    val permissions: List<String> = listOf("essentials.back", "essentials.back.ondeath"),
    @SerialName("is_join_message_enabled")
    val isJoinMessageEnabled: Boolean = true,
) {
    companion object {
        val MIN_NEW_BEE_DURATION = 1.minutes
        val BACK_AFTER_DEATH_PERMISSIONS = setOf("essentials.back", "essentials.back.ondeath")
    }
}
