package ru.astrainteractive.aspekt.module.duel.command

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.pointSaved
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.arena.model.SetPointResult
import ru.astrainteractive.aspekt.module.duel.arena.usecase.SetArenaPointUseCase
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.util.selectResolution
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class SetPointCommandExecutor(
    translationKrate: CachedKrate<PluginTranslation>,
    private val setArenaPointUseCase: SetArenaPointUseCase,
    private val fighterGateway: FighterGateway,
    private val mainScope: CoroutineScope
) {
    private val translation by translationKrate

    private suspend fun setPoint(kind: ArenaPointKind, location: DuelLocation?): List<LocalizableComponent> {
        if (location == null) return listOf(translation.duel.pointNotSaved)
        return when (val result = setArenaPointUseCase.invoke(kind, location)) {
            is SetPointResult.Saved -> listOf(
                translation.duel.pointSaved(kind.label),
                translation.duel.selectResolution(result.resolution)
            )

            SetPointResult.ConfigurationUnreadable -> listOf(translation.duel.configurationUnreadable)
            SetPointResult.NotSaved -> listOf(translation.duel.pointNotSaved)
        }
    }

    fun execute(player: OnlineKPlayer, kind: ArenaPointKind) {
        val location = fighterGateway.findLocation(PlayerId(player.uuid))
        mainScope.launch { setPoint(kind, location).forEach(player::sendMessage) }
    }
}
