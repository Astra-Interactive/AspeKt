package ru.astrainteractive.aspekt.module.jail.file

import kotlinx.serialization.StringFormat
import ru.astrainteractive.aspekt.core.util.keepBrokenCopy
import ru.astrainteractive.aspekt.module.jail.api.JailRepository
import ru.astrainteractive.aspekt.module.jail.model.Jail
import ru.astrainteractive.aspekt.module.jail.model.JailInmate
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.parseOrDefault
import ru.astrainteractive.astralibs.util.parseOrNull
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

internal class FileJailRepository(
    private val folder: File,
    private val stringFormat: StringFormat
) : JailRepository,
    Logger by JUtiltLogger("AspeKt-FileJailRepository") {
    private fun readInmatesToUpdate(file: File): List<JailInmate> {
        if (file.length() == 0L) return emptyList()
        return stringFormat.parse<List<JailInmate>>(file)
            .onFailure { t -> error(t) { "Could not parse ${file.name}, its inmates are ignored" } }
            .getOrDefault(emptyList())
    }

    override suspend fun deleteJail(jailName: String): Result<Unit> {
        return runCatching {
            val file = folder.resolve("$jailName.yml")
            file.delete()
            Unit
        }.propagateCancellationException()
    }

    override suspend fun addJail(jail: Jail): Result<Unit> {
        return runCatching {
            val file = folder.resolve("${jail.name}.yml")
            stringFormat.keepBrokenCopy<Jail>(file)
            stringFormat.writeIntoFile(jail, file)
        }.propagateCancellationException()
    }

    override suspend fun findJails(): Result<List<Jail>> {
        return runCatching {
            folder.listFiles()
                .orEmpty()
                .mapNotNull { file -> stringFormat.parseOrNull<Jail>(file) }
        }.propagateCancellationException()
    }

    override suspend fun findJail(name: String): Result<Jail> {
        val file = folder.resolve("$name.yml")
        return stringFormat.parse(file)
    }

    override suspend fun findInmates(): Result<List<JailInmate>> {
        val file = folder.resolve("jail.inmates.yml")
        return runCatching {
            stringFormat.parseOrDefault(file = file, factory = { emptyList<JailInmate>() })
        }.propagateCancellationException()
    }

    override suspend fun findJailInmates(jailName: String): Result<List<JailInmate>> {
        return findInmates().map { inmates -> inmates.filter { inmate -> inmate.jailName == jailName } }
    }

    override suspend fun addInmate(inmate: JailInmate): Result<Unit> {
        return runCatching {
            val file = folder.resolve("jail.inmates.yml")
            val inmates = readInmatesToUpdate(file)
            stringFormat.keepBrokenCopy<List<JailInmate>>(file)
            stringFormat.writeIntoFile(inmates.plus(inmate), file)
        }.propagateCancellationException()
    }

    override suspend fun findInmate(uuid: String): Result<JailInmate> {
        val file = folder.resolve("jail.inmates.yml")
        return runCatching {
            stringFormat.parseOrDefault(file = file, factory = { emptyList<JailInmate>() })
                .first { inmate -> inmate.uuid == uuid }
        }.propagateCancellationException()
    }

    override suspend fun free(uuid: String): Result<Unit> {
        val file = folder.resolve("jail.inmates.yml")
        return runCatching {
            val newInmatesList = readInmatesToUpdate(file).filter { inmate -> inmate.uuid != uuid }
            stringFormat.keepBrokenCopy<List<JailInmate>>(file)
            stringFormat.writeIntoFile(newInmatesList, file)
        }.propagateCancellationException()
    }
}
