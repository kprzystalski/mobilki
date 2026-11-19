// Skąd Gradle pobiera wtyczki potrzebne do budowania aplikacji Android?
pluginManagement {
    repositories {
        google()              // Wtyczka Android Gradle Plugin
        mavenCentral()        // Biblioteki Kotlin i inne zależności
        gradlePluginPortal()  // Wtyczki Gradle
    }
}

// Repozytoria używane przez zależności modułu app.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Nazwa projektu widoczna w Android Studio.
rootProject.name = "TodoComposeDwieAktywnosci"

// Nasza aplikacja ma tylko jeden moduł: app.
include(":app")
