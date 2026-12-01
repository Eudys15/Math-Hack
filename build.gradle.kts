import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.4.0"
    id("app.morphe.patches") version "1.3.4" // Versión correcta del plugin
}

group = "app.morphe.patches"
version = "1.0.0"

dependencies {
    compileOnly("app.morphe:morphe-patcher:1.14.1") // Versión del patcher (opcional, el plugin suele gestionarla)
    compileOnly("com.android.tools.smali:smali:3.0.5")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.add("-Xexplicit-context-arguments")
    }
}
