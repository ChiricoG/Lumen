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
        // Google's mirror of Maven Central: Central itself often refuses Robolectric's large files (HTTP 429)
        exclusiveContent {
            forRepository { maven("https://maven-central.storage-download.googleapis.com/maven2/") }
            filter { includeGroupByRegex("org\\.robolectric.*") }
        }
        mavenCentral()
    }
}
rootProject.name = "Lumen"
include(":app", ":core", ":privileged")
include(":benchmark")
