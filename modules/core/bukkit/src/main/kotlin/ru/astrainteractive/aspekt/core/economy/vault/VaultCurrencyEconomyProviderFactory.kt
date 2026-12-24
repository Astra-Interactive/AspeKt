@file:Suppress("RolelessClassName")

package ru.astrainteractive.aspekt.core.economy.vault

import net.milkbowl.vault.economy.Economy
import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.core.economy.api.CurrencyEconomyProviderFactory
import ru.astrainteractive.astralibs.economy.EconomyFacade
import ru.astrainteractive.astralibs.economy.EssentialsEconomyFacade
import ru.astrainteractive.astralibs.economy.VaultEconomyFacade
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class VaultCurrencyEconomyProviderFactory :
    CurrencyEconomyProviderFactory,
    Logger by JUtiltLogger("CurrencyEconomyProviderFactory") {
    override fun findByCurrencyId(currencyId: String): EconomyFacade? {
        val registrations = Bukkit.getServer().servicesManager.getRegistrations(Economy::class.java)
        info { "#findEconomyProviderByCurrency registrations: ${registrations.size}" }
        val specificEconomyProvider = registrations
            .firstOrNull { registration -> registration.provider.currencyNameSingular() == currencyId }
            ?.provider
            ?.let(::VaultEconomyFacade)
        if (specificEconomyProvider == null) {
            error { "#economyProvider could not find economy with currency: $currencyId" }
        }
        return specificEconomyProvider
    }

    override fun findDefault(): EconomyFacade? {
        return kotlin.runCatching {
            Bukkit.getServer()
                .servicesManager
                .getRegistration(Economy::class.java)
                ?.provider
                ?.let(::VaultEconomyFacade)
        }.getOrNull() ?: kotlin.runCatching {
            info { "Could not find default vault economy provider" }
            if (!Bukkit.getServer().pluginManager.isPluginEnabled("Essentials")) {
                info { "Essentials is not enabled, there is no default economy" }
                null
            } else {
                EssentialsEconomyFacade
            }
        }.onFailure { t -> error(t) { "#findDefault could not use the Essentials economy" } }.getOrNull()
    }
}
