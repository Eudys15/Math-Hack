plugins {
    kotlin("jvm") version "2.4.10" // Versión alineada con morphe-patcher 1.11.0
}
group = "app.morphe.patches"
version = "1.0.0"
dependencies {
    compileOnly("app.morphe:morphe-patcher:1.11.0") // Incluye fileWorkspace
    compileOnly("com.android.tools.smali:smali:3.0.5")
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + "-Xcontext-parameters" // Bandera actualizada
    }
}
