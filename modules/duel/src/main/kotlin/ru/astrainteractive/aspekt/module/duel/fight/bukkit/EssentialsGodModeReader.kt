package ru.astrainteractive.aspekt.module.duel.fight.bukkit

import com.earth2me.essentials.Essentials
import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class EssentialsGodModeReader {
    fun hasGodMode(id: PlayerId): Boolean {
        return Bukkit.getPluginManager()
            .getPlugin("Essentials")
            ?.tryCast<Essentials>()
            ?.getUser(id.uuid)
            ?.isGodModeEnabled == true
    }
}
