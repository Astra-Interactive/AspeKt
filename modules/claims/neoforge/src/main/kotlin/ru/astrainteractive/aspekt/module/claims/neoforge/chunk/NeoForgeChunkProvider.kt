@file:Suppress("KindImportDirection")

package ru.astrainteractive.aspekt.module.claims.neoforge.chunk

import ru.astrainteractive.aspekt.module.claims.api.api.ChunkProvider
import ru.astrainteractive.aspekt.module.claims.api.model.ClaimChunk
import ru.astrainteractive.aspekt.module.claims.neoforge.util.toClaimChunk
import ru.astrainteractive.astralibs.server.player.MinecraftOnlineKPlayer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class NeoForgeChunkProvider : ChunkProvider {
    override fun resolveChunk(player: OnlineKPlayer): ClaimChunk {
        @Suppress("MaxLineLength")
        return player.tryCast<MinecraftOnlineKPlayer>()
            ?.instance
            ?.toClaimChunk()
            ?: error(
                "Could not convert OnlineKPlayer into MinecraftOnlineKPlayer. " +
                    "This should not happen. Contact developer."
            )
    }
}
