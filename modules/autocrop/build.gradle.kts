plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.Context())
    rootPackage.set("ru.astrainteractive.aspekt.module.autocrop")
}

dependencies {
    compileOnly(libs.minecraft.paper.api)

    implementation(libs.klibs.kstorage)
    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.json.serialization)
    implementation(libs.kotlin.kaml.serialization)
    implementation(libs.minecraft.astralibs.core)
    implementation(libs.minecraft.astralibs.bukkit.core)
    implementation(libs.minecraft.bstats)

    implementation(projects.modules.core.api)
    implementation(projects.modules.core.bukkit)

    testImplementation(libs.tests.kotlin.test)
}
