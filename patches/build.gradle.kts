import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") // Sin versión, usa la que inyecta app.morphe.patches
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
