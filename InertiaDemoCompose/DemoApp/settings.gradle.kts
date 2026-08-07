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
        maven { url = uri("https://jitpack.io") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "DemoApp"
include(":app")

// Builds against the runtime checked out next to this app rather than the
// published artifact `app/build.gradle.kts` names, so a change to
// `runtime-compose` lands here without a jitpack release in between.
//
// This has to stay on until an inertia-compose carrying the MessagePack wire
// format is released: the editor speaks MessagePack now, and v1.0.9 still
// speaks JSON — which the editor reads as one integer followed by a frame's
// worth of trailing bytes.

// includeBuild("../../../runtime-compose/inertia-compose") {
//     dependencySubstitution {
//         substitute(module("com.github.hpennington:inertia-compose"))
//             .using(project(":lib"))
//     }
// }
 