package ru.astrainteractive.aspekt.module.tpa.api.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer

internal class TpaCommandRegistrar(
    private val executor: TpaCommandExecutor,
    private val platformServer: PlatformServer,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private fun buildTpaNode(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("tpa") {
                argument(
                    "player",
                    StringArgumentType.string()
                ) { playerArg ->
                    hints { platformServer.getOnlinePlayers().map(OnlineKPlayer::name) }
                    runs(commandExceptionHandler::onException) { ctx ->
                        val targetPlayerName = ctx.requireArgument(playerArg)
                        val input = TpaCommand.TpaTo(
                            executorPlayer = ctx.requirePlayer(),
                            targetPlayer = platformServer.findOnlinePlayer(targetPlayerName)
                                ?: return@runs
                        )
                        executor.execute(input)
                    }
                }
            }
        }
    }

    private fun buildTpaHereNode(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("tpahere") {
                argument(
                    "player",
                    StringArgumentType.string()
                ) { playerArg ->
                    hints { platformServer.getOnlinePlayers().map(OnlineKPlayer::name) }
                    runs(commandExceptionHandler::onException) { ctx ->
                        val targetPlayerName = ctx.requireArgument(playerArg)
                        val input = TpaCommand.TpaHere(
                            executorPlayer = ctx.requirePlayer(),
                            targetPlayer = platformServer.findOnlinePlayer(targetPlayerName)
                                ?: return@runs
                        )
                        executor.execute(input)
                    }
                }
            }
        }
    }

    fun buildNodes(): List<LiteralArgumentBuilder<Any>> {
        return with(multiplatformCommand) {
            val cancelNode = command("tpacancel") {
                runs(commandExceptionHandler::onException) { ctx ->
                    executor.execute(TpaCommand.TpaCancel(executorPlayer = ctx.requirePlayer()))
                }
            }
            val acceptNode = command("tpaccept") {
                runs(commandExceptionHandler::onException) { ctx ->
                    executor.execute(TpaCommand.TpaAccept(executorPlayer = ctx.requirePlayer()))
                }
            }
            val denyNode = command("tpadeny") {
                runs(commandExceptionHandler::onException) { ctx ->
                    executor.execute(TpaCommand.TpaDeny(executorPlayer = ctx.requirePlayer()))
                }
            }
            listOf(
                buildTpaNode(),
                buildTpaHereNode(),
                cancelNode,
                acceptNode,
                denyNode
            )
        }
    }
}
