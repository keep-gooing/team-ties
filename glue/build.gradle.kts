plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.oleshchuk.teamties.glue"
}

dependencies {
    implementation(projects.features.chats.domain)
    implementation(projects.features.tasks.domain)
    implementation(projects.features.directory.domain)
    implementation(projects.features.calendar.domain)
    implementation(projects.features.search.domain)
    implementation(projects.features.signUp.domain)
    implementation(projects.features.signIn.domain)
    implementation(projects.features.init.domain)
    implementation(projects.data)
    implementation(projects.core.data)
    implementation(projects.core.commonAndroid)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
}
