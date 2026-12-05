plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose)
}

android {
    namespace = "com.oleshchuk.teamties.feature.init.presentation"
    resourcePrefix = "init_"
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

setupCompose()

dependencies {
    api(projects.features.init.domain)
    implementation(projects.core.presentation)
    implementation(projects.core.essentials)
    implementation(projects.core.theme)
    implementation(projects.core.navigationDsl)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(projects.core.presentationTest)
}
