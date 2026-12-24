package ru.astrainteractive.aspekt.module.newbee.util

import org.bukkit.Statistic
import org.bukkit.entity.Player
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val TICKS_IN_SECOND = 20

internal val Player.playDuration: Duration
    get() {
        val ticksPlayed = getStatistic(Statistic.PLAY_ONE_MINUTE)
        return ticksPlayed.div(TICKS_IN_SECOND).seconds
    }
