dependencies {
    compileOnlyApi("org.jetbrains:annotations:26.1.0")
    compileOnlyApi("net.kyori:adventure-api:4.7.0")
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            artifactId = "api"
        }
    }
}