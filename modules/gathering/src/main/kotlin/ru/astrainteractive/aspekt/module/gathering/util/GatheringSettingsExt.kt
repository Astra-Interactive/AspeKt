package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Duration
import kotlin.time.Instant

internal fun GatheringSettings.ensureValid(): Result<GatheringSettings> {
    val failure = listOf(
        tickInterval.ensureIn(name = "tick_interval", allowed = GatheringSettings.ALLOWED_TICK_INTERVAL),
        missedAfter.ensureIn(name = "missed_after", allowed = GatheringSettings.ALLOWED_WINDOW),
        earlyStartWindow.ensureIn(name = "early_start_window", allowed = GatheringSettings.ALLOWED_WINDOW),
        parseTimeFormat(timeFormat),
        parseTimeFormat(dateTimeFormat)
    ).firstNotNullOfOrNull(Result<*>::exceptionOrNull) ?: return Result.success(this)
    return Result.failure(failure)
}

private fun GatheringSettings.withCheckedGatherings(logger: Logger): GatheringSettings {
    val resultById = gatherings.mapValues { entry -> entry.value.copy(id = entry.key).ensureValid() }
    resultById.forEach { (id, result) ->
        result.onFailure { t -> logger.error { "Gathering '${id.value}' is skipped: ${t.message}" } }
    }
    return copy(
        gatherings = resultById.values.mapNotNull(Result<Gathering>::getOrNull).associateBy(Gathering::id),
        invalidIds = resultById.filterValues(Result<Gathering>::isFailure).keys
    )
}

private fun GatheringSettings.logLoaded(now: Instant, logger: Logger) {
    val ids = gatherings.keys.joinToString(transform = GatheringId::value)
    logger.info { "Loaded gatherings: [$ids]" }
    findScheduleOverlaps(gatherings.values.toList(), now).forEach { overlap ->
        logger.warn {
            "Gatherings '${overlap.firstId.value}' and '${overlap.secondId.value}' overlap by schedule, " +
                "the one that starts while the other runs is skipped"
        }
    }
}

internal fun GatheringSettings.toUsableSettings(now: Instant, logger: Logger): GatheringSettings? {
    ensureValid().getOrElse { t ->
        logger.error { "Gatherings are paused until gathering.yml is fixed: ${t.message}" }
        return null
    }
    return withCheckedGatherings(logger).also { settings -> settings.logLoaded(now = now, logger = logger) }
}

internal fun GatheringSettings.findGathering(id: GatheringId): Gathering? = gatherings[id]

internal fun GatheringSettings.isLate(lateness: Duration): Boolean = lateness > missedAfter + tickInterval
