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
        // For Agora SDK if needed
        maven { url = uri("https://maven.zoom.us/artifactory/zoom-repo/") }
    }
}

rootProject.name = "StudentPortal"
include(":app")
