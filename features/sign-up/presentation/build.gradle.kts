plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.oleshchuk.teamties.feature.signup.presentation"
    resourcePrefix = "signup_"
}

setupCompose()
setupScreenshotTests()

dependencies {
    api(projects.features.signUp.domain)
    implementation(projects.core.essentials)
    implementation(projects.core.theme)
    implementation(projects.core.presentation)
    implementation(projects.core.navigationDsl)
    implementation(projects.core.commonAndroid)
    testImplementation(projects.core.presentationTest)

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
    implementation(libs.material.icons.core)
    implementation(libs.material.icons.extended)
}
