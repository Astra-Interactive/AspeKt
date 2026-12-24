plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
    `java-test-fixtures`
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.CorePlatform())
    rootPackage.set("ru.astrainteractive.aspekt.core")
}

dependencies {
    implementation(libs.klibs.kstorage)

    compileOnly(libs.minecraft.discordsrv)
    compileOnly(libs.minecraft.paper.api)
    compileOnly(libs.minecraft.vaultapi)

    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.coroutines.core)
    implementation(libs.minecraft.astralibs.command)
    implementation(libs.minecraft.astralibs.command.bukkit)
    implementation(libs.minecraft.astralibs.core)
    implementation(libs.minecraft.astralibs.core.bukkit)
    implementation(libs.minecraft.astralibs.menu.bukkit)

    implementation(projects.modules.core.api)

    testFixturesImplementation(libs.minecraft.paper.api)

    testImplementation(libs.kotlin.coroutines.test)
    testImplementation(libs.minecraft.paper.api)
    testImplementation(libs.tests.kotlin.test)
}
