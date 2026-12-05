plugins {
    alias(libs.plugins.kover)
}

subprojects {
    pluginManager.withPlugin("org.jetbrains.kotlinx.kover") {
        rootProject.dependencies.add("kover", this@subprojects)
    }
}

val includeGeneratedCode = providers.gradleProperty("kover.includeGenerated").map(String::toBoolean).getOrElse(false)

kover {
    currentProject {
        createVariant("coverage") {}
    }
    reports {
        filters {
            excludes {
                if (!includeGeneratedCode) {
                    classes(
                        "*.BuildConfig",
                        "*.R",
                        "*.R$*",
                        "*_Factory",
                        "*_Factory$*",
                        "*Module_*Factory",
                        "*Module_*Factory$*",
                        "*_MembersInjector",
                        "*_HiltModules*",
                        "*_GeneratedInjector",
                        "*_ComponentTreeDeps",
                        "*_HiltComponents*",
                        "Hilt_*",
                        "*.Hilt_*",
                        "HiltWrapper_*",
                        "*.HiltWrapper_*",
                        "dagger.hilt.internal.*",
                        "hilt_aggregated_deps.*",
                        "*ComposableSingletons*",
                    )
                    annotatedBy(
                        "dagger.Module",
                        "androidx.compose.ui.tooling.preview.Preview",
                    )
                }
            }
        }
    }
}
