package ru.astrainteractive.aspekt.module.gathering.file

import kotlinx.serialization.SerializationException
import kotlinx.serialization.StringFormat
import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStateEncodeError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStateFormatError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStateMissingError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStateReadError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStateWriteError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringUnknownError
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import ru.astrainteractive.aspekt.module.gathering.util.isPossible
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

internal class FileGatheringStateRepository(
    private val file: File,
    private val jsonFormat: StringFormat
) : GatheringStateRepository,
    Logger by JUtiltLogger("AspeKt-FileGatheringStateRepository") {
    private var cachedState: GatheringState? = null

    private fun dropImpossibleRunning(state: GatheringState): GatheringState {
        val running = state.running?.takeUnless(RunningGathering::isPossible) ?: return state
        error {
            "Running gathering '${running.id.value}' from ${file.name} is dropped, its values are impossible: " +
                "duration ${running.duration}, started at ${running.startedAt}, counted from ${running.countedFrom}"
        }
        return state.copy(running = null)
    }

    private fun readState(): Result<GatheringState> {
        if (!file.exists()) return Result.success(GatheringState())
        return jsonFormat.parse<GatheringState>(file).fold(
            onSuccess = { state -> Result.success(dropImpossibleRunning(state)) },
            onFailure = { t ->
                val stateError = when (t) {
                    is IOException -> GatheringStateReadError("Could not read $file: ${t.message}", t)

                    is IllegalArgumentException -> {
                        val message = "$file is broken, fix it or delete it to start over: ${t.message}"
                        GatheringStateFormatError(message, t)
                    }

                    is IllegalStateException -> {
                        GatheringStateMissingError("$file was removed or has a broken value: ${t.message}", t)
                    }

                    else -> GatheringUnknownError("Could not load $file: $t", t)
                }
                Result.failure(stateError)
            }
        )
    }

    override suspend fun loadState(): Result<GatheringState> {
        val state = cachedState ?: readState().getOrElse { t -> return Result.failure(t) }
        cachedState = state
        return Result.success(state)
    }

    override suspend fun saveState(state: GatheringState): Result<Unit> {
        return runCatching {
            file.parentFile.mkdirs()
            val temporaryFile = file.resolveSibling("${file.name}.tmp")
            jsonFormat.writeIntoFile(state, temporaryFile)
            Files.move(
                temporaryFile.toPath(),
                file.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
        }.propagateCancellationException().fold(
            onSuccess = { _ ->
                cachedState = state
                Result.success(Unit)
            },
            onFailure = { t ->
                val stateError = when (t) {
                    is IOException -> GatheringStateWriteError("Could not write $file: ${t.message}", t)

                    is SerializationException -> {
                        GatheringStateEncodeError("Could not encode the state for $file: ${t.message}", t)
                    }

                    else -> GatheringUnknownError("Could not save $file: $t", t)
                }
                Result.failure(stateError)
            }
        )
    }
}
