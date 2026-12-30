package ru.astrainteractive.aspekt.module.gathering.file

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlException
import com.charleskorn.kaml.YamlMap
import kotlinx.serialization.SerializationException
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettingsEncodeError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettingsReadError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettingsWriteError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSyntaxError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringUnknownError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringValueError
import ru.astrainteractive.aspekt.module.gathering.util.findScheduleOverlaps
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File
import java.io.IOException
import kotlin.Result.Companion.success
import kotlin.time.Clock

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

    private fun writeDefaultKeys(settings: GatheringSettings) {
        runCatching { yaml.writeIntoFile(settings, file) }.onFailure { t ->
            val defaultsError = when (t) {
                is IOException -> GatheringSettingsWriteError("Could not write ${file.name}: ${t.message}", t)

                is SerializationException -> {
                    GatheringSettingsEncodeError("Could not encode the default keys: ${t.message}", t)
                }

                else -> GatheringUnknownError("Could not save ${file.name}: $t", t)
            }
            warn { "The default keys are not filled in, the file is used as it is. ${defaultsError.message}" }
        }
    }

    private fun readSettings(): Result<GatheringSettings> {
        if (file.length() == 0L) return Result.success(GatheringSettings().also(::writeDefaultKeys))
        val text = readText().getOrElse { t -> return Result.failure(t) }
        val node = runCatching { yaml.parseToYamlNode(text) }.getOrElse { t ->
            val nodeError = when (t) {
                is YamlException -> GatheringSyntaxError("${file.name} is not valid YAML: ${t.message}", t)
                else -> GatheringUnknownError("Could not parse ${file.name}: $t", t)
            }
            return Result.failure(nodeError)
        }
        val settings = runCatching { yaml.decodeFromYamlNode<GatheringSettings>(node) }.getOrElse { t ->
            val valueError = when (t) {
                is IllegalArgumentException -> GatheringValueError("A value is wrong: ${t.message}", t)
                else -> GatheringUnknownError("Could not decode the values: $t", t)
            }
            return Result.failure(valueError)
        }
        val isOnlyOldFlag = node is YamlMap && node.entries.keys.all { key -> key.content == OLD_FLAG_KEY }
        if (isOnlyOldFlag) writeDefaultKeys(settings)
        return Result.success(settings)
    }

    fun read(): GatheringSettings? {
        return readSettings()
            .onSuccess { settings ->
                settings.catalog.errorById.forEach { (id, t) ->
                    error { "Gathering '${id.value}' is skipped: ${t.message}" }
                }
                val ids = settings.catalog.gatherings.joinToString { gathering -> gathering.id.value }
                info { "Loaded gatherings: [$ids]" }
                findScheduleOverlaps(settings.catalog.gatherings, clock.now()).forEach { overlap ->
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
        private const val OLD_FLAG_KEY = "is_enabled"
    }
}
