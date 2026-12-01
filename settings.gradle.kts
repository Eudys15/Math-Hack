pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("PAT_TOKEN")
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("PAT_TOKEN")
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MorpheMathHacker"

// El plugin se aplica aquí
plugins {
    id("app.morphe.patches") version "1.3.4"
}
