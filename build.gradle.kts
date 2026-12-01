plugins {
    kotlin("jvm") version "1.9.22"
}

group = "app.morphe.patches"
version = "1.0.0"

// EL BLOQUE REPOSITORIES HA SIDO ELIMINADO

dependencies {
    // Revisa que estas líneas estén completas en tu archivo:
    compileOnly("com.github.revanced:revanced-patcher:19.0.0") // o la versión que uses
    compileOnly("com.android.tools.smali:smali:3.0.5")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions.jvmTarget = "17"
}
