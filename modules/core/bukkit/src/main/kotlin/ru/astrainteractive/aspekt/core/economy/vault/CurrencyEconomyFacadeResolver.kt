package ru.astrainteractive.aspekt.core.economy.vault

import net.milkbowl.vault.economy.Economy
import org.bukkit.plugin.java.JavaPlugin
import ru.astrainteractive.aspekt.core.economy.api.CurrencyEconomy
import ru.astrainteractive.astralibs.economy.CurrencyId
import ru.astrainteractive.astralibs.economy.EconomyFacade
import ru.astrainteractive.astralibs.economy.EconomyFacadeResolver
import ru.astrainteractive.astralibs.economy.VaultEconomyFacade
import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class CurrencyEconomyFacadeResolver(
    private val plugin: JavaPlugin,
    private val pluginStatusProvider: PluginStatusProvider,
    private val fallback: EconomyFacadeResolver
) : EconomyFacadeResolver,
    Logger by JUtiltLogger("CurrencyEconomyFacadeResolver") {
    override fun findByCurrencyId(currencyId: CurrencyId): EconomyFacade? {
        if (pluginStatusProvider.isPluginEnabled(VAULT_PLUGIN_NAME)) {
            val matchedProvider = runCatching {
                plugin.server.servicesManager
                    .getRegistrations(Economy::class.java)
                    .mapNotNull { registration -> registration.provider }
                    .firstOrNull { provider -> provider.tryCast<CurrencyEconomy>()?.currencyId == currencyId }
            }.onFailure { t ->
                error(t) { "#findByCurrencyId failed to resolve CurrencyEconomy for '${currencyId.value}'" }
            }.getOrNull()
            if (matchedProvider != null) return VaultEconomyFacade(matchedProvider)
        }
        return fallback.findByCurrencyId(currencyId)
    }

    override fun findDefault(): EconomyFacade? = fallback.findDefault()

    private companion object {
        const val VAULT_PLUGIN_NAME = "Vault"
    }
}
