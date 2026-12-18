dependencies {
    api(project(":common"))
    api(project(":paper:paper-api"))
    compileOnly("me.clip:placeholderapi:2.12.3")
    compileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            artifactId = "paper-common"
        }
    }
}