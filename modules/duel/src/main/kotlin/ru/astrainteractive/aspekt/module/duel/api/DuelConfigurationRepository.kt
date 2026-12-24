package ru.astrainteractive.aspekt.module.duel.api

import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration

internal interface DuelConfigurationRepository {
    fun find(): DuelConfiguration?

    fun reload()

    suspend fun write(configuration: DuelConfiguration): Result<Unit>
}
