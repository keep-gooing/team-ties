plugins {
    alias(libs.plugins.kover)
}

subprojects {
    pluginManager.withPlugin("org.jetbrains.kotlinx.kover") {
        rootProject.dependencies.add("kover", this@subprojects)
    }
}

kover {
    currentProject {
        createVariant("coverage") {}
    }
    reports {
        filters {
            excludes {
                classes(
                    "*.BuildConfig",
                    "*.R",
                    "*.R$*",
                    "*_Factory",
                    "*_Factory$*",
                    "*_MembersInjector",
                    "*_HiltModules*",
                    "*_GeneratedInjector",
                    "*_ComponentTreeDeps",
                    "*_HiltComponents*",
                    "Hilt_*",
                    "*.Hilt_*",
                    "dagger.hilt.internal.*",
                    "hilt_aggregated_deps.*",
                    "*ComposableSingletons*",
                )
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
            }
        }
    }
}
