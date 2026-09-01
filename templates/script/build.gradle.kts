plugins {
    alias(libs.plugins.custom.kotlin.script)
}

kotlinScript {
    scriptName = "create"
    mainClass = "com.oleshchuk.teamties.templates.script.MainKt"
}

tasks.register<Copy>("bundleScript") {
    dependsOn("fatJar")
    group = "build"
    from(tasks.named("fatJar").get().outputs.files)
    into(rootDir)
}

dependencies {

}