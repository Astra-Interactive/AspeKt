package ru.astrainteractive.aspekt.module.economy.service

import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import ru.astrainteractive.aspekt.module.economy.api.EconomyRepository
import ru.astrainteractive.aspekt.module.economy.model.CurrencyConfiguration
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class PreHeatService(
    private val currencyConfigKrate: CachedKrate<CurrencyConfiguration>,
    dispatchers: KotlinDispatchers,
    private val repository: EconomyRepository
) : CoroutineFeature by CoroutineFeature.Default(dispatchers.IO).withTimings(),
    Logger by JUtiltLogger("PreHeatService") {
    private var lastJob: Job? = null

    fun tryPreHeat() {
        launch {
            lastJob?.join()
            lastJob = coroutineContext.job
            repository.updateCurrencies(currencyConfigKrate.cachedValue.currencies.values.toList())
            lastJob = null
        }
    }
}
