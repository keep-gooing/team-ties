plugins {
    alias(libs.plugins.custom.android.library)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.oleshchuk.teamties.glue"
}

dependencies {
    implementation(projects.features.chats.presentation)
    implementation(projects.features.tasks.presentation)
    implementation(projects.features.directory.presentation)
    implementation(projects.features.calendar.presentation)
    implementation(projects.features.search.presentation)
    implementation(projects.features.signUp.presentation)
    implementation(projects.features.signIn.presentation)
    implementation(projects.features.init.presentation)
    implementation(projects.data)
    implementation(projects.core.data)
    implementation(projects.core.commonAndroid)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
}
