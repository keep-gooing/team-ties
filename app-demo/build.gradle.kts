plugins {
    alias(libs.plugins.custom.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "com.oleshchuk.teamties.demo"

    defaultConfig {
        applicationId = "com.oleshchuk.teamties.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(projects.features.chats.demo)
    implementation(projects.features.tasks.demo)
    implementation(projects.features.directory.demo)
    implementation(projects.features.calendar.demo)
    implementation(projects.features.search.demo)
    implementation(projects.features.init.demo)
    implementation(projects.features.signIn.demo)
    implementation(projects.features.signUp.demo)

    implementation(projects.core.theme)
    implementation(projects.core.commonAndroid)
    implementation(projects.navigation)

    implementation(libs.kotlin.reflection)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.kotlin.metadata.jvm)


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
