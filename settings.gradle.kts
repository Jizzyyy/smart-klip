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
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SmartKlip"
include(":app")
include(":core:designsystem")
include(":core:model")
include(":core:database")
include(":core:domain")
include(":core:network")
include(":core:data")
include(":core:datastore")
include(":feature:home")
include(":feature:quicksave")
include(":feature:collections")
include(":feature:detail")
include(":feature:settings")
include(":feature:widget")
