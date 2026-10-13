import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.1.0"
    kotlin("plugin.serialization") version "2.1.0"
    id("org.jetbrains.kotlinx.kover") version "0.9.11"
    application
}

group = "com.oleshchuk.teamties.integration"
version = "0.1.0"

val ktorVersion = "3.0.3"
val logbackVersion = "1.5.12"
val serializationVersion = "1.7.3"

dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages:$ktorVersion")
    implementation("io.ktor:ktor-server-call-logging:$ktorVersion")

    implementation("io.ktor:ktor-client-core:$ktorVersion")
    implementation("io.ktor:ktor-client-cio:$ktorVersion")
    implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$serializationVersion")
    implementation("ch.qos.logback:logback-classic:$logbackVersion")

    testImplementation(kotlin("test"))
    testImplementation("io.ktor:ktor-server-test-host:$ktorVersion")
    testImplementation("io.ktor:ktor-client-mock:$ktorVersion")
    testImplementation("io.mockk:mockk:1.14.7")
}

application {
    mainClass.set("com.oleshchuk.teamties.integration.ApplicationKt")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runBotLoginCheck") {
    group = "verification"
    description = "Logs the Matrix bot in using env vars and prints the user id."
    mainClass.set("com.oleshchuk.teamties.integration.matrix.BotLoginCheckKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runJiraSetup") {
    group = "setup"
    description = "Checks Jira credentials, creates JIRA_PROJECT_KEY if missing and seeds demo issues."
    mainClass.set("com.oleshchuk.teamties.integration.jira.JiraSetupKt")
    classpath = sourceSets["main"].runtimeClasspath
}
