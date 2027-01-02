pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        maven("https://reposilite.astrainteractive.ru/releases") {
            content { includeGroupAndSubgroups("ru.astrainteractive") }
        }
        gradlePluginPortal()
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://oss.sonatype.org/content/groups/public/")
        maven("https://nexus.scarsz.me/content/groups/public/")
        maven("https://repo.dmulloy2.net/repository/public/")
        maven("https://repo.essentialsx.net/snapshots/")
        maven("https://repo.maven.apache.org/maven2/")
        maven("https://maven.neoforged.net/releases") {
            content { includeGroupAndSubgroups("net.neoforged") }
        }
        maven("https://maven.enginehub.org/repo/")
        maven("https://repo1.maven.org/maven2/")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.playpro.com")
        maven("https://jitpack.io")
        maven("https://maven.creeperhost.net/")
        maven("https://maven.minecraftforge.net")
        maven("https://files.minecraftforge.net/maven")
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        maven("https://reposilite.astrainteractive.ru/releases") {
            content { includeGroupAndSubgroups("ru.astrainteractive") }
        }
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://oss.sonatype.org/content/groups/public/")
        maven("https://nexus.scarsz.me/content/groups/public/")
        maven("https://repo.dmulloy2.net/repository/public/")
        maven("https://repo.essentialsx.net/snapshots/")
        maven("https://repo.essentialsx.net/releases/")
        maven("https://repo.maven.apache.org/maven2/")
        maven("https://maven.enginehub.org/repo/")
        maven("https://libraries.minecraft.net/")
        maven("https://repo1.maven.org/maven2/")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.playpro.com")
        maven("https://jitpack.io")
        maven("https://repo.william278.net/releases")
        maven("https://repo.fancyinnovations.com/releases")
        maven("https://maven.creeperhost.net/")
        maven("https://maven.minecraftforge.net/")
        maven("https://files.minecraftforge.net/maven")
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "AspeKt"

// Spigot
include(":instances:bukkit")
include(":instances:neoforge")
include(":instances:forge")
include(":instances:bungee")
// Modules
include(
    ":modules:core:api",
    ":modules:core:bukkit",
    ":modules:core:neoforge",
    ":modules:core:forge",
)
include(":modules:menu")
include(":modules:broadcast")
include(
    ":modules:claims:api",
    ":modules:claims:bukkit",
    ":modules:claims:neoforge",
    ":modules:claims:forge",
)
include(":modules:sethome:api")
include(":modules:tpa:api")
include(":modules:rtp:api", ":modules:rtp:minecraft")
include(":modules:pvp-guard:api", ":modules:pvp-guard:bukkit")
include(":modules:duel")
include(":modules:moneydrop")
include(":modules:money-advancements")
include(":modules:playtime-reward")
include(":modules:autocrop")
include(":modules:newbee")
include(":modules:antiswear")
include(":modules:chatgame")
include(":modules:economy")
include(":modules:restrictions")
include(":modules:oregeneration")
include(":modules:sit")
include(":modules:inventorysort")
include(":modules:treecapitator")
include(":modules:jail")
include(":modules:command:api")
include(":modules:command:bukkit")
include(
    ":modules:auth:api",
    ":modules:auth:dao",
    ":modules:auth:exposed",
    ":modules:auth:neoforge",
    ":modules:auth:forge",
)
include(":modules:invisible-item-frames")
include(":modules:gathering")
include(":modules:street")
