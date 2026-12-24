package ru.astrainteractive.aspekt.module.economy.command

import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.module.economy.api.CurrencyCache
import ru.astrainteractive.aspekt.module.economy.model.Currency
import ru.astrainteractive.aspekt.module.economy.model.EkonCommand
import ru.astrainteractive.astralibs.command.api.argumenttype.KPlayerArgumentConverter
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class EkonLiteralArgumentBuilder(
    translationKrate: CachedKrate<PluginTranslation>,
    private val currencyCache: CurrencyCache,
    private val executor: EkonCommandExecutor,
    private val multiplatformCommand: MultiplatformCommand,
    private val platformServer: PlatformServer,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private val translation by translationKrate
    private fun currencyNames(): List<String> = currencyCache.loadAllCurrencies().map(Currency::name)

    @Suppress("LongMethod")
    fun build(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("ekon") {
                runs(commandExceptionHandler::onException) { ctx ->
                    ctx.requirePermission(PluginPermission.ADMIN_CLAIM)
                    ctx.getSender().sendMessage(translation.commandError.wrongUsage)
                }
                literal("list") {
                    runs(commandExceptionHandler::onException) { ctx ->
                        ctx.requirePermission(PluginPermission.ADMIN_CLAIM)
                        executor.execute(EkonCommand.ListCurrencies(ctx.getSender()))
                    }
                }
                literal("top") {
                    argument(
                        "currency",
                        StringArgumentType.string()
                    ) { currencyArg ->
                        hints { currencyNames() }
                        runs(commandExceptionHandler::onException) { ctx ->
                            ctx.requirePermission(PluginPermission.ADMIN_CLAIM)
                            val currencyName = ctx.requireArgument(currencyArg)
                            val currency = currencyCache.loadAllCurrencies()
                                .firstOrNull { candidate -> candidate.name.equals(currencyName, true) }
                            if (currency == null) {
                                ctx.getSender().sendMessage(translation.economy.currencyNotFound)
                                return@runs
                            }
                            val input = EkonCommand.Top(
                                sender = ctx.getSender(),
                                currency = currency,
                                page = 0
                            )
                            executor.execute(input)
                        }
                        argument(
                            "page",
                            IntegerArgumentType.integer(0)
                        ) { pageArg ->
                            runs(commandExceptionHandler::onException) { ctx ->
                                ctx.requirePermission(PluginPermission.ADMIN_CLAIM)
                                val currencyName = ctx.requireArgument(currencyArg)
                                val page = ctx.requireArgument(pageArg)
                                val currency = currencyCache.loadAllCurrencies().firstOrNull { candidate ->
                                    candidate.name.equals(currencyName, true)
                                }
                                if (currency == null) {
                                    ctx.getSender().sendMessage(translation.economy.currencyNotFound)
                                    return@runs
                                }
                                val input = EkonCommand.Top(
                                    sender = ctx.getSender(),
                                    currency = currency,
                                    page = page
                                )
                                executor.execute(input)
                            }
                        }
                    }
                }
                literal("balance") {
                    argument(
                        "currency",
                        StringArgumentType.string()
                    ) { currencyArg ->
                        hints { currencyNames() }
                        argument(
                            "player",
                            StringArgumentType.string()
                        ) { playerArg ->
                            hints { Bukkit.getOnlinePlayers().map(Player::getName) }
                            runs(commandExceptionHandler::onException) { ctx ->
                                ctx.requirePermission(PluginPermission.ADMIN_CLAIM)
                                val currencyName = ctx.requireArgument(currencyArg)
                                val currency = currencyCache.loadAllCurrencies().firstOrNull { candidate ->
                                    candidate.name.equals(currencyName, true)
                                }
                                if (currency == null) {
                                    ctx.getSender().sendMessage(translation.economy.currencyNotFound)
                                    return@runs
                                }
                                val offlinePlayer = ctx.requireArgument(
                                    playerArg,
                                    KPlayerArgumentConverter(platformServer)
                                )
                                val input = EkonCommand.Balance(
                                    sender = ctx.getSender(),
                                    otherPlayer = offlinePlayer,
                                    currency = currency
                                )
                                executor.execute(input)
                            }
                        }
                    }
                }
                literal("set") {
                    argument(
                        "currency",
                        StringArgumentType.string()
                    ) { currencyArg ->
                        hints { currencyNames() }
                        argument(
                            "player",
                            StringArgumentType.string()
                        ) { playerArg ->
                            hints { Bukkit.getOnlinePlayers().map(Player::getName) }
                            argument(
                                "amount",
                                DoubleArgumentType.doubleArg()
                            ) { amountArg ->
                                runs(commandExceptionHandler::onException) { ctx ->
                                    ctx.requirePermission(PluginPermission.SET_BALANCE)
                                    val currencyName = ctx.requireArgument(currencyArg)
                                    val currency = currencyCache.loadAllCurrencies().firstOrNull { candidate ->
                                        candidate.name.equals(currencyName, true)
                                    }
                                    if (currency == null) {
                                        ctx.getSender().sendMessage(translation.economy.currencyNotFound)
                                        return@runs
                                    }
                                    val offlinePlayer = ctx.requireArgument(
                                        playerArg,
                                        KPlayerArgumentConverter(platformServer)
                                    )
                                    val amount: Double = ctx.requireArgument(amountArg)
                                    val input = EkonCommand.Set(
                                        sender = ctx.getSender(),
                                        otherPlayer = offlinePlayer,
                                        currency = currency,
                                        amount = amount
                                    )
                                    executor.execute(input)
                                }
                            }
                        }
                    }
                }
                literal("add") {
                    argument(
                        "currency",
                        StringArgumentType.string()
                    ) { currencyArg ->
                        hints { currencyNames() }
                        argument(
                            "player",
                            StringArgumentType.string()
                        ) { playerArg ->
                            hints { Bukkit.getOnlinePlayers().map(Player::getName) }
                            argument(
                                "amount",
                                DoubleArgumentType.doubleArg()
                            ) { amountArg ->
                                runs(commandExceptionHandler::onException) { ctx ->
                                    ctx.requirePermission(PluginPermission.SET_BALANCE)
                                    val currencyName = ctx.requireArgument(currencyArg)
                                    val currency = currencyCache.loadAllCurrencies().firstOrNull { candidate ->
                                        candidate.name.equals(currencyName, true)
                                    }
                                    if (currency == null) {
                                        ctx.getSender().sendMessage(translation.economy.currencyNotFound)
                                        return@runs
                                    }
                                    val offlinePlayer = ctx.requireArgument(
                                        playerArg,
                                        KPlayerArgumentConverter(platformServer)
                                    )
                                    val amount: Double = ctx.requireArgument(amountArg)
                                    val input = EkonCommand.Add(
                                        sender = ctx.getSender(),
                                        otherPlayer = offlinePlayer,
                                        currency = currency,
                                        amount = amount
                                    )
                                    executor.execute(input)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
