package ru.astrainteractive.aspekt.module.menu.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
internal value class ItemsAdderId(
    @SerialName("value")
    val value: String
)
