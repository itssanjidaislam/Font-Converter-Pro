pluginManagement {
    // Kotlin 2.4 needs R8 9.1.29+, newer than the R8 bundled with AGP 8.13.1.
    buildscript {
        repositories {
            mavenCentral()
            maven { url = uri("https://storage.googleapis.com/r8-releases/raw") }
        }
        dependencies { classpath("com.android.tools:r8:9.1.29") }
    }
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
rootProject.name = "FontConverterPro"
include(":app")
