plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.oleshchuk.teamties.data"
}

dependencies {
    api(projects.core.essentials)
    implementation(projects.core.data)
    implementation(projects.features.chats.domain)
    implementation(projects.features.tasks.domain)
    implementation(projects.features.directory.domain)
    implementation(projects.features.calendar.domain)
    implementation(projects.features.search.domain)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Second Retrofit instance pointed at the integration service.
    implementation(libs.okhttp)
    implementation(libs.retrofit.converter.kotlinx.serialization)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
}
