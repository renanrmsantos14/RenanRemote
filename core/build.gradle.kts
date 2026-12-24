import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Lógica pura do controle (protocolos IR, catálogo, candidatos): sem Android, testada em JVM comum.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

dependencies {
    testImplementation(libs.junit)
}
