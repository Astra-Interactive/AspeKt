plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.Context())
    rootPackage.set("ru.astrainteractive.aspekt.module.duel")
    technologyWords.add("bukkit")
}

dependencies {
    compileOnly(libs.minecraft.essentialsx)
    compileOnly(libs.minecraft.paper.api)
    compileOnly(libs.minecraft.papi)

    implementation(libs.klibs.kstorage)
    implementation(libs.klibs.mikro.core)
    implementation(libs.klibs.mikro.extensions)
    implementation(libs.kotlin.coroutines.core)
    implementation(libs.kotlin.json.serialization)
    implementation(libs.kotlin.kaml.serialization)
    implementation(libs.minecraft.astralibs.command)
    implementation(libs.minecraft.astralibs.bukkit.command)
    implementation(libs.minecraft.astralibs.core)
    implementation(libs.minecraft.astralibs.bukkit.core)

    implementation(projects.modules.core.api)
    implementation(projects.modules.core.bukkit)
    implementation(projects.modules.pvpGuard.api)

    testImplementation(libs.kotlin.coroutines.test)
    testImplementation(libs.minecraft.paper.api)
    testImplementation(libs.tests.kotlin.test)

    testImplementation(testFixtures(projects.modules.core.bukkit))
}
