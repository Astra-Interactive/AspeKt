package ru.astrainteractive.aspekt.module.sit.api

import org.bukkit.Location
import org.bukkit.entity.Player

internal interface PlayerSeats {
    fun toggleSitPlayer(
        player: Player,
        location: Location = player.location.clone(),
        locationWithOffset: Location? = null
    )

    fun stopSitPlayer(player: Player)

    fun onDisable()
}
