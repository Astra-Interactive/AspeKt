package ru.astrainteractive.aspekt.module.gathering.model

internal sealed class GatheringError(message: String, cause: Throwable?) : Exception(message, cause)

internal class GatheringIdError(message: String) : GatheringError(message, null)

internal class GatheringDurationError(message: String) : GatheringError(message, null)

internal class GatheringDayError(message: String) : GatheringError(message, null)

internal class GatheringLocaleError(message: String) : GatheringError(message, null)

internal class GatheringTimeError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringTimeZoneError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringTimeFormatError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringSyntaxError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringValueError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringSettingsEncodeError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringSettingsReadError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringSettingsWriteError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringStateEncodeError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringStateFormatError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringStateMissingError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringStateReadError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringStateWriteError(message: String, cause: Throwable) : GatheringError(message, cause)

internal class GatheringUnknownError(message: String, cause: Throwable) : GatheringError(message, cause)
