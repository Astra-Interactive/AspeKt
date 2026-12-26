@file:Suppress("FieldDependencyConstruction")

package ru.astrainteractive.aspekt.module.claims.neoforge.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.storage.ServerLevelData
import net.neoforged.bus.api.ICancellableEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.level.ExplosionEvent
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.actionBlocked
import ru.astrainteractive.aspekt.core.util.onEachCatching
import ru.astrainteractive.aspekt.module.claims.api.debounce.api.RetractKey
import ru.astrainteractive.aspekt.module.claims.api.debounce.memory.EventDebounce
import ru.astrainteractive.aspekt.module.claims.api.model.ChunkFlag
import ru.astrainteractive.aspekt.module.claims.api.model.ClaimChunk
import ru.astrainteractive.aspekt.module.claims.api.usecase.CheckChunkActionUseCase
import ru.astrainteractive.aspekt.module.claims.api.util.uniqueWorldKey
import ru.astrainteractive.aspekt.module.claims.neoforge.util.toClaimPlayer
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.astralibs.server.util.asPermissible
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import kotlin.time.Duration.Companion.seconds

internal class ForgeClaimEvent(
    private val checkChunkActionUseCase: CheckChunkActionUseCase,
    private val mainScope: CoroutineScope,
    translationKrate: CachedKrate<PluginTranslation>
) : Logger by JUtiltLogger("AspeKt-ForgeClaimEvent") {
    private val translation by translationKrate

    @Suppress("MagicNumber")
    private val debounce = EventDebounce<RetractKey>(5.seconds)
    val breakEvent = flowEvent<BlockEvent.BreakEvent>()
        .onEachCatching(this) { e ->
            val serverPlayer = e.player.tryCast<ServerPlayer>() ?: return@onEachCatching
            val chunk = e.level.getChunk(e.pos)
            val claimChunk = chunk.toClaimChunk(e.level) ?: return@onEachCatching

            tryCancelEvent(
                retractKey = RetractKey.Vararg(
                    e.pos,
                    serverPlayer,
                    "breakEvent"
                ),
                cancellableEvent = e,
                claimChunk = claimChunk,
                player = serverPlayer,
                flag = ChunkFlag.ALLOW_BREAK
            )
        }
        .launchIn(mainScope)

    val entityPlaceEvent = flowEvent<BlockEvent.EntityPlaceEvent>()
        .onEachCatching(this) { e ->
            val serverPlayer = e.entity?.tryCast<ServerPlayer>() ?: return@onEachCatching
            val chunk = e.level.getChunk(e.pos)
            val claimChunk = chunk.toClaimChunk(e.level) ?: return@onEachCatching

            tryCancelEvent(
                retractKey = RetractKey.Vararg(
                    e.pos,
                    serverPlayer,
                    "entityPlaceEvent"
                ),
                cancellableEvent = e,
                claimChunk = claimChunk,
                player = serverPlayer,
                flag = ChunkFlag.ALLOW_PLACE
            )
        }
        .launchIn(mainScope)

    val playerInteractEvent = flowEvent<PlayerInteractEvent>()
        .onEachCatching(this) { e ->
            val serverPlayer = e.entity.tryCast<ServerPlayer>() ?: return@onEachCatching
            val chunk = e.level.getChunk(e.pos)
            val claimChunk = chunk.toClaimChunk(e.level) ?: return@onEachCatching

            tryCancelEvent(
                retractKey = RetractKey.Vararg(
                    e.pos,
                    serverPlayer,
                    "playerInteractEvent"
                ),
                cancellableEvent = e.tryCast<ICancellableEvent>(),
                claimChunk = claimChunk,
                player = serverPlayer,
                flag = ChunkFlag.ALLOW_INTERACT
            )
        }
        .launchIn(mainScope)

    val explodeEvent = flowEvent<ExplosionEvent>()
        .onEachCatching(this) { e ->
            val blocksPos = if (e is ExplosionEvent.Detonate) {
                e.affectedBlocks
            } else {
                e.explosion.toBlow
            }
            val isCancelled = blocksPos
                .map { blockPos -> e.level.getChunkAt(blockPos) }
                .mapNotNull { chunk -> chunk.toClaimChunk(e.level) }
                .distinct()
                .map { claimChunk ->
                    tryCancelEvent(
                        retractKey = RetractKey.Vararg(
                            claimChunk.x,
                            claimChunk.z,
                            "ExplosionEvent"
                        ),
                        cancellableEvent = e.tryCast<ICancellableEvent>(),
                        claimChunk = claimChunk,
                        player = null,
                        flag = ChunkFlag.ALLOW_EXPLODE
                    )
                }
                .contains(true)
            if (isCancelled && e is ExplosionEvent.Detonate) {
                e.affectedBlocks.clear()
                e.affectedEntities.clear()
            }
        }
        .launchIn(mainScope)

    private fun tryCancelEvent(
        retractKey: RetractKey,
        cancellableEvent: ICancellableEvent?,
        claimChunk: ClaimChunk,
        player: ServerPlayer?,
        flag: ChunkFlag
    ): Boolean {
        if (player?.asPermissible()?.hasPermission(PluginPermission.ADMIN_CLAIM) == true) return false
        if (cancellableEvent?.isCanceled == true) return true
        val sharedEvent = cancellableEvent?.let(::ForgeSharedCancellableEvent) ?: ForgeEmptyCancellableEvent()
        return debounce.debounceEvent(
            retractKey,
            sharedEvent
        ) {
            val isAble = checkChunkActionUseCase.invoke(
                key = claimChunk.uniqueWorldKey,
                chunkFlag = flag,
                claimPlayer = player?.toClaimPlayer()
            )
            val isCancelled = !isAble
            if (isCancelled && player != null) {
                player.asKAudience().sendMessage(translation.claim.actionBlocked(flag.name))
            }
            isCancelled
        }
    }

    @Suppress("MagicNumber")
    private fun ChunkAccess.toClaimChunk(level: LevelAccessor): ClaimChunk? {
        val levelData = level.levelData.tryCast<ServerLevelData>()
        if (levelData == null) {
            warn { "Claims are not checked: $level is not a server level" }
            return null
        }
        val chunkKey = pos.x.toLong() and 0xffffffffL or ((pos.z.toLong() and 0xffffffffL) shl 32)
        return ClaimChunk(
            x = pos.x,
            z = pos.z,
            worldName = levelData.levelName,
            flags = emptyMap(),
            chunkKey = chunkKey
        )
    }
}
