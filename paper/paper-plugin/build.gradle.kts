plugins {
    id("com.gradleup.shadow")
    alias(libs.plugins.run.paper)
}

dependencies {
    implementation(project(":paper:paper-common"))
    implementation(project(":paper:nms"))
    compileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
}

tasks.jar {
    enabled = false
}

tasks.shadowJar {
    archiveBaseName.set("JGuiWrapper")
    archiveClassifier.set("")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.runServer {
    minecraftVersion("26.4")
    jvmArgs("-DPaper.IgnoreJavaVersion=true")

    javaLauncher = javaToolchains.launcherFor {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<ProcessResources>().configureEach {
    val props = mapOf("version" to project.version)

    inputs.properties(props)

    filesMatching("plugin.yml") {
        expand(props)
    }
}