package ru.astrainteractive.aspekt.module.newbee.usecase

import ru.astrainteractive.aspekt.module.newbee.api.NewBeePermission
import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import ru.astrainteractive.aspekt.module.newbee.util.isPermitted
import ru.astrainteractive.aspekt.module.newbee.util.timeLeft
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import java.util.UUID
import kotlin.time.Duration

internal class RefreshNewBeePermissionsUseCase(
    configurationKrate: CachedKrate<NewBeeConfiguration>,
    private val newBeePermission: NewBeePermission
) {
    private val configuration by configurationKrate

    operator fun invoke(playerUuid: UUID, playDuration: Duration): Boolean {
        if (!configuration.isPermitted(playDuration)) {
            newBeePermission.revoke(playerUuid)
            return false
        }
        return newBeePermission.grant(
            playerUuid = playerUuid,
            permissions = configuration.permissions,
            duration = configuration.timeLeft(playDuration)
        )
    }
}
