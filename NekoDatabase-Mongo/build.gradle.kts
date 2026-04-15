plugins {
    `java-library`
    `maven-publish`
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
    withSourcesJar()
}

dependencies {
    api(project(":NekoDatabase-API"))
    compileOnly("org.mongodb:mongodb-driver-sync:5.3.0-beta0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "NekoDatabase-Mongo"
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "reposiliteReleases"
            url = uri(providers.gradleProperty("nekoDatabasePublishUrl").orElse("http://110.42.99.246:8080/releases").get())
            isAllowInsecureProtocol = true
            credentials {
                username = providers.gradleProperty("nekoMavenUser").orElse(providers.environmentVariable("NEKO_MAVEN_USER")).orNull
                password = providers.gradleProperty("nekoMavenToken").orElse(providers.environmentVariable("NEKO_MAVEN_TOKEN")).orNull
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}
