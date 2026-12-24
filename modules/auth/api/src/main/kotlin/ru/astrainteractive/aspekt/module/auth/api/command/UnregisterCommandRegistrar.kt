package ru.astrainteractive.aspekt.module.auth.api.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.aspekt.module.auth.api.api.AuthStateRepository
import ru.astrainteractive.aspekt.module.auth.api.model.AuthPermission
import ru.astrainteractive.aspekt.module.auth.api.model.AuthTranslation
import ru.astrainteractive.aspekt.module.auth.api.model.PlayerLogin
import ru.astrainteractive.aspekt.module.auth.dao.api.AuthRepository
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.player.KPlayer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class UnregisterCommandRegistrar(
    translationKrate: CachedKrate<AuthTranslation>,
    private val ioScope: CoroutineScope,
    private val authRepository: AuthRepository,
    private val authStateRepository: AuthStateRepository,
    private val platformServer: PlatformServer,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private val translation by translationKrate

    private fun OnlineKPlayer.toPlayerLogin(): PlayerLogin {
        return PlayerLogin(
            username = name,
            uuid = uuid,
            ip = address.hostName
        )
    }

    private fun KPlayer.toPlayerLogin(username: String): PlayerLogin {
        return PlayerLogin(
            username = name ?: username,
            uuid = uuid,
            ip = ""
        )
    }

    @Suppress("LongMethod")
    private fun buildNode(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("unregister") {
                argument(
                    alias = "username",
                    type = StringArgumentType.string(),
                    block = { usernameArg ->
                        hints { platformServer.getOnlinePlayers().map(OnlineKPlayer::name) }
                        runs(commandExceptionHandler::onException) { ctx ->
                            ctx.requirePermission(AuthPermission.Unregister)
                            val usernameToDelete = ctx.requireArgument(usernameArg)
                            ioScope.launch {
                                val authData = authRepository.loadUser(usernameToDelete)
                                    .onFailure {
                                        ctx.getSender().sendMessage(translation.userNotFound)
                                    }
                                    .getOrNull()
                                    ?: return@launch

                                authRepository.deleteAccount(authData.uuid)
                                    .onSuccess {
                                        val onlinePlayerLoginModel = platformServer
                                            .findOnlinePlayer(usernameToDelete)
                                            ?.toPlayerLogin()
                                        val offlinePlayerLoginModel = platformServer
                                            .findOfflinePlayer(usernameToDelete)
                                            ?.toPlayerLogin(usernameToDelete)
                                        val playerLoginModel = onlinePlayerLoginModel ?: offlinePlayerLoginModel
                                        if (playerLoginModel != null) {
                                            authStateRepository.forgetUser(playerLoginModel.uuid)
                                            ctx.getSender().sendMessage(translation.userDeleted)
                                        }
                                        if (onlinePlayerLoginModel != null) {
                                            authStateRepository.loadUserInfo(onlinePlayerLoginModel)
                                        }
                                    }
                                    .onFailure {
                                        ctx.getSender().sendMessage(translation.userCouldNotBeDeleted)
                                    }
                            }
                        }
                    }
                )
            }
        }
    }

    fun buildNodes(): List<LiteralArgumentBuilder<Any>> {
        return listOf(buildNode())
    }
}
