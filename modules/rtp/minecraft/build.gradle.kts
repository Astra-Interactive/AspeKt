plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("ru.astrainteractive.gradleplugin.java.version")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.publication")
    id("ru.astrainteractive.gradleplugin.rootinfo")
    alias(libs.plugins.gradle.fabric.loom)
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.Platform())
    rootPackage.set("ru.astrainteractive.aspekt.module.rtp.minecraft")
}

repositories {
    mavenCentral()
    maven("https://reposilite.astrainteractive.ru/releases") {
        content { includeGroupAndSubgroups("ru.astrainteractive") }
    }
    mavenLocal()
}

dependencies {
    minecraft(libs.minecraft.fabric.mojang)
    mappings(loom.officialMojangMappings())
}

dependencies {
    compileOnly(libs.guava)
    compileOnly(libs.minecraft.kyori.gson)
    compileOnly(libs.minecraft.kyori.legacy)
    compileOnly(libs.minecraft.kyori.plain)

    implementation(libs.klibs.kstorage)
    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.coroutines.core)
    implementation(libs.minecraft.astralibs.core)
    implementation(libs.minecraft.astralibs.minecraft.core)

    implementation(projects.modules.core.api)
    implementation(projects.modules.rtp.api)

    testImplementation(libs.tests.kotlin.test)
}

dependencies {
    compileOnly(libs.minecraft.brigadier)
    compileOnly(libs.minecraft.datafixerupper)
    compileOnly(libs.joml)
}
