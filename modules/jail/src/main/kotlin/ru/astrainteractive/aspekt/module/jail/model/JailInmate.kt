package ru.astrainteractive.aspekt.module.jail.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Instant

@Serializable
internal data class JailInmate(
    @SerialName("uuid")
    val uuid: String,
    @SerialName("lastUsername")
    val lastUsername: String,
    @SerialName("jailName")
    val jailName: String,
    @SerialName("duration")
    val duration: Duration,
    @Serializable(InstantSerializer::class)
    @SerialName("start")
    val start: Instant,
    @SerialName("lastLocation")
    val lastLocation: JailLocation
)
