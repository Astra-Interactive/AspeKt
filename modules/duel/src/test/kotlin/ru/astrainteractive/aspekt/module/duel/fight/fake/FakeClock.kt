package ru.astrainteractive.aspekt.module.duel.fight.fake

import kotlin.time.Clock
import kotlin.time.Instant

internal class FakeClock(
    private val current: Instant
) : Clock {
    override fun now(): Instant = current
}
