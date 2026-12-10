pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "stepik-android-kotlin"

// Задание 1: «Анализатор партий в крестики-нолики»
include(":tictactoe")
// Задание 2: «Обработка нажатий на уведомление»
include(":notifications")
