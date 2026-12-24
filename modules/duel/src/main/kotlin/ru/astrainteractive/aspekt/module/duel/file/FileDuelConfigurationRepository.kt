package ru.astrainteractive.aspekt.module.duel.file

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.StringFormat
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.util.findProblems
import ru.astrainteractive.aspekt.module.duel.util.isFirstConfiguration
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class FileDuelConfigurationRepository(
    private val queuedTextFile: QueuedTextFile,
    private val stringFormat: StringFormat
) : DuelConfigurationRepository,
    Logger by JUtiltLogger("AspeKt-FileDuelConfigurationRepository") {
    private val configurationState = MutableStateFlow<DuelConfiguration?>(null)

    private fun isAccepted(configuration: DuelConfiguration): Boolean {
        val problems = configuration.findProblems()
        if (problems.isEmpty()) return true
        error { "duel.yml has an error, duels are closed: ${problems.joinToString()}" }
        return false
    }

    override fun find(): DuelConfiguration? = configurationState.value

    fun save(configuration: DuelConfiguration) {
        configurationState.value = configuration
        queuedTextFile.write(stringFormat.encodeToString(configuration))
    }

    override suspend fun write(configuration: DuelConfiguration): Result<Unit> {
        return queuedTextFile.writeNow(stringFormat.encodeToString(configuration))
    }

    override fun reload() {
        val storedText = queuedTextFile.find()
        val configuration = storedText
            .mapCatching { text ->
                if (text == null) DuelConfiguration() else stringFormat.decodeFromString<DuelConfiguration>(text)
            }
            .onFailure { t -> error(t) { "duel.yml has an error, duels are closed: ${t.message}" } }
            .getOrNull()
            ?.takeIf(::isAccepted)
        configurationState.value = configuration
        val isFirst = storedText.getOrNull()?.let(::isFirstConfiguration) ?: true
        if (configuration != null && isFirst) save(configuration)
    }
}
