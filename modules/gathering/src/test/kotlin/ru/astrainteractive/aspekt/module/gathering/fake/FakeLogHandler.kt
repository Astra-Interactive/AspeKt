package ru.astrainteractive.aspekt.module.gathering.fake

import java.util.logging.Handler
import java.util.logging.LogRecord

internal class FakeLogHandler : Handler() {
    val records = mutableListOf<LogRecord>()

    override fun publish(record: LogRecord) {
        records += record
    }

    override fun flush() = Unit

    override fun close() = Unit
}
