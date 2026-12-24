package ru.astrainteractive.aspekt.module.rtp.minecraft.search

import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import net.minecraft.core.SectionPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.storage.ServerLevelData
import ru.astrainteractive.aspekt.module.rtp.api.api.RtpSearchResult
import ru.astrainteractive.aspekt.module.rtp.api.model.RtpConfig
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import kotlin.random.Random

internal class SafeLocationSearcher(
    private val dispatchers: KotlinDispatchers,
    private val chunkLoader: ChunkLoader,
    private val hazardDetector: ChunkHazardDetector,
    private val columnScanner: SafeColumnScanner,
    private val destinationPreparer: DestinationPreparer,
) : Logger by JUtiltLogger("SafeLocationProvider") {

    private fun hasSearchArea(config: RtpConfig): Boolean {
        if (config.minX < config.maxX && config.minZ < config.maxZ) return true
        error {
            "#hasSearchArea min must be less than max in the config: " +
                "x ${config.minX}..${config.maxX}, z ${config.minZ}..${config.maxZ}"
        }
        return false
    }

    @Suppress("LoopWithTooManyJumpStatements", "ReturnCount")
    suspend fun searchSafeLocation(level: ServerLevel, config: RtpConfig): RtpSearchResult {
        val worldName = level.levelData.tryCast<ServerLevelData>()?.levelName
        if (worldName == null) {
            error { "#searchSafeLocation could not get world name" }
            return RtpSearchResult.NotFound
        }
        if (!hasSearchArea(config)) return RtpSearchResult.NotFound
        repeat(config.maxRetryCount) { attempt ->
            val chunkX = SectionPos.blockToSectionCoord(Random.nextInt(config.minX, config.maxX))
            val chunkZ = SectionPos.blockToSectionCoord(Random.nextInt(config.minZ, config.maxZ))
            info { "#searchSafeLocation started finding chunk..." }
            val chunk = chunkLoader.loadToFull(
                level,
                chunkX,
                chunkZ
            )
            info { "#searchSafeLocation chunk find finished: $chunk" }
            if (chunk == null) {
                error { "#searchSafeLocation could not load chunk. Attempt: ${attempt + 1}" }
                yield()
                return@repeat
            }
            if (hazardDetector.isHazardous(chunk, config.hazardNamespaces)) {
                error { "#searchSafeLocation chunk is hazardous. Attempt: ${attempt + 1}" }
                yield()
                return@repeat
            }
            yield()

            info { "#searchSafeLocation started finding safe location..." }
            val location = withContext(dispatchers.Main) {
                columnScanner.findStandableLocation(
                    chunk = chunk,
                    worldName = worldName,
                    minY = config.minY,
                    maxY = config.maxY,
                )
            }
            info { "#searchSafeLocation safe location found: $location" }
            if (location != null) {
                // Pre-generate & hold the destination area loaded before the teleport happens.
                val isHazardous = destinationPreparer.prepare(
                    level,
                    chunkX,
                    chunkZ
                )
                    .any { preparedChunk -> hazardDetector.isHazardous(preparedChunk, config.hazardNamespaces) }
                if (isHazardous) {
                    yield()
                    return@repeat
                }
                return RtpSearchResult.Success(location)
            }

            error { "#searchSafeLocation could not find safe location. Attempt: ${attempt + 1}" }
            yield()
        }
        error { "#searchSafeLocation reached max retry count: ${config.maxRetryCount}" }
        return RtpSearchResult.MaxRetriesReached
    }
}
