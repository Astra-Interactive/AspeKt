@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.core.command.error

import com.mojang.brigadier.Command
import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.astralibs.command.api.argumenttype.IntArgumentConverter
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.exception.BadArgumentException
import ru.astrainteractive.astralibs.command.api.exception.CommandException
import ru.astrainteractive.astralibs.command.api.exception.DefaultCommandExceptionHandler
import ru.astrainteractive.astralibs.command.api.exception.LocalizableComponentCommandException
import ru.astrainteractive.astralibs.command.api.exception.NoPlayerException
import ru.astrainteractive.astralibs.command.api.exception.NoPotionEffectTypeException
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.astralibs.testing.command.FakeMultiplatformCommands
import ru.astrainteractive.astralibs.testing.command.RecordingConsoleKCommandSender
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class TranslationCommandExceptionHandlerTest {
    private val sender = RecordingConsoleKCommandSender()
    private val rawMultiplatformCommand = MultiplatformCommand(FakeMultiplatformCommands { sender })
    private val translationKrate = DefaultMutableKrate(
        factory = ::PluginTranslation,
        loader = { null }
    ).asCachedMutableKrate()
    private val handler = DefaultCommandExceptionHandler(
        multiplatformCommand = rawMultiplatformCommand,
        messagesProvider = { translationKrate.cachedValue.commandError }
    )
    private val multiplatformCommand = rawMultiplatformCommand.withFailureHandler(handler::onFailure)
    private val commandError = PluginTranslation().commandError

    private fun assertSenderReadOnly(message: LocalizableComponent) {
        assertEquals(listOf(message.toComponent(Locale.ROOT)), sender.sentComponents)
    }

    private fun execute(command: LiteralArgumentBuilder<Any>, input: String): Int {
        val dispatcher = CommandDispatcher<Any>()
        dispatcher.register(command)
        return dispatcher.execute(input, Any())
    }

    private fun executeFailing(t: Throwable) {
        val command = with(multiplatformCommand) { command("fail") { runs { _ -> throw t } } }
        execute(command, "fail")
    }

    @Test
    fun GIVEN_sender_without_permission_WHEN_command_requires_it_THEN_sender_reads_no_permission() {
        val command = with(multiplatformCommand) {
            command("reload") {
                runs { ctx -> ctx.requirePermission(PluginPermission.RELOAD) }
            }
        }

        execute(command, "reload")

        assertSenderReadOnly(commandError.noPermission)
    }

    @Test
    fun GIVEN_console_WHEN_command_requires_player_THEN_console_reads_only_player_command() {
        @Suppress("TrivialLambdaReference")
        val command = with(multiplatformCommand) { command("sit") { runs { ctx -> ctx.requirePlayer() } } }

        execute(command, "sit")

        assertSenderReadOnly(commandError.onlyPlayerCommand)
    }

    @Test
    fun GIVEN_unknown_player_name_WHEN_command_looks_it_up_THEN_sender_reads_player_not_found() {
        executeFailing(NoPlayerException("Notch"))

        assertSenderReadOnly(commandError.playerNotFound)
    }

    @Test
    fun GIVEN_argument_that_is_not_a_number_WHEN_command_converts_it_THEN_sender_reads_invalid_argument() {
        val command = with(multiplatformCommand) {
            command("pay") {
                argument(
                    "amount",
                    StringArgumentType.string()
                ) { amountArg ->
                    runs { ctx -> ctx.requireArgument(amountArg, IntArgumentConverter) }
                }
            }
        }

        execute(command, "pay ten")

        assertSenderReadOnly(commandError.invalidArgument)
    }

    @Test
    fun GIVEN_argument_of_incompatible_type_WHEN_command_fails_THEN_sender_reads_invalid_argument() {
        executeFailing(BadArgumentException(wrongArgument = "ten", type = IntArgumentConverter))

        assertSenderReadOnly(commandError.invalidArgument)
    }

    @Test
    fun GIVEN_unknown_potion_effect_WHEN_command_fails_THEN_sender_reads_invalid_argument() {
        executeFailing(NoPotionEffectTypeException("flying"))

        assertSenderReadOnly(commandError.invalidArgument)
    }

    @Test
    fun GIVEN_command_exception_without_own_text_WHEN_command_fails_THEN_sender_reads_wrong_usage() {
        executeFailing(CommandException("Unknown command source"))

        assertSenderReadOnly(commandError.wrongUsage)
    }

    @Test
    fun GIVEN_failure_with_its_own_text_WHEN_command_fails_THEN_sender_reads_that_text() {
        val text = LocalizedText.shared("This chunk is already claimed")

        executeFailing(LocalizableComponentCommandException(text))

        assertSenderReadOnly(text)
    }

    @Test
    fun GIVEN_argument_missing_from_the_node_WHEN_command_reads_it_THEN_sender_reads_unknown_error() {
        val missingArgument = MultiplatformCommand.BrigadierArgument(
            alias = "amount",
            type = StringArgumentType.string(),
            clazz = String::class.java
        )
        val command = with(multiplatformCommand) {
            command("pay") {
                runs { ctx -> ctx.requireArgument(missingArgument) }
            }
        }

        execute(command, "pay")

        assertSenderReadOnly(commandError.unknownError)
    }

    @Test
    fun GIVEN_unexpected_exception_WHEN_command_fails_THEN_sender_reads_unknown_error() {
        executeFailing(IllegalStateException("Database is closed"))

        assertSenderReadOnly(commandError.unknownError)
    }

    @Test
    fun GIVEN_translations_reloaded_WHEN_command_fails_THEN_sender_reads_reloaded_text() {
        val reloadedText = LocalizedText.shared("Reloaded unknown error")
        translationKrate.save(
            PluginTranslation(commandError = PluginTranslation.CommandError(unknownError = reloadedText))
        )

        executeFailing(IllegalStateException("Database is closed"))

        assertSenderReadOnly(reloadedText)
    }

    @Test
    fun GIVEN_sender_that_can_not_be_resolved_WHEN_command_fails_THEN_command_still_completes() {
        val unresolvableRawCommand = MultiplatformCommand(FakeMultiplatformCommands())
        val unresolvableHandler = DefaultCommandExceptionHandler(
            multiplatformCommand = unresolvableRawCommand,
            messagesProvider = { translationKrate.cachedValue.commandError }
        )
        val unresolvableCommand = unresolvableRawCommand.withFailureHandler(unresolvableHandler::onFailure)
        val command = with(unresolvableCommand) { command("reload") { runs { _ -> throw NoPlayerException("Notch") } } }

        val result = execute(command, "reload")

        assertEquals(Command.SINGLE_SUCCESS, result)
    }
}
