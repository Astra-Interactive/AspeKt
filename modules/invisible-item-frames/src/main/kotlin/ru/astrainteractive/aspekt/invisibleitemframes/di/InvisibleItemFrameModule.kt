package ru.astrainteractive.aspekt.invisibleitemframes.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.invisibleitemframes.event.InvisibleFramesEvent
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

class InvisibleItemFrameModule(
    bukkitCoreModule: BukkitCoreModule
) {
    private val invisibleFramesEvent: InvisibleFramesEvent = InvisibleFramesEvent()

    @Suppress("TrivialLambdaReference")
    val lifecycle = Lifecycle.Lambda(
        onEnable = {
            invisibleFramesEvent.onEnable(bukkitCoreModule.plugin)
        },
        onDisable = {
            invisibleFramesEvent.onDisable()
        }
    )
}
