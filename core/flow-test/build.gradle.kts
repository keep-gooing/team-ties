plugins {
    alias(libs.plugins.custom.kotlin.library)
}

dependencies {
    api(libs.coroutines.core)
    api(libs.coroutines.test)
}
