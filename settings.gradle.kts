pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "EmailGame"
// ---------------------------------------------------------------
// MÓDULOS DEL PROYECTO
// Cada include(...) es una carpeta. ":core:common" = carpeta core/common
// ---------------------------------------------------------------

// La app: arranca todo y une las piezas
include(":app")

// core: cosas compartidas por todos (NO puede depender de feature ni minigames)
include(":core:common")
include(":core:designsystem")
include(":core:data")          // modelos + repositorios (Firebase)

// feature: las partes principales de la app
include(":feature:home")
include(":feature:emailgame")

// minigames: cada minijuego en su carpeta.
// Para BORRAR un minijuego: borra su carpeta, su línea aquí,
// su línea en app/build.gradle.kts y su línea en MiniGameRegistry.kt
include(":minigames:trivia")
