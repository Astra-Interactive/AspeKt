plugins {
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.Api())
    rootPackage.set("ru.astrainteractive.aspekt.module.pvpguard.api")
}

dependencies {
    implementation(libs.kotlin.coroutines.core)

    testImplementation(libs.tests.kotlin.test)
}
