plugins {
    kotlin("jvm") version "1.9.22"
}

group = "app.morphe.patches"
version = "1.0.0"

dependencies {
    compileOnly("app.revanced:revanced-patcher:22.0.1")
    compileOnly("com.android.tools.smali:smali:3.0.5")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions.jvmTarget = "17"
}
