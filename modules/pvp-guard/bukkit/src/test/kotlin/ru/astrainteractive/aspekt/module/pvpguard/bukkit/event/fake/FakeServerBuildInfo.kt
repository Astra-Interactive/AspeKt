package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event.fake

import io.papermc.paper.ServerBuildInfo
import net.kyori.adventure.key.Key
import java.util.Optional
import java.util.OptionalInt
import kotlin.time.Instant
import kotlin.time.toJavaInstant

internal class FakeServerBuildInfo : ServerBuildInfo {
    override fun brandId(): Key = BRAND_ID

    override fun isBrandCompatible(brandId: Key): Boolean = brandId == BRAND_ID

    override fun brandName(): String = BRAND_NAME

    override fun minecraftVersionId(): String = MINECRAFT_VERSION

    override fun minecraftVersionName(): String = MINECRAFT_VERSION

    override fun buildNumber(): OptionalInt = OptionalInt.empty()

    override fun buildTime() = Instant.fromEpochSeconds(0).toJavaInstant()

    override fun gitBranch(): Optional<String> = Optional.empty()

    override fun gitCommit(): Optional<String> = Optional.empty()

    override fun asString(representation: ServerBuildInfo.StringRepresentation): String = BRAND_NAME

    private companion object {
        val BRAND_ID: Key = Key.key("papermc", "paper")
        const val BRAND_NAME = "Paper"
        const val MINECRAFT_VERSION = "26.1.2"
    }
}
