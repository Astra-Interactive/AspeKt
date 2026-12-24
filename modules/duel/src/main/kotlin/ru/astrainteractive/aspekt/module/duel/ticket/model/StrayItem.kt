package ru.astrainteractive.aspekt.module.duel.ticket.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class StrayItem(
    @SerialName("entity")
    val entityUuid: String?,
    @SerialName("item")
    val encodedItem: String
)
