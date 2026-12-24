@file:Suppress("FieldDependencyConstruction")

package ru.astrainteractive.aspekt.module.economy.integration.vault.service

import net.milkbowl.vault.economy.Economy
import org.bukkit.Bukkit
import org.bukkit.plugin.ServicePriority
import org.bukkit.plugin.java.JavaPlugin
import ru.astrainteractive.aspekt.module.economy.api.EconomyRepository
import ru.astrainteractive.aspekt.module.economy.model.CurrencyConfiguration
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class BukkitVaultService(
    private val plugin: JavaPlugin,
    private val currencyConfigKrate: CachedKrate<CurrencyConfiguration>,
    private val dispatchers: KotlinDispatchers,
    private val repository: EconomyRepository
) : Logger by JUtiltLogger("BukkitService") {

    fun clear() {
        plugin.server.servicesManager.getRegistrations(plugin)
            .filter { registration -> registration.service == Economy::class.java }
            .onEach { registration -> Bukkit.getServer().servicesManager.unregister(registration.provider) }
    }

    fun tryPrepare() {
        clear()

        val currencies = currencyConfigKrate.cachedValue.currencies.values.toList()
        if (currencies.isEmpty()) {
            error { "#prepare currency list is empty!" }
        }
        currencies.forEach { currency ->
            info { "#prepare Registered ${currency.id.value} currency as VaultEconomyProvider" }
            plugin.server.servicesManager.register(
                Economy::class.java,
                VaultEconomyProvider(
                    primaryCurrencyModel = currency,
                    dispatchers = dispatchers,
                    repository = repository
                ),
                plugin,
                ServicePriority.entries.getOrElse(index = currency.priority, defaultValue = { ServicePriority.Normal })
            )
        }
    }
}
