plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.compose)
}

android {
    namespace = "com.oleshchuk.teamties.core.presentation.test"
}
setupCompose()

dependencies {
    implementation(projects.core.theme)

    api(projects.core.presentation)
    api(projects.core.navigationDsl)
    api(projects.core.essentials)

    api(libs.androidx.appcompat)
    api(libs.junit)
    api(libs.mockk)
    api(libs.coroutines.test)
    api(projects.core.flowTest)

    implementation(platform(libs.androidx.compose.bom))
    api(libs.androidx.ui.test.junit4)
    api(libs.androidx.ui.test.manifest)
    api(libs.robolectric)
    api(libs.roborazzi)
}
