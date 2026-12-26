package ru.astrainteractive.aspekt.core.util

import kotlinx.serialization.KSerializer
import kotlinx.serialization.StringFormat
import kotlinx.serialization.serializer
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.kstorage.api.value.ValueFactory
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File

inline fun <reified T> StringFormat.keepBrokenCopy(file: File) {
    if (file.length() == 0L || parse<T>(file).isSuccess) return
    val copy = File.createTempFile(
        "${file.name}.",
        ".broken",
        file.absoluteFile.parentFile
    )
    file.copyTo(target = copy, overwrite = true)
}

fun <T> StringFormat.readOrDefault(
    serializer: KSerializer<T>,
    file: File,
    factory: ValueFactory<T>
): T {
    val logger = JUtiltLogger("AspeKt-StringFormat")
    val isEmpty = file.length() == 0L
    val result = parse(deserializer = serializer, file = file)
    val value = result.getOrElse { _ -> factory.create() }
    val targetFile = if (isEmpty || result.isSuccess) {
        file
    } else {
        file.resolveSibling("${file.nameWithoutExtension}.default.${file.extension}")
    }
    if (!isEmpty) {
        result.onFailure { t ->
            logger.error {
                "${file.name} can't be read, the default values are used until it is fixed: ${t.message}"
            }
        }
    }
    runCatching {
        writeIntoFile(
            serializer = serializer,
            value = value,
            file = targetFile
        )
    }.onFailure { t -> logger.error { "Could not write ${targetFile.name}: ${t.message}" } }
    return value
}

inline fun <reified T> StringFormat.krateOf(
    file: File,
    factory: ValueFactory<T>
): DefaultMutableKrate<T> {
    return DefaultMutableKrate(
        factory = factory,
        loader = {
            readOrDefault(
                serializer = serializer<T>(),
                file = file,
                factory = factory
            )
        },
        saver = { value ->
            keepBrokenCopy<T>(file)
            if (value == null) {
                file.delete()
            } else {
                writeIntoFile<T>(value = value, file = file)
            }
        }
    )
}

fun <T : Any> StringFormat.readOrCreate(
    serializer: KSerializer<T>,
    file: File,
    factory: ValueFactory<T>
): T? {
    val logger = JUtiltLogger("AspeKt-StringFormat")
    if (file.length() == 0L) {
        val value = factory.create()
        runCatching {
            writeIntoFile(
                serializer = serializer,
                value = value,
                file = file
            )
        }.onFailure { t -> logger.error(t) { "Could not write the defaults into ${file.name}" } }
        return value
    }
    return parse(deserializer = serializer, file = file)
        .onFailure { t -> logger.error { "${file.name} can't be read: ${t.message}" } }
        .getOrNull()
}
