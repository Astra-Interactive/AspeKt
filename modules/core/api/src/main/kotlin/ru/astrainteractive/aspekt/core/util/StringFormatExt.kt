package ru.astrainteractive.aspekt.core.util

import kotlinx.serialization.StringFormat
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.kstorage.api.value.ValueFactory
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.StubLogger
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
                writeIntoFile<T>(
                    value = value,
                    file = file
                )
            }
        }
    )
}
