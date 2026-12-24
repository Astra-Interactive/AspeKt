package ru.astrainteractive.aspekt.module.duel.fake

import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration

internal class FakeDuelConfigurationRepository(
    private val configuration: DuelConfiguration?
) : DuelConfigurationRepository {
    val saved = mutableListOf<DuelConfiguration>()

    override fun find(): DuelConfiguration? = configuration

    override fun reload() = Unit

    override suspend fun write(configuration: DuelConfiguration): Result<Unit> {
        saved += configuration
        return Result.success(Unit)
    }
}
