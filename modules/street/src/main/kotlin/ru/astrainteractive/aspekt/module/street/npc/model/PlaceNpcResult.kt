package ru.astrainteractive.aspekt.module.street.npc.model

internal enum class PlaceNpcResult {
    PLACED,
    MOVED,
    NOT_OWN_PLOT,
    NPCS_LOADING,
    UNSAFE_OWNER_NAME,
    UNAVAILABLE,
    FAILED
}
