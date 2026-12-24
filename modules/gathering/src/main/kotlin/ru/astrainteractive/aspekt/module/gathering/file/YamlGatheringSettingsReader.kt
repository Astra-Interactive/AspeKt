package ru.astrainteractive.aspekt.module.gathering.file

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlException
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlNode
import kotlinx.serialization.SerializationException
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettingsEncodeError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettingsReadError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettingsWriteError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSyntaxError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringUnknownError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringValueError
import ru.astrainteractive.aspekt.module.gathering.util.findScheduleOverlaps
import ru.astrainteractive.aspekt.module.gathering.util.parseDuration
import ru.astrainteractive.aspekt.module.gathering.util.parseGatheringId
import ru.astrainteractive.aspekt.module.gathering.util.parseGatheringSchedule
import ru.astrainteractive.aspekt.module.gathering.util.parseTimeFormat
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File
import java.io.IOException
import kotlin.Result.Companion.success
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal class YamlGatheringSettingsReader(
    private val file: File,
    private val yaml: Yaml,
    private val clock: Clock
) : Logger by JUtiltLogger("AspeKt-YamlGatheringSettingsReader") {

    private fun readText(): Result<String> {
        return runCatching { file.readText() }
            .fold(
                onSuccess = ::success,
                onFailure = { t ->
                    val textError = when (t) {
                        is IOException -> {
                            GatheringSettingsReadError("Could not read ${file.name}: ${t.message}", t)
                        }

                        else -> GatheringUnknownError("Could not load ${file.name}: $t", t)
                    }
                    Result.failure(textError)
                }
            )
    }

    private fun parseNode(text: String): Result<YamlNode> {
        return runCatching { yaml.parseToYamlNode(text) }
            .fold(
                onSuccess = ::success,
                onFailure = { t ->
                    val nodeError = when (t) {
                        is YamlException -> GatheringSyntaxError("${file.name} is not valid YAML: ${t.message}", t)
                        else -> GatheringUnknownError("Could not parse ${file.name}: $t", t)
                    }
                    Result.failure(nodeError)
                }
            )
    }

    private inline fun <reified T> decode(node: YamlNode): Result<T> {
        return runCatching { yaml.decodeFromYamlNode<T>(node) }
            .fold(
                onSuccess = ::success,
                onFailure = { t ->
                    val valueError = when (t) {
                        is IllegalArgumentException -> GatheringValueError("A value is wrong: ${t.message}", t)
                        else -> GatheringUnknownError("Could not decode the values: $t", t)
                    }
                    Result.failure(valueError)
                }
            )
    }

    private fun writeDefaults(settings: YamlGatheringSettings): Result<Unit> {
        return runCatching { yaml.writeIntoFile(settings, file) }
            .fold(
                onSuccess = ::success,
                onFailure = { t ->
                    val defaultsError = when (t) {
                        is IOException -> {
                            GatheringSettingsWriteError("Could not write ${file.name}: ${t.message}", t)
                        }

                        is SerializationException -> {
                            GatheringSettingsEncodeError("Could not encode the default keys: ${t.message}", t)
                        }

                        else -> GatheringUnknownError("Could not save ${file.name}: $t", t)
                    }
                    Result.failure(defaultsError)
                }
            )
    }

    private fun readSource(): Result<YamlGatheringSettings> {
        val text = readText().getOrElse { t -> return Result.failure(t) }
        val node = parseNode(text).getOrElse { t -> return Result.failure(t) }
        val source = decode<YamlGatheringSettings>(node).getOrElse { t -> return Result.failure(t) }
        val isFilledIn = node is YamlMap && node.entries.size > 1
        if (!isFilledIn) {
            writeDefaults(source).onFailure { t ->
                warn { "The default keys are not filled in, the file is used as it is. ${t.message}" }
            }
        }
        return Result.success(source)
    }

    private fun readGathering(rawId: String, node: YamlNode): Result<Gathering> {
        val id = parseGatheringId(rawId).getOrElse { t -> return Result.failure(t) }
        val source = decode<YamlGathering>(node).getOrElse { t -> return Result.failure(t) }
        val duration = parseDuration(source.duration, Gathering.ALLOWED_DURATION)
            .getOrElse { t -> return Result.failure(t) }
        val schedule = source.schedule?.let { schedule ->
            parseGatheringSchedule(
                day = schedule.day,
                time = schedule.time,
                timeZone = schedule.timeZone
            ).getOrElse { t -> return Result.failure(t) }
        }
        val announceBefore = source.announceBefore.map { raw ->
            parseDuration(raw, Gathering.ALLOWED_DURATION).getOrElse { t -> return Result.failure(t) }
        }
        val gathering = Gathering(
            id = id,
            name = source.name,
            barText = source.barText,
            barColor = source.barColor,
            barStyle = source.barStyle,
            isBarDraining = source.isBarDraining,
            duration = duration,
            schedule = schedule,
            announceBefore = announceBefore
        )
        return Result.success(gathering)
    }

    private fun readSettings(): Result<GatheringSettings> {
        val source = readSource().getOrElse { t -> return Result.failure(t) }
        val tickInterval = parseDuration(source.tickInterval, ALLOWED_TICK_INTERVAL)
            .getOrElse { t -> return Result.failure(t) }
        val missedAfter = parseDuration(source.missedAfter, ALLOWED_WINDOW)
            .getOrElse { t -> return Result.failure(t) }
        val earlyStartWindow = parseDuration(source.earlyStartWindow, ALLOWED_WINDOW)
            .getOrElse { t -> return Result.failure(t) }
        val timeFormat = parseTimeFormat(source.timeFormat).getOrElse { t -> return Result.failure(t) }
        val dateTimeFormat = parseTimeFormat(source.dateTimeFormat).getOrElse { t -> return Result.failure(t) }
        val gatheringById = source.gatherings.orEmpty().mapValues { entry ->
            readGathering(entry.key, entry.value)
                .onFailure { t -> error { "Gathering '${entry.key}' is skipped: ${t.message}" } }
                .getOrNull()
        }
        val settings = GatheringSettings(
            tickInterval = tickInterval,
            missedAfter = missedAfter,
            missedAnnouncements = source.missedAnnouncements,
            isWaitingForPlayers = source.isWaitingForPlayers,
            isStartMessageSent = source.isStartMessageSent,
            isEndMessageSent = source.isEndMessageSent,
            isRestartedAfterStop = source.isRestartedAfterStop,
            earlyStart = source.earlyStart,
            earlyStartWindow = earlyStartWindow,
            overlap = source.overlap,
            timeFormat = timeFormat,
            dateTimeFormat = dateTimeFormat,
            gatherings = gatheringById.values.filterNotNull(),
            invalidIds = gatheringById.filterValues { gathering -> gathering == null }.keys
                .map(::GatheringId)
                .toSet()
        )
        return Result.success(settings)
    }

    fun read(): GatheringSettings? {
        return readSettings()
            .onSuccess { settings ->
                val ids = settings.gatherings.joinToString { gathering -> gathering.id.value }
                info { "Loaded gatherings: [$ids]" }
                findScheduleOverlaps(settings.gatherings, clock.now()).forEach { overlap ->
                    warn {
                        "Gatherings '${overlap.firstId.value}' and '${overlap.secondId.value}' overlap by schedule, " +
                            "the one that starts while the other runs is skipped"
                    }
                }
            }
            .onFailure { t -> error { "Gatherings are paused until ${file.name} is fixed: ${t.message}" } }
            .getOrNull()
    }

    companion object {
        private val ALLOWED_TICK_INTERVAL = 1.seconds..1.minutes
        private val ALLOWED_WINDOW = Duration.ZERO..Gathering.ALLOWED_DURATION.endInclusive
    }
}
