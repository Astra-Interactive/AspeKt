package ru.astrainteractive.aspekt.module.newbee.util

import io.papermc.paper.util.Tick
import org.bukkit.Statistic
import org.bukkit.entity.Player
import kotlin.time.Duration
import kotlin.time.toKotlinDuration

internal val Player.playDuration: Duration
    get() {
        val ticksPlayed = getStatistic(Statistic.PLAY_ONE_MINUTE)
        return Tick.of(ticksPlayed.toLong()).toKotlinDuration()
    }
