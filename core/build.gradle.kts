// Uses the JDK the build runs on (CI pins Temurin 17). No explicit toolchain:
// we only need bytecode for 17, which JDK 17 and newer can both emit, and
// requiring a toolchain breaks on hosts that only have a newer JDK.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

extensions.configure<JavaPluginExtension> {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}


dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}
