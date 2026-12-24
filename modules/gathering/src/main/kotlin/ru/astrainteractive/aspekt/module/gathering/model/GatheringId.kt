package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.Serializable

@Serializable
@JvmInline
internal value class GatheringId(val value: String) {
    companion object {
        val PATTERN = Regex("[A-Za-z0-9_.+-]+")
    }
}
