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
        flatDir {
            dirs("unityLibrary/libs")
        }
    }
}

rootProject.name = "Anum2"
include(":app")
include(":unityLibrary")
include (":unityLibrary:xrmanifest.androidlib")
include (":unityLibrary:FirebaseApp.androidlib")
include(":launcher")
