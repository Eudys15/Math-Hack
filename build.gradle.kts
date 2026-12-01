import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.jvm.tasks.Jar

plugins {
    kotlin("jvm") version "2.4.0"
}

group = "app.morphe.patches"
version = "1.0.0"

dependencies {
    compileOnly("app.morphe:morphe-patcher:1.14.0")
    compileOnly("com.android.tools.smali:smali:3.0.5")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.add("-Xexplicit-context-arguments")
    }
}

// Tarea para empaquetar el JAR como un .mpp (Morphe Patch Package)
tasks.register<Jar>("buildMpp") {
    archiveExtension.set("mpp")
    archiveBaseName.set("MathHacker")
    from(sourceSets.main.get().output)
    // Incluye las dependencias necesarias si el parche las requiere en tiempo de ejecución
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
