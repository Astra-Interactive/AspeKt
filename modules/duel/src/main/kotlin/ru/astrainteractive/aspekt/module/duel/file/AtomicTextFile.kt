package ru.astrainteractive.aspekt.module.duel.file

import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

internal class AtomicTextFile(private val file: File) {
    val name: String = file.name

    fun find(): Result<String?> {
        return runCatching { file.takeIf(File::exists)?.readText() }
    }

    fun write(text: String): Result<Unit> {
        return runCatching<Unit> {
            val folder = file.absoluteFile.parentFile
            Files.createDirectories(folder.toPath())
            val temporaryFile = folder.resolve("${file.name}.tmp")
            FileOutputStream(temporaryFile).use { stream ->
                stream.write(text.toByteArray())
                stream.fd.sync()
            }
            Files.move(
                temporaryFile.toPath(),
                file.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
        }
    }
}
