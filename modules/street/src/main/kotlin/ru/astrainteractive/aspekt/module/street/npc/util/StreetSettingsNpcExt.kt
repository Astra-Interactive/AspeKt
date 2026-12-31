package ru.astrainteractive.aspekt.module.street.npc.util

import ru.astrainteractive.aspekt.module.street.model.StreetSettings

internal fun StreetSettings.Npc.renderCommand(ownerName: String): String? {
    if (!ownerName.matches(Regex("[A-Za-z0-9_.-]+"))) return null
    return command.removePrefix("/").replace("%owner%", ownerName)
}
