package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.entity.EnderPearl

internal fun EnderPearl.bindToFight() {
    isPersistent = false
}

internal fun EnderPearl.isBoundToFight(): Boolean = !isPersistent
