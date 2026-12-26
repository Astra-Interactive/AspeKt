package ru.astrainteractive.aspekt.core.util

import kotlinx.serialization.KSerializer
import kotlinx.serialization.StringFormat
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.kstorage.api.Krate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.kstorage.api.value.ValueFactory
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.StubLogger
import java.io.File
import ru.astrainteractive.astralibs.util.krateOf as resultKrateOf

inline fun <reified T> StringFormat.keepBrokenCopy(file: File) {
    if (file.length() == 0L || parse<T>(file).isSuccess) return
    val copy = File.createTempFile(
        "${file.name}.",
        ".broken",
        file.absoluteFile.parentFile
    )
    file.copyTo(target = copy, overwrite = true)
}

inline fun <reified T> StringFormat.krateOf(
    file: File,
    factory: ValueFactory<T>
): DefaultMutableKrate<T> {
    return DefaultMutableKrate(
        factory = factory,
        loader = {
            parseOrWriteIntoDefault<T?>(
                file = file,
                logger = if (file.length() == 0L) StubLogger else JUtiltLogger("AspeKt-StringFormat"),
                default = factory::create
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

inline fun <reified T : Any> StringFormat.krateOrNullOf(
    file: File,
    factory: ValueFactory<T>
): Krate<T?> {
    val resultKrate = resultKrateOf(file = file, factory = factory)
    return DefaultMutableKrate(
        factory = { null },
        loader = {
            resultKrate.getValue()
                .onFailure { t ->
                    JUtiltLogger("AspeKt-StringFormat").error {
                        "${file.name} can't be read, what it configures stays off until it is fixed: ${t.message}"
                    }
                }
                .getOrNull()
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
