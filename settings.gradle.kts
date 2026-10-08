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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "TeamTies"
include(":app")
include(":app-demo")
include(":templates:script")
include(":core:essentials")
include(":core:demo")
include(":core:common-android")
include(":core:theme")
include(":core:presentation")
include(":core:presentation-test")
include(":core:flow-test")
include(":core:navigation-dsl")
include(":core:data")
include(":navigation")
include(":data")
include(":glue")
include(":features:init:demo")
include(":features:init:domain")
include(":features:init:presentation")
include(":features:sign-in:demo")
include(":features:sign-in:domain")
include(":features:sign-in:presentation")
include(":features:sign-up:domain")
include(":features:sign-up:demo")
include(":features:sign-up:presentation")
include(":features:home:presentation")
include(":features:chats:domain")
include(":features:chats:demo")
include(":features:chats:presentation")
include(":features:tasks:domain")
include(":features:tasks:demo")
include(":features:tasks:presentation")
include(":features:directory:domain")
include(":features:directory:demo")
include(":features:directory:presentation")
include(":features:calendar:domain")
include(":features:calendar:demo")
include(":features:calendar:presentation")
include(":features:search:domain")
include(":features:search:demo")
include(":features:search:presentation")
