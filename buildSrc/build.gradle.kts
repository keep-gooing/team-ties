import org.gradle.accessors.dm.LibrariesForLibs

plugins {
    `kotlin-dsl`
}

dependencies {
    // implementation(files(LibrariesForLibs::class.java.protectionDomain.codeSource.location))
    implementation(libs.plugin.android.application)
    implementation(libs.plugin.android.library)
    implementation(libs.plugin.kotlin.jvm)
    implementation(libs.plugin.kotlin.android)
    implementation(libs.plugin.kotlin.compose)
    implementation(libs.plugin.kotlin.serialization)
    implementation(libs.plugin.hilt.android)
    implementation(libs.plugin.ksp)
    implementation(libs.plugin.roborazzi)
}
