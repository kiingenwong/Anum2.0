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
        // Firebase Unity SDK wrappers (firebase-app-unity, firebase-auth-unity,
        // firebase-database-unity) are generated locally by Unity's External
        // Dependency Manager and live in the Unity project, not the Android one.
        maven { url = uri("C:/Anum_Unity/Assets/GeneratedLocalRepo/Firebase/m2repository") }
    }
}

rootProject.name = "Anum2"
include(":app")
include(":unityLibrary")
include (":unityLibrary:xrmanifest.androidlib")
include (":unityLibrary:FirebaseApp.androidlib")
include(":launcher")
