package ru.astrainteractive.aspekt.module.street.npc.util

import ru.astrainteractive.aspekt.module.street.model.StreetSettings
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpcKind

internal fun selectNpcSettings(settings: StreetSettings, kind: StreetNpcKind): StreetSettings.Npc {
    return when (kind) {
        StreetNpcKind.SHOP -> settings.shop
        StreetNpcKind.MARKET -> settings.market
        StreetNpcKind.ORDERS -> settings.orders
    }
}
