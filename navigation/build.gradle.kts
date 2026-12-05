plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.oleshchuk.teamties.navigation"
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}
setupCompose()

dependencies {
    implementation(projects.features.home.presentation)
    implementation(projects.features.chats.presentation)
    implementation(projects.features.tasks.presentation)
    implementation(projects.features.directory.presentation)
    implementation(projects.features.calendar.presentation)
    implementation(projects.features.search.presentation)
    implementation(projects.features.signUp.presentation)
    implementation(projects.features.init.presentation)
    implementation(projects.features.signIn.presentation)
    implementation(projects.core.navigationDsl)
    implementation(projects.core.theme)
    implementation(projects.core.essentials)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.material.icons.core)
    implementation(libs.material.icons.extended)
    testImplementation(libs.junit)
    testImplementation(projects.core.presentationTest)
}
