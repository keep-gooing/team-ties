import java.util.Properties

plugins {
    alias(libs.plugins.custom.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) file.inputStream().use(::load)
}

fun localProperty(key: String, default: String): String =
    localProperties.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() } ?: default

android {
    namespace = "com.oleshchuk.teamties"

    defaultConfig {
        applicationId = "com.oleshchuk.teamties"
        versionCode = 1
        versionName = "1.0"

        buildConfigField(
            "String",
            "MATRIX_BASE_URL",
            "\"${localProperty("MATRIX_BASE_URL", "http://10.0.2.2:8008/_matrix/client/v3/")}\"",
        )
        buildConfigField(
            "String",
            "INTEGRATION_BASE_URL",
            "\"${localProperty("INTEGRATION_BASE_URL", "http://10.0.2.2:8080/")}\"",
        )
        buildConfigField(
            "String",
            "BOT_USER_ID",
            "\"${localProperty("BOT_USER_ID", "@collabbot:localhost")}\"",
        )

        testInstrumentationRunnerArguments["clearPackageData"] = "true"
    }
    
    buildFeatures {
        buildConfig = true
    }

    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }

}

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.theme)
    implementation(projects.core.commonAndroid)
    implementation(projects.navigation)
    implementation(projects.glue)
    implementation(projects.features.init.presentation)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    ksp(libs.kotlin.metadata.jvm)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestUtil(libs.androidx.test.orchestrator)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
