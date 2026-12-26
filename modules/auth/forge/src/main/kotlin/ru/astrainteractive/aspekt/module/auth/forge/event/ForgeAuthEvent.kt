package ru.astrainteractive.aspekt.module.auth.forge.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraftforge.event.entity.EntityEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.level.BlockEvent
import net.minecraftforge.eventbus.api.EventPriority
import ru.astrainteractive.aspekt.core.util.onEachCatching
import ru.astrainteractive.aspekt.module.auth.api.api.AuthStateRepository
import ru.astrainteractive.aspekt.module.auth.api.model.AuthState
import ru.astrainteractive.aspekt.module.auth.api.model.AuthTranslation
import ru.astrainteractive.aspekt.module.auth.api.model.PlayerLogin
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.astralibs.event.playerMoveFlowEvent
import ru.astrainteractive.astralibs.server.location.dist
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.astralibs.server.util.toPlain
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class ForgeAuthEvent(
    private val authStateRepository: AuthStateRepository,
    private val mainScope: CoroutineScope,
    translationKrate: CachedKrate<AuthTranslation>
) : Logger by JUtiltLogger("AspeKt-ForgeAuthEvent") {
    val translation by translationKrate

    val playerLoggedOutEvent = flowEvent<PlayerEvent.PlayerLoggedOutEvent>()
        .onEachCatching(this) { event -> authStateRepository.forgetUser(event.entity.uuid) }
        .launchIn(mainScope)

    val playerLoggedInEvent = flowEvent<PlayerEvent.PlayerLoggedInEvent>()
        .onEachCatching(this) { event ->
            val playerLoginModel = PlayerLogin(
                username = event.entity.name.toPlain(),
                uuid = event.entity.uuid,
                ip = (event.entity as ServerPlayer).ipAddress
            )
            authStateRepository.loadUserInfo(playerLoginModel)
        }
        .launchIn(mainScope)

    @Suppress("MagicNumber")
    val playerMoveEvent = playerMoveFlowEvent()
        .onEachCatching(this) { event ->
            if (authStateRepository.resolveAuthState(event.player.uuid) is AuthState.Authorized) return@onEachCatching
            if (event.newKLocation.dist(event.oldKLocation) <= 0.001) return@onEachCatching
            // Only a server-side player has a client to send the message to
            event.player
                .tryCast<ServerPlayer>()
                ?.let(::notifyPlayer)
            event.player.teleportTo(
                event.oldKLocation.x,
                event.oldKLocation.y,
                event.oldKLocation.z
            )
        }
        .launchIn(mainScope)

    val breakEvent = flowEvent<BlockEvent.BreakEvent>(EventPriority.HIGHEST)
        .onEachCatching(this) { event ->
            if (!event.player.isAlive) return@onEachCatching
            if (authStateRepository.resolveAuthState(event.player.uuid) is AuthState.Authorized) return@onEachCatching
            debug { "#breakEvent cancelled for unauthorized player ${event.player.uuid}: $event" }
            event.isCanceled = true
            event.player
                .tryCast<ServerPlayer>()
                ?.let(::notifyPlayer)
        }
        .launchIn(mainScope)

    val playerEvent = flowEvent<EntityEvent>(EventPriority.HIGHEST)
        .onEachCatching(this) { event ->
            if (event.entity !is Player) return@onEachCatching
            if (event is EntityJoinLevelEvent) return@onEachCatching
            if (event is PlayerEvent.PlayerLoggedInEvent) return@onEachCatching
            if (!event.entity.isAlive) return@onEachCatching
            if (authStateRepository.resolveAuthState(event.entity.uuid) is AuthState.Authorized) return@onEachCatching
            if (event.isCancelable) event.isCanceled = true
            event.entity
                .tryCast<ServerPlayer>()
                ?.let(::notifyPlayer)
        }
        .launchIn(mainScope)

    private fun notifyPlayer(player: ServerPlayer) {
        mainScope.launch {
            try {
                when (authStateRepository.resolveAuthState(player.uuid)) {
                    AuthState.Authorized -> Unit

                    AuthState.Pending,
                    AuthState.NotAuthorized -> {
                        player
                            .asKAudience()
                            .sendMessage(translation.notAuthorized)
                    }

                    AuthState.NotRegistered -> {
                        player
                            .asKAudience()
                            .sendMessage(translation.notRegistered)
                    }
                }
            } catch (_: NullPointerException) {
            }
        }
    }
}
