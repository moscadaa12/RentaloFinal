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
dependencyResolutionManagement {
    // Modo estricto, debemos definir dónde están las librerías
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // ¡LÍNEA FALTANTE! AÑADIR JITPACK PARA LIBRERÍAS DE TERCEROS (Material Calendar View)
        // settings.gradle.kts (Línea 21 Corregida)
        maven { url = uri("https://www.jitpack.io") } // <--- ¡Sintaxis Kotlin correcta!
    }
}

rootProject.name = "RentaloApp"
include(":app")