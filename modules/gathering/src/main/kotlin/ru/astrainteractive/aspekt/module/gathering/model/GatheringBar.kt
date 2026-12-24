package ru.astrainteractive.aspekt.module.gathering.model

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent

internal data class GatheringBar(
    val text: LocalizableComponent,
    val color: GatheringBarColor,
    val style: GatheringBarStyle,
    val progress: Float
)
