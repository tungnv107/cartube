pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "CarTube"
include(":core-model", ":core-safety", ":android-auto-adapter", ":core-data", ":core-player", ":ui", ":app-mobile", ":app-automotive-video")
